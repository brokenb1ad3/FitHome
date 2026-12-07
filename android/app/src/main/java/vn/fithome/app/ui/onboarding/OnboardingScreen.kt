package vn.fithome.app.ui.onboarding

import vn.fithome.app.ui.theme.Ocean
import vn.fithome.app.ui.common.muscleColor
import vn.fithome.app.ui.common.SelectTile
import vn.fithome.app.ui.common.FitTextField
import vn.fithome.app.ui.common.ErrorBanner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.SignalCellularAlt2Bar
import androidx.compose.material.icons.outlined.SignalCellularAlt1Bar
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Male
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Height
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Female
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import vn.fithome.app.R
import vn.fithome.app.data.ProfileUpdateRequest
import vn.fithome.app.ui.common.Labels
import vn.fithome.app.ui.common.ProgressBar
import vn.fithome.app.ui.common.rememberRepository

private const val STEPS = 5

/** Thu thập thông tin để cá nhân hóa. Dùng cho lần đầu và khi sửa mục tiêu (editMode). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(editMode: Boolean, onDone: () -> Unit, onBack: () -> Unit) {
    val repo = rememberRepository()
    val scope = rememberCoroutineScope()
    val p = repo.user.value?.profile

    var step by rememberSaveable { mutableIntStateOf(0) }
    var goal by rememberSaveable { mutableStateOf(p?.goal ?: "lose_weight") }
    var level by rememberSaveable { mutableIntStateOf(p?.level ?: 1) }
    var minutes by rememberSaveable { mutableIntStateOf(p?.minutesPerSession ?: 30) }
    var days by rememberSaveable { mutableIntStateOf(p?.daysPerWeek ?: 3) }
    var equipment by remember { mutableStateOf((p?.equipment ?: listOf("none")).filter { it != "none" }) }
    var focus by remember { mutableStateOf(p?.focus ?: emptyList()) }
    var gender by rememberSaveable { mutableStateOf(p?.gender) }
    var age by rememberSaveable { mutableStateOf(p?.age?.toString() ?: "") }
    var height by rememberSaveable { mutableStateOf(p?.heightCm?.toString() ?: "") }
    var weight by rememberSaveable { mutableStateOf(p?.weightKg?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun save() {
        saving = true; error = null
        scope.launch {
            repo.updateProfile(
                ProfileUpdateRequest(
                    goal = goal, level = level, minutesPerSession = minutes, daysPerWeek = days,
                    equipment = listOf("none") + equipment, focus = focus, gender = gender,
                    age = age.toIntOrNull(), heightCm = height.toIntOrNull(), weightKg = weight.replace(',', '.').toDoubleOrNull(),
                )
            ).onSuccess { onDone() }.onFailure { error = it.message }
            saving = false
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { if (step > 0) step-- else if (editMode) onBack() },
                enabled = step > 0 || editMode,
            ) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null) }
            Column(Modifier.weight(1f).padding(end = 16.dp)) {
                Text(stringResource(R.string.onboarding_step, step + 1, STEPS), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                // Thanh bước dạng đoạn: bước hiện tại dài hơn
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    repeat(STEPS) { i ->
                        val w by animateDpAsState(if (i == step) 28.dp else 10.dp, label = "dot")
                        Box(
                            Modifier.width(w).height(8.dp).clip(RoundedCornerShape(50))
                                .background(if (i <= step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                        )
                    }
                }
            }
        }

        AnimatedContent(targetState = step, label = "onboarding", modifier = Modifier.weight(1f)) { s ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (s) {
                    0 -> {
                        Title(R.string.onboarding_goal_title, R.string.onboarding_goal_sub)
                        Labels.goals.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.height(IntrinsicSize.Max)) {
                                row.forEach { g ->
                                    SelectTile(
                                        stringResource(Labels.goal(g)), goal == g, goalIcon(g), goalColor(g), { goal = g },
                                        modifier = Modifier.weight(1f).fillMaxHeight(), desc = stringResource(Labels.goalDesc(g)), vertical = true,
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        Title(R.string.onboarding_level_title, R.string.onboarding_level_sub)
                        (1..3).forEach { l ->
                            SelectTile(
                                stringResource(Labels.level(l)), level == l, levelIcon(l), Color(0xFF5E35B1), { level = l },
                                modifier = Modifier.fillMaxWidth(), desc = stringResource(Labels.levelDesc(l)),
                            )
                        }
                    }
                    2 -> {
                        Title(R.string.onboarding_time_title, R.string.onboarding_time_sub)
                        SubTitle(Icons.Outlined.Timer, R.string.onboarding_minutes)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 20, 30, 45).forEach { m ->
                                NumberTile("$m", stringResource(R.string.unit_minutes), minutes == m, Modifier.weight(1f)) { minutes = m }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        SubTitle(Icons.Outlined.CalendarMonth, R.string.onboarding_days)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (2..6).forEach { d ->
                                NumberTile("$d", stringResource(R.string.unit_per_week), days == d, Modifier.weight(1f)) { days = d }
                            }
                        }
                    }
                    3 -> {
                        Title(R.string.onboarding_equipment_title, R.string.onboarding_equipment_sub)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.height(IntrinsicSize.Max)) {
                            SelectTile(stringResource(R.string.equipment_none), true, Icons.Outlined.SelfImprovement, Color(0xFF00897B), {}, Modifier.weight(1f).fillMaxHeight(), vertical = true)
                            listOf("dumbbell" to Icons.Outlined.FitnessCenter, "band" to Icons.Outlined.Cable).forEach { (e, icon) ->
                                SelectTile(
                                    stringResource(Labels.equipment(e)), e in equipment, icon, Color(0xFF2E7D32),
                                    { equipment = if (e in equipment) equipment - e else equipment + e },
                                    Modifier.weight(1f).fillMaxHeight(), vertical = true,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        SubTitle(Icons.Outlined.TrackChanges, R.string.onboarding_focus)
                        Text(stringResource(R.string.onboarding_focus_sub), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Labels.muscles.filter { it != "fullbody" }.forEach { m ->
                                MuscleChip(stringResource(Labels.muscle(m)), muscleColor(m), m in focus) { focus = if (m in focus) focus - m else focus + m }
                            }
                        }
                    }
                    else -> {
                        Title(R.string.onboarding_body_title, R.string.onboarding_body_sub)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                Triple("male", R.string.gender_male, Icons.Outlined.Male),
                                Triple("female", R.string.gender_female, Icons.Outlined.Female),
                                Triple("other", R.string.gender_other, Icons.Outlined.Person),
                            ).forEach { (g, label, icon) ->
                                SelectTile(stringResource(label), gender == g, icon, Ocean, { gender = if (gender == g) null else g }, Modifier.weight(1f), vertical = true)
                            }
                        }
                        NumberField(age, { age = it }, R.string.field_age, Icons.Outlined.Cake)
                        NumberField(height, { height = it }, R.string.field_height, Icons.Outlined.Height)
                        NumberField(weight, { weight = it }, R.string.field_weight, Icons.Outlined.MonitorWeight, decimal = true)
                        Text(stringResource(R.string.onboarding_disclaimer), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Column(Modifier.padding(20.dp)) {
            error?.let { ErrorBanner(it, Modifier.padding(bottom = 8.dp)) }
            Button(
                onClick = { if (step < STEPS - 1) step++ else save() },
                enabled = !saving,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(54.dp).shadow(8.dp, RoundedCornerShape(50), spotColor = Ocean),
            ) {
                when {
                    saving -> CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    step < STEPS - 1 -> Text(stringResource(R.string.action_next), fontWeight = FontWeight.Bold)
                    editMode -> Text(stringResource(R.string.action_save_program), fontWeight = FontWeight.Bold)
                    else -> Text(stringResource(R.string.action_create_program), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Title(title: Int, sub: Int) {
    Column(Modifier.padding(bottom = 4.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(4.dp))
        Text(stringResource(sub), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SubTitle(icon: ImageVector, text: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(text), style = MaterialTheme.typography.titleSmall)
    }
}

/** Ô số lớn chọn được (số phút, số buổi). */
@Composable
private fun NumberTile(value: String, unit: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface),
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(if (selected) 4.dp else 0.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
            Text(unit, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun MuscleChip(text: String, color: Color, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(50))
            .background(if (selected) color else color.copy(alpha = 0.10f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) {
            Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else color)
    }
}

private fun goalIcon(g: String): ImageVector = when (g) {
    "lose_weight" -> Icons.Outlined.LocalFireDepartment
    "build_muscle" -> Icons.Outlined.FitnessCenter
    "endurance" -> Icons.AutoMirrored.Outlined.DirectionsRun
    else -> Icons.Outlined.FavoriteBorder
}

private fun goalColor(g: String): Color = when (g) {
    "lose_weight" -> Color(0xFFFF8A3D)
    "build_muscle" -> Color(0xFF1565C0)
    "endurance" -> Color(0xFF00897B)
    else -> Color(0xFFD81B60)
}

private fun levelIcon(l: Int): ImageVector = when (l) {
    1 -> Icons.Outlined.SignalCellularAlt1Bar
    2 -> Icons.Outlined.SignalCellularAlt2Bar
    else -> Icons.Outlined.SignalCellularAlt
}

@Composable
private fun NumberField(value: String, onChange: (String) -> Unit, label: Int, icon: ImageVector, decimal: Boolean = false) {
    FitTextField(
        value = value,
        onValueChange = { v -> if (v.length <= 5 && v.all { it.isDigit() || (decimal && (it == '.' || it == ',')) }) onChange(v) },
        label = stringResource(label),
        icon = icon,
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
    )
}
