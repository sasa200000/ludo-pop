package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.R

// Base shared palette tokens
val PopWhite = Color(0xFFFFFFFF)
val PopCanvas = Color(0xFFFFFAF6)
val PopSurfaceSoft = Color(0xFFF6F1EC)
val PopBlack = Color(0xFF111111)
val PopCharcoal = Color(0xFF1E1E22)
val PopInkMuted = Color(0xFF5A5550)
val PopDivider = Color(0xFFE7DFD8)

val PopOrange = Color(0xFFFF6A00)
val PopOrangeBright = Color(0xFFFF8830)
val PopOrangeDeep = Color(0xFFD65100)
val PopOrangeSoft = Color(0xFFFFEEE2)

val PopPink = Color(0xFFFF2E88)
val PopPinkBright = Color(0xFFFF5CA3)
val PopPinkDeep = Color(0xFFC81462)
val PopPinkSoft = Color(0xFFFFE6F1)

val PopBlue = Color(0xFF0066FF)
val PopBlueBright = Color(0xFF00C2FF)
val PopBlueDeep = Color(0xFF0040B8)
val PopBlueSoft = Color(0xFFE6F3FF)

val PopYellow = Color(0xFFFFD400)
val PopYellowDeep = Color(0xFFC99B00)
val PopYellowSoft = Color(0xFFFFF8D6)

val PopPurple = Color(0xFF9B5CFF)
val PopMint = Color(0xFF00E59B)

val PopBlackSoft = Color(0xFFEAEAEF)
val PopWhiteTrack = Color(0xFFF2ECE6)
val PopGold = Color(0xFFFFB800)

// Disco party palette cycling every 1 second across pawns & Snake!
val DiscoColors: List<Color> = listOf(
    PopPink,
    PopBlueBright,
    PopYellow,
    PopOrange,
    PopPurple,
    PopMint
)

/**
 * Selectable UI themes requested by user: Blue, Black, Yellow, Pink + original Orange Pop.
 */
enum class AppThemeMode(
    val id: String,
    val labelResId: Int,
    val swatchColor: Color,
    val isDark: Boolean
) {
    ORANGE("orange", R.string.theme_orange, PopOrange, false),
    BLUE("blue", R.string.theme_blue, PopBlue, false),
    BLACK("black", R.string.theme_black, Color(0xFF14141C), true),
    YELLOW("yellow", R.string.theme_yellow, PopYellow, false),
    PINK("pink", R.string.theme_pink, PopPink, false);

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: BLUE
    }
}

/**
 * Dynamic neo-brutalist semantic palette injected via LocalPopPalette.
 */
data class PopPalette(
    val mode: AppThemeMode,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val ink: Color,
    val inkMuted: Color,
    val border: Color,
    val shadow: Color,
    val primary: Color,
    val onPrimary: Color,
    val primarySoft: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondarySoft: Color,
    val accent: Color,
    val onAccent: Color,
    val isDark: Boolean
)

fun paletteFor(mode: AppThemeMode): PopPalette = when (mode) {
    AppThemeMode.ORANGE -> PopPalette(
        mode = mode,
        background = Color(0xFFFFFAF6),
        surface = PopWhite,
        surfaceAlt = Color(0xFFF6F1EC),
        ink = PopBlack,
        inkMuted = PopInkMuted,
        border = PopBlack,
        shadow = PopBlack,
        primary = PopOrange,
        onPrimary = PopWhite,
        primarySoft = PopOrangeSoft,
        secondary = PopPink,
        onSecondary = PopWhite,
        secondarySoft = PopPinkSoft,
        accent = PopBlack,
        onAccent = PopWhite,
        isDark = false
    )
    AppThemeMode.BLUE -> PopPalette(
        mode = mode,
        background = Color(0xFFF3F8FF),
        surface = PopWhite,
        surfaceAlt = Color(0xFFE6F0FF),
        ink = Color(0xFF0A1428),
        inkMuted = Color(0xFF475875),
        border = Color(0xFF0A1428),
        shadow = Color(0xFF0A1428),
        primary = PopBlue,
        onPrimary = PopWhite,
        primarySoft = PopBlueSoft,
        secondary = PopPink,
        onSecondary = PopWhite,
        secondarySoft = PopPinkSoft,
        accent = PopBlueBright,
        onAccent = Color(0xFF0A1428),
        isDark = false
    )
    AppThemeMode.BLACK -> PopPalette(
        mode = mode,
        background = Color(0xFF0D0D14),
        surface = Color(0xFF1A1A26),
        surfaceAlt = Color(0xFF252536),
        ink = PopWhite,
        inkMuted = Color(0xFFA9A9C2),
        border = Color(0xFFFF2E88),
        shadow = Color(0xFF000000),
        primary = PopPink,
        onPrimary = PopWhite,
        primarySoft = Color(0xFF331426),
        secondary = PopYellow,
        onSecondary = PopBlack,
        secondarySoft = Color(0xFF2E290F),
        accent = PopBlueBright,
        onAccent = PopBlack,
        isDark = true
    )
    AppThemeMode.YELLOW -> PopPalette(
        mode = mode,
        background = Color(0xFFFFFBE8),
        surface = PopWhite,
        surfaceAlt = Color(0xFFFFF3BF),
        ink = PopBlack,
        inkMuted = Color(0xFF5E5324),
        border = PopBlack,
        shadow = PopBlack,
        primary = PopYellow,
        onPrimary = PopBlack,
        primarySoft = PopYellowSoft,
        secondary = PopPink,
        onSecondary = PopWhite,
        secondarySoft = PopPinkSoft,
        accent = PopBlack,
        onAccent = PopWhite,
        isDark = false
    )
    AppThemeMode.PINK -> PopPalette(
        mode = mode,
        background = Color(0xFFFFF3F8),
        surface = PopWhite,
        surfaceAlt = Color(0xFFFFE2EE),
        ink = Color(0xFF1A0B14),
        inkMuted = Color(0xFF6B4157),
        border = Color(0xFF1A0B14),
        shadow = Color(0xFF1A0B14),
        primary = PopPink,
        onPrimary = PopWhite,
        primarySoft = PopPinkSoft,
        secondary = PopBlue,
        onSecondary = PopWhite,
        secondarySoft = PopBlueSoft,
        accent = PopYellow,
        onAccent = PopBlack,
        isDark = false
    )
}
