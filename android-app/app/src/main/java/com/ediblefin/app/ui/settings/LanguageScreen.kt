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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ediblefin.app.R
import com.ediblefin.app.data.local.AppLanguage
import com.ediblefin.app.data.local.ThemeMode
import com.ediblefin.app.ui.LanguageViewModel
import com.ediblefin.app.ui.appStringResource
import com.ediblefin.app.ui.components.ScreenTitle
import com.ediblefin.app.ui.components.SelectionRow
import com.ediblefin.app.ui.components.SettingsDivider
import com.ediblefin.app.ui.theme.EdibleFinTheme
import com.ediblefin.app.ui.theme.ScreenPadding
import com.ediblefin.app.ui.theme.ScrollableBottomPadding
import com.ediblefin.app.ui.theme.SectionGap
import com.ediblefin.app.ui.theme.Shapes

@Composable
fun LanguageScreen(
    languageViewModel: LanguageViewModel,
    onBack: () -> Unit
) {
    val currentLanguage by languageViewModel.currentLanguage.collectAsState()

    LanguageScreenContent(
        currentLanguage = currentLanguage,
        onSelectLanguage = { lang ->
            languageViewModel.setLanguage(lang)
        },
        onBack = onBack
    )
}

@Composable
fun LanguageScreenContent(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EdibleFinTheme.colors.canvas)
    ) {
        // Fixed header: centered title with back button
        ScreenTitle(
            text = appStringResource(R.string.screen_title_languages),
            onBack = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .background(EdibleFinTheme.colors.canvas)
                .statusBarsPadding()
                .padding(horizontal = ScreenPadding, vertical = 8.dp)
        )

        // Scrolling content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding)
                .padding(top = 8.dp, bottom = ScrollableBottomPadding),
            verticalArrangement = Arrangement.spacedBy(SectionGap)
        ) {
            // Grouped card with two rows
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = Shapes.large,
                colors = CardDefaults.cardColors(containerColor = EdibleFinTheme.colors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SelectionRow(
                        label = appStringResource(R.string.language_english),
                        selected = currentLanguage == AppLanguage.ENGLISH,
                        onClick = { onSelectLanguage(AppLanguage.ENGLISH) }
                    )
                    SettingsDivider()
                    SelectionRow(
                        label = appStringResource(R.string.language_cebuano_full),
                        selected = currentLanguage == AppLanguage.CEBUANO,
                        onClick = { onSelectLanguage(AppLanguage.CEBUANO) }
                    )
                }
            }
        }
    }
}

@Preview(name = "Language Screen - Light", showBackground = true)
@Composable
fun LanguageScreenPreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        LanguageScreenContent(
            currentLanguage = AppLanguage.ENGLISH,
            onSelectLanguage = {},
            onBack = {}
        )
    }
}

@Preview(name = "Language Screen - Dark", showBackground = true)
@Composable
fun LanguageScreenPreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        LanguageScreenContent(
            currentLanguage = AppLanguage.CEBUANO,
            onSelectLanguage = {},
            onBack = {}
        )
    }
}
