package vn.fithome.app.ui.common

import androidx.compose.animation.Crossfade
import vn.fithome.app.ui.theme.Accent
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import kotlinx.coroutines.delay
import vn.fithome.app.R
import vn.fithome.app.data.Exercise
import vn.fithome.app.data.ProgramItem
import vn.fithome.app.ui.theme.AccentLight
import vn.fithome.app.ui.theme.AccentText

/**
 * Ảnh minh họa bài tập. Dữ liệu có 2 ảnh (tư thế bắt đầu và kết thúc),
 * nên hiển thị luân phiên để tạo cảm giác động tác như ảnh GIF.
 */
@Composable
fun ExerciseImage(exercise: Exercise?, modifier: Modifier = Modifier, animate: Boolean = true) {
    val images = exercise?.images.orEmpty()
    var index by remember(exercise?.code) { mutableIntStateOf(0) }
    if (animate && images.size > 1) {
        LaunchedEffect(exercise?.code) {
            while (true) {
                delay(900)
                index = (index + 1) % images.size
            }
        }
    }
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (images.isEmpty()) {
            PlaceholderIcon()
        } else {
            Crossfade(targetState = images[index % images.size], label = "exercise-frame") { url ->
                SubcomposeAsyncImage(
                    model = url,
                    contentDescription = exercise?.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp) } },
                    error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { PlaceholderIcon() } },
                )
            }
        }
    }
}

@Composable
private fun PlaceholderIcon() {
    Icon(
        Icons.Outlined.FitnessCenter,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
        modifier = Modifier.size(40.dp),
    )
}

/** Tên hiển thị: tên tiếng Anh, kèm tên tiếng Việt bên dưới nếu có. */
@Composable
fun ExerciseName(exercise: Exercise?, modifier: Modifier = Modifier, large: Boolean = false) {
    Column(modifier) {
        Text(
            exercise?.name ?: "",
            style = if (large) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
        )
        exercise?.nameVi?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** "3 hiệp × 12 lần" hoặc "2 hiệp × 30 giây" */
@Composable
fun itemDoseText(item: ProgramItem): String {
    val work = if (item.seconds != null) stringResource(R.string.dose_seconds, item.seconds)
    else stringResource(R.string.dose_reps, item.reps ?: 0)
    return if (item.sets > 1) stringResource(R.string.dose_sets, item.sets, work) else work
}

@Composable
fun Tag(text: String, container: Color = MaterialTheme.colorScheme.secondaryContainer, content: Color = MaterialTheme.colorScheme.onSecondaryContainer) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = content,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun StreakBadge(streak: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(AccentLight)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = AccentText, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("$streak", color = AccentText, fontWeight = FontWeight.Bold)
    }
}

/** Streak nổi bật kiểu Duolingo: vòng tròn cam gradient với ngọn lửa, số ngày bên cạnh. */
@Composable
fun StreakHero(streak: Int, modifier: Modifier = Modifier) {
    val active = streak > 0
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(AccentLight)
            .padding(start = 4.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    if (active) Brush.linearGradient(listOf(Color(0xFFFFB74D), Accent, Color(0xFFF4511E)))
                    else Brush.linearGradient(listOf(Color(0xFFFFCC80), Color(0xFFFFB74D)))
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text("$streak", color = AccentText, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, lineHeight = 20.sp)
            Text(stringResource(R.string.streak_days_label), color = AccentText, style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** Vòng tiến độ kiểu Apple Fitness. */
@Composable
fun RingProgress(
    progress: Float,
    size: Dp,
    stroke: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    track: Color = color.copy(alpha = 0.15f),
    content: @Composable () -> Unit = {},
) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val inset = w / 2
            val arcSize = androidx.compose.ui.geometry.Size(this.size.width - w, this.size.height - w)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(w))
            drawArc(color, -90f, 360f * progress.coerceIn(0f, 1f), false, topLeft, arcSize, style = Stroke(w, cap = StrokeCap.Round))
        }
        content()
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier, progress: Float? = null, note: String? = null) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge)
            if (progress != null) {
                Spacer(Modifier.height(6.dp))
                ProgressBar(progress)
            }
            if (note != null) {
                Spacer(Modifier.height(4.dp))
                Text(note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}

@Composable
fun ProgressBar(progress: Float, height: Dp = 6.dp, color: Color = MaterialTheme.colorScheme.primary) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(color),
        )
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Outlined.CloudOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text(message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        action?.invoke()
    }
}

@Composable
fun InitialsAvatar(name: String, size: Dp = 56.dp) {
    val initials = name.trim().split(" ").filter { it.isNotBlank() }.takeLast(2).joinToString("") { it.first().uppercase() }
    Box(
        Modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(initials, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
    }
}

val ScreenPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
