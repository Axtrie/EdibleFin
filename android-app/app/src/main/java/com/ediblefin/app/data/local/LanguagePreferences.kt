package com.ediblefin.app.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(val tag: String, val shortLabel: String) {
    ENGLISH("en", "EN"),
    CEBUANO("ceb", "CEB")
}

class LanguagePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("ediblefin_prefs", Context.MODE_PRIVATE)

    private val _currentLanguage = MutableStateFlow(readSavedLanguage())
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private fun readSavedLanguage(): AppLanguage =
        when (prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.tag)) {
            AppLanguage.CEBUANO.tag -> AppLanguage.CEBUANO
            else -> AppLanguage.ENGLISH
        }

    fun applySavedLocale() {
        _currentLanguage.value = readSavedLanguage()
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.tag).apply()
        _currentLanguage.value = language
    }

    fun toggleLanguage() {
        val next = if (_currentLanguage.value == AppLanguage.ENGLISH) {
            AppLanguage.CEBUANO
        } else {
            AppLanguage.ENGLISH
        }
        setLanguage(next)
    }

    companion object {
        private const val KEY_LANGUAGE = "app_language"
    }
}
