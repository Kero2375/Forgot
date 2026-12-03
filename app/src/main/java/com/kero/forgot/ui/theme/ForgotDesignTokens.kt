package com.kero.forgot.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class NoteColors(
    val bg: Color,
    val edge: Color,
    val ink: Color
)

/**
 * Single source of truth for all colors, surfaces, borders, radii, elevations,
 * icon sizes, and font families across the Forgot app.
 *
 * To introduce a new theme (e.g. Industrial, High-Contrast, etc.), define a new
 * [ForgotDesignTokens] instance and pass it to [ForgotTheme].
 */
@Immutable
data class ForgotDesignTokens(
    val isDark: Boolean,
    // Surfaces & borders
    val desk: Color,
    val header: Color,
    val paper: Color,
    val edge: Color,
    val doneBg: Color,
    val doneEdge: Color,
    // Inks
    val ink: Color,
    val inkMuted: Color,
    // Semantic sticky-note accents
    val notePrimary: NoteColors,
    val noteArchive: NoteColors,
    val noteDanger: NoteColors,
    // Category sticky-note presets
    val noteHealth: NoteColors,
    val noteWork: NoteColors,
    val noteHome: NoteColors,
    val notePersonal: NoteColors,
    // Geometry & elevation
    val borderWidth: Dp = 1.dp,
    val cardRadius: Dp = 6.dp,
    val buttonRadius: Dp = 6.dp,
    val chipRadius: Dp = 4.dp,
    val inputRadius: Dp = 6.dp,
    val checkboxRadius: Dp = 4.dp,
    val dialogRadius: Dp = 10.dp,
    val sheetTopRadius: Dp = 12.dp,
    val toggleTrackRadius: Dp = 20.dp,
    val toggleThumbRadius: Dp = 20.dp,
    val paperElevation: Dp = 2.dp,
    val dialogElevation: Dp = 6.dp,
    // Standard icon sizes
    val iconSmall: Dp = 14.dp,
    val iconMedium: Dp = 18.dp,
    val iconLarge: Dp = 22.dp,
    // Typography families
    val displayFontFamily: FontFamily = FontFamily.Serif,
    val bodyFontFamily: FontFamily = FontFamily.SansSerif
) {
    /**
     * Maps any persisted category ARGB color to a cohesive [NoteColors] triple
     * adapted for the current light or dark theme.
     */
    fun categoryNoteColors(categoryArgb: Long): NoteColors = when (categoryArgb) {
        0xFF0F766EL, 0xFF15803DL -> noteHealth
        0xFF1D4ED8L, 0xFF0369A1L -> noteWork
        0xFFB45309L -> noteHome
        0xFF7E22CEL -> notePersonal
        else -> {
            val base = Color(categoryArgb)
            if (isDark) {
                NoteColors(
                    bg = lerp(desk, base, 0.22f),
                    edge = lerp(desk, base, 0.44f),
                    ink = lerp(base, Color.White, 0.45f)
                )
            } else {
                NoteColors(
                    bg = lerp(Color.White, base, 0.14f),
                    edge = lerp(Color.White, base, 0.34f),
                    ink = lerp(base, Color.Black, 0.22f)
                )
            }
        }
    }
}

val PaperPostItLightTokens = ForgotDesignTokens(
    isDark = false,
    desk = Color(0xFFFAF7F0),
    header = Color(0xFFF3EFE4),
    paper = Color(0xFFFFFDF8),
    edge = Color(0xFFE6DFD1),
    doneBg = Color(0xFFF2EFE8),
    doneEdge = Color(0xFFE2DDD2),
    ink = Color(0xFF2A2622),
    inkMuted = Color(0xFF766E64),
    notePrimary = NoteColors(
        bg = Color(0xFFFEF4C5),
        edge = Color(0xFFEAD98B),
        ink = Color(0xFF6B5510)
    ),
    noteArchive = NoteColors(
        bg = Color(0xFFFDE8D2),
        edge = Color(0xFFF0C89E),
        ink = Color(0xFFA85216)
    ),
    noteDanger = NoteColors(
        bg = Color(0xFFFDE8E8),
        edge = Color(0xFFE5A8A8),
        ink = Color(0xFF9E2A2B)
    ),
    noteHealth = NoteColors(
        bg = Color(0xFFDDF3E4),
        edge = Color(0xFFB5DFC4),
        ink = Color(0xFF276B47)
    ),
    noteWork = NoteColors(
        bg = Color(0xFFDFEBFD),
        edge = Color(0xFFB8D0F5),
        ink = Color(0xFF2C559E)
    ),
    noteHome = NoteColors(
        bg = Color(0xFFFDE8D2),
        edge = Color(0xFFF0C89E),
        ink = Color(0xFFA85216)
    ),
    notePersonal = NoteColors(
        bg = Color(0xFFEFE4FA),
        edge = Color(0xFFD5BDEF),
        ink = Color(0xFF6B3D99)
    )
)

val PaperPostItDarkTokens = ForgotDesignTokens(
    isDark = true,
    desk = Color(0xFF1B1917),
    header = Color(0xFF22201D),
    paper = Color(0xFF2A2723),
    edge = Color(0xFF3A352F),
    doneBg = Color(0xFF23211E),
    doneEdge = Color(0xFF34312C),
    ink = Color(0xFFF2EDE4),
    inkMuted = Color(0xFFA59D92),
    notePrimary = NoteColors(
        bg = Color(0xFF332C1A),
        edge = Color(0xFF564927),
        ink = Color(0xFFF5D67B)
    ),
    noteArchive = NoteColors(
        bg = Color(0xFF32241A),
        edge = Color(0xFF563C29),
        ink = Color(0xFFF0B382)
    ),
    noteDanger = NoteColors(
        bg = Color(0xFF361F20),
        edge = Color(0xFF633638),
        ink = Color(0xFFF2A1A2)
    ),
    noteHealth = NoteColors(
        bg = Color(0xFF1B2D24),
        edge = Color(0xFF2F5240),
        ink = Color(0xFF8FD4AE)
    ),
    noteWork = NoteColors(
        bg = Color(0xFF1C2636),
        edge = Color(0xFF314563),
        ink = Color(0xFF99BCF5)
    ),
    noteHome = NoteColors(
        bg = Color(0xFF32241A),
        edge = Color(0xFF563C29),
        ink = Color(0xFFF0B382)
    ),
    notePersonal = NoteColors(
        bg = Color(0xFF292133),
        edge = Color(0xFF463759),
        ink = Color(0xFFC9A8EB)
    )
)

val LocalForgotTokens = staticCompositionLocalOf { PaperPostItLightTokens }
