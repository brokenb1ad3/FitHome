package vn.fithome.app.ui.workout

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import vn.fithome.app.data.Adjustment
import vn.fithome.app.data.ProgramDay
import vn.fithome.app.data.ProgramItem
import vn.fithome.app.data.Repository
import vn.fithome.app.data.SessionExercise
import vn.fithome.app.data.SessionRequest
import vn.fithome.app.data.SingleSessionRequest

/** Cấu hình buổi tập lẻ: một bài chọn từ thư viện. */
data class SingleConfig(
    val exerciseCode: String,
    val sets: Int,
    val reps: Int?,
    val seconds: Int?,
    val restSeconds: Int = 30,
)

/** Một bước trong buổi tập: chuẩn bị, tập một hiệp, hoặc nghỉ. */
sealed interface Step {
    val itemIndex: Int

    data class Prepare(override val itemIndex: Int, val seconds: Int = 10) : Step
    data class Work(override val itemIndex: Int, val set: Int, val totalSets: Int) : Step
    /** itemIndex: bài sẽ tập tiếp theo sau khi nghỉ */
    data class Rest(override val itemIndex: Int, val nextSet: Int, val seconds: Int) : Step
}

enum class Phase { LOADING, ERROR, RUNNING, FEEDBACK, SAVING, DONE }

data class WorkoutState(
    val phase: Phase = Phase.LOADING,
    val day: ProgramDay? = null,
    val steps: List<Step> = emptyList(),
    val stepIndex: Int = 0,
    val remaining: Int = 0, // giây còn lại của bước có đếm ngược
    val stepElapsed: Int = 0, // giây đã trôi qua trong bước hiện tại
    val totalElapsed: Int = 0,
    val paused: Boolean = false,
    val itemSetsDone: List<Int> = emptyList(), // số hiệp đã làm của từng bài
    val feeling: String? = null,
    val error: String? = null,
    val adjustment: Adjustment? = null,
    val calories: Int = 0,
    val isSingle: Boolean = false,
    val setsDone: Int = 0, // tổng số hiệp đã hoàn thành
) {
    val step: Step? get() = steps.getOrNull(stepIndex)
    /** Số bài đã làm đủ tất cả các hiệp. */
    val completedCount: Int get() = day?.items.orEmpty().withIndex().count { (i, it) -> (itemSetsDone.getOrNull(i) ?: 0) >= it.sets }
    val totalSets: Int get() = day?.items?.sumOf { it.sets } ?: 0
    val workStepsTotal: Int get() = steps.count { it is Step.Work }
    val workStepsDone: Int get() = steps.take(stepIndex).count { it is Step.Work }
}

/**
 * dayOfWeek: tập theo buổi trong chương trình. single: tập lẻ một bài (khi đó bỏ qua dayOfWeek).
 */
class WorkoutViewModel(
    private val repo: Repository,
    private val dayOfWeek: Int,
    private val single: SingleConfig? = null,
) : ViewModel() {
    private val _state = MutableStateFlow(WorkoutState())
    val state: StateFlow<WorkoutState> = _state.asStateFlow()

    private var ticker: Job? = null
    private val tone = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 70) }.getOrNull()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(phase = Phase.LOADING, error = null) }
            val day = if (single != null) {
                // Tập lẻ: tạo một "buổi" chỉ gồm một bài để dùng lại toàn bộ màn hình tập
                val exercise = repo.exercise(single.exerciseCode).getOrElse {
                    _state.update { s -> s.copy(phase = Phase.ERROR, error = it.message) }
                    return@launch
                }
                ProgramDay(
                    dayOfWeek = 0,
                    type = "single",
                    title = exercise.name,
                    estimatedMinutes = 1,
                    items = listOf(
                        ProgramItem(
                            exerciseCode = exercise.code, phase = "main", sets = single.sets,
                            reps = single.reps, seconds = single.seconds, restSeconds = single.restSeconds, exercise = exercise,
                        )
                    ),
                )
            } else {
                val program = repo.program.value ?: repo.loadProgram().getOrElse {
                    _state.update { s -> s.copy(phase = Phase.ERROR, error = it.message) }
                    return@launch
                }
                program.day(dayOfWeek) ?: program.days.first()
            }
            val steps = buildSteps(day)
            _state.value = WorkoutState(
                phase = Phase.RUNNING,
                day = day,
                steps = steps,
                remaining = durationOf(steps.first(), day),
                itemSetsDone = List(day.items.size) { 0 },
                isSingle = single != null,
            )
            startTicker()
        }
    }

    private fun buildSteps(day: ProgramDay): List<Step> {
        val steps = mutableListOf<Step>(Step.Prepare(0))
        day.items.forEachIndexed { i, item ->
            for (set in 1..item.sets) {
                steps += Step.Work(i, set, item.sets)
                val isLast = i == day.items.lastIndex && set == item.sets
                if (!isLast) {
                    val nextIndex = if (set < item.sets) i else i + 1
                    val nextSet = if (set < item.sets) set + 1 else 1
                    steps += Step.Rest(nextIndex, nextSet, item.restSeconds)
                }
            }
        }
        return steps
    }

    /** Số giây đếm ngược của bước; 0 nghĩa là bước tính theo số lần (người dùng tự bấm Xong). */
    private fun durationOf(step: Step, day: ProgramDay): Int = when (step) {
        is Step.Prepare -> step.seconds
        is Step.Rest -> step.seconds
        is Step.Work -> day.items[step.itemIndex].seconds ?: 0
    }

    private fun startTicker() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val s = _state.value
                if (s.phase != Phase.RUNNING || s.paused) continue
                val countdown = s.step?.let { durationOf(it, s.day!!) } ?: 0
                if (countdown > 0) {
                    val left = s.remaining - 1
                    _state.update { it.copy(remaining = left, stepElapsed = it.stepElapsed + 1, totalElapsed = it.totalElapsed + 1) }
                    if (left in 1..3) beep(short = true)
                    if (left <= 0) advance(completed = true)
                } else {
                    _state.update { it.copy(stepElapsed = it.stepElapsed + 1, totalElapsed = it.totalElapsed + 1) }
                }
            }
        }
    }

    private fun beep(short: Boolean) {
        runCatching { tone?.startTone(if (short) ToneGenerator.TONE_PROP_BEEP else ToneGenerator.TONE_PROP_BEEP2, if (short) 120 else 300) }
    }

    /** Sang bước tiếp theo. completed = hiệp vừa rồi được tính là đã tập. */
    private fun advance(completed: Boolean) {
        val s = _state.value
        val day = s.day ?: return
        var done = s.itemSetsDone
        val step = s.step
        if (completed && step is Step.Work) {
            done = done.toMutableList().also { it[step.itemIndex] += 1 }
        }
        val setsDone = s.setsDone + if (completed && step is Step.Work) 1 else 0
        val nextIndex = s.stepIndex + 1
        if (nextIndex >= s.steps.size) {
            beep(short = false)
            _state.update { it.copy(itemSetsDone = done, setsDone = setsDone, phase = Phase.FEEDBACK, calories = estimateCalories(it.totalElapsed)) }
            return
        }
        beep(short = false)
        val next = s.steps[nextIndex]
        _state.update { it.copy(stepIndex = nextIndex, remaining = durationOf(next, day), stepElapsed = 0, itemSetsDone = done, setsDone = setsDone) }
    }

    /** Bấm "Xong" khi tập theo số lần, hoặc "Bỏ qua" khi đang nghỉ / chuẩn bị. */
    fun next() = advance(completed = true)

    /** Bỏ qua hiệp đang tập (nút ⏭, hoặc Kết thúc sớm ở bài tính theo giây): sang bước tiếp, hiệp này không được tính. */
    fun endSetEarly() = advance(completed = false)

    /** Bỏ qua cả bài hiện tại (không tính là hoàn thành). */
    fun skipExercise() {
        val s = _state.value
        val step = s.step as? Step.Work ?: return next()
        val lastStepOfItem = s.steps.indexOfLast { it is Step.Work && it.itemIndex == step.itemIndex }
        // Nhảy tới bước sau hiệp cuối của bài này, bỏ qua luôn phần nghỉ ngay sau đó.
        var target = lastStepOfItem + 1
        if (s.steps.getOrNull(target) is Step.Rest) target++
        if (target >= s.steps.size) {
            _state.update { it.copy(phase = Phase.FEEDBACK, calories = estimateCalories(it.totalElapsed)) }
            return
        }
        val next = s.steps[target]
        _state.update { it.copy(stepIndex = target, remaining = durationOf(next, it.day!!), stepElapsed = 0) }
    }

    fun togglePause() = _state.update { it.copy(paused = !it.paused) }

    fun setPaused(paused: Boolean) = _state.update { it.copy(paused = paused) }

    fun addRest(seconds: Int) = _state.update { if (it.step is Step.Rest) it.copy(remaining = it.remaining + seconds) else it }

    fun finishEarly() = _state.update { it.copy(paused = false, phase = Phase.FEEDBACK, calories = estimateCalories(it.totalElapsed)) }

    fun selectFeeling(feeling: String) = _state.update { it.copy(feeling = feeling) }

    fun save() {
        val s = _state.value
        val day = s.day ?: return
        _state.update { it.copy(phase = Phase.SAVING, error = null) }
        if (single != null) {
            viewModelScope.launch {
                repo.saveSingleSession(
                    SingleSessionRequest(
                        exerciseCode = single.exerciseCode, sets = single.sets, reps = single.reps, seconds = single.seconds,
                        completedSets = s.setsDone, durationSeconds = s.totalElapsed.coerceAtLeast(30), feeling = s.feeling ?: "ok",
                    )
                )
                    .onSuccess { res -> _state.update { it.copy(phase = Phase.DONE, calories = res.session.calories) } }
                    .onFailure { e -> _state.update { it.copy(phase = Phase.FEEDBACK, error = e.message) } }
            }
            return
        }
        viewModelScope.launch {
            val req = SessionRequest(
                dayOfWeek = day.dayOfWeek,
                durationSeconds = s.totalElapsed.coerceAtLeast(60),
                feeling = s.feeling ?: "ok",
                exercises = day.items.mapIndexed { i, it ->
                    val setsDone = s.itemSetsDone.getOrElse(i) { 0 }
                    SessionExercise(it.exerciseCode, setsDone >= it.sets, it.sets, it.reps, it.seconds, setsDone)
                },
            )
            repo.saveSession(req)
                .onSuccess { res ->
                    _state.update { it.copy(phase = Phase.DONE, adjustment = res.adjustment, calories = res.session.calories) }
                    repo.loadProgram()
                }
                .onFailure { e -> _state.update { it.copy(phase = Phase.FEEDBACK, error = e.message) } }
        }
    }

    private fun estimateCalories(seconds: Int): Int {
        val day = _state.value.day ?: return 0
        val met = day.items.mapNotNull { it.exercise?.met }.average().takeIf { !it.isNaN() } ?: 4.0
        val weight = repo.user.value?.profile?.weightKg ?: 60.0
        return Math.round(met * weight * seconds / 3600.0).toInt()
    }

    override fun onCleared() {
        ticker?.cancel()
        tone?.release()
    }
}
