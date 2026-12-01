package com.cowlsly.sovereignvault.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Cowlsly Labs color palette for Sovereign Vault.
 * Based on approved branding from Asset Studio.
 * 
 * Primary palette:
 * - Background: charcoal #17191F
 * - Primary: ruby #C90016
 * - Accent: emerald #00A86B
 * - Text: mother-of-pearl off-white #F7F7F5
 */
object CowlslyColors {

    // Brand colors
    val Charcoal = Color(0xFF17191F)
    val Ruby = Color(0xFFC90016)
    val Emerald = Color(0xFF00A86B)
    val MotherOfPearl = Color(0xFFF7F7F5)

    // Semantic roles for light theme (rarely used, but defined for completeness)
    val LightPrimary = Ruby
    val LightOnPrimary = MotherOfPearl
    val LightPrimaryContainer = Color(0xFFE84D4D)
    val LightOnPrimaryContainer = Charcoal

    val LightSecondary = Emerald
    val LightOnSecondary = Charcoal
    val LightSecondaryContainer = Color(0xFF4DE8A0)
    val LightOnSecondaryContainer = Charcoal

    val LightTertiary = MotherOfPearl
    val LightOnTertiary = Charcoal
    val LightTertiaryContainer = Charcoal
    val LightOnTertiaryContainer = MotherOfPearl

    val LightBackground = MotherOfPearl
    val LightOnBackground = Charcoal
    val LightSurface = Color(0xFFF0F0ED)
    val LightOnSurface = Charcoal
    val LightSurfaceVariant = Color(0xFFE0E0DD)
    val LightOnSurfaceVariant = Color(0xFF4A4A48)

    val LightError = Color(0xFFBA1A1A)
    val LightOnError = MotherOfPearl
    val LightErrorContainer = Color(0xFFFFDAD6)
    val LightOnErrorContainer = Color(0xFF410002)

    val LightOutline = Color(0xFF767674)
    val LightOutlineVariant = Color(0xFFC6C6C4)
    val LightInverseSurface = Charcoal
    val LightInverseOnSurface = MotherOfPearl
    val LightInversePrimary = Color(0xFFFFB4B4)

    // Semantic roles for dark theme (primary theme)
    val DarkPrimary = Ruby
    val DarkOnPrimary = MotherOfPearl
    val DarkPrimaryContainer = Color(0xFF8B0010)
    val DarkOnPrimaryContainer = Color(0xFFFFDAD6)

    val DarkSecondary = Emerald
    val DarkOnSecondary = Charcoal
    val DarkSecondaryContainer = Color(0xFF00704A)
    val DarkOnSecondaryContainer = Color(0xFF4DE8A0)

    val DarkTertiary = MotherOfPearl
    val DarkOnTertiary = Charcoal
    val DarkTertiaryContainer = Color(0xFF4A4A48)
    val DarkOnTertiaryContainer = MotherOfPearl

    val DarkBackground = Charcoal
    val DarkOnBackground = MotherOfPearl
    val DarkSurface = Color(0xFF1E2026)
    val DarkOnSurface = MotherOfPearl
    val DarkSurfaceVariant = Color(0xFF2A2D33)
    val DarkOnSurfaceVariant = Color(0xFFB8B8B5)

    val DarkError = Color(0xFFFFB4AB)
    val DarkOnError = Color(0xFF690005)
    val DarkErrorContainer = Color(0xFF93000A)
    val DarkOnErrorContainer = Color(0xFFFFDAD6)

    val DarkOutline = Color(0xFF8C8C8A)
    val DarkOutlineVariant = Color(0xFF4A4D53)
    val DarkInverseSurface = MotherOfPearl
    val DarkInverseOnSurface = Charcoal
    val DarkInversePrimary = Ruby

    // Surface elevations for dark theme
    val DarkSurfaceDim = Charcoal
    val DarkSurfaceBright = Color(0xFF2A2D33)
    val DarkSurfaceContainerLow = Color(0xFF1E2026)
    val DarkSurfaceContainer = Color(0xFF212329)
    val DarkSurfaceContainerHigh = Color(0xFF2A2D33)
    val DarkSurfaceContainerHighest = Color(0xFF33363C)
}

/**
 * Composable to access Cowlsly colors from MaterialTheme
 */
@Composable
fun cowlslyColors(): CowlslyColorPalette {
    val colors = MaterialTheme.colorScheme
    return CowlslyColorPalette(
        charcoal = CowlslyColors.Charcoal,
        ruby = CowlslyColors.Ruby,
        emerald = CowlslyColors.Emerald,
        motherOfPearl = CowlslyColors.MotherOfPearl,
        // Map Material3 colors to our semantic roles
        primary = colors.primary,
        onPrimary = colors.onPrimary,
        primaryContainer = colors.primaryContainer,
        onPrimaryContainer = colors.onPrimaryContainer,
        secondary = colors.secondary,
        onSecondary = colors.onSecondary,
        secondaryContainer = colors.secondaryContainer,
        onSecondaryContainer = colors.onSecondaryContainer,
        tertiary = colors.tertiary,
        onTertiary = colors.onTertiary,
        tertiaryContainer = colors.tertiaryContainer,
        onTertiaryContainer = colors.onTertiaryContainer,
        background = colors.background,
        onBackground = colors.onBackground,
        surface = colors.surface,
        onSurface = colors.onSurface,
        surfaceVariant = colors.surfaceVariant,
        onSurfaceVariant = colors.onSurfaceVariant,
        error = colors.error,
        onError = colors.onError,
        errorContainer = colors.errorContainer,
        onErrorContainer = colors.onErrorContainer,
        outline = colors.outline,
        outlineVariant = colors.outlineVariant,
        inverseSurface = colors.inverseSurface,
        inverseOnSurface = colors.inverseOnSurface,
        inversePrimary = colors.inversePrimary
    )
}

/**
 * Color palette data class for easy access in composables
 */
data class CowlslyColorPalette(
    val charcoal: androidx.compose.ui.graphics.Color,
    val ruby: androidx.compose.ui.graphics.Color,
    val emerald: androidx.compose.ui.graphics.Color,
    val motherOfPearl: androidx.compose.ui.graphics.Color,
    val primary: androidx.compose.ui.graphics.Color,
    val onPrimary: androidx.compose.ui.graphics.Color,
    val primaryContainer: androidx.compose.ui.graphics.Color,
    val onPrimaryContainer: androidx.compose.ui.graphics.Color,
    val secondary: androidx.compose.ui.graphics.Color,
    val onSecondary: androidx.compose.ui.graphics.Color,
    val secondaryContainer: androidx.compose.ui.graphics.Color,
    val onSecondaryContainer: androidx.compose.ui.graphics.Color,
    val tertiary: androidx.compose.ui.graphics.Color,
    val onTertiary: androidx.compose.ui.graphics.Color,
    val tertiaryContainer: androidx.compose.ui.graphics.Color,
    val onTertiaryContainer: androidx.compose.ui.graphics.Color,
    val background: androidx.compose.ui.graphics.Color,
    val onBackground: androidx.compose.ui.graphics.Color,
    val surface: androidx.compose.ui.graphics.Color,
    val onSurface: androidx.compose.ui.graphics.Color,
    val surfaceVariant: androidx.compose.ui.graphics.Color,
    val onSurfaceVariant: androidx.compose.ui.graphics.Color,
    val error: androidx.compose.ui.graphics.Color,
    val onError: androidx.compose.ui.graphics.Color,
    val errorContainer: androidx.compose.ui.graphics.Color,
    val onErrorContainer: androidx.compose.ui.graphics.Color,
    val outline: androidx.compose.ui.graphics.Color,
    val outlineVariant: androidx.compose.ui.graphics.Color,
    val inverseSurface: androidx.compose.ui.graphics.Color,
    val inverseOnSurface: androidx.compose.ui.graphics.Color,
    val inversePrimary: androidx.compose.ui.graphics.Color
)