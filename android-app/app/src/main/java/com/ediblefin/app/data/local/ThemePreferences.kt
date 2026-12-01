package com.ediblefin.app.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode {
    System,
    Light,
    Dark
}

class ThemePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("ediblefin_prefs", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(readSavedThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun readSavedThemeMode(): ThemeMode =
        when (prefs.getString(KEY_THEME_MODE, "system")) {
            "light" -> ThemeMode.Light
            "dark" -> ThemeMode.Dark
            else -> ThemeMode.System
        }

    fun setThemeMode(mode: ThemeMode) {
        val strVal = when (mode) {
            ThemeMode.System -> "system"
            ThemeMode.Light -> "light"
            ThemeMode.Dark -> "dark"
        }
        prefs.edit().putString(KEY_THEME_MODE, strVal).apply()
        _themeMode.value = mode
    }

    companion object {
        private const val KEY_THEME_MODE = "app_theme_mode"
    }
}
