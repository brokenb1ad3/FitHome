package vn.fithome.app.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vn.fithome.app.R
import vn.fithome.app.data.ProgramDay
import vn.fithome.app.data.ProgramItem
import kotlin.random.Random

/** Màu riêng cho từng nhóm cơ (dùng cho nhãn và hình cơ thể). */
fun muscleColor(code: String): Color = when (code) {
    "chest" -> Color(0xFF1565C0)
    "back" -> Color(0xFF00897B)
    "shoulders" -> Color(0xFF5E35B1)
    "arms" -> Color(0xFF8E24AA)
    "abs" -> Color(0xFFFF8A3D)
    "legs" -> Color(0xFF2E7D32)
    "glutes" -> Color(0xFFD81B60)
    else -> Color(0xFF0288D1) // toàn thân
}

/** Nhãn nhóm cơ có màu riêng. */
@Composable
fun MuscleTag(code: String) {
    val c = muscleColor(code)
    Text(
        stringResource(Labels.muscle(code)),
        style = MaterialTheme.typography.labelMedium,
        color = c,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(c.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/** Liều tập gọn kiểu Fitbod: số to "3 × 12", chú thích nhỏ "hiệp × lần". */
@Composable
fun DoseBadge(item: ProgramItem) {
    Column(horizontalAlignment = Alignment.End) {
        val work = if (item.seconds != null) "${item.seconds}s" else "${item.reps ?: 0}"
        Text(
            if (item.sets > 1) "${item.sets} × $work" else work,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            stringResource(
                when {
                    item.sets > 1 && item.seconds != null -> R.string.dose_caption_sets_seconds
                    item.sets > 1 -> R.string.dose_caption_sets_reps
                    item.seconds != null -> R.string.dose_caption_seconds
                    else -> R.string.dose_caption_reps
                }
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Mức độ tập của từng nhóm cơ trong buổi (0..1), tính theo số hiệp của phần bài chính.
 * Bài "toàn thân" chia đều một phần cho mọi nhóm.
 */
fun muscleLoad(day: ProgramDay): Map<String, Float> {
    val load = mutableMapOf<String, Float>()
    day.items.filter { it.phase == "main" }.forEach { item ->
        val m = item.exercise?.muscleGroup ?: return@forEach
        if (m == "fullbody") {
            listOf("chest", "back", "shoulders", "arms", "abs", "legs", "glutes").forEach { load[it] = (load[it] ?: 0f) + item.sets * 0.35f }
        } else {
            load[m] = (load[m] ?: 0f) + item.sets.toFloat()
        }
    }
    val max = load.values.maxOrNull() ?: return emptyMap()
    return load.mapValues { (it.value / max).coerceIn(0f, 1f) }
}

/** Hình cơ thể mặt trước và mặt sau, tô màu vùng cơ được tập trong buổi. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BodyMap(day: ProgramDay, modifier: Modifier = Modifier) {
    val load = remember(day) { muscleLoad(day) }
    val base = MaterialTheme.colorScheme.surfaceVariant
    val head = MaterialTheme.colorScheme.outlineVariant
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BodyFigure(front = true, load = load, base = base, head = head, label = stringResource(R.string.body_front))
            BodyFigure(front = false, load = load, base = base, head = head, label = stringResource(R.string.body_back))
        }
        Spacer(Modifier.width(16.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f),
        ) {
            load.entries.sortedByDescending { it.value }.forEach { (m, _) -> MuscleTag(m) }
        }
    }
}

/** Hình cơ thể cho một bài tập: tô nhóm cơ chính của bài (bài toàn thân tô tất cả). */
@Composable
fun ExerciseBodyMap(muscleGroup: String, modifier: Modifier = Modifier) {
    val all = listOf("chest", "back", "shoulders", "arms", "abs", "legs", "glutes")
    val load = if (muscleGroup == "fullbody") all.associateWith { 0.6f } else mapOf(muscleGroup to 1f)
    val base = MaterialTheme.colorScheme.surfaceVariant
    val head = MaterialTheme.colorScheme.outlineVariant
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BodyFigure(front = true, load = load, base = base, head = head, label = stringResource(R.string.body_front))
            BodyFigure(front = false, load = load, base = base, head = head, label = stringResource(R.string.body_back))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) { MuscleTag(muscleGroup) }
    }
}

@Composable
private fun BodyFigure(front: Boolean, load: Map<String, Float>, base: Color, head: Color, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(width = 60.dp, height = 120.dp)) {
            val u = size.height / 20f
            val cx = size.width / 2f
            fun fill(m: String): Color {
                val v = load[m] ?: 0f
                return if (v <= 0f) base else muscleColor(m).copy(alpha = 0.35f + 0.65f * v)
            }
            fun part(m: String, left: Float, top: Float, right: Float, bottom: Float, r: Float = 0.8f) =
                drawRoundRect(fill(m), Offset(left, top), Size(right - left, bottom - top), CornerRadius(r * u))

            drawCircle(head, radius = 1.3f * u, center = Offset(cx, 1.5f * u))
            // Vai
            drawOval(fill("shoulders"), Offset(cx - 4.1f * u, 3.0f * u), Size(1.9f * u, 1.8f * u))
            drawOval(fill("shoulders"), Offset(cx + 2.2f * u, 3.0f * u), Size(1.9f * u, 1.8f * u))
            // Tay
            part("arms", cx - 4.4f * u, 5.0f * u, cx - 3.2f * u, 10.2f * u, 0.6f)
            part("arms", cx + 3.2f * u, 5.0f * u, cx + 4.4f * u, 10.2f * u, 0.6f)
            if (front) {
                part("chest", cx - 2.5f * u, 3.2f * u, cx - 0.1f * u, 5.6f * u)
                part("chest", cx + 0.1f * u, 3.2f * u, cx + 2.5f * u, 5.6f * u)
                part("abs", cx - 1.8f * u, 5.9f * u, cx + 1.8f * u, 9.4f * u)
                part("glutes", cx - 2.5f * u, 9.6f * u, cx + 2.5f * u, 10.9f * u, 0.5f) // hông
            } else {
                part("back", cx - 2.5f * u, 3.2f * u, cx + 2.5f * u, 8.6f * u)
                part("abs", cx - 1.6f * u, 8.8f * u, cx + 1.6f * u, 9.6f * u, 0.4f) // lưng dưới
                part("glutes", cx - 2.5f * u, 9.8f * u, cx - 0.1f * u, 12.0f * u, 1.1f)
                part("glutes", cx + 0.1f * u, 9.8f * u, cx + 2.5f * u, 12.0f * u, 1.1f)
            }
            // Chân
            val legTop = if (front) 11.1f * u else 12.2f * u
            part("legs", cx - 2.4f * u, legTop, cx - 0.3f * u, 19.6f * u, 0.9f)
            part("legs", cx + 0.3f * u, legTop, cx + 2.4f * u, 19.6f * u, 0.9f)
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Pháo giấy rơi liên tục, vẽ bằng Canvas (dùng khi lên trình độ mới). */
@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val pieces = remember {
        val colors = listOf(Color(0xFF1565C0), Color(0xFF4FC3F7), Color(0xFFFF8A3D), Color(0xFFFFD54F), Color(0xFFD81B60), Color(0xFF66BB6A))
        val r = Random(7)
        List(70) {
            Confetti(
                x = r.nextFloat(), delay = r.nextFloat(), speed = 0.6f + r.nextFloat() * 0.8f,
                drift = (r.nextFloat() - 0.5f) * 0.15f, spin = r.nextFloat() * 720f - 360f,
                w = 6f + r.nextFloat() * 6f, h = 10f + r.nextFloat() * 8f, color = colors[it % colors.size],
            )
        }
    }
    val t by rememberInfiniteTransition(label = "confetti").animateFloat(
        0f, 1f, infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart), label = "t",
    )
    Canvas(modifier.fillMaxSize()) { pieces.forEach { drawConfetti(it, t) } }
}

private data class Confetti(
    val x: Float, val delay: Float, val speed: Float, val drift: Float, val spin: Float,
    val w: Float, val h: Float, val color: Color,
)

private fun DrawScope.drawConfetti(c: Confetti, t: Float) {
    val p = ((t + c.delay) % 1f) * c.speed
    if (p > 1.1f) return
    val px = (c.x + c.drift * p) * size.width
    val py = -20f + p * (size.height + 40f)
    rotate(c.spin * p, Offset(px, py)) {
        drawRect(c.color, Offset(px - c.w.dp.toPx() / 2, py - c.h.dp.toPx() / 2), Size(c.w.dp.toPx(), c.h.dp.toPx()))
    }
}

/** Chấm tròn nhỏ dùng cho chú thích biểu đồ. */
@Composable
fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
