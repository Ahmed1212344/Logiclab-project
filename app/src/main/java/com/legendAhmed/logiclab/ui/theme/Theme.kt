package com.legendAhmed.logiclab.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat

/**
 * Wraps the whole app with balanced accent-tinted surfaces and locks font scaling/weight
 * unless [followSystem] is enabled.
 */
@Composable
fun LogicLabTheme(
    dark: Boolean = isSystemInDarkTheme(),
    palette: AppPalette = AppPalette.VIOLET,
    followSystem: Boolean = false,
    fontWeightAdjustment: Int = 0,
    content: @Composable () -> Unit
) {
    val pal = remember(dark, palette) { Pal(dark, palette) }
    val scheme = remember(pal) {
        if (pal.dark) {
            darkColorScheme(
                primary = pal.primary,
                secondary = pal.primary,
                background = pal.bg,
                surface = pal.card,
                surfaceVariant = pal.topBar,
                outline = pal.border,
                error = Danger,
                onPrimary = Color.White,
                onSecondary = Color.White,
                onBackground = pal.ink,
                onSurface = pal.ink,
                onSurfaceVariant = pal.sub
            )
        } else {
            lightColorScheme(
                primary = pal.primary,
                secondary = pal.primary,
                background = pal.bg,
                surface = pal.card,
                surfaceVariant = pal.topBar,
                outline = pal.border,
                error = Danger,
                onPrimary = Color.White,
                onSecondary = Color.White,
                onBackground = pal.ink,
                onSurface = pal.ink,
                onSurfaceVariant = pal.sub
            )
        }
    }

    val typography = remember(followSystem, fontWeightAdjustment) {
        buildAppTypography(if (followSystem) fontWeightAdjustment else 0)
    }

    val baseDensity = LocalDensity.current
    val effectiveDensity = remember(baseDensity.density, baseDensity.fontScale, followSystem) {
        if (followSystem) baseDensity else Density(density = baseDensity.density, fontScale = 1f)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
        }
    }

    CompositionLocalProvider(LocalDensity provides effectiveDensity) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            content = content
        )
    }
}