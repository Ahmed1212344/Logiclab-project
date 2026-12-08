package com.legendAhmed.logiclab.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Signals & Status
val LampOn = Color(0xFFFFC83D)
val Danger = Color(0xFFDC2626)
val OnlineGreen = Color(0xFF10B981)
val SignalHigh = Color(0xFF10B981)
val SignalLow = Color(0xFF64748B)

// Neutral Base Surfaces (blended with the active accent palette at a balanced mid-level ratio)
private val NeutralDarkCanvas = Color(0xFF0E0F14)
private val NeutralDarkTopBar = Color(0xFF12141B)
private val NeutralDarkCard = Color(0xFF161922)
private val NeutralDarkBorder = Color(0xFF282D38)

private val NeutralLightCanvas = Color(0xFFF6F7FA)
private val NeutralLightTopBar = Color(0xFFFFFFFF)
private val NeutralLightCard = Color(0xFFFFFFFF)
private val NeutralLightBorder = Color(0xFFD1D5DB)

@Immutable
enum class AppPalette(
    val id: String,
    val displayName: String,
    val displayNameAr: String,
    val primary: Color
) {
    VIOLET(
        id = "violet",
        displayName = "Violet",
        displayNameAr = "بنفسجي",
        primary = Color(0xFF7C3AED)
    ),
    EMERALD(
        id = "emerald",
        displayName = "Emerald",
        displayNameAr = "زمردي",
        primary = Color(0xFF10B981)
    ),
    OCEAN(
        id = "ocean",
        displayName = "Ocean",
        displayNameAr = "سماوي",
        primary = Color(0xFF0284C7)
    ),
    BLUE(
        id = "blue",
        displayName = "Blue",
        displayNameAr = "أزرق",
        primary = Color(0xFF2563EB)
    ),
    AMBER(
        id = "amber",
        displayName = "Amber",
        displayNameAr = "كهرماني",
        primary = Color(0xFFD97706)
    ),
    CRIMSON(
        id = "crimson",
        displayName = "Crimson",
        displayNameAr = "قرمزي",
        primary = Color(0xFFDC2626)
    );

    companion object {
        fun fromId(id: String?): AppPalette = entries.firstOrNull { it.id == id } ?: VIOLET
    }
}

/** Light / Dark CAD palette with balanced accent-tinted surfaces across all 6 selectable themes. */
@Immutable
class Pal(val dark: Boolean, val palette: AppPalette = AppPalette.VIOLET) {
    val primary: Color = palette.primary
    val secondary: Color = palette.primary
    val segOn: Color = palette.primary

    val bg: Color = if (dark) {
        lerp(NeutralDarkCanvas, palette.primary, 0.09f)
    } else {
        lerp(NeutralLightCanvas, palette.primary, 0.08f)
    }

    val topBar: Color = if (dark) {
        lerp(NeutralDarkTopBar, palette.primary, 0.12f)
    } else {
        lerp(NeutralLightTopBar, palette.primary, 0.04f)
    }

    val card: Color = if (dark) {
        lerp(NeutralDarkCard, palette.primary, 0.14f)
    } else {
        lerp(NeutralLightCard, palette.primary, 0.025f)
    }

    val border: Color = if (dark) {
        lerp(NeutralDarkBorder, palette.primary, 0.28f)
    } else {
        lerp(NeutralLightBorder, palette.primary, 0.24f)
    }

    val grid: Color = border

    val ink: Color = if (dark) Color(0xFFF3F4F8) else Color(0xFF111827)
    val sub: Color = if (dark) Color(0xFFA7B0C2) else Color(0xFF4B5563)
    val low: Color = SignalLow
    val signalHigh: Color = SignalHigh
    val signalError: Color = Danger
}