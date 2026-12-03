package com.kero.forgot.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Semantic text styles used across all Forgot screens, cards, dialogs, and controls.
 */
@Immutable
data class ForgotTextStyles(
    val screenTitle: TextStyle,
    val dialogTitle: TextStyle,
    val sectionTitle: TextStyle,
    val cardTitle: TextStyle,
    val body: TextStyle,
    val bodyMedium: TextStyle,
    val caption: TextStyle,
    val buttonLabel: TextStyle,
    val chipLabel: TextStyle,
    val fieldLabel: TextStyle,
    val navLabel: TextStyle
)

fun forgotTextStyles(
    displayFontFamily: FontFamily = FontFamily.Serif,
    bodyFontFamily: FontFamily = FontFamily.SansSerif
): ForgotTextStyles = ForgotTextStyles(
    screenTitle = TextStyle(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 29.sp
    ),
    dialogTitle = TextStyle(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    sectionTitle = TextStyle(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    cardTitle = TextStyle(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    body = TextStyle(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    caption = TextStyle(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.sp
    ),
    buttonLabel = TextStyle(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    chipLabel = TextStyle(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    ),
    fieldLabel = TextStyle(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    navLabel = TextStyle(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

fun forgotMaterialTypography(styles: ForgotTextStyles): Typography = Typography(
    headlineSmall = styles.screenTitle,
    titleLarge = styles.dialogTitle,
    titleMedium = styles.sectionTitle,
    titleSmall = styles.fieldLabel,
    bodyLarge = styles.bodyMedium,
    bodyMedium = styles.body,
    bodySmall = styles.caption,
    labelLarge = styles.buttonLabel,
    labelMedium = styles.chipLabel,
    labelSmall = styles.caption
)

val LocalForgotTextStyles = staticCompositionLocalOf { forgotTextStyles() }
