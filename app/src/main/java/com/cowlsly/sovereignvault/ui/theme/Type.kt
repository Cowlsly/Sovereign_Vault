package com.cowlsly.sovereignvault.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Cowlsly Labs typography for Sovereign Vault.
 * Uses system fonts with custom weights and scales.
 * Font families can be replaced with custom fonts from assets/fonts when available.
 */
object CowlslyTypography {

    // Font families - using system fonts for now, replace with custom fonts when available
    val HeadlineFontFamily = FontFamily.Default
    val TitleFontFamily = FontFamily.Default
    val BodyFontFamily = FontFamily.Default
    val LabelFontFamily = FontFamily.Default

    // Text styles matching Material3 scale with Cowlsly adjustments
    val DisplayLarge = TextStyle(
        fontFamily = HeadlineFontFamily,
        fontWeight = FontWeight.W700,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = -0.25.sp
    )

    val DisplayMedium = TextStyle(
        fontFamily = HeadlineFontFamily,
        fontWeight = FontWeight.W700,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    )

    val DisplaySmall = TextStyle(
        fontFamily = HeadlineFontFamily,
        fontWeight = FontWeight.W700,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    )

    val HeadlineLarge = TextStyle(
        fontFamily = HeadlineFontFamily,
        fontWeight = FontWeight.W700,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    )

    val HeadlineMedium = TextStyle(
        fontFamily = HeadlineFontFamily,
        fontWeight = FontWeight.W600,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    )

    val HeadlineSmall = TextStyle(
        fontFamily = HeadlineFontFamily,
        fontWeight = FontWeight.W600,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    )

    val TitleLarge = TextStyle(
        fontFamily = TitleFontFamily,
        fontWeight = FontWeight.W600,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    )

    val TitleMedium = TextStyle(
        fontFamily = TitleFontFamily,
        fontWeight = FontWeight.W500,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    )

    val TitleSmall = TextStyle(
        fontFamily = TitleFontFamily,
        fontWeight = FontWeight.W500,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    )

    val BodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.W400,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )

    val BodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.W400,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    )

    val BodySmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.W400,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    )

    val LabelLarge = TextStyle(
        fontFamily = LabelFontFamily,
        fontWeight = FontWeight.W500,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    )

    val LabelMedium = TextStyle(
        fontFamily = LabelFontFamily,
        fontWeight = FontWeight.W500,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )

    val LabelSmall = TextStyle(
        fontFamily = LabelFontFamily,
        fontWeight = FontWeight.W500,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
}

/**
 * Material3 Typography with Cowlsly customizations
 */
val CowlslyTypography = Typography(
    displayLarge = CowlslyTypography.DisplayLarge,
    displayMedium = CowlslyTypography.DisplayMedium,
    displaySmall = CowlslyTypography.DisplaySmall,
    headlineLarge = CowlslyTypography.HeadlineLarge,
    headlineMedium = CowlslyTypography.HeadlineMedium,
    headlineSmall = CowlslyTypography.HeadlineSmall,
    titleLarge = CowlslyTypography.TitleLarge,
    titleMedium = CowlslyTypography.TitleMedium,
    titleSmall = CowlslyTypography.TitleSmall,
    bodyLarge = CowlslyTypography.BodyLarge,
    bodyMedium = CowlslyTypography.BodyMedium,
    bodySmall = CowlslyTypography.BodySmall,
    labelLarge = CowlslyTypography.LabelLarge,
    labelMedium = CowlslyTypography.LabelMedium,
    labelSmall = CowlslyTypography.LabelSmall
)