package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FubsyLightColorScheme = lightColorScheme(
    primary = Royal600,
    onPrimary = PureWhite,
    primaryContainer = Royal100,
    onPrimaryContainer = Navy900,
    secondary = Navy900,
    onSecondary = PureWhite,
    secondaryContainer = SurfaceMuted,
    onSecondaryContainer = Navy900,
    tertiary = Royal500,
    onTertiary = PureWhite,
    tertiaryContainer = Royal50,
    onTertiaryContainer = Royal700,
    background = CanvasLight,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = ColorCompat.SurfaceLow,
    surfaceContainer = SurfaceMuted,
    surfaceContainerHigh = ColorCompat.SurfaceHigh,
    surfaceContainerHighest = BorderSoft,
    outline = BorderSoft,
    outlineVariant = ColorCompat.OutlineSubtle,
    error = Crimson600,
    onError = PureWhite,
    errorContainer = Crimson50,
    onErrorContainer = Crimson600,
)

private object ColorCompat {
    val SurfaceLow = androidx.compose.ui.graphics.Color(0xFFF8FAFE)
    val SurfaceHigh = androidx.compose.ui.graphics.Color(0xFFE3ECFA)
    val OutlineSubtle = androidx.compose.ui.graphics.Color(0xFFE6EDF7)
}

val FubsyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FubsyPointTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FubsyLightColorScheme,
        typography = FubsyTypography,
        shapes = FubsyShapes,
        content = content
    )
}
