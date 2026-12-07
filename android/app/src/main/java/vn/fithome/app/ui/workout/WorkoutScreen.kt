package vn.fithome.app.ui.workout

import vn.fithome.app.ui.theme.SkyLight
import vn.fithome.app.ui.common.SelectTile
import vn.fithome.app.ui.common.ErrorBanner
import androidx.compose.material.icons.outlined.SentimentVerySatisfied
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.SentimentDissatisfied
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import vn.fithome.app.ui.common.ConfettiOverlay
import vn.fithome.app.ui.theme.SkyText
import vn.fithome.app.ui.theme.Sky
import vn.fithome.app.ui.theme.OceanDark
import vn.fithome.app.ui.theme.Ocean
import vn.fithome.app.ui.theme.AccentText
import vn.fithome.app.ui.theme.Accent
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.background
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.RepeatMode
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import vn.fithome.app.R
import vn.fithome.app.data.ProgramItem
import vn.fithome.app.ui.common.Dates
import vn.fithome.app.ui.common.ErrorBox
import vn.fithome.app.ui.common.ExerciseImage
import vn.fithome.app.ui.common.ExerciseName
import vn.fithome.app.ui.common.Labels
import vn.fithome.app.ui.common.LoadingBox
import vn.fithome.app.ui.common.ProgressBar
import vn.fithome.app.ui.common.StatCard
import vn.fithome.app.ui.common.itemDoseText
import vn.fithome.app.ui.common.rememberRepository

@Composable
fun WorkoutScreen(dayOfWeek: Int, onExit: () -> Unit, single: SingleConfig? = null) {
    val repo = rememberRepository()
    val key = if (single != null) "single-${single.exerciseCode}-${single.sets}-${single.reps}-${single.seconds}" else "workout-$dayOfWeek"
    val vm: WorkoutViewModel = viewModel(key = key) { WorkoutViewModel(repo, dayOfWeek, single) }
    val state by vm.state.collectAsStateWithLifecycle()
    var confirmExit by remember { mutableStateOf(false) }
    // Mở hộp thoại dừng thì tạm dừng đồng hồ; "Tập tiếp" chỉ chạy lại nếu trước đó đang chạy.
    var resumeAfterDialog by remember { mutableStateOf(false) }
    val openExit = {
        resumeAfterDialog = !state.paused
        vm.setPaused(true)
        confirmExit = true
    }
    val closeExit = {
        confirmExit = false
        if (resumeAfterDialog) vm.setPaused(false)
    }

    // Giữ màn hình sáng trong lúc tập
    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    BackHandler(enabled = state.phase == Phase.RUNNING) { openExit() }

    when (state.phase) {
        Phase.LOADING -> LoadingBox()
        Phase.ERROR -> ErrorBox(state.error ?: "", onRetry = vm::load)
        Phase.RUNNING -> RunningContent(state, vm, onClose = openExit)
        Phase.FEEDBACK, Phase.SAVING -> FeedbackContent(state, vm, onDiscard = onExit)
        Phase.DONE -> DoneContent(state, onExit)
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = closeExit,
            icon = { Icon(Icons.Outlined.PauseCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(R.string.workout_exit_title)) },
            text = { Text(stringResource(R.string.workout_exit_message)) },
            confirmButton = {
                TextButton(onClick = { confirmExit = false; vm.finishEarly() }) { Text(stringResource(R.string.workout_exit_save)) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { confirmExit = false; onExit() }) { Text(stringResource(R.string.workout_exit_discard)) }
                    TextButton(onClick = closeExit) { Text(stringResource(R.string.workout_exit_continue)) }
                }
            },
        )
    }
}

@Composable
private fun RunningContent(state: WorkoutState, vm: WorkoutViewModel, onClose: () -> Unit) {
    val day = state.day ?: return
    val step = state.step ?: return
    val item = day.items[step.itemIndex]

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Outlined.Close, contentDescription = null) }
            Column(Modifier.weight(1f)) {
                Text(day.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (state.isSingle) stringResource(R.string.workout_single_label)
                    else stringResource(R.string.workout_exercise_of, step.itemIndex + 1, day.items.size),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(Dates.clock(state.totalElapsed), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(end = 16.dp))
        }
        Box(Modifier.padding(horizontal = 20.dp)) {
            ProgressBar(if (state.workStepsTotal == 0) 0f else state.workStepsDone.toFloat() / state.workStepsTotal)
        }

        when (step) {
            is Step.Work -> WorkStep(state, step, item, vm)
            is Step.Rest -> RestStep(state, step, item, vm, title = stringResource(R.string.workout_rest))
            is Step.Prepare -> RestStep(state, null, item, vm, title = stringResource(R.string.workout_prepare))
        }
    }
}

@Composable
private fun WorkStep(state: WorkoutState, step: Step.Work, item: ProgramItem, vm: WorkoutViewModel) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Ảnh lớn tràn ngang, mờ dần xuống nền; nhãn phần tập và số hiệp đặt trên ảnh (tối giản kiểu Nike Training Club)
        val bg = MaterialTheme.colorScheme.background
        Box(Modifier.fillMaxWidth().aspectRatio(1.05f)) {
            ExerciseImage(item.exercise, Modifier.fillMaxSize(), animate = !state.paused)
            Box(
                Modifier.fillMaxWidth().height(90.dp).align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, bg)))
            )
            Row(Modifier.align(Alignment.TopStart).padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OverlayChip(stringResource(Labels.phase(item.phase)))
                OverlayChip(stringResource(R.string.workout_set_of, step.set, step.totalSets))
            }
        }
        Text(
            item.exercise?.name ?: "",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        )
        if (item.seconds != null) {
            Countdown(state.remaining, item.seconds, Dates.clock(state.remaining))
        } else {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("${item.reps}", fontSize = 96.sp, lineHeight = 96.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.workout_reps_unit), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 14.dp))
            }
            Text(Dates.clock(state.stepElapsed), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = vm::togglePause, modifier = Modifier.size(56.dp)) {
                Icon(if (state.paused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause, contentDescription = null)
            }
            if (item.seconds != null) {
                // Bài tính theo thời gian: hiệp chỉ được tính khi hết giờ; dừng sớm thì hiệp này không được tính.
                FilledTonalButton(
                    onClick = vm::endSetEarly,
                    modifier = Modifier.height(56.dp).widthIn(min = 170.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ),
                ) {
                    Icon(Icons.Outlined.StopCircle, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.workout_end_set_early),
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            } else {
                Button(onClick = vm::next, modifier = Modifier.height(56.dp).width(170.dp)) {
                    Icon(Icons.Outlined.Check, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.workout_done_set))
                }
            }
            // Bỏ qua 1 hiệp: sang phần nghỉ / hiệp sau, hiệp này không được tính
            FilledTonalIconButton(onClick = vm::endSetEarly, modifier = Modifier.size(56.dp)) {
                Icon(Icons.Outlined.SkipNext, contentDescription = stringResource(R.string.workout_skip_set))
            }
        }
        if (state.paused) Text(stringResource(R.string.workout_paused), color = MaterialTheme.colorScheme.tertiary)
    }
}

@Composable
private fun OverlayChip(text: String) {
    Text(
        text,
        color = Color.White,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f)).padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun RestStep(state: WorkoutState, step: Step.Rest?, nextItem: ProgramItem, vm: WorkoutViewModel, title: String) {
    val total = when (val s = state.step) {
        is Step.Rest -> s.seconds
        is Step.Prepare -> s.seconds
        else -> 1
    }
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyLight, MaterialTheme.colorScheme.background)))
            .verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(if (step != null) Icons.Outlined.SelfImprovement else Icons.Outlined.Bolt, contentDescription = null, tint = SkyText, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.headlineSmall, color = SkyText)
        }
        Countdown(state.remaining, total, "${state.remaining}", color = Sky)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (step != null) {
                FilledTonalButton(onClick = { vm.addRest(10) }, shape = RoundedCornerShape(50), modifier = Modifier.height(52.dp)) {
                    Text(stringResource(R.string.workout_add_10s), fontWeight = FontWeight.Bold)
                }
            }
            FilledTonalIconButton(onClick = vm::togglePause, modifier = Modifier.size(52.dp)) {
                Icon(if (state.paused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause, contentDescription = null)
            }
            Button(onClick = vm::next, shape = RoundedCornerShape(50), modifier = Modifier.height(52.dp)) {
                Icon(Icons.Outlined.SkipNext, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.workout_skip_rest), fontWeight = FontWeight.Bold)
            }
        }
        if (state.paused) Text(stringResource(R.string.workout_paused), color = MaterialTheme.colorScheme.tertiary)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(4.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ExerciseImage(nextItem.exercise, Modifier.size(100.dp).clip(RoundedCornerShape(18.dp)))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        stringResource(R.string.workout_next_up).uppercase(),
                        style = MaterialTheme.typography.labelMedium, color = Color.White,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(Ocean).padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                    Text(nextItem.exercise?.name ?: "", style = MaterialTheme.typography.titleMedium)
                    val setText = step?.let { stringResource(R.string.workout_set_of, it.nextSet, nextItem.sets) + " · " } ?: ""
                    Text(setText + itemDoseText(nextItem), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun Countdown(remaining: Int, total: Int, label: String, color: Color = Ocean) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
        CircularProgressIndicator(
            progress = { if (total <= 0) 0f else remaining.toFloat() / total },
            modifier = Modifier.fillMaxSize(),
            strokeWidth = 14.dp,
            color = color,
            trackColor = color.copy(alpha = 0.15f),
            strokeCap = StrokeCap.Round,
        )
        Text(label, fontSize = 60.sp, fontWeight = FontWeight.Black, color = if (color == Sky) SkyText else color)
    }
}

@Composable
private fun FeedbackContent(state: WorkoutState, vm: WorkoutViewModel, onDiscard: () -> Unit) {
    val day = state.day ?: return
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(Brush.linearGradient(listOf(OceanDark, Ocean, Sky))), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Flag, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(stringResource(R.string.feedback_title), style = MaterialTheme.typography.headlineSmall)
                Text(day.title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DoneStat(Icons.Outlined.Timer, stringResource(R.string.stat_time), Dates.clock(state.totalElapsed), Ocean, Modifier.weight(1f))
            DoneStat(Icons.Outlined.FitnessCenter, stringResource(R.string.stat_sets), "${state.setsDone}/${state.totalSets}", SkyText, Modifier.weight(1f))
            DoneStat(Icons.Outlined.LocalFireDepartment, stringResource(R.string.stat_calories), "${state.calories}", AccentText, Modifier.weight(1f))
        }
        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.feedback_question), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.feedback_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.height(IntrinsicSize.Max)) {
            Labels.feelings.forEach { f ->
                val (icon, color) = when (f) {
                    "easy" -> Icons.Outlined.SentimentVerySatisfied to Color(0xFF43A047)
                    "hard" -> Icons.Outlined.SentimentDissatisfied to Accent
                    else -> Icons.Outlined.SentimentSatisfied to Ocean
                }
                SelectTile(
                    stringResource(Labels.feeling(f)), state.feeling == f, icon, color, { vm.selectFeeling(f) },
                    Modifier.weight(1f).fillMaxHeight(), vertical = true,
                )
            }
        }
        state.error?.let { ErrorBanner(it) }
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = vm::save,
            enabled = state.feeling != null && state.phase != Phase.SAVING,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(54.dp),
        ) {
            if (state.phase == Phase.SAVING) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(stringResource(R.string.action_save_session), fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onDiscard, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(stringResource(R.string.workout_exit_discard), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DoneContent(state: WorkoutState, onExit: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        DoneBody(state, onExit)
        // Lên trình độ mới (luật R1): bắn pháo giấy
        if (state.adjustment?.ruleId == "R1_LEVEL_UP") ConfettiOverlay()
    }
}

@Composable
private fun DoneBody(state: WorkoutState, onExit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hiệu ứng: cúp bật ra (spring) và vòng sáng lan tỏa phía sau
        var shown by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { shown = true }
        val scale by animateFloatAsState(
            if (shown) 1f else 0.3f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
            label = "trophy",
        )
        val pulse = rememberInfiniteTransition(label = "pulse")
        val glow by pulse.animateFloat(
            0.85f, 1.1f,
            infiniteRepeatable(tween(1200), RepeatMode.Reverse),
            label = "glow",
        )
        Spacer(Modifier.height(24.dp))
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
            Box(
                Modifier.size(170.dp).graphicsLayer { scaleX = glow; scaleY = glow }
                    .clip(CircleShape).background(Sky.copy(alpha = 0.18f))
            )
            Box(
                Modifier.size(130.dp).graphicsLayer { scaleX = scale; scaleY = scale }
                    .shadow(12.dp, CircleShape, spotColor = Ocean)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(OceanDark, Ocean, Sky))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(68.dp))
            }
            // Chấm màu trang trí như pháo giấy
            listOf(
                Triple(-70, -60, Accent), Triple(72, -48, Sky), Triple(-80, 40, Ocean),
                Triple(78, 56, Accent), Triple(0, -86, Ocean), Triple(-30, 82, Sky),
            ).forEach { (x, y, c) ->
                Box(
                    Modifier.offset(x.dp, y.dp).graphicsLayer { scaleX = scale; scaleY = scale; alpha = scale.coerceIn(0f, 1f) }
                        .size(10.dp).clip(CircleShape).background(c)
                )
            }
        }
        Text(stringResource(R.string.done_title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(stringResource(R.string.done_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            DoneStat(Icons.Outlined.Timer, stringResource(R.string.stat_time), Dates.clock(state.totalElapsed), Ocean, Modifier.weight(1f))
            DoneStat(
                Icons.Outlined.FitnessCenter, stringResource(R.string.stat_sets),
                if (state.isSingle) "${state.setsDone}/${state.day?.items?.firstOrNull()?.sets ?: 0}" else "${state.setsDone}/${state.totalSets}",
                SkyText, Modifier.weight(1f),
            )
            DoneStat(Icons.Outlined.LocalFireDepartment, stringResource(R.string.stat_calories), "${state.calories}", AccentText, Modifier.weight(1f))
        }
        state.adjustment?.let { adj ->
            val levelUp = adj.ruleId == "R1_LEVEL_UP"
            Card(colors = CardDefaults.cardColors(containerColor = if (levelUp) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer)) {
                Row(Modifier.padding(16.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(adj.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(adj.message, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onExit, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(54.dp)) {
            Text(stringResource(R.string.action_back_home), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DoneStat(icon: ImageVector, label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.10f)),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = color, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
