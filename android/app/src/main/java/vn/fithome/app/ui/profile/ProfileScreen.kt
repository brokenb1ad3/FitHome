package vn.fithome.app.ui.profile

import vn.fithome.app.ui.theme.SkyText
import vn.fithome.app.ui.theme.Sky
import vn.fithome.app.ui.theme.OceanDark
import vn.fithome.app.ui.theme.Ocean
import vn.fithome.app.ui.theme.Accent
import vn.fithome.app.data.ProgressSummary
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import vn.fithome.app.R
import vn.fithome.app.ui.common.InitialsAvatar
import vn.fithome.app.ui.common.Labels
import vn.fithome.app.ui.common.rememberRepository

@Composable
fun ProfileScreen(onEditGoals: () -> Unit, onLoggedOut: () -> Unit) {
    val repo = rememberRepository()
    val scope = rememberCoroutineScope()
    val user by repo.user.collectAsStateWithLifecycle()
    var editingName by remember { mutableStateOf(false) }

    var summary by remember { mutableStateOf<ProgressSummary?>(null) }
    val refresh by repo.refresh.collectAsStateWithLifecycle()
    LaunchedEffect(refresh) { repo.progress().onSuccess { summary = it } }

    val u = user ?: return
    val p = u.profile

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // ---- Banner gradient + thẻ thành tích đè lên mép dưới ----
        Box(Modifier.fillMaxWidth()) {
            Box(
                Modifier.fillMaxWidth().height(230.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Brush.linearGradient(listOf(OceanDark, Ocean, Sky))),
            ) {
                Icon(
                    Icons.Outlined.FitnessCenter, contentDescription = null, tint = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.size(180.dp).align(Alignment.TopEnd).offset(x = 40.dp, y = (-30).dp),
                )
                Row(Modifier.padding(start = 20.dp, end = 8.dp, top = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(80.dp).clip(CircleShape).background(Color.White).padding(3.dp)) {
                        InitialsAvatar(u.name, size = 74.dp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(u.name, style = MaterialTheme.typography.headlineSmall, color = Color.White, maxLines = 1)
                        Text(u.email, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BannerChip(stringResource(Labels.goal(p.goal)))
                            BannerChip(stringResource(Labels.level(p.level)))
                        }
                    }
                    IconButton(onClick = { editingName = true }) {
                        Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.profile_edit_name), tint = Color.White)
                    }
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(6.dp),
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 175.dp),
            ) {
                Row(Modifier.padding(vertical = 16.dp)) {
                    AchievementCell(Icons.Outlined.EmojiEvents, Ocean, "${summary?.total?.sessions ?: 0}", stringResource(R.string.profile_total_sessions), Modifier.weight(1f))
                    AchievementCell(Icons.Filled.LocalFireDepartment, Accent, "${summary?.streak ?: 0}", stringResource(R.string.profile_streak), Modifier.weight(1f))
                    AchievementCell(Icons.Outlined.Timer, SkyText, "${summary?.month?.minutes ?: 0}", stringResource(R.string.profile_month_minutes), Modifier.weight(1f))
                }
            }
        }

        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // ---- Chỉ số cơ thể + BMI ----
            if (p.heightCm != null && p.weightKg != null && p.heightCm > 0) {
                BodyCard(p.heightCm, p.weightKg)
            }

            // ---- Thông số tập luyện ----
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.profile_training), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    SettingRow(Icons.Outlined.Flag, Ocean, R.string.profile_goal, stringResource(Labels.goal(p.goal)))
                    SettingRow(Icons.Outlined.SignalCellularAlt, Color(0xFF5E35B1), R.string.profile_level, stringResource(Labels.level(p.level)))
                    SettingRow(Icons.Outlined.Timer, SkyText, R.string.profile_minutes_per_session, stringResource(R.string.minutes_value, p.minutesPerSession))
                    SettingRow(Icons.Outlined.CalendarMonth, Color(0xFF00897B), R.string.profile_days_per_week, stringResource(R.string.days_value, p.daysPerWeek))
                    SettingRow(Icons.Outlined.FitnessCenter, Color(0xFF2E7D32), R.string.profile_equipment, p.equipment.map { stringResource(Labels.equipment(it)) }.joinToString(", "))
                    SettingRow(
                        Icons.Outlined.TrackChanges, Accent, R.string.profile_focus,
                        if (p.focus.isEmpty()) stringResource(R.string.profile_focus_none) else p.focus.map { stringResource(Labels.muscle(it)) }.joinToString(", "),
                        divider = false,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onEditGoals, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_edit_goals), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ---- Đăng xuất ----
            OutlinedButton(
                onClick = { scope.launch { repo.logout(); onLoggedOut() } },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.05f),
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_logout), fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(4.dp))
        }
    }

    if (editingName) {
        EditNameDialog(
            current = u.name,
            onDismiss = { editingName = false },
            onSave = { newName, onError ->
                scope.launch {
                    repo.updateName(newName)
                        .onSuccess { editingName = false }
                        .onFailure { onError(it.message ?: "") }
                }
            },
        )
    }
}

@Composable
private fun EditNameDialog(current: String, onDismiss: () -> Unit, onSave: (String, (String) -> Unit) -> Unit) {
    var name by remember { mutableStateOf(current) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(stringResource(R.string.profile_edit_name)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = { Text(stringResource(R.string.field_name)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                isError = error != null,
                supportingText = error?.let { { Text(it) } },
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(name) { error = it } }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun BannerChip(text: String) {
    Text(
        text,
        color = Color.White,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.2f)).padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
private fun AchievementCell(icon: ImageVector, color: Color, value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SettingRow(icon: ImageVector, color: Color, label: Int, value: String, divider: Boolean = true) {
    Column {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(stringResource(label), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Text(
                value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End, maxLines = 2, modifier = Modifier.widthIn(max = 180.dp),
            )
        }
        if (divider) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), modifier = Modifier.padding(start = 48.dp))
    }
}

/** Chiều cao, cân nặng, BMI và thanh phân loại (Gầy / Bình thường / Thừa cân / Béo phì, ngưỡng cho người châu Á). */
@Composable
private fun BodyCard(heightCm: Int, weightKg: Double) {
    val bmi = weightKg / ((heightCm / 100.0) * (heightCm / 100.0))
    val (labelRes, color) = when {
        bmi < 18.5 -> R.string.bmi_under to Color(0xFF29B6F6)
        bmi < 23 -> R.string.bmi_normal to Color(0xFF43A047)
        bmi < 25 -> R.string.bmi_over to Color(0xFFFFA726)
        else -> R.string.bmi_obese to Color(0xFFE53935)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.profile_body_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Row {
                BodyValue(stringResource(R.string.profile_height), "$heightCm", "cm", Modifier.weight(1f))
                BodyValue(stringResource(R.string.profile_weight), formatNumber(weightKg), "kg", Modifier.weight(1f))
                Column(Modifier.weight(1f)) {
                    Text("BMI", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(String.format(java.util.Locale.US, "%.1f", bmi), style = MaterialTheme.typography.titleLarge, color = color)
                    Text(stringResource(labelRes), style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(14.dp))
            // Thanh 4 vùng, thang 15..32, chấm đánh dấu vị trí BMI
            val zones = listOf(15.0 to 18.5, 18.5 to 23.0, 23.0 to 25.0, 25.0 to 32.0)
            val zoneColors = listOf(Color(0xFF29B6F6), Color(0xFF43A047), Color(0xFFFFA726), Color(0xFFE53935))
            BoxWithConstraints(Modifier.fillMaxWidth().height(18.dp)) {
                val w = maxWidth
                Row(Modifier.fillMaxWidth().height(8.dp).align(Alignment.Center).clip(RoundedCornerShape(50))) {
                    zones.forEachIndexed { i, (a, b) ->
                        Box(Modifier.weight(((b - a) / 17.0).toFloat()).fillMaxHeight().background(zoneColors[i]))
                    }
                }
                val pos = ((bmi.coerceIn(15.0, 32.0) - 15.0) / 17.0).toFloat()
                Box(
                    Modifier.offset(x = w * pos - 9.dp).size(18.dp).clip(CircleShape).background(Color.White).padding(3.dp)
                        .clip(CircleShape).background(color)
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth()) {
                listOf(R.string.bmi_under, R.string.bmi_normal, R.string.bmi_over, R.string.bmi_obese).forEach {
                    Text(stringResource(it), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BodyValue(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.width(3.dp))
            Text(unit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 3.dp))
        }
    }
}

private fun formatNumber(x: Double): String = if (x % 1.0 == 0.0) x.toInt().toString() else String.format(java.util.Locale.US, "%.1f", x)
