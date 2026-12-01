package com.ediblefin.app.ui

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.ediblefin.app.data.local.AppLanguage
import com.ediblefin.app.data.local.LanguagePreferences
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

/**
 * Type alias exposing [AppLanguage] as [Language] for clean `StateFlow<Language>` consumption
 * while preserving full compatibility with existing [AppLanguage] preferences and toggles.
 */
typealias Language = AppLanguage

/**
 * Central manager exposing a [StateFlow] of [Language] to dynamically switch
 * application text resources between English (`en`) and Cebuano (`ceb`).
 */
class LanguageManager(
    private val languagePreferences: LanguagePreferences
) {
    constructor(context: Context) : this(LanguagePreferences(context.applicationContext))

    val language: StateFlow<Language> = languagePreferences.currentLanguage
    val currentLanguage: StateFlow<Language> = languagePreferences.currentLanguage

    fun applySavedLocale() {
        languagePreferences.applySavedLocale()
    }

    fun setLanguage(language: Language) {
        languagePreferences.setLanguage(language)
    }

    fun setLanguageByTag(tag: String) {
        val target = if (tag.equals(Language.CEBUANO.tag, ignoreCase = true)) {
            Language.CEBUANO
        } else {
            Language.ENGLISH
        }
        setLanguage(target)
    }

    fun switchToEnglish() {
        setLanguage(Language.ENGLISH)
    }

    fun switchToCebuano() {
        setLanguage(Language.CEBUANO)
    }

    fun toggleLanguage() {
        languagePreferences.toggleLanguage()
    }

    fun getString(
        context: Context,
        @StringRes resId: Int,
        vararg formatArgs: Any
    ): String {
        val resources = localizedResources(context, currentLanguage.value)
        return if (formatArgs.isEmpty()) {
            resources.getString(resId)
        } else {
            resources.getString(resId, *formatArgs)
        }
    }

    companion object {
        /**
         * Builds locale-configured Android [Resources] for [language] so Composable text
         * components resolve `values/strings.xml` vs `values-b+ceb/strings.xml` dynamically.
         * VERIFY: Confirm createConfigurationContext with Locale.forLanguageTag("ceb") on Honor X7a (API 34) & API 26.
         */
        fun localizedResources(baseContext: Context, language: Language): Resources {
            val locale = Locale.forLanguageTag(language.tag)
            val config = Configuration(baseContext.resources.configuration).apply {
                setLocale(locale)
                setLayoutDirection(locale)
            }
            return baseContext.createConfigurationContext(config).resources
        }
    }
}

@Composable
fun ProvideLanguageManager(
    languageManager: LanguageManager,
    content: @Composable () -> Unit
) {
    val activeLanguage by languageManager.language.collectAsState()
    ProvideLanguageState(
        state = LanguageState(language = activeLanguage),
        content = content
    )
}
