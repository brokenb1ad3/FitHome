package vn.fithome.app.ui.progress

import vn.fithome.app.ui.theme.Sky
import vn.fithome.app.ui.theme.Ocean
import vn.fithome.app.ui.common.LegendDot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import vn.fithome.app.R
import vn.fithome.app.data.Adjustment
import vn.fithome.app.data.ProgressSummary
import vn.fithome.app.data.WorkoutSession
import vn.fithome.app.ui.common.Dates
import vn.fithome.app.ui.common.ErrorBox
import vn.fithome.app.ui.common.Labels
import vn.fithome.app.ui.common.LoadingBox
import vn.fithome.app.ui.common.SectionTitle
import vn.fithome.app.ui.common.StatCard
import vn.fithome.app.ui.common.Tag
import vn.fithome.app.ui.common.rememberRepository

@Composable
fun ProgressScreen() {
    val repo = rememberRepository()
    val refresh by repo.refresh.collectAsStateWithLifecycle()
    var summary by remember { mutableStateOf<ProgressSummary?>(null) }
    var sessions by remember { mutableStateOf<List<WorkoutSession>>(emptyList()) }
    var adjustments by remember { mutableStateOf<List<Adjustment>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var retry by remember { mutableIntStateOf(0) }

    LaunchedEffect(refresh, retry) {
        error = null
        repo.progress().onSuccess { summary = it }.onFailure { error = it.message }
        repo.sessions().onSuccess { sessions = it }
        repo.adjustments().onSuccess { adjustments = it }
    }

    val s = summary
    when {
        s == null && error != null -> ErrorBox(error!!, onRetry = { retry++ })
        s == null -> LoadingBox()
        else -> Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(R.string.progress_title), style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    stringResource(R.string.home_this_week),
                    stringResource(R.string.sessions_ratio, s.week.sessions, s.week.planned),
                    Modifier.weight(1f),
                    note = s.week.extra.takeIf { it > 0 }?.let { stringResource(R.string.home_extra_sessions, it) },
                )
                StatCard(stringResource(R.string.progress_streak), stringResource(R.string.progress_streak_value, s.streak), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(stringResource(R.string.progress_week_minutes), stringResource(R.string.minutes_value, s.week.minutes), Modifier.weight(1f))
                StatCard(stringResource(R.string.progress_week_calories), "${s.week.calories} kcal", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(stringResource(R.string.progress_month), stringResource(R.string.progress_month_value, s.month.sessions, s.month.minutes), Modifier.weight(1f))
                StatCard(stringResource(R.string.progress_completion), "${s.avgCompletion}%", Modifier.weight(1f))
            }

            val weekMinutes = s.daily.sumOf { it.minutes }
            val activeDays = s.daily.count { it.minutes > 0 }
            ChartCard(
                stringResource(R.string.progress_chart_week),
                subtitle = stringResource(R.string.chart_week_subtitle, weekMinutes, if (activeDays > 0) weekMinutes / activeDays else 0),
                legend = {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LegendDot(Ocean, stringResource(R.string.chart_legend_today))
                        LegendDot(Sky, stringResource(R.string.chart_legend_other_days))
                    }
                },
            ) {
                BarChart(
                    values = s.daily.map { it.minutes },
                    labels = s.daily.map { stringResource(Labels.dayShort(it.dayOfWeek)) },
                    highlight = Dates.todayDayOfWeek() - 1,
                )
            }
            ChartCard(
                stringResource(R.string.progress_chart_4weeks),
                subtitle = stringResource(R.string.chart_4weeks_subtitle, s.weekly.sumOf { it.sessions }),
                legend = {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LegendDot(Ocean, stringResource(R.string.chart_legend_this_week))
                        LegendDot(Sky, stringResource(R.string.chart_legend_prev_weeks))
                    }
                },
            ) {
                BarChart(
                    values = s.weekly.map { it.sessions },
                    labels = s.weekly.map { Dates.dayMonth(it.weekStart) },
                    highlight = s.weekly.lastIndex,
                    valueSuffix = "",
                )
            }

            if (adjustments.isNotEmpty()) {
                SectionTitle(stringResource(R.string.progress_adjustments))
                adjustments.take(5).forEach { a ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(a.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f))
                                Text(Dates.dayMonth(a.date), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                            Text(a.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(a.ruleId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f))
                        }
                    }
                }
            }

            SectionTitle(stringResource(R.string.progress_history))
            if (sessions.isEmpty()) {
                Text(stringResource(R.string.progress_no_history), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    sessions.forEachIndexed { i, ss ->
                        if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(ss.title ?: "", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    Dates.full(ss.date) + " · " + stringResource(R.string.minutes_value, ss.durationSeconds / 60) +
                                        " · " + (if (ss.plannedSets > 0) stringResource(R.string.history_sets_done, ss.completedSets, ss.plannedSets) else stringResource(if (ss.isSingle) R.string.history_sets_done else R.string.history_done, ss.completedCount, ss.plannedCount)),
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Tag(stringResource(Labels.feeling(ss.feeling)))
                                if (ss.isSingle) Tag(stringResource(R.string.history_single), MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ChartCard(title: String, subtitle: String? = null, legend: (@Composable () -> Unit)? = null, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Spacer(Modifier.height(16.dp))
            content()
            legend?.let {
                Spacer(Modifier.height(12.dp))
                it()
            }
        }
    }
}

/**
 * Biểu đồ cột bo tròn, vẽ bằng Box (không cần thư viện ngoài).
 * Mỗi cột có rãnh nền nhạt; cột được nhấn (hôm nay / tuần này) tô gradient; cột mọc lên khi mở màn hình.
 */
@Composable
private fun BarChart(values: List<Int>, labels: List<String>, highlight: Int, valueSuffix: String = "'") {
    val max = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val grow by animateFloatAsState(if (shown) 1f else 0f, tween(700), label = "bars")
    Row(Modifier.fillMaxWidth().height(170.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
        values.forEachIndexed { i, v ->
            val isHi = i == highlight
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Text(
                    if (v > 0) "$v$valueSuffix" else "",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isHi) FontWeight.Bold else FontWeight.Normal,
                    color = if (isHi) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier.width(26.dp).weight(1f).clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    if (v > 0) {
                        Box(
                            Modifier.fillMaxWidth()
                                .fillMaxHeight(fraction = ((v.toFloat() / max) * grow).coerceIn(0.08f, 1f))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isHi) Brush.verticalGradient(listOf(Sky, Ocean))
                                    else Brush.verticalGradient(listOf(Sky.copy(alpha = 0.55f), Sky))
                                ),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    labels.getOrElse(i) { "" },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isHi) FontWeight.Bold else FontWeight.Normal,
                    color = if (isHi) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}
