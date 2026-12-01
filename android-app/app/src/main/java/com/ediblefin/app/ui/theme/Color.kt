package com.ediblefin.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Clean monochrome palette supporting Light and Dark modes with an ocean-blue Hero card exception.
 * Top-level color tokens are encapsulated in [EdibleFinColors].
 */
data class EdibleFinColors(
    val canvas: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val ink: Color,
    val onInk: Color,
    val inkSoft: Color,
    val inkFaint: Color,
    val hairline: Color,
    val heroTop: Color,
    val heroBottom: Color,
    val edibleFg: Color,
    val edibleBg: Color,
    val hazardFg: Color,
    val hazardBg: Color,
    val cautionFg: Color,
    val cautionBg: Color,
    val isDark: Boolean
)

val LightEdibleFinColors = EdibleFinColors(
    canvas = Color(0xFFF3F3F3),
    surface = Color(0xFFFFFFFF),
    surfaceMuted = Color(0xFFF1F1F1),
    ink = Color(0xFF111111),
    onInk = Color(0xFFFFFFFF),
    inkSoft = Color(0xFF5E5E5E),
    inkFaint = Color(0xFF9E9E9E),
    hairline = Color(0xFFE6E6E6),
    heroTop = Color(0xFF1A5C8F),
    heroBottom = Color(0xFF071E38),
    edibleFg = Color(0xFF1B7F52),
    edibleBg = Color(0xFFE5F3EB),
    hazardFg = Color(0xFFB83232),
    hazardBg = Color(0xFFFBE8E8),
    cautionFg = Color(0xFF8A5A00),
    cautionBg = Color(0xFFFCF1DC),
    isDark = false
)

val DarkEdibleFinColors = EdibleFinColors(
    canvas = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    surfaceMuted = Color(0xFF282828),
    ink = Color(0xFFF5F5F5),
    onInk = Color(0xFF121212),
    inkSoft = Color(0xFFA0A0A0),
    inkFaint = Color(0xFF6E6E6E),
    hairline = Color(0xFF2C2C2C),
    heroTop = Color(0xFF1E5E92),
    heroBottom = Color(0xFF0B2B4B),
    edibleFg = Color(0xFF5FD39B),
    edibleBg = Color(0xFF1A3326),
    hazardFg = Color(0xFFFF8A8A),
    hazardBg = Color(0xFF381F1F),
    cautionFg = Color(0xFFF2C46B),
    cautionBg = Color(0xFF382F18),
    isDark = true
)

val LocalEdibleFinColors = staticCompositionLocalOf<EdibleFinColors> {
    LightEdibleFinColors
}

object EdibleFinTheme {
    val colors: EdibleFinColors
        @Composable
        get() = LocalEdibleFinColors.current
}
