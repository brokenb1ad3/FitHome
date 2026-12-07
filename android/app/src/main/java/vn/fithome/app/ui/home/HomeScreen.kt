package vn.fithome.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import vn.fithome.app.R
import vn.fithome.app.data.Program
import vn.fithome.app.data.ProgressSummary
import vn.fithome.app.ui.common.Dates
import vn.fithome.app.ui.common.ErrorBox
import vn.fithome.app.ui.common.Labels
import vn.fithome.app.ui.common.LoadingBox
import vn.fithome.app.ui.common.SectionTitle
import vn.fithome.app.ui.common.RingProgress
import vn.fithome.app.ui.common.StreakHero
import vn.fithome.app.ui.common.rememberRepository
import vn.fithome.app.ui.theme.Accent
import vn.fithome.app.ui.theme.Ocean
import vn.fithome.app.ui.theme.OceanDark
import vn.fithome.app.ui.theme.Sky

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onStartWorkout: (Int) -> Unit, onOpenProgram: () -> Unit) {
    val repo = rememberRepository()
    val user by repo.user.collectAsStateWithLifecycle()
    val program by repo.program.collectAsStateWithLifecycle()
    val refresh by repo.refresh.collectAsStateWithLifecycle()
    var progress by remember { mutableStateOf<ProgressSummary?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(refresh, reloadKey) {
        loading = true; error = null
        repo.loadProgram().onFailure { error = it.message }
        repo.progress().onSuccess { progress = it }
        loading = false
    }

    val p = program
    when {
        p == null && error != null -> ErrorBox(error!!, onRetry = { reloadKey++ })
        p == null -> LoadingBox()
        else -> PullToRefreshBox(isRefreshing = loading, onRefresh = { reloadKey++ }) {
            HomeContent(user?.name ?: "", p, progress, onStartWorkout, onOpenProgram)
        }
    }
}

@Composable
private fun HomeContent(
    name: String,
    program: Program,
    progress: ProgressSummary?,
    onStartWorkout: (Int) -> Unit,
    onOpenProgram: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.home_greeting), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(name, style = MaterialTheme.typography.headlineMedium)
            }
            StreakHero(progress?.streak ?: 0)
        }

        NextWorkoutCard(program, onStartWorkout)

        // Buổi đã qua trong tuần mà chưa tập: cho phép tập bù (sang tuần mới thì hết)
        if (program.missed.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.home_missed_title), style = MaterialTheme.typography.titleSmall)
                program.missed.forEach { d ->
                    val day = program.day(d)
                    OutlinedButton(onClick = { onStartWorkout(d) }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            stringResource(R.string.home_missed_item, stringResource(Labels.dayLong(d)), day?.title ?: ""),
                            modifier = Modifier.weight(1f),
                        )
                        Text(stringResource(R.string.action_makeup), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        WeekRingsCard(program, progress)

        program.latestAdjustment?.let { adj ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Row(Modifier.padding(14.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(adj.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(adj.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.home_week_schedule)) {
            TextButton(onClick = onOpenProgram) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.action_view_program))
            }
        }
        WeekStrip(program, progress)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun NextWorkoutCard(program: Program, onStartWorkout: (Int) -> Unit) {
    val next = program.next
    val day = next?.let { program.day(it.dayOfWeek) }
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(28.dp), spotColor = Ocean)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(OceanDark, Ocean, Sky))),
    ) {
        // Icon trang trí mờ ở góc
        Icon(
            Icons.Outlined.FitnessCenter,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.10f),
            modifier = Modifier.size(150.dp).align(Alignment.TopEnd).offset(x = 30.dp, y = (-20).dp),
        )
        Column(Modifier.padding(22.dp)) {
            val whenText = when {
                next == null -> ""
                next.isToday -> stringResource(R.string.home_today, stringResource(Labels.dayLong(next.dayOfWeek)))
                next.inDays == 1 -> stringResource(R.string.home_done_today_next)
                next.inDays >= 7 || next.dayOfWeek < Dates.todayDayOfWeek() ->
                    stringResource(R.string.home_next_week, stringResource(Labels.dayLong(next.dayOfWeek)))
                else -> stringResource(R.string.home_next_day, stringResource(Labels.dayLong(next.dayOfWeek)))
            }
            Text(whenText.uppercase(), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            Text(day?.title ?: "", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Text(program.name, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
            if (day != null) {
                Spacer(Modifier.height(14.dp))
                val equip = program.params.equipment.filter { it != "none" }
                val equipText = if (equip.isEmpty()) stringResource(R.string.equipment_none)
                else equip.map { stringResource(Labels.equipment(it)) }.joinToString(", ")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassChip(Icons.Outlined.Timer, stringResource(R.string.home_chip_minutes, day.estimatedMinutes))
                    GlassChip(Icons.AutoMirrored.Outlined.FormatListBulleted, stringResource(R.string.home_chip_exercises, day.items.size))
                }
                Spacer(Modifier.height(8.dp))
                GlassChip(Icons.Outlined.FitnessCenter, equipText)
            }
            Spacer(Modifier.height(18.dp))
            if (program.doneToday) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.home_done_today), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(12.dp))
            }
            if (day != null) {
                Button(
                    onClick = { onStartWorkout(day.dayOfWeek) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Ocean),
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(if (next?.isToday == true) R.string.action_start_workout else R.string.action_train_early),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/** Nhãn trong suốt trên nền gradient. */
@Composable
private fun GlassChip(icon: ImageVector, text: String) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.18f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = Color.White, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

/** Vòng tiến độ tuần kiểu Apple Fitness: buổi (vòng lớn), phút tập và chương trình (vòng nhỏ). */
@Composable
private fun WeekRingsCard(program: Program, progress: ProgressSummary?) {
    val planned = program.params.daysPerWeek
    val sessions = progress?.week?.sessions ?: 0
    val minutes = progress?.week?.minutes ?: 0
    val plannedMinutes = planned * program.params.minutesPerSession
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RingProgress(sessions.toFloat() / planned, 112.dp, 12.dp, Ocean) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$sessions/$planned", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(stringResource(R.string.home_ring_sessions), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.home_this_week), style = MaterialTheme.typography.titleSmall)
                progress?.week?.extra?.takeIf { it > 0 }?.let {
                    Text(stringResource(R.string.home_extra_sessions, it), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                }
            }
            Spacer(Modifier.width(20.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SmallRingRow(
                    progress = if (plannedMinutes > 0) minutes.toFloat() / plannedMinutes else 0f,
                    color = Sky,
                    label = stringResource(R.string.home_ring_minutes),
                    value = stringResource(R.string.home_minutes_value, minutes, plannedMinutes),
                )
                SmallRingRow(
                    progress = program.progressPercent / 100f,
                    color = Accent,
                    label = stringResource(R.string.home_ring_program),
                    value = "${program.progressPercent}%",
                )
            }
        }
    }
}

@Composable
private fun SmallRingRow(progress: Float, color: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RingProgress(progress, 48.dp, 7.dp, color)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun WeekStrip(program: Program, progress: ProgressSummary?) {
    val today = Dates.todayDayOfWeek()
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            (1..7).forEach { d ->
                val scheduled = program.day(d) != null
                val done = progress?.daily?.firstOrNull { it.dayOfWeek == d }?.done == true
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(Labels.dayShort(d)),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (d == today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal,
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(
                            when {
                                done -> MaterialTheme.colorScheme.primary
                                scheduled -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (done) Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        else if (scheduled) Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    }
                }
            }
        }
    }
}
