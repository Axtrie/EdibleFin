package com.ediblefin.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ediblefin.app.di.AppContainer
import com.ediblefin.app.ui.components.FloatingBottomBar
import com.ediblefin.app.ui.navigation.AppNavHost
import com.ediblefin.app.ui.navigation.NavMotion
import com.ediblefin.app.ui.navigation.Screen
import com.ediblefin.app.ui.navigation.bottomNavRoutes
import com.ediblefin.app.ui.navigation.navigateToBottomNavRoute
import com.ediblefin.app.ui.theme.EdibleFinTheme

/**
 * Top-level app shell implementing pinned fixed headers, smooth bottom fade scrim,
 * and custom FloatingBottomBar to host AppNavHost across Home, Identify, Guide, and Settings.
 */
@Composable
fun MainScreen(
    appContainer: AppContainer,
    navController: NavHostController = rememberNavController(),
    languageViewModel: LanguageViewModel = viewModel(
        factory = appContainer.languageViewModelFactory()
    )
) {
    val languageState by languageViewModel.languageState.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route

    // Hide floating bar on Settings sub-screens (Languages, Theme, About)
    val isSettingsSubScreen = currentRoute == Screen.Languages.route ||
        currentRoute == Screen.Theme.route ||
        currentRoute == Screen.About.route
    val showBottomBar = !isSettingsSubScreen

    // Step 2: Tab refresh tokens & single unified navigateToTab function
    val tabRefreshTokens = remember {
        mutableStateMapOf(
            Screen.Home.route to 0,
            Screen.Identify.route to 0,
            Screen.Guide.route to 0,
            Screen.Settings.route to 0
        )
    }

    val navigateToTab: (String) -> Unit = { route ->
        tabRefreshTokens[route] = (tabRefreshTokens[route] ?: 0) + 1
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = false
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    ProvideLanguageState(state = languageState) {
        val canvasColor = EdibleFinTheme.colors.canvas

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(canvasColor)
        ) {
            // Main navigation content (scrolls underneath the bottom bar and scrim)
            AppNavHost(
                navController = navController,
                appContainer = appContainer,
                languageViewModel = languageViewModel,
                tabRefreshTokens = tabRefreshTokens,
                onNavigateToTab = navigateToTab,
                modifier = Modifier.fillMaxSize()
            )

            AnimatedVisibility(
                visible = showBottomBar,
                enter = fadeIn(
                    animationSpec = tween(
                        durationMillis = NavMotion.BottomBarEnterDurationMs,
                        delayMillis = NavMotion.BottomBarEnterDelayMs,
                        easing = NavMotion.Easing
                    )
                ),
                exit = fadeOut(
                    animationSpec = tween(
                        durationMillis = NavMotion.BottomBarExitDurationMs,
                        easing = NavMotion.Easing
                    )
                ),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Bottom fade scrim: soft 3-stop gradient from alpha 0 to solid canvas
                    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    val scrimHeight = 72.dp + bottomInset + 32.dp

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(scrimHeight)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    0.0f to canvasColor.copy(alpha = 0f),
                                    0.6f to canvasColor.copy(alpha = 0.6f),
                                    1.0f to canvasColor
                                )
                            )
                    )

                    // Floating bottom nav bar
                    FloatingBottomBar(
                        sections = bottomNavRoutes,
                        currentRoute = currentRoute,
                        isHierarchyMatch = { route ->
                            val isChildRouteSelected = when (route) {
                                Screen.Identify.route -> currentRoute == Screen.Result.route
                                Screen.Guide.route -> currentRoute == Screen.GuideDetail.route
                                else -> false
                            }
                            isChildRouteSelected || (currentDestination?.hierarchy?.any { it.route == route } == true)
                        },
                        onSectionSelected = { section ->
                            navigateToTab(section.screen.route)
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                    )
                }
            }
        }
    }
}
