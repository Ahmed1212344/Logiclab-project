package com.legendAhmed.logiclab.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Default Brand colors (Violet Pulse)
val Violet = Color(0xFF7C3AED)
val Blue = Color(0xFF2563EB)
val Brand = Brush.linearGradient(listOf(Violet, Blue))

// Signals
val LampOn = Color(0xFFFFC83D)
val SegOn = Color(0xFF8B5CF6)
val Danger = Color(0xFFEF4444)
val OnlineGreen = Color(0xFF10B981)

enum class AppPalette(
    val id: String,
    val displayName: String,
    val primary: Color,
    val secondary: Color,
    val darkBg: Color,
    val darkCard: Color,
    val darkGrid: Color,
    val lightBg: Color,
    val lightCard: Color,
    val lightGrid: Color
) {
    VIOLET(
        id = "violet",
        displayName = "Violet Pulse",
        primary = Color(0xFF7C3AED),
        secondary = Color(0xFF2563EB),
        darkBg = Color(0xFF0E0F1E),
        darkCard = Color(0xFF181A33),
        darkGrid = Color(0xFF23264A),
        lightBg = Color(0xFFF4F3FF),
        lightCard = Color.White,
        lightGrid = Color(0xFFDAD8F5)
    ),
    EMERALD(
        id = "emerald",
        displayName = "Emerald Logic",
        primary = Color(0xFF059669),
        secondary = Color(0xFF0D9488),
        darkBg = Color(0xFF091614),
        darkCard = Color(0xFF112622),
        darkGrid = Color(0xFF1E3B35),
        lightBg = Color(0xFFECFDF5),
        lightCard = Color.White,
        lightGrid = Color(0xFFC7EFE0)
    ),
    OCEAN(
        id = "ocean",
        displayName = "Oceanic Cyan",
        primary = Color(0xFF0284C7),
        secondary = Color(0xFF4F46E5),
        darkBg = Color(0xFF0A1320),
        darkCard = Color(0xFF122136),
        darkGrid = Color(0xFF1E3352),
        lightBg = Color(0xFFF0F9FF),
        lightCard = Color.White,
        lightGrid = Color(0xFFCCE7F8)
    ),
    AMBER(
        id = "amber",
        displayName = "Amber Spark",
        primary = Color(0xFFD97706),
        secondary = Color(0xFFEA580C),
        darkBg = Color(0xFF18110B),
        darkCard = Color(0xFF271C12),
        darkGrid = Color(0xFF3D2C1D),
        lightBg = Color(0xFFFFFBEB),
        lightCard = Color.White,
        lightGrid = Color(0xFFFDE68A)
    ),
    CRIMSON(
        id = "crimson",
        displayName = "Crimson Lab",
        primary = Color(0xFFDC2626),
        secondary = Color(0xFFDB2777),
        darkBg = Color(0xFF190C11),
        darkCard = Color(0xFF29141C),
        darkGrid = Color(0xFF401F2C),
        lightBg = Color(0xFFFFF1F2),
        lightCard = Color.White,
        lightGrid = Color(0xFFFECDD3)
    );

    companion object {
        fun fromId(id: String?): AppPalette = entries.firstOrNull { it.id == id } ?: VIOLET
    }
}

/** Light / Dark palette used by every screen and by the canvas. */
class Pal(val dark: Boolean, val palette: AppPalette = AppPalette.VIOLET) {
    val primary: Color = palette.primary
    val secondary: Color = palette.secondary
    val brand: Brush = Brush.linearGradient(listOf(primary, secondary))
    val segOn: Color = primary

    val bg: Color = if (dark) palette.darkBg else palette.lightBg
    val card: Color = if (dark) palette.darkCard else palette.lightCard
    val ink: Color = if (dark) Color(0xFFE8E9FF) else Color(0xFF1B1C3A)
    val sub: Color = if (dark) Color(0xFF9A9FC8) else Color(0xFF6B6F99)
    val low: Color = if (dark) Color(0xFF5A5F85) else Color(0xFFA3A8C8)
    val grid: Color = if (dark) palette.darkGrid else palette.lightGrid
}