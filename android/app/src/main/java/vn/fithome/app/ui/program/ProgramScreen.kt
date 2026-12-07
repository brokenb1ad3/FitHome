package vn.fithome.app.ui.program

import vn.fithome.app.ui.common.BodyMap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import vn.fithome.app.R
import vn.fithome.app.data.ProgramDay
import vn.fithome.app.ui.common.Dates
import vn.fithome.app.ui.common.ErrorBox
import vn.fithome.app.ui.common.Labels
import vn.fithome.app.ui.common.LoadingBox
import vn.fithome.app.ui.common.ProgressBar
import vn.fithome.app.ui.common.Tag
import vn.fithome.app.ui.common.itemDoseText
import vn.fithome.app.ui.common.rememberRepository
import vn.fithome.app.ui.library.ExerciseRow

@Composable
fun ProgramScreen(onBack: () -> Unit, onStartWorkout: (Int) -> Unit, onOpenExercise: (String) -> Unit) {
    val repo = rememberRepository()
    val program by repo.program.collectAsStateWithLifecycle()
    var error by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf<Int?>(program?.next?.dayOfWeek) }
    var retry by remember { mutableIntStateOf(0) }

    LaunchedEffect(retry) {
        if (repo.program.value == null) repo.loadProgram().onFailure { error = it.message }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null) }
            Text(stringResource(R.string.program_title), style = MaterialTheme.typography.titleMedium)
        }
        val p = program
        when {
            p == null && error != null -> ErrorBox(error!!, onRetry = { error = null; retry++ })
            p == null -> LoadingBox()
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(p.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(
                                stringResource(R.string.program_week_of, p.weekNumber, p.totalWeeks) + " · " +
                                    stringResource(R.string.program_started, Dates.dayMonth(p.startedAt)),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Spacer(Modifier.height(10.dp))
                            ProgressBar(p.progressPercent / 100f)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                stringResource(
                                    R.string.program_params,
                                    p.params.minutesPerSession,
                                    p.params.daysPerWeek,
                                    p.params.restSeconds,
                                    Math.round(p.params.repsMultiplier * 100).toInt(),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
                items(p.days, key = { it.dayOfWeek }) { day ->
                    DayCard(
                        day = day,
                        isNext = p.next?.dayOfWeek == day.dayOfWeek,
                        expanded = expanded == day.dayOfWeek,
                        onToggle = { expanded = if (expanded == day.dayOfWeek) null else day.dayOfWeek },
                        onStart = { onStartWorkout(day.dayOfWeek) },
                        onOpenExercise = onOpenExercise,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCard(
    day: ProgramDay,
    isNext: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    onStart: () -> Unit,
    onOpenExercise: (String) -> Unit,
) {
    Card(
        onClick = onToggle,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        border = if (isNext) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Labels.dayLong(day.dayOfWeek)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(day.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.home_workout_meta, day.estimatedMinutes, day.items.size),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isNext) Tag(stringResource(R.string.program_next))
                Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null)
            }
            AnimatedVisibility(expanded) {
                Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.body_title), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    BodyMap(day, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(4.dp))
                    var lastPhase = ""
                    day.items.forEach { item ->
                        if (item.phase != lastPhase) {
                            lastPhase = item.phase
                            Text(stringResource(Labels.phase(item.phase)), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        item.exercise?.let { ex -> ExerciseRow(ex, item = item) { onOpenExercise(ex.code) } }
                    }
                    Spacer(Modifier.height(4.dp))
                    Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_start_workout))
                    }
                }
            }
        }
    }
}
