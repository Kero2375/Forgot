package com.kero.forgot.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private fun ForgotDesignTokens.toColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = notePrimary.ink,
        onPrimary = desk,
        primaryContainer = notePrimary.bg,
        onPrimaryContainer = notePrimary.ink,
        secondary = noteHealth.ink,
        onSecondary = desk,
        secondaryContainer = noteHealth.bg,
        onSecondaryContainer = noteHealth.ink,
        tertiary = noteArchive.ink,
        onTertiary = desk,
        tertiaryContainer = noteArchive.bg,
        onTertiaryContainer = noteArchive.ink,
        error = noteDanger.ink,
        onError = desk,
        errorContainer = noteDanger.bg,
        onErrorContainer = noteDanger.ink,
        background = desk,
        onBackground = ink,
        surface = desk,
        onSurface = ink,
        surfaceVariant = paper,
        onSurfaceVariant = inkMuted,
        surfaceContainerLowest = desk,
        surfaceContainerLow = header,
        surfaceContainer = paper,
        surfaceContainerHigh = paper,
        surfaceContainerHighest = doneBg,
        outline = edge,
        outlineVariant = edge
    )
} else {
    lightColorScheme(
        primary = notePrimary.ink,
        onPrimary = Color.White,
        primaryContainer = notePrimary.bg,
        onPrimaryContainer = notePrimary.ink,
        secondary = noteHealth.ink,
        onSecondary = Color.White,
        secondaryContainer = noteHealth.bg,
        onSecondaryContainer = noteHealth.ink,
        tertiary = noteArchive.ink,
        onTertiary = Color.White,
        tertiaryContainer = noteArchive.bg,
        onTertiaryContainer = noteArchive.ink,
        error = noteDanger.ink,
        onError = Color.White,
        errorContainer = noteDanger.bg,
        onErrorContainer = noteDanger.ink,
        background = desk,
        onBackground = ink,
        surface = desk,
        onSurface = ink,
        surfaceVariant = paper,
        onSurfaceVariant = inkMuted,
        surfaceContainerLowest = paper,
        surfaceContainerLow = header,
        surfaceContainer = paper,
        surfaceContainerHigh = doneBg,
        surfaceContainerHighest = doneBg,
        outline = edge,
        outlineVariant = edge
    )
}

object ForgotTheme {
    val tokens: ForgotDesignTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalForgotTokens.current

    val textStyles: ForgotTextStyles
        @Composable
        @ReadOnlyComposable
        get() = LocalForgotTextStyles.current
}

@Composable
fun ForgotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    tokens: ForgotDesignTokens = if (darkTheme) PaperPostItDarkTokens else PaperPostItLightTokens,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> remember(tokens) { tokens.toColorScheme() }
    }

    val textStyles = remember(tokens.displayFontFamily, tokens.bodyFontFamily) {
        forgotTextStyles(
            displayFontFamily = tokens.displayFontFamily,
            bodyFontFamily = tokens.bodyFontFamily
        )
    }
    val materialTypography = remember(textStyles) {
        forgotMaterialTypography(textStyles)
    }

    CompositionLocalProvider(
        LocalForgotTokens provides tokens,
        LocalForgotTextStyles provides textStyles
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = materialTypography,
            content = content
        )
    }
}
