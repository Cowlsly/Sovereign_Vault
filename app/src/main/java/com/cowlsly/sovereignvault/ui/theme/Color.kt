package com.cowlsly.sovereignvault.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Cowlsly Labs color palette for Sovereign Vault.
 * Canonical source: github.com/Cowlsly-Labs/branding-cowlsly-labs (brand/tokens.json).
 *
 * Base palette:
 * - Ivory #F5F1E8 (was mother-of-pearl #F7F7F5)
 * - Charcoal #252321 (was #17191F)
 * - Ruby #B3202C (was #C90016)
 * - Emerald #008F65 (was #00A86B)
 *
 * Gold is structure only; at text weight use GoldDeep. Ruby is destructive
 * actions and the crown's jewels only.
 */
object CowlslyColors {

    // Brand colors
    val Charcoal = Color(0xFF252321)
    val Ruby = Color(0xFFB3202C)
    val Emerald = Color(0xFF008F65)
    val MotherOfPearl = Color(0xFFF5F1E8)

    val Ivory = Color(0xFFF5F1E8)
    val IvoryLight = Color(0xFFFFFCF7)
    val Marble = Color(0xFFEDE8DF)
    val Gold = Color(0xFFC9A96E)
    val GoldDeep = Color(0xFF94713E)
    val EmeraldDeep = Color(0xFF006B4C)

    // Semantic roles for light theme (rarely used, but defined for completeness)
    val LightPrimary = Ruby
    val LightOnPrimary = IvoryLight
    val LightPrimaryContainer = Ruby
    val LightOnPrimaryContainer = IvoryLight

    val LightSecondary = Emerald
    val LightOnSecondary = Charcoal
    val LightSecondaryContainer = Color(0xFFE6F1E8)
    val LightOnSecondaryContainer = Charcoal

    val LightTertiary = Gold
    val LightOnTertiary = Charcoal
    val LightTertiaryContainer = Marble
    val LightOnTertiaryContainer = Charcoal

    val LightBackground = Ivory
    val LightOnBackground = Charcoal
    val LightSurface = IvoryLight
    val LightOnSurface = Charcoal
    val LightSurfaceVariant = Marble
    val LightOnSurfaceVariant = GoldDeep

    val LightError = Ruby
    val LightOnError = IvoryLight
    val LightErrorContainer = Color(0xFFF3DCDE)
    val LightOnErrorContainer = Color(0xFF410002)

    val LightOutline = Gold
    val LightOutlineVariant = Marble
    val LightInverseSurface = Charcoal
    val LightInverseOnSurface = Ivory
    val LightInversePrimary = Color(0xFFE8A0A6)

    // Semantic roles for dark theme (primary theme)
    val DarkPrimary = Ruby
    val DarkOnPrimary = IvoryLight
    val DarkPrimaryContainer = Color(0xFF6E1019)
    val DarkOnPrimaryContainer = Color(0xFFFFDAD6)

    val DarkSecondary = Emerald
    val DarkOnSecondary = Charcoal
    val DarkSecondaryContainer = EmeraldDeep
    val DarkOnSecondaryContainer = IvoryLight

    val DarkTertiary = Gold
    val DarkOnTertiary = Charcoal
    val DarkTertiaryContainer = GoldDeep
    val DarkOnTertiaryContainer = IvoryLight

    val DarkBackground = Charcoal
    val DarkOnBackground = Ivory
    val DarkSurface = Color(0xFF363331)
    val DarkOnSurface = Ivory
    val DarkSurfaceVariant = Color(0xFF3F3B37)
    val DarkOnSurfaceVariant = Marble

    val DarkError = Ruby
    val DarkOnError = IvoryLight
    val DarkErrorContainer = Color(0xFF6E1019)
    val DarkOnErrorContainer = Color(0xFFFFDAD6)

    val DarkOutline = Color(0xFF8A8175)
    val DarkOutlineVariant = Color(0xFF3F3B37)
    val DarkInverseSurface = Ivory
    val DarkInverseOnSurface = Charcoal
    val DarkInversePrimary = Ruby

    // Surface elevations for dark theme
    val DarkSurfaceDim = Charcoal
    val DarkSurfaceBright = Color(0xFF3F3B37)
    val DarkSurfaceContainerLow = Color(0xFF363331)
    val DarkSurfaceContainer = Color(0xFF363331)
    val DarkSurfaceContainerHigh = Color(0xFF3F3B37)
    val DarkSurfaceContainerHighest = Color(0xFF474340)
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
