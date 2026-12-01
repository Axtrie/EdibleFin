package com.ediblefin.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.ediblefin.app.di.AppContainer
import com.ediblefin.app.ui.LanguageViewModel

/**
 * Compatibility wrapper delegating to AppNavHost defined in AppNavigation.kt.
 */
@Composable
fun EdibleFinNavGraph(
    navController: NavHostController,
    appContainer: AppContainer,
    languageViewModel: LanguageViewModel,
    modifier: Modifier = Modifier
) {
    AppNavHost(
        navController = navController,
        appContainer = appContainer,
        languageViewModel = languageViewModel,
        modifier = modifier
    )
}
