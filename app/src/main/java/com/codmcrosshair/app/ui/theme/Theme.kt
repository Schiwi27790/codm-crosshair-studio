package com.codmcrosshair.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Bg = Color(0xFF05080F)
val BgElevated = Color(0xFF090E18)
val Panel = Color(0xFF0E1624)
val PanelHigh = Color(0xFF152135)
val PanelTop = Color(0xFF1B2A42)
val Stroke = Color(0xFF1E2E45)
val StrokeBright = Color(0xFF2C4263)
val Cyan = Color(0xFF35E0FF)
val CyanSoft = Color(0xFF57F2C6)
val Pink = Color(0xFFFF3D8B)
val Lime = Color(0xFFB6FF3B)
val Amber = Color(0xFFFFD23F)
val TextPrimary = Color(0xFFEAF2FF)
val TextSecondary = Color(0xFF9FB0C9)
val TextMuted = Color(0xFF6C7E9B)
val Success = Color(0xFF3DE08A)
val Danger = Color(0xFFFF5470)

private val StudioColors = darkColorScheme(
    primary = Cyan,
    onPrimary = Color(0xFF031C24),
    primaryContainer = Color(0xFF0C3545),
    onPrimaryContainer = Color(0xFFBDF4FF),
    secondary = Pink,
    onSecondary = Color(0xFF3A0719),
    secondaryContainer = Color(0xFF4A1230),
    onSecondaryContainer = Color(0xFFFFD3E2),
    tertiary = Lime,
    onTertiary = Color(0xFF1B2B00),
    background = Bg,
    onBackground = TextPrimary,
    surface = Panel,
    onSurface = TextPrimary,
    surfaceVariant = PanelHigh,
    onSurfaceVariant = TextSecondary,
    outline = Stroke,
    outlineVariant = Color(0xFF16243A),
    error = Danger,
    onError = Color.White
)

private val StudioTypography: Typography = Typography().let { t ->
    t.copy(
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.6).sp),
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.2).sp),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.Bold),
        titleSmall = t.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        bodyMedium = t.bodyMedium.copy(lineHeight = 20.sp),
        bodySmall = t.bodySmall.copy(lineHeight = 17.sp),
        labelLarge = t.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
        labelMedium = t.labelMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
    )
}

@Composable
fun CrosshairStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudioColors,
        typography = StudioTypography,
        content = content
    )
}
