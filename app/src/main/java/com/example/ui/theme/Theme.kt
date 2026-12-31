package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KeptDarkColorScheme = darkColorScheme(
    primary = KeptBlue,
    onPrimary = KeptTextPrimary,
    primaryContainer = KeptBlueContainer,
    onPrimaryContainer = KeptBlueGlow,
    secondary = KeptBlueGlow,
    onSecondary = KeptObsidian,
    secondaryContainer = ColorTokens.SecondaryContainer,
    onSecondaryContainer = KeptTextPrimary,
    tertiary = CatTravel,
    onTertiary = KeptObsidian,
    background = KeptObsidian,
    onBackground = KeptTextPrimary,
    surface = KeptSurfaceDark,
    onSurface = KeptTextPrimary,
    surfaceVariant = ColorTokens.SurfaceVariant,
    onSurfaceVariant = KeptTextSecondary,
    surfaceContainerLowest = KeptObsidian,
    surfaceContainerLow = ColorTokens.SurfaceContainerLow,
    surfaceContainer = ColorTokens.SurfaceContainer,
    surfaceContainerHigh = ColorTokens.SurfaceContainerHigh,
    surfaceContainerHighest = ColorTokens.SurfaceContainerHighest,
    outline = KeptGlassBorder,
    outlineVariant = KeptDivider,
    error = KeptError,
    onError = KeptObsidian,
    errorContainer = KeptErrorContainer,
    onErrorContainer = KeptError
)

private object ColorTokens {
    val SecondaryContainer = androidx.compose.ui.graphics.Color(0xFF1A1F2E)
    val SurfaceVariant = androidx.compose.ui.graphics.Color(0xFF17171D)
    val SurfaceContainerLow = androidx.compose.ui.graphics.Color(0xFF111116)
    val SurfaceContainer = androidx.compose.ui.graphics.Color(0xFF16161C)
    val SurfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFF1D1D25)
    val SurfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFF25252F)
}

val KeptShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KeptTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KeptDarkColorScheme,
        typography = KeptTypography,
        shapes = KeptShapes,
        content = content
    )
}
