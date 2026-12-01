package com.ediblefin.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ediblefin.app.EdibleFinApp
import com.ediblefin.app.R
import com.ediblefin.app.data.local.ThemeMode
import com.ediblefin.app.data.model.FishSpecies
import com.ediblefin.app.ui.PreviewSampleData
import com.ediblefin.app.ui.appStringResource
import com.ediblefin.app.ui.components.AppLogo
import com.ediblefin.app.ui.components.AwarenessNoticeCard
import com.ediblefin.app.ui.components.DarkHeroCard
import com.ediblefin.app.ui.components.FishCard
import com.ediblefin.app.ui.components.FishCardSkeleton
import com.ediblefin.app.ui.components.InfoCard
import com.ediblefin.app.ui.components.NumberedRow
import com.ediblefin.app.ui.components.RefreshIndicator
import com.ediblefin.app.ui.components.SectionHeader
import com.ediblefin.app.ui.guide.GuideViewModel
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.lazy.rememberLazyListState
import com.ediblefin.app.ui.theme.AppIcons
import com.ediblefin.app.ui.theme.EdibleFinTheme
import com.ediblefin.app.ui.theme.Gap
import com.ediblefin.app.ui.theme.ScreenPadding
import com.ediblefin.app.ui.theme.ScrollableBottomPadding
import com.ediblefin.app.ui.theme.SectionGap
import com.ediblefin.app.ui.theme.SolarIcon
import com.ediblefin.app.ui.theme.SolarIconSize
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    guideViewModel: GuideViewModel? = null,
    onNavigateToIdentify: () -> Unit,
    onNavigateToGuide: () -> Unit,
    onSpeciesClick: (String) -> Unit = {},
    refreshToken: Int = 0
) {
    val guideState = guideViewModel?.uiState?.collectAsState()?.value
    // Home Fish Guide displays exclusively Edible fishes
    val speciesList = guideState?.edibleList ?: emptyList()

    HomeScreenContent(
        speciesList = speciesList,
        isLoading = guideState?.isLoading ?: false,
        onNavigateToIdentify = onNavigateToIdentify,
        onNavigateToGuide = onNavigateToGuide,
        onSpeciesClick = onSpeciesClick,
        onRefresh = { guideViewModel?.refreshCatalog() },
        refreshToken = refreshToken
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    speciesList: List<FishSpecies>,
    isLoading: Boolean = false,
    onNavigateToIdentify: () -> Unit,
    onNavigateToGuide: () -> Unit,
    onSpeciesClick: (String) -> Unit = {},
    onRefresh: () -> Unit = {},
    refreshToken: Int = 0
) {
    val colors = EdibleFinTheme.colors
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val pullToRefreshState = rememberPullToRefreshState()

    // Cold start fish-row skeleton: exactly once per process lifetime (~400ms shimmer, 150ms fade)
    // Ensures real data is loaded before crossfading away from skeleton (no empty placeholder glitch)
    val isColdStart = remember { !EdibleFinApp.homeFishRowSkeletonShown }
    var minSkeletonTimePassed by remember { mutableStateOf(!isColdStart) }

    LaunchedEffect(isColdStart) {
        if (isColdStart) {
            delay(400)
            minSkeletonTimePassed = true
        }
    }

    val isRowLoading = !minSkeletonTimePassed || (isColdStart && speciesList.isEmpty())

    LaunchedEffect(isRowLoading) {
        if (!isRowLoading && isColdStart) {
            EdibleFinApp.homeFishRowSkeletonShown = true
        }
    }

    // Tab entry / re-tap reset token observer: scroll to top and refresh with NO skeleton
    LaunchedEffect(refreshToken) {
        if (refreshToken > 0) {
            if (scrollState.value > 0) {
                scrollState.scrollTo(0)
            }
            onRefresh()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        // Pinned fixed header: logo row with statusBarsPadding (never moves during pull)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .statusBarsPadding()
                .padding(horizontal = ScreenPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLogo(
                size = 36.dp,
                contentDescription = appStringResource(R.string.app_name)
            )
        }

        // Pull-to-refresh box wraps scrolling content below the pinned header
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                coroutineScope.launch {
                    isRefreshing = true
                    try {
                        if (scrollState.value > 0) {
                            scrollState.scrollTo(0)
                        }
                        onRefresh()
                    } catch (_: Exception) {
                    } finally {
                        delay(600) // Minimum 600ms rotation so spin is visible
                        isRefreshing = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            state = pullToRefreshState,
            indicator = {
                RefreshIndicator(
                    progress = pullToRefreshState.distanceFraction,
                    isRefreshing = isRefreshing,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
            // Scrolling content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = ScreenPadding)
                    .padding(bottom = ScrollableBottomPadding),
                verticalArrangement = Arrangement.spacedBy(SectionGap)
            ) {
                // Dark Hero Card (static UI, renders immediately)
                DarkHeroCard(
                    headline = appStringResource(R.string.home_hero_headline),
                    ctaText = appStringResource(R.string.home_hero_cta),
                    onCtaClick = onNavigateToIdentify,
                    overline = appStringResource(R.string.home_hero_overline),
                    logoResId = R.drawable.logo
                )

                // Fish Guide Section with horizontally scrolling FishCards
                Column(verticalArrangement = Arrangement.spacedBy(Gap)) {
                    SectionHeader(
                        title = appStringResource(R.string.home_section_guide),
                        actionText = appStringResource(R.string.see_all),
                        onAction = onNavigateToGuide
                    )

                    AnimatedContent(
                        targetState = isRowLoading,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
                        },
                        label = "home_fish_row_crossfade"
                    ) { loading ->
                        if (loading) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(Gap),
                                contentPadding = PaddingValues(horizontal = 2.dp),
                                userScrollEnabled = false
                            ) {
                                items(3) {
                                    FishCardSkeleton(modifier = Modifier.width(190.dp))
                                }
                            }
                        } else {
                            val fishRowState = rememberLazyListState()
                            LazyRow(
                                state = fishRowState,
                                horizontalArrangement = Arrangement.spacedBy(Gap),
                                contentPadding = PaddingValues(horizontal = 2.dp),
                                flingBehavior = ScrollableDefaults.flingBehavior(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(speciesList, key = { it.id }) { species ->
                                    FishCard(
                                        species = species,
                                        onClick = { onSpeciesClick(species.id) },
                                        modifier = Modifier.width(190.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Single shared AwarenessNoticeCard (static UI, renders immediately)
                AwarenessNoticeCard()

                // Feature NumberedRows (static UI, renders immediately)
                Column(verticalArrangement = Arrangement.spacedBy(Gap)) {
                    SectionHeader(title = appStringResource(R.string.home_section_features))

                    NumberedRow(
                        index = "1",
                        title = appStringResource(R.string.home_feature_identify_title),
                        subtitle = appStringResource(R.string.home_feature_identify_desc)
                    )
                    NumberedRow(
                        index = "2",
                        title = appStringResource(R.string.home_feature_info_title),
                        subtitle = appStringResource(R.string.home_feature_info_desc)
                    )
                    NumberedRow(
                        index = "3",
                        title = appStringResource(R.string.home_feature_safety_title),
                        subtitle = appStringResource(R.string.home_feature_safety_desc)
                    )
                }
            }
        }
    }
}

@Preview(name = "Home Screen - Light", showBackground = true)
@Composable
fun HomeScreenPreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        HomeScreenContent(
            speciesList = PreviewSampleData.SampleSpeciesList,
            onNavigateToIdentify = {},
            onNavigateToGuide = {}
        )
    }
}

@Preview(name = "Home Screen - Dark", showBackground = true)
@Composable
fun HomeScreenPreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        HomeScreenContent(
            speciesList = PreviewSampleData.SampleSpeciesList,
            onNavigateToIdentify = {},
            onNavigateToGuide = {}
        )
    }
}
