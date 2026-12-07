package vn.fithome.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val goal: String = "lose_weight",
    val level: Int = 1,
    val minutesPerSession: Int = 30,
    val daysPerWeek: Int = 3,
    val equipment: List<String> = listOf("none"),
    val focus: List<String> = emptyList(),
    val gender: String? = null,
    val age: Int? = null,
    val heightCm: Int? = null,
    val weightKg: Double? = null,
)

@Serializable
data class User(
    val id: String,
    val name: String,
    val email: String,
    val onboarded: Boolean = false,
    val profile: Profile = Profile(),
)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(val name: String, val email: String, val password: String)

@Serializable
data class AuthResponse(val token: String, val user: User)

@Serializable
data class ProfileUpdateRequest(
    val name: String? = null,
    val goal: String,
    val level: Int,
    val minutesPerSession: Int,
    val daysPerWeek: Int,
    val equipment: List<String>,
    val focus: List<String>,
    val gender: String? = null,
    val age: Int? = null,
    val heightCm: Int? = null,
    val weightKg: Double? = null,
)

@Serializable
data class NameUpdateRequest(val name: String)

@Serializable
data class ProfileUpdateResponse(val user: User, val programChanged: Boolean = false)

@Serializable
data class Exercise(
    val code: String,
    val name: String,
    val nameVi: String? = null,
    val muscleGroup: String,
    val slot: String,
    val level: Int,
    val equipment: String,
    val mode: String,
    val defaultReps: Int? = null,
    val defaultSeconds: Int? = null,
    val met: Double = 4.0,
    val images: List<String> = emptyList(),
    val instructionsVi: List<String> = emptyList(),
    val instructionsEn: List<String> = emptyList(),
    val youtubeId: String? = null,
) {
    val isTimed: Boolean get() = mode == "time"
}

@Serializable
data class ProgramItem(
    val exerciseCode: String,
    val phase: String,
    val sets: Int,
    val reps: Int? = null,
    val seconds: Int? = null,
    val restSeconds: Int,
    val exercise: Exercise? = null,
)

@Serializable
data class ProgramDay(
    val dayOfWeek: Int,
    val type: String,
    val title: String,
    val estimatedMinutes: Int,
    val items: List<ProgramItem>,
)

@Serializable
data class ProgramParams(
    val goal: String,
    val level: Int,
    val minutesPerSession: Int,
    val daysPerWeek: Int,
    val equipment: List<String> = emptyList(),
    val focus: List<String> = emptyList(),
    val repsMultiplier: Double = 1.0,
    val restSeconds: Int = 30,
    val step: Int = 0,
)

@Serializable
data class Adjustment(
    val date: String,
    val ruleId: String,
    val title: String,
    val message: String,
)

@Serializable
data class NextWorkout(val dayOfWeek: Int, val inDays: Int, val isToday: Boolean)

@Serializable
data class Program(
    val id: String,
    val name: String,
    val startedAt: String,
    val totalWeeks: Int,
    val weekNumber: Int,
    val progressPercent: Int,
    val params: ProgramParams,
    val days: List<ProgramDay>,
    val next: NextWorkout? = null,
    val missed: List<Int> = emptyList(), // các buổi đã qua trong tuần mà chưa tập (có thể tập bù)
    val doneToday: Boolean = false,
    val latestAdjustment: Adjustment? = null,
) {
    fun day(dayOfWeek: Int): ProgramDay? = days.firstOrNull { it.dayOfWeek == dayOfWeek }
}

@Serializable
data class SessionExercise(
    val exerciseCode: String,
    val completed: Boolean,
    val sets: Int,
    val reps: Int? = null,
    val seconds: Int? = null,
    val setsDone: Int? = null,
)

@Serializable
data class SessionRequest(
    val dayOfWeek: Int,
    val durationSeconds: Int,
    val feeling: String,
    val exercises: List<SessionExercise>,
)

@Serializable
data class WorkoutSession(
    @SerialName("_id") val id: String,
    val title: String? = null,
    val date: String,
    val durationSeconds: Int,
    val plannedCount: Int = 0,
    val completedCount: Int = 0,
    val plannedSets: Int = 0,
    val completedSets: Int = 0,
    val completionRate: Double = 0.0,
    val feeling: String = "ok",
    val calories: Int = 0,
    val simulated: Boolean = false,
    val kind: String = "program",
) {
    val isSingle: Boolean get() = kind == "single"
}

@Serializable
data class SingleSessionRequest(
    val exerciseCode: String,
    val sets: Int,
    val reps: Int? = null,
    val seconds: Int? = null,
    val completedSets: Int,
    val durationSeconds: Int,
    val feeling: String,
)

@Serializable
data class SessionResponse(val session: WorkoutSession, val adjustment: Adjustment? = null)

@Serializable
data class SimulateRequest(val scenario: String)

@Serializable
data class SimulateResponse(val adjustment: Adjustment, val program: Program)

@Serializable
data class PeriodStats(val sessions: Int = 0, val planned: Int = 0, val extra: Int = 0, val minutes: Int = 0, val calories: Int = 0)

@Serializable
data class DailyStat(val dayOfWeek: Int, val date: String, val minutes: Int, val sessions: Int, val done: Boolean = false)

@Serializable
data class WeeklyStat(val weekStart: String, val sessions: Int, val minutes: Int)

@Serializable
data class ProgressSummary(
    val week: PeriodStats = PeriodStats(),
    val month: PeriodStats = PeriodStats(),
    val total: PeriodStats = PeriodStats(),
    val streak: Int = 0,
    val avgCompletion: Int = 0,
    val daily: List<DailyStat> = emptyList(),
    val weekly: List<WeeklyStat> = emptyList(),
)

@Serializable
data class ErrorBody(val message: String? = null)
