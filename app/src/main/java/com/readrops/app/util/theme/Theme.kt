package com.readrops.app.util.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color


private val lightScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    background = backgroundLight,
    onBackground = onBackgroundLight,
    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    scrim = scrimLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,
    surfaceDim = surfaceDimLight,
    surfaceBright = surfaceBrightLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,
)

private val darkScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,
    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    background = backgroundDark,
    onBackground = onBackgroundDark,
    surface = surfaceDark,
    onSurface = onSurfaceDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,
    outline = outlineDark,
    outlineVariant = outlineVariantDark,
    scrim = scrimDark,
    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,
    surfaceDim = surfaceDimDark,
    surfaceBright = surfaceBrightDark,
    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark,
)

// Keep the canvas black even under tonal elevation. Containers provide the visible layers.
private val oledScheme = darkScheme.copy(
    primary = Color(0xFFB7D3AB),
    onPrimary = Color(0xFF1A2C18),
    primaryContainer = Color(0xFF354831),
    onPrimaryContainer = Color(0xFFD7E9CF),
    secondary = Color(0xFFA1B797),
    onSecondary = Color(0xFF192517),
    secondaryContainer = Color(0xFF293827),
    onSecondaryContainer = Color(0xFFBED2B4),
    tertiary = Color(0xFFC9CAA2),
    onTertiary = Color(0xFF282A16),
    tertiaryContainer = Color(0xFF3F412B),
    onTertiaryContainer = Color(0xFFE4E6C5),
    background = Color.Black,
    onBackground = Color(0xFFDFDFDF),
    surface = Color.Black,
    onSurface = Color(0xFFF3F3F3),
    surfaceVariant = Color(0xFF242424),
    onSurfaceVariant = Color(0xFFB7B7B7),
    surfaceTint = Color.Black,
    surfaceDim = Color.Black,
    surfaceBright = Color(0xFF383838),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF101010),
    surfaceContainer = Color(0xFF181818),
    surfaceContainerHigh = Color(0xFF222222),
    surfaceContainerHighest = Color(0xFF2D2D2D),
    outline = Color(0xFF8A8A8A),
    outlineVariant = Color(0xFF505050),
    inverseSurface = Color(0xFFE5E5E5),
    inverseOnSurface = Color(0xFF191919),
    inversePrimary = Color(0xFF435E3B),
)

internal val LocalOledTheme = staticCompositionLocalOf { false }

internal fun readropsColorScheme(useDarkTheme: Boolean, useOledTheme: Boolean): ColorScheme =
    when {
        useOledTheme -> oledScheme
        useDarkTheme -> darkScheme
        else -> lightScheme
    }

@Composable
fun ReadropsTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    useOledTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalOledTheme provides useOledTheme) {
        MaterialTheme(
            colorScheme = readropsColorScheme(useDarkTheme, useOledTheme),
            content = content
        )
    }
}
