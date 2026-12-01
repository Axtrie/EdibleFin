package com.ediblefin.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ediblefin.app.R
import com.ediblefin.app.data.local.AppLanguage
import com.ediblefin.app.data.local.ThemeMode
import com.ediblefin.app.data.local.ThemePreferences
import com.ediblefin.app.ui.LanguageViewModel
import com.ediblefin.app.ui.appStringResource
import com.ediblefin.app.ui.components.ScreenTitle
import com.ediblefin.app.ui.components.SettingsDivider
import com.ediblefin.app.ui.components.SettingsGroup
import com.ediblefin.app.ui.components.SettingsRow
import com.ediblefin.app.ui.theme.EdibleFinTheme
import com.ediblefin.app.ui.theme.ScreenPadding
import com.ediblefin.app.ui.theme.ScrollableBottomPadding
import com.ediblefin.app.ui.theme.SectionGap

@Composable
fun SettingsScreen(
    languageViewModel: LanguageViewModel,
    themePreferences: ThemePreferences,
    onNavigateToLanguages: () -> Unit,
    onNavigateToTheme: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onBack: (() -> Unit)? = null,
    refreshToken: Int = 0
) {
    val currentLanguage by languageViewModel.currentLanguage.collectAsState()
    val themeMode by themePreferences.themeMode.collectAsState()

    val languageValue = when (currentLanguage) {
        AppLanguage.ENGLISH -> appStringResource(R.string.language_english)
        AppLanguage.CEBUANO -> appStringResource(R.string.language_cebuano)
    }

    val themeValue = when (themeMode) {
        ThemeMode.System -> appStringResource(R.string.theme_automatic)
        ThemeMode.Light -> appStringResource(R.string.theme_light)
        ThemeMode.Dark -> appStringResource(R.string.theme_dark)
    }

    SettingsScreenContent(
        languageValue = languageValue,
        themeValue = themeValue,
        onNavigateToLanguages = onNavigateToLanguages,
        onNavigateToTheme = onNavigateToTheme,
        onNavigateToAbout = onNavigateToAbout,
        onBack = onBack,
        refreshToken = refreshToken
    )
}

@Composable
fun SettingsScreenContent(
    languageValue: String,
    themeValue: String,
    onNavigateToLanguages: () -> Unit,
    onNavigateToTheme: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onBack: (() -> Unit)? = null,
    refreshToken: Int = 0
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(refreshToken) {
        if (refreshToken > 0) {
            scrollState.scrollTo(0)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EdibleFinTheme.colors.canvas)
    ) {
        // Pinned fixed header with centered ScreenTitle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(EdibleFinTheme.colors.canvas)
                .statusBarsPadding()
                .padding(horizontal = ScreenPadding, vertical = 8.dp)
        ) {
            ScreenTitle(
                text = appStringResource(R.string.screen_title_settings),
                onBack = onBack
            )
        }

        // Scrolling content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = ScreenPadding)
                .padding(top = 8.dp, bottom = ScrollableBottomPadding),
            verticalArrangement = Arrangement.spacedBy(SectionGap)
        ) {
            // Preferences group
            SettingsGroup(overline = appStringResource(R.string.settings_group_preferences)) {
                SettingsRow(
                    label = appStringResource(R.string.settings_languages_title),
                    value = languageValue,
                    onClick = onNavigateToLanguages
                )
                SettingsDivider()
                SettingsRow(
                    label = appStringResource(R.string.settings_theme_title),
                    value = themeValue,
                    onClick = onNavigateToTheme
                )
            }

            // About group
            SettingsGroup(overline = appStringResource(R.string.settings_group_about)) {
                SettingsRow(
                    label = appStringResource(R.string.settings_about_title),
                    value = null,
                    onClick = onNavigateToAbout
                )
            }
        }
    }
}

@Preview(name = "Settings Screen - Light", showBackground = true)
@Composable
fun SettingsScreenPreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        SettingsScreenContent(
            languageValue = "English",
            themeValue = "Automatic",
            onNavigateToLanguages = {},
            onNavigateToTheme = {},
            onNavigateToAbout = {}
        )
    }
}

@Preview(name = "Settings Screen - Dark", showBackground = true)
@Composable
fun SettingsScreenPreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        SettingsScreenContent(
            languageValue = "English",
            themeValue = "Automatic",
            onNavigateToLanguages = {},
            onNavigateToTheme = {},
            onNavigateToAbout = {}
        )
    }
}
