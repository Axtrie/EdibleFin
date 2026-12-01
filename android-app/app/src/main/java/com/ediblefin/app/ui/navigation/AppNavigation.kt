package com.ediblefin.app.ui.navigation

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlin.math.roundToInt
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ediblefin.app.R
import com.ediblefin.app.di.AppContainer
import com.ediblefin.app.ui.LanguageViewModel
import com.ediblefin.app.ui.about.AboutScreen
import com.ediblefin.app.ui.guide.GuideScreen
import com.ediblefin.app.ui.guide.GuideViewModel
import com.ediblefin.app.ui.identify.IdentifyViewModel
import com.ediblefin.app.ui.identify.ResultScreen
import com.ediblefin.app.ui.screens.FishDetailScreen
import com.ediblefin.app.ui.screens.HomeScreen
import com.ediblefin.app.ui.screens.IdentifyScreen
import com.ediblefin.app.ui.settings.LanguageScreen
import com.ediblefin.app.ui.settings.SettingsScreen
import com.ediblefin.app.ui.settings.ThemeScreen
import com.ediblefin.app.ui.theme.AppIcons

/**
 * Application navigation routes covering the four primary tabs (Home, Identify, Guide, Settings)
 * and detail/pushed destinations (Result, GuideDetail, Languages, Theme, About) with zero auth gates.
 */
sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Identify : Screen("identify")
    data object Result : Screen("result")
    data object Guide : Screen("guide")
    data object GuideDetail : Screen("guide_detail/{speciesId}") {
        const val ARG_SPECIES_ID = "speciesId"
        fun createRoute(speciesId: String): String = "guide_detail/${Uri.encode(speciesId)}"
    }
    data object Settings : Screen("settings")
    data object Languages : Screen("settings/languages")
    data object Theme : Screen("settings/theme")
    data object About : Screen("settings/about")
}

data class BottomNavRoute(
    val screen: Screen,
    @StringRes val labelResId: Int,
    @DrawableRes val iconResId: Int
)

val bottomNavRoutes: List<BottomNavRoute> = listOf(
    BottomNavRoute(Screen.Home, R.string.nav_home, AppIcons.Home),
    BottomNavRoute(Screen.Identify, R.string.nav_identify, AppIcons.Camera),
    BottomNavRoute(Screen.Guide, R.string.nav_guide, AppIcons.Guide),
    BottomNavRoute(Screen.Settings, R.string.nav_settings, AppIcons.Settings)
)

/**
 * Universal navigation motion constants defining durations, curves, and transition types.
 */
object NavMotion {
    const val TabFadeOutMs = 90
    const val TabFadeInMs = 180
    const val PushDurationMs = 280
    const val PopDurationMs = 240
    const val BottomBarSelectionFadeMs = 150
    const val BottomBarEnterDelayMs = 200
    const val BottomBarEnterDurationMs = 200
    const val BottomBarExitDurationMs = 200

    val Easing = FastOutSlowInEasing

    val bottomNavTabRoutes = setOf(
        Screen.Home.route,
        Screen.Identify.route,
        Screen.Guide.route,
        Screen.Settings.route
    )

    fun isTabSwitch(initialRoute: String?, targetRoute: String?): Boolean {
        return initialRoute in bottomNavTabRoutes && targetRoute in bottomNavTabRoutes
    }
}

fun NavHostController.navigateToBottomNavRoute(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = false
        }
        launchSingleTop = true
        restoreState = false
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    appContainer: AppContainer,
    languageViewModel: LanguageViewModel,
    modifier: Modifier = Modifier,
    tabRefreshTokens: Map<String, Int> = emptyMap(),
    onNavigateToTab: (String) -> Unit = { navController.navigateToBottomNavRoute(it) }
) {
    val identifyViewModel: IdentifyViewModel = viewModel(
        factory = appContainer.identifyViewModelFactory()
    )
    val guideViewModel: GuideViewModel = viewModel(
        factory = appContainer.guideViewModelFactory()
    )

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier,
        enterTransition = {
            val from = initialState.destination.route
            val to = targetState.destination.route
            if (from == to) {
                EnterTransition.None
            } else if (NavMotion.isTabSwitch(from, to)) {
                fadeIn(
                    animationSpec = tween(NavMotion.TabFadeInMs, easing = NavMotion.Easing)
                ) + scaleIn(
                    initialScale = 0.98f,
                    animationSpec = tween(NavMotion.TabFadeInMs, easing = NavMotion.Easing)
                )
            } else {
                slideInHorizontally(
                    initialOffsetX = { (it * 0.28f).roundToInt() },
                    animationSpec = tween(NavMotion.PushDurationMs, easing = NavMotion.Easing)
                ) + fadeIn(
                    animationSpec = tween(NavMotion.PushDurationMs, easing = NavMotion.Easing)
                )
            }
        },
        exitTransition = {
            val from = initialState.destination.route
            val to = targetState.destination.route
            if (from == to) {
                ExitTransition.None
            } else if (NavMotion.isTabSwitch(from, to)) {
                fadeOut(
                    animationSpec = tween(NavMotion.TabFadeOutMs, easing = NavMotion.Easing)
                )
            } else {
                slideOutHorizontally(
                    targetOffsetX = { -(it * 0.10f).roundToInt() },
                    animationSpec = tween(NavMotion.PushDurationMs, easing = NavMotion.Easing)
                ) + fadeOut(
                    animationSpec = tween(NavMotion.PushDurationMs, easing = NavMotion.Easing)
                )
            }
        },
        popEnterTransition = {
            val from = initialState.destination.route
            val to = targetState.destination.route
            if (from == to) {
                EnterTransition.None
            } else if (NavMotion.isTabSwitch(from, to)) {
                fadeIn(
                    animationSpec = tween(NavMotion.TabFadeInMs, easing = NavMotion.Easing)
                ) + scaleIn(
                    initialScale = 0.98f,
                    animationSpec = tween(NavMotion.TabFadeInMs, easing = NavMotion.Easing)
                )
            } else {
                slideInHorizontally(
                    initialOffsetX = { -(it * 0.12f).roundToInt() },
                    animationSpec = tween(NavMotion.PopDurationMs, easing = NavMotion.Easing)
                ) + fadeIn(
                    animationSpec = tween(NavMotion.PopDurationMs, easing = NavMotion.Easing)
                )
            }
        },
        popExitTransition = {
            val from = initialState.destination.route
            val to = targetState.destination.route
            if (from == to) {
                ExitTransition.None
            } else if (NavMotion.isTabSwitch(from, to)) {
                fadeOut(
                    animationSpec = tween(NavMotion.TabFadeOutMs, easing = NavMotion.Easing)
                )
            } else {
                slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(NavMotion.PopDurationMs, easing = NavMotion.Easing)
                ) + fadeOut(
                    animationSpec = tween(NavMotion.PopDurationMs, easing = NavMotion.Easing)
                )
            }
        }
    ) {
        composable(route = Screen.Home.route) {
            HomeScreen(
                guideViewModel = guideViewModel,
                onNavigateToIdentify = {
                    onNavigateToTab(Screen.Identify.route)
                },
                onNavigateToGuide = {
                    onNavigateToTab(Screen.Guide.route)
                },
                onSpeciesClick = { speciesId ->
                    navController.navigate(Screen.GuideDetail.createRoute(speciesId)) {
                        launchSingleTop = true
                    }
                },
                refreshToken = tabRefreshTokens[Screen.Home.route] ?: 0
            )
        }

        composable(route = Screen.Identify.route) {
            IdentifyScreen(
                viewModel = identifyViewModel,
                onResultReady = {
                    navController.navigate(Screen.Result.route) {
                        launchSingleTop = true
                    }
                },
                refreshToken = tabRefreshTokens[Screen.Identify.route] ?: 0
            )
        }

        composable(route = Screen.Result.route) {
            ResultScreen(
                viewModel = identifyViewModel,
                languageViewModel = languageViewModel,
                onBackToIdentify = {
                    navController.popBackStack(Screen.Result.route, inclusive = true)
                },
                onViewSpeciesDetail = { speciesId ->
                    navController.navigate(Screen.GuideDetail.createRoute(speciesId)) {
                        launchSingleTop = true
                    }
                },
                onOpenGuide = {
                    onNavigateToTab(Screen.Guide.route)
                }
            )
        }

        composable(route = Screen.Guide.route) {
            GuideScreen(
                viewModel = guideViewModel,
                onSpeciesClick = { speciesId ->
                    navController.navigate(Screen.GuideDetail.createRoute(speciesId)) {
                        launchSingleTop = true
                    }
                },
                refreshToken = tabRefreshTokens[Screen.Guide.route] ?: 0
            )
        }

        composable(
            route = Screen.GuideDetail.route,
            arguments = listOf(navArgument(Screen.GuideDetail.ARG_SPECIES_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val fishId = backStackEntry.arguments?.getString(Screen.GuideDetail.ARG_SPECIES_ID).orEmpty()
            FishDetailScreen(
                fishId = fishId,
                viewModel = guideViewModel,
                languageViewModel = languageViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = Screen.Settings.route) {
            SettingsScreen(
                languageViewModel = languageViewModel,
                themePreferences = appContainer.themePreferences,
                onNavigateToLanguages = {
                    navController.navigate(Screen.Languages.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToTheme = {
                    navController.navigate(Screen.Theme.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToAbout = {
                    navController.navigate(Screen.About.route) {
                        launchSingleTop = true
                    }
                },
                onBack = {
                    onNavigateToTab(Screen.Home.route)
                },
                refreshToken = tabRefreshTokens[Screen.Settings.route] ?: 0
            )
        }

        composable(route = Screen.Languages.route) {
            LanguageScreen(
                languageViewModel = languageViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = Screen.Theme.route) {
            ThemeScreen(
                themePreferences = appContainer.themePreferences,
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = Screen.About.route) {
            AboutScreen(
                onBack = { navController.popBackStack() },
                onNavigateToGuide = {
                    onNavigateToTab(Screen.Guide.route)
                }
            )
        }
    }
}
