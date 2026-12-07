package vn.fithome.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Bảng màu FitHome: xanh nước biển (chính), xanh da trời (phụ), cam (nhấn cho streak)
val Ocean = Color(0xFF1565C0)
val OceanDark = Color(0xFF0B3A66)
val Sky = Color(0xFF4FC3F7)
val SkyLight = Color(0xFFE1F5FE)
val SkyText = Color(0xFF01579B)
val Accent = Color(0xFFFF8A3D)
val AccentLight = Color(0xFFFFF1E6)
val AccentText = Color(0xFFB4530F)
val Success = Color(0xFF2E7D32)
val SuccessLight = Color(0xFFE8F5E9)

private val LightColors = lightColorScheme(
    primary = Ocean,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E8FB),
    onPrimaryContainer = OceanDark,
    secondary = Sky,
    onSecondary = OceanDark,
    secondaryContainer = SkyLight,
    onSecondaryContainer = SkyText,
    tertiary = Accent,
    onTertiary = Color.White,
    tertiaryContainer = AccentLight,
    onTertiaryContainer = AccentText,
    background = Color(0xFFF7FAFD),
    onBackground = Color(0xFF1B2733),
    surface = Color.White,
    onSurface = Color(0xFF1B2733),
    surfaceVariant = Color(0xFFEEF3F8),
    onSurfaceVariant = Color(0xFF6B7A89),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF9FBFD),
    surfaceContainer = Color(0xFFF2F6FA),
    surfaceContainerHigh = Color(0xFFECF1F6),
    outline = Color(0xFFB9C7D4),
    outlineVariant = Color(0xFFD6E2EE),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF90CAF9),
    onPrimary = OceanDark,
    primaryContainer = Color(0xFF0D47A1),
    onPrimaryContainer = Color(0xFFD6E8FB),
    secondary = Sky,
    onSecondary = OceanDark,
    secondaryContainer = Color(0xFF0B3A66),
    onSecondaryContainer = SkyLight,
    tertiary = Accent,
    tertiaryContainer = Color(0xFF5A2A06),
    onTertiaryContainer = AccentLight,
    background = Color(0xFF0E1621),
    surface = Color(0xFF15202C),
    surfaceVariant = Color(0xFF1E2A37),
    onSurfaceVariant = Color(0xFF9FB0C0),
    outlineVariant = Color(0xFF2B3a4a),
)

private val AppTypography = Typography().let { t ->
    t.copy(
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 26.sp),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    )
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun FitHomeTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
