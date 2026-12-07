package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SmokeOffDarkColorScheme = darkColorScheme(
    primary = NeonLime,
    onPrimary = UvDeepPineText,
    primaryContainer = UvPanelElevated,
    onPrimaryContainer = NeonLime,
    secondary = ComicYellow,
    onSecondary = DarkGoldText,
    secondaryContainer = UvGoldContainer,
    onSecondaryContainer = ComicYellow,
    tertiary = BlacklightMagenta,
    onTertiary = ComicShadowInk,
    tertiaryContainer = UvAmethystContainer,
    onTertiaryContainer = BlacklightCyan,
    background = UvBlacklightBg,
    onBackground = UvInkWhite,
    surface = UvVelvetSurface,
    onSurface = UvInkWhite,
    surfaceVariant = UvPanelElevated,
    onSurfaceVariant = UvMutedLavender,
    outline = UvVioletBorder,
    outlineVariant = HairlineBorder,
    error = EmberCoral,
    onError = ComicInkBlack
)

val SmokeOffShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun SmokeOffTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SmokeOffDarkColorScheme,
        typography = Typography,
        shapes = SmokeOffShapes,
        content = content
    )
}
