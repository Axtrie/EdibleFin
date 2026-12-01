package com.ediblefin.app.ui

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.ediblefin.app.data.local.AppLanguage

/**
 * Immutable UI state describing the active global application language (English / Cebuano).
 */
@Immutable
data class LanguageState(
    val language: AppLanguage = AppLanguage.ENGLISH
) {
    val isCebuano: Boolean
        get() = language == AppLanguage.CEBUANO

    val localeTag: String
        get() = language.tag

    val shortLabel: String
        get() = language.shortLabel

    /**
     * Selects the Cebuano text when Cebuano is active and non-blank, otherwise falls back to English.
     */
    fun localizedText(english: String, cebuano: String): String =
        if (isCebuano && cebuano.isNotBlank()) cebuano else english
}

val LocalLanguageState = staticCompositionLocalOf { LanguageState() }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }
val LocalLocalizedResources = compositionLocalOf<Resources?> { null }

/**
 * Provides locale-configured Android [Resources] and [LanguageState] to the Compose tree so
 * all Composable text components switch immediately between values/strings.xml and values-b+ceb/strings.xml
 * without recreating the Activity.
 */
@Composable
fun ProvideLanguageState(
    state: LanguageState,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val currentConfig = baseContext.resources.configuration
    val localizedResources = remember(state.language, baseContext, currentConfig) {
        LanguageManager.localizedResources(baseContext, state.language)
    }

    CompositionLocalProvider(
        LocalLanguageState provides state,
        LocalAppLanguage provides state.language,
        LocalLocalizedResources provides localizedResources,
        content = content
    )
}

@Composable
fun ProvideAppLanguage(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    ProvideLanguageState(
        state = LanguageState(language = language),
        content = content
    )
}

@Composable
fun appStringResource(@StringRes id: Int): String {
    // Observing LocalLanguageState guarantees recomposition on global language toggle.
    LocalLanguageState.current
    val resources = LocalLocalizedResources.current ?: LocalContext.current.resources
    return resources.getString(id)
}

@Composable
fun appStringResource(@StringRes id: Int, vararg formatArgs: Any): String {
    LocalLanguageState.current
    val resources = LocalLocalizedResources.current ?: LocalContext.current.resources
    return resources.getString(id, *formatArgs)
}

/**
 * Composable Text helper bound directly to [LanguageState] and [appStringResource].
 */
@Composable
fun LocalizedText(
    @StringRes id: Int,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    Text(
        text = appStringResource(id),
        modifier = modifier,
        color = color,
        style = style,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = overflow
    )
}

/**
 * Composable Text helper for formatted string resources bound to [LanguageState].
 */
@Composable
fun LocalizedText(
    @StringRes id: Int,
    vararg formatArgs: Any,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    Text(
        text = appStringResource(id, *formatArgs),
        modifier = modifier,
        color = color,
        style = style,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = overflow
    )
}

/**
 * Composable Text helper selecting between dynamic English and Cebuano catalog strings
 * using the active [LocalLanguageState].
 */
@Composable
fun LocalizedText(
    english: String,
    cebuano: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val languageState = LocalLanguageState.current
    Text(
        text = languageState.localizedText(english = english, cebuano = cebuano),
        modifier = modifier,
        color = color,
        style = style,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = overflow
    )
}
