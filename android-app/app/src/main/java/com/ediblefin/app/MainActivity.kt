package com.ediblefin.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.ediblefin.app.ui.MainScreen
import com.ediblefin.app.ui.theme.EdibleFinTheme

/**
 * Single Activity entry point inheriting from ComponentActivity.
 * Wraps the root Compose UI in EdibleFinTheme and sets up the NavController/NavHost via MainScreen.
 * Opens directly to Home with zero login/authentication flow.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as EdibleFinApp).container
        appContainer.languageManager.applySavedLocale()
        val initialThemeMode = appContainer.themePreferences.readSavedThemeMode()

        setContent {
            val themeMode by appContainer.themePreferences.themeMode.collectAsState(initial = initialThemeMode)
            EdibleFinTheme(themeMode = themeMode) {
                val navController = rememberNavController()
                MainScreen(
                    appContainer = appContainer,
                    navController = navController
                )
            }
        }
    }
}

