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
import com.ediblefin.app.data.local.ThemeMode
import com.ediblefin.app.data.local.ThemePreferences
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
fun ThemeScreen(
    themePreferences: ThemePreferences,
    onBack: () -> Unit
) {
    val currentMode by themePreferences.themeMode.collectAsState()

    ThemeScreenContent(
        currentMode = currentMode,
        onSelectMode = { mode ->
            themePreferences.setThemeMode(mode)
        },
        onBack = onBack
    )
}

@Composable
fun ThemeScreenContent(
    currentMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EdibleFinTheme.colors.canvas)
    ) {
        // Fixed header: centered title with back button
        ScreenTitle(
            text = appStringResource(R.string.screen_title_theme),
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
            // Grouped card with three rows
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = Shapes.large,
                colors = CardDefaults.cardColors(containerColor = EdibleFinTheme.colors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SelectionRow(
                        label = appStringResource(R.string.theme_automatic),
                        selected = currentMode == ThemeMode.System,
                        onClick = { onSelectMode(ThemeMode.System) }
                    )
                    SettingsDivider()
                    SelectionRow(
                        label = appStringResource(R.string.theme_light),
                        selected = currentMode == ThemeMode.Light,
                        onClick = { onSelectMode(ThemeMode.Light) }
                    )
                    SettingsDivider()
                    SelectionRow(
                        label = appStringResource(R.string.theme_dark),
                        selected = currentMode == ThemeMode.Dark,
                        onClick = { onSelectMode(ThemeMode.Dark) }
                    )
                }
            }
        }
    }
}

@Preview(name = "Theme Screen - Light", showBackground = true)
@Composable
fun ThemeScreenPreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        ThemeScreenContent(
            currentMode = ThemeMode.System,
            onSelectMode = {},
            onBack = {}
        )
    }
}

@Preview(name = "Theme Screen - Dark", showBackground = true)
@Composable
fun ThemeScreenPreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        ThemeScreenContent(
            currentMode = ThemeMode.Dark,
            onSelectMode = {},
            onBack = {}
        )
    }
}
