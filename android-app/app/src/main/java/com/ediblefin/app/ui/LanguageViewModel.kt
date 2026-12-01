package com.ediblefin.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ediblefin.app.data.local.LanguagePreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Global MVVM language ViewModel managing English (en) and Cebuano (ceb) [LanguageState].
 * Drives immediate Compose recomposition across static string resources and dynamic catalog fields.
 */
class LanguageViewModel(
    private val languageManager: LanguageManager
) : ViewModel() {

    constructor(languagePreferences: LanguagePreferences) : this(LanguageManager(languagePreferences))

    val currentLanguage: StateFlow<Language> = languageManager.currentLanguage

    val languageState: StateFlow<LanguageState> = languageManager.currentLanguage
        .map { LanguageState(language = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = LanguageState(language = languageManager.currentLanguage.value)
        )

    val isCebuano: StateFlow<Boolean> = languageManager.currentLanguage
        .map { it == Language.CEBUANO }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = languageManager.currentLanguage.value == Language.CEBUANO
        )

    fun setLanguage(language: Language) {
        languageManager.setLanguage(language)
    }

    fun setLanguageByTag(tag: String) {
        languageManager.setLanguageByTag(tag)
    }

    fun selectEnglish() {
        languageManager.switchToEnglish()
    }

    fun selectCebuano() {
        languageManager.switchToCebuano()
    }

    fun toggleLanguage() {
        languageManager.toggleLanguage()
    }

    fun localizedText(english: String, cebuano: String): String =
        languageState.value.localizedText(english = english, cebuano = cebuano)
}
