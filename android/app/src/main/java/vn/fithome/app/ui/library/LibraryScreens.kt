package vn.fithome.app.ui.library

import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.FilterChipDefaults
import vn.fithome.app.ui.theme.Ocean
import vn.fithome.app.ui.theme.Accent
import vn.fithome.app.ui.common.ExerciseBodyMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.clickable
import vn.fithome.app.ui.common.muscleColor
import vn.fithome.app.ui.common.MuscleTag
import vn.fithome.app.ui.common.DoseBadge
import vn.fithome.app.data.ProgramItem
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.background
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import vn.fithome.app.ui.workout.SingleConfig
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import vn.fithome.app.R
import vn.fithome.app.data.Exercise
import vn.fithome.app.ui.common.ErrorBox
import vn.fithome.app.ui.common.ExerciseImage
import vn.fithome.app.ui.common.ExerciseName
import vn.fithome.app.ui.common.Labels
import vn.fithome.app.ui.common.LoadingBox
import vn.fithome.app.ui.common.Tag
import vn.fithome.app.ui.common.YouTubeVideo
import vn.fithome.app.ui.common.rememberRepository

@Composable
fun LibraryScreen(onOpenExercise: (String) -> Unit) {
    val repo = rememberRepository()
    var query by rememberSaveable { mutableStateOf("") }
    var muscle by rememberSaveable { mutableStateOf<String?>(null) }
    var level by rememberSaveable { mutableStateOf<Int?>(null) }
    var equipment by rememberSaveable { mutableStateOf<String?>(null) }
    var items by remember { mutableStateOf<List<Exercise>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var retry by remember { mutableIntStateOf(0) }

    LaunchedEffect(query, muscle, level, equipment, retry) {
        delay(250) // chờ người dùng gõ xong
        error = null
        repo.exercises(query, muscle, level, equipment)
            .onSuccess { items = it }
            .onFailure { error = it.message }
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
            Text(stringResource(R.string.library_title), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.library_search_hint)) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, contentDescription = null) }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = Color.Transparent,
                ),
                modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(50)),
            )
        }
        Spacer(Modifier.height(8.dp))
        ChipRow(
            options = listOf<String?>(null) + Labels.muscles,
            selected = muscle,
            label = { if (it == null) stringResource(R.string.filter_all_muscles) else stringResource(Labels.muscle(it)) },
            onSelect = { muscle = it },
        )
        Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..3).forEach { l ->
                FilterChip(
                    level == l, { level = if (level == l) null else l }, label = { Text(stringResource(Labels.level(l))) },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF5E35B1), selectedLabelColor = Color.White,
                        containerColor = Color(0xFF5E35B1).copy(alpha = 0.08f), labelColor = Color(0xFF5E35B1),
                    ),
                    border = null,
                )
            }
        }
        ChipRow(
            options = Labels.equipments,
            selected = equipment,
            label = { stringResource(Labels.equipment(it!!)) },
            onSelect = { equipment = if (equipment == it) null else it },
        )

        val list = items
        when {
            list == null && error != null -> ErrorBox(error!!, onRetry = { retry++ })
            list == null -> LoadingBox()
            list.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.library_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text(stringResource(R.string.library_count, list.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(list, key = { it.code }) { e -> ExerciseRow(e) { onOpenExercise(e.code) } }
            }
        }
    }
}

/** Hộp chọn số hiệp và số lần (hoặc số giây) trước khi tập lẻ một bài. Mặc định theo trình độ. */
@Composable
private fun SingleSetupDialog(exercise: Exercise, level: Int, onDismiss: () -> Unit, onStart: (SingleConfig) -> Unit) {
    val volume = when (level) { 1 -> 0.8; 2 -> 1.0; else -> 1.3 }
    var sets by remember { mutableIntStateOf(if (level == 1) 2 else 3) }
    var amount by remember {
        mutableIntStateOf(
            if (exercise.isTimed) (Math.round((exercise.defaultSeconds ?: 30) * volume / 5.0) * 5).toInt().coerceAtLeast(15)
            else Math.round((exercise.defaultReps ?: 10) * volume).toInt().coerceAtLeast(4)
        )
    }
    val step = if (exercise.isTimed) 5 else 1
    val min = if (exercise.isTimed) 10 else 1
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            // Vòng tròn gradient theo màu nhóm cơ; icon tạ (theo lần) hoặc đồng hồ (theo giây)
            val c = muscleColor(exercise.muscleGroup)
            Box(
                Modifier.size(72.dp).shadow(10.dp, CircleShape, spotColor = c).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(c.copy(alpha = 0.75f), c))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (exercise.isTimed) Icons.Outlined.Timer else Icons.Outlined.FitnessCenter,
                    contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp),
                )
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(exercise.name, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                MuscleTag(exercise.muscleGroup)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Stepper(stringResource(R.string.single_sets), "$sets", null, { if (sets > 1) sets-- }, { if (sets < 10) sets++ })
                Stepper(
                    stringResource(if (exercise.isTimed) R.string.single_seconds else R.string.single_reps),
                    "$amount",
                    stringResource(if (exercise.isTimed) R.string.dose_caption_seconds else R.string.dose_caption_reps),
                    { if (amount - step >= min) amount -= step },
                    { if (amount < 300) amount += step },
                )
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.single_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onStart(
                        SingleConfig(
                            exerciseCode = exercise.code, sets = sets,
                            reps = if (exercise.isTimed) null else amount,
                            seconds = if (exercise.isTimed) amount else null,
                        )
                    )
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(48.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_start_workout), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text(stringResource(R.string.action_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}

@Composable
private fun bg2() = MaterialTheme.colorScheme.background

@Composable
private fun InfoTile(
    icon: ImageVector, color: Color, label: String, value: String?, modifier: Modifier = Modifier,
    content: (@Composable () -> Unit)? = null,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (content != null) content()
                else Text(value ?: "", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, action: @Composable () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                action()
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun LangOption(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(if (selected) Ocean else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 6.dp),
    )
}

/** Hàng chọn số: nền nhạt bo tròn, nút tròn −/+ và số to ở giữa. */
@Composable
private fun Stepper(label: String, value: String, unit: String?, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        FilledTonalIconButton(onClick = onMinus, modifier = Modifier.size(38.dp)) { Icon(Icons.Outlined.Remove, contentDescription = null, modifier = Modifier.size(20.dp)) }
        Column(Modifier.width(64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            unit?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        FilledTonalIconButton(onClick = onPlus, modifier = Modifier.size(38.dp)) { Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(20.dp)) }
    }
}

@Composable
private fun ChipRow(options: List<String?>, selected: String?, label: @Composable (String?) -> String, onSelect: (String?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(options) { o ->
            // Nhóm cơ có màu riêng; mục "Tất cả" và dụng cụ dùng màu chính
            val c = if (o != null && o in Labels.muscles) muscleColor(o) else MaterialTheme.colorScheme.primary
            FilterChip(
                selected == o, { onSelect(o) }, label = { Text(label(o)) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = c, selectedLabelColor = Color.White,
                    containerColor = c.copy(alpha = 0.08f), labelColor = c,
                ),
                border = null,
            )
        }
    }
}

@Composable
fun ExerciseRow(e: Exercise, trailing: String? = null, item: ProgramItem? = null, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box {
                ExerciseImage(e, Modifier.size(76.dp).clip(RoundedCornerShape(14.dp)), animate = false)
                // Vạch màu nhóm cơ ở cạnh trái ảnh
                Box(
                    Modifier.align(Alignment.CenterStart).padding(start = 4.dp)
                        .size(width = 4.dp, height = 28.dp).clip(RoundedCornerShape(50)).background(muscleColor(e.muscleGroup))
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(e.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                e.nameVi?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MuscleTag(e.muscleGroup)
                    Tag(stringResource(Labels.level(e.level)), MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.width(8.dp))
            when {
                item != null -> DoseBadge(item)
                trailing != null -> Text(trailing, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                else -> Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailScreen(code: String, onBack: () -> Unit, onStartSingle: (SingleConfig) -> Unit) {
    val repo = rememberRepository()
    val context = LocalContext.current
    var exercise by remember { mutableStateOf<Exercise?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var retry by remember { mutableIntStateOf(0) }
    var showEnglish by remember { mutableStateOf(false) }
    var showSetup by remember { mutableStateOf(false) }
    val userLevel = repo.user.value?.profile?.level ?: 1

    LaunchedEffect(code, retry) {
        error = null
        repo.exercise(code).onSuccess { exercise = it }.onFailure { error = it.message }
    }

    val e = exercise
    when {
        e == null && error != null -> Column(Modifier.fillMaxSize()) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null) }
            ErrorBox(error!!, onRetry = { retry++ })
        }
        e == null -> LoadingBox()
        else -> Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 96.dp)) {
                // ---- Ảnh lớn tràn viền, mờ dần xuống nền ----
                val bg = MaterialTheme.colorScheme.background
                Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
                    ExerciseImage(e, Modifier.fillMaxSize())
                    Box(
                        Modifier.fillMaxWidth().height(110.dp).align(Alignment.BottomCenter)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, bg)))
                    )
                }
                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Column {
                        Text(e.name, style = MaterialTheme.typography.headlineMedium)
                        e.nameVi?.let { Text(it, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }

                    // ---- Lưới 4 ô thông tin ----
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoTile(Icons.Outlined.AccessibilityNew, muscleColor(e.muscleGroup), stringResource(R.string.detail_muscle), stringResource(Labels.muscle(e.muscleGroup)), Modifier.weight(1f))
                        InfoTile(Icons.Outlined.SignalCellularAlt, Color(0xFF5E35B1), stringResource(R.string.detail_level), null, Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                (1..3).forEach { i ->
                                    Box(Modifier.size(9.dp).clip(CircleShape).background(if (i <= e.level) Color(0xFF5E35B1) else MaterialTheme.colorScheme.outlineVariant))
                                }
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(Labels.level(e.level)), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoTile(Icons.Outlined.FitnessCenter, Color(0xFF2E7D32), stringResource(R.string.detail_equipment), stringResource(Labels.equipment(e.equipment)), Modifier.weight(1f))
                        InfoTile(
                            Icons.Outlined.Timer, Accent, stringResource(R.string.detail_default),
                            if (e.isTimed) stringResource(R.string.dose_seconds, e.defaultSeconds ?: 30) else stringResource(R.string.dose_reps, e.defaultReps ?: 10),
                            Modifier.weight(1f),
                        )
                    }

                    // ---- Hình cơ thể ----
                    SectionCard(stringResource(R.string.body_title)) {
                        ExerciseBodyMap(e.muscleGroup)
                    }

                    // ---- Video ----
                    e.youtubeId?.let { id ->
                        SectionCard(stringResource(R.string.detail_video)) {
                            Box(Modifier.clip(RoundedCornerShape(14.dp))) { YouTubeVideo(id) }
                            TextButton(
                                onClick = {
                                    val searchUrl = "https://www.youtube.com/results?search_query=" + Uri.encode("${e.name} exercise how to")
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl))) }
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            ) {
                                Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.action_find_other_video))
                            }
                        }
                    }

                    // ---- Các bước hướng dẫn ----
                    val steps = if (showEnglish) e.instructionsEn else e.instructionsVi
                    SectionCard(
                        stringResource(R.string.exercise_how_to),
                        action = {
                            if (e.instructionsEn.isNotEmpty()) {
                                Row(Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceVariant).padding(3.dp)) {
                                    LangOption("VI", !showEnglish) { showEnglish = false }
                                    LangOption("EN", showEnglish) { showEnglish = true }
                                }
                            }
                        },
                    ) {
                        steps.forEachIndexed { i, step ->
                            Row(Modifier.height(IntrinsicSize.Min)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        Modifier.size(30.dp).clip(CircleShape).background(Ocean),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("${i + 1}", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    if (i < steps.lastIndex) {
                                        Box(Modifier.width(2.dp).weight(1f).background(Ocean.copy(alpha = 0.25f)))
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    step,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f).padding(top = 4.dp, bottom = if (i < steps.lastIndex) 16.dp else 0.dp),
                                )
                            }
                        }
                    }
                }
            }

            // ---- Nút quay lại tròn mờ trên ảnh ----
            IconButton(
                onClick = onBack,
                modifier = Modifier.padding(12.dp).size(44.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.35f)),
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null, tint = Color.White)
            }

            // ---- Nút Tập bài này cố định ở đáy ----
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, bg2(), bg2())))
                    .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 16.dp),
            ) {
                Button(
                    onClick = { showSetup = true },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(56.dp).shadow(8.dp, RoundedCornerShape(50), spotColor = Ocean),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_train_this), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showSetup && e != null) {
        SingleSetupDialog(e, userLevel, onDismiss = { showSetup = false }) { config ->
            showSetup = false
            onStartSingle(config)
        }
    }
}
