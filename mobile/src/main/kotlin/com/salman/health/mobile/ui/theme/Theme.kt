package com.salman.health.mobile.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = BrandGreen40,
    onPrimary = NeutralGrey99,
    primaryContainer = BrandGreen90,
    onPrimaryContainer = BrandGreen10,
    secondary = BrandCoral40,
    onSecondary = NeutralGrey99,
    secondaryContainer = BrandCoral90,
    onSecondaryContainer = BrandCoral40,
    background = NeutralGrey99,
    onBackground = NeutralGrey10,
    surface = NeutralGrey99,
    onSurface = NeutralGrey10,
    surfaceVariant = NeutralGrey95,
    onSurfaceVariant = NeutralGrey20,
    error = DangerRed40,
)

private val DarkColors = darkColorScheme(
    primary = BrandGreen80,
    onPrimary = BrandGreen20,
    primaryContainer = BrandGreen30,
    onPrimaryContainer = BrandGreen90,
    secondary = BrandCoral80,
    onSecondary = BrandCoral40,
    secondaryContainer = BrandCoral40,
    onSecondaryContainer = BrandCoral90,
    background = NeutralGrey10,
    onBackground = NeutralGrey90,
    surface = NeutralGrey10,
    onSurface = NeutralGrey90,
    surfaceVariant = NeutralGrey20,
    onSurfaceVariant = NeutralGrey90,
    error = DangerRed80,
)

/**
 * Uses the brand's own green/coral palette by default. Dynamic color (Material You) is only
 * applied when the person explicitly opts in via settings — not by default — so the app keeps
 * a consistent, designed identity across devices instead of inheriting a random wallpaper hue.
 */
@Composable
fun GlobalHealthPlatformTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content,
    )
}
