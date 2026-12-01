package com.cowlsly.sovereignvault.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.view.View

/**
 * Sovereign Vault theme entry point.
 * Uses Cowlsly Labs branding colors with Material3.
 * 
 * Primary palette:
 * - Background: charcoal #17191F
 * - Primary: ruby #C90016
 * - Accent: emerald #00A86B
 * - Text: mother-of-pearl off-white #F7F7F5
 */
@Composable
fun SovereignVaultTheme(
    darkTheme: Boolean = true, // Sovereign Vault is dark-first
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = CowlslyColors.DarkPrimary,
            onPrimary = CowlslyColors.DarkOnPrimary,
            primaryContainer = CowlslyColors.DarkPrimaryContainer,
            onPrimaryContainer = CowlslyColors.DarkOnPrimaryContainer,
            secondary = CowlslyColors.DarkSecondary,
            onSecondary = CowlslyColors.DarkOnSecondary,
            secondaryContainer = CowlslyColors.DarkSecondaryContainer,
            onSecondaryContainer = CowlslyColors.DarkOnSecondaryContainer,
            tertiary = CowlslyColors.DarkTertiary,
            onTertiary = CowlslyColors.DarkOnTertiary,
            tertiaryContainer = CowlslyColors.DarkTertiaryContainer,
            onTertiaryContainer = CowlslyColors.DarkOnTertiaryContainer,
            background = CowlslyColors.DarkBackground,
            onBackground = CowlslyColors.DarkOnBackground,
            surface = CowlslyColors.DarkSurface,
            onSurface = CowlslyColors.DarkOnSurface,
            surfaceVariant = CowlslyColors.DarkSurfaceVariant,
            onSurfaceVariant = CowlslyColors.DarkOnSurfaceVariant,
            error = CowlslyColors.DarkError,
            onError = CowlslyColors.DarkOnError,
            errorContainer = CowlslyColors.DarkErrorContainer,
            onErrorContainer = CowlslyColors.DarkOnErrorContainer,
            outline = CowlslyColors.DarkOutline,
            outlineVariant = CowlslyColors.DarkOutlineVariant,
            inverseSurface = CowlslyColors.DarkInverseSurface,
            inverseOnSurface = CowlslyColors.DarkInverseOnSurface,
            inversePrimary = CowlslyColors.DarkInversePrimary,
            surfaceDim = CowlslyColors.DarkSurfaceDim,
            surfaceBright = CowlslyColors.DarkSurfaceBright,
            surfaceContainerLowest = CowlslyColors.DarkBackground,
            surfaceContainerLow = CowlslyColors.DarkSurfaceContainerLow,
            surfaceContainer = CowlslyColors.DarkSurfaceContainer,
            surfaceContainerHigh = CowlslyColors.DarkSurfaceContainerHigh,
            surfaceContainerHighest = CowlslyColors.DarkSurfaceContainerHighest
        )
    } else {
        lightColorScheme(
            primary = CowlslyColors.LightPrimary,
            onPrimary = CowlslyColors.LightOnPrimary,
            primaryContainer = CowlslyColors.LightPrimaryContainer,
            onPrimaryContainer = CowlslyColors.LightOnPrimaryContainer,
            secondary = CowlslyColors.LightSecondary,
            onSecondary = CowlslyColors.LightOnSecondary,
            secondaryContainer = CowlslyColors.LightSecondaryContainer,
            onSecondaryContainer = CowlslyColors.LightOnSecondaryContainer,
            tertiary = CowlslyColors.LightTertiary,
            onTertiary = CowlslyColors.LightOnTertiary,
            tertiaryContainer = CowlslyColors.LightTertiaryContainer,
            onTertiaryContainer = CowlslyColors.LightOnTertiaryContainer,
            background = CowlslyColors.LightBackground,
            onBackground = CowlslyColors.LightOnBackground,
            surface = CowlslyColors.LightSurface,
            onSurface = CowlslyColors.LightOnSurface,
            surfaceVariant = CowlslyColors.LightSurfaceVariant,
            onSurfaceVariant = CowlslyColors.LightOnSurfaceVariant,
            error = CowlslyColors.LightError,
            onError = CowlslyColors.LightOnError,
            errorContainer = CowlslyColors.LightErrorContainer,
            onErrorContainer = CowlslyColors.LightOnErrorContainer,
            outline = CowlslyColors.LightOutline,
            outlineVariant = CowlslyColors.LightOutlineVariant,
            inverseSurface = CowlslyColors.LightInverseSurface,
            inverseOnSurface = CowlslyColors.LightInverseOnSurface,
            inversePrimary = CowlslyColors.LightInversePrimary
        )
    }

    // Apply system bar colors
    val context = LocalContext.current
    val view = LocalView.current
    SideEffect {
        val activity = (context as? Activity)
        activity?.let { act ->
            val window = act.window
            val isDark = darkTheme
            
            // Set navigation bar color
            window.navigationBarColor = if (isDark) {
                CowlslyColors.DarkBackground.toArgb()
            } else {
                CowlslyColors.LightBackground.toArgb()
            }
            
            // Set status bar color
            window.statusBarColor = if (isDark) {
                CowlslyColors.DarkBackground.toArgb()
            } else {
                CowlslyColors.LightBackground.toArgb()
            }
            
            // Set system bar behavior
            WindowCompat.getInsetsController(window, view).systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            
            // Set light/dark status bar icons
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val decorView = window.decorView
                if (isDark) {
                    decorView.systemUiVisibility = decorView.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
                } else {
                    decorView.systemUiVisibility = decorView.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CowlslyTypography,
        content = content
    )
}

/**
 * Preview helper for dark theme
 */
@Composable
fun SovereignVaultDarkTheme(content: @Composable () -> Unit) {
    SovereignVaultTheme(darkTheme = true, content = content)
}

/**
 * Preview helper for light theme
 */
@Composable
fun SovereignVaultLightTheme(content: @Composable () -> Unit) {
    SovereignVaultTheme(darkTheme = false, content = content)
}

