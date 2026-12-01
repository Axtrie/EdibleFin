package com.ediblefin.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.ediblefin.app.data.local.ThemeMode

@Composable
fun EdibleFinTheme(
    themeMode: ThemeMode = ThemeMode.System,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    val customColors = if (darkTheme) DarkEdibleFinColors else LightEdibleFinColors

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            background = customColors.canvas,
            surface = customColors.surface,
            onBackground = customColors.ink,
            onSurface = customColors.ink,
            primary = customColors.ink,
            onPrimary = customColors.onInk,
            surfaceVariant = customColors.surfaceMuted,
            onSurfaceVariant = customColors.inkSoft,
            outline = customColors.hairline,
            error = customColors.hazardFg,
            surfaceTint = Color.Transparent
        )
    } else {
        lightColorScheme(
            background = customColors.canvas,
            surface = customColors.surface,
            onBackground = customColors.ink,
            onSurface = customColors.ink,
            primary = customColors.ink,
            onPrimary = customColors.onInk,
            surfaceVariant = customColors.surfaceMuted,
            onSurfaceVariant = customColors.inkSoft,
            outline = customColors.hairline,
            error = customColors.hazardFg,
            surfaceTint = Color.Transparent
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalEdibleFinColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

@Preview(name = "Theme Light Preview", showBackground = true)
@Composable
fun ThemeLightPreview() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        Box(modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "Theme Dark Preview", showBackground = true)
@Composable
fun ThemeDarkPreview() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        Box(modifier = Modifier.padding(16.dp))
    }
}
