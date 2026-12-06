package com.readrops.app.util.theme

import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTest {

    @Test
    fun oledCanvasStaysBlackAndContainersIncreaseInBrightness() {
        val scheme = readropsColorScheme(useDarkTheme = true, useOledTheme = true)
        listOf(
            scheme.background,
            scheme.surface,
            scheme.surfaceDim,
            scheme.surfaceContainerLowest
        ).forEach { assertEquals(Color.Black, it) }

        listOf(0, 1, 3, 6, 12).forEach { elevation ->
            assertEquals(Color.Black, scheme.surfaceColorAtElevation(elevation.dp))
        }
        val layers = listOf(
            scheme.background,
            scheme.surfaceContainerLow,
            scheme.surfaceContainer,
            scheme.surfaceContainerHigh,
            scheme.surfaceContainerHighest,
        )
        layers.zipWithNext().forEach { (lower, higher) ->
            assertTrue(higher.luminance() > lower.luminance())
        }
        // Cards and reading text stay neutral; sage is reserved for emphasis and actions.
        (layers + listOf(scheme.surfaceVariant, scheme.onSurface, scheme.onBackground, scheme.onSurfaceVariant)).forEach { tone ->
            assertTrue(tone.red == tone.green && tone.green == tone.blue)
        }
    }

    @Test
    fun oledSageEmphasizesUnreadHeadlinesAndSavedActions() {
        val scheme = readropsColorScheme(useDarkTheme = true, useOledTheme = true)
        listOf(scheme.primary, scheme.secondary, scheme.primaryContainer, scheme.secondaryContainer).forEach { accent ->
            assertTrue("Expected a muted green accent", accent.green > accent.red && accent.red > accent.blue)
        }
        assertTrue(scheme.primary.luminance() > scheme.secondary.luminance())
        assertTrue(scheme.primary.luminance() > scheme.onSurfaceVariant.luminance())
        assertTrue(scheme.primaryContainer.luminance() > scheme.secondaryContainer.luminance())
    }

    @Test
    fun oledTextAndAccentsRemainReadable() {
        val scheme = readropsColorScheme(useDarkTheme = true, useOledTheme = true)
        listOf(
            scheme.onBackground to scheme.background,
            scheme.onSurface to scheme.surface,
            scheme.onSurface to scheme.surfaceContainerHigh,
            scheme.onSurfaceVariant to scheme.surfaceVariant,
            scheme.primary to scheme.background,
            scheme.primary to scheme.surfaceContainerHighest,
            scheme.primary to scheme.surfaceVariant,
            scheme.secondary to scheme.surfaceContainerHighest,
            scheme.secondary to scheme.surfaceVariant,
            scheme.onSurfaceVariant to scheme.surfaceContainer,
            scheme.onTertiaryContainer to scheme.tertiaryContainer,
            scheme.onPrimary to scheme.primary,
            scheme.onSurface to scheme.surfaceContainerHighest,
            scheme.onSurfaceVariant to scheme.surfaceContainerHighest,
            scheme.onPrimaryContainer to scheme.primaryContainer,
            scheme.onSecondaryContainer to scheme.secondaryContainer,
            scheme.inverseOnSurface to scheme.inverseSurface
        ).forEach { (foreground, background) ->
            val lighter = maxOf(foreground.luminance(), background.luminance())
            val darker = minOf(foreground.luminance(), background.luminance())
            assertTrue("Text contrast must be at least 4.5:1", (lighter + 0.05f) / (darker + 0.05f) >= 4.5f)
        }
    }

    @Test
    fun switchingAwayFromOledRestoresTheExistingPalettes() {
        val oled = readropsColorScheme(useDarkTheme = false, useOledTheme = true)
        val light = readropsColorScheme(useDarkTheme = false, useOledTheme = false)
        val dark = readropsColorScheme(useDarkTheme = true, useOledTheme = false)

        assertEquals(Color.Black, oled.background)
        assertEquals(backgroundLight, light.background)
        assertEquals(surfaceLight, light.surface)
        assertEquals(backgroundDark, dark.background)
        assertEquals(surfaceDark, dark.surface)
        assertNotEquals(dark.primary, oled.primary)
        assertEquals(dark.error, oled.error)
    }
}
