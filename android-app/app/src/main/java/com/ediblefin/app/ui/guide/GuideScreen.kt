package com.ediblefin.app.ui.guide

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ediblefin.app.R
import com.ediblefin.app.data.local.ThemeMode
import com.ediblefin.app.ui.PreviewSampleData
import com.ediblefin.app.ui.appStringResource
import com.ediblefin.app.ui.components.FishCard
import com.ediblefin.app.ui.components.InfoCard
import com.ediblefin.app.ui.components.RefreshIndicator
import com.ediblefin.app.ui.components.ScreenTitle
import com.ediblefin.app.ui.components.SegmentedPillTabs
import com.ediblefin.app.ui.theme.AppIcons
import com.ediblefin.app.ui.theme.EdibleFinTheme
import com.ediblefin.app.ui.theme.Gap
import com.ediblefin.app.ui.theme.PillShape
import com.ediblefin.app.ui.theme.ScreenPadding
import com.ediblefin.app.ui.theme.ScrollableBottomPadding
import com.ediblefin.app.ui.theme.SolarIcon
import com.ediblefin.app.ui.theme.SolarIconSize
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.Normalizer

private fun String.normalizeForSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        .lowercase()
        .trim()

@Composable
fun GuideScreen(
    viewModel: GuideViewModel,
    onSpeciesClick: (String) -> Unit,
    refreshToken: Int = 0
) {
    val uiState by viewModel.uiState.collectAsState()

    GuideScreenContent(
        uiState = uiState,
        onSpeciesClick = onSpeciesClick,
        onUpdateSearch = viewModel::updateSearch,
        onSelectTab = viewModel::selectTab,
        onRefresh = { viewModel.refreshCatalog() },
        onReset = { viewModel.reset() },
        refreshToken = refreshToken
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreenContent(
    uiState: GuideUiState,
    onSpeciesClick: (String) -> Unit,
    onUpdateSearch: (String) -> Unit,
    onSelectTab: (GuideCategoryTab) -> Unit,
    onRefresh: () -> Unit = {},
    onReset: () -> Unit = {},
    refreshToken: Int = 0
) {
    val focusManager = LocalFocusManager.current
    val colors = EdibleFinTheme.colors
    val coroutineScope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val pullToRefreshState = rememberPullToRefreshState()

    val edibleGridState = rememberLazyGridState()
    val hazardousGridState = rememberLazyGridState()

    val initialPage = if (uiState.selectedTab == GuideCategoryTab.EDIBLE) 0 else 1
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { 2 }
    )

    // Synchronize settled pager page with ViewModel tab selection
    LaunchedEffect(pagerState.settledPage) {
        val targetTab = if (pagerState.settledPage == 0) GuideCategoryTab.EDIBLE else GuideCategoryTab.HAZARDOUS
        if (uiState.selectedTab != targetTab) {
            onSelectTab(targetTab)
        }
    }

    // Synchronize external tab changes (e.g. from reset / navigation) with pager
    LaunchedEffect(uiState.selectedTab) {
        val targetPage = if (uiState.selectedTab == GuideCategoryTab.EDIBLE) 0 else 1
        if (pagerState.currentPage != targetPage) {
            pagerState.scrollToPage(targetPage)
        }
    }

    // Tab entry / re-tap reset token observer: reset filters/scroll with NO skeleton delay
    LaunchedEffect(refreshToken) {
        if (refreshToken > 0) {
            onReset()
            pagerState.scrollToPage(0)
            if (edibleGridState.firstVisibleItemIndex > 0) {
                edibleGridState.scrollToItem(0)
            }
            if (hazardousGridState.firstVisibleItemIndex > 0) {
                hazardousGridState.scrollToItem(0)
            }
            onRefresh()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        // Pinned fixed header: centered title with statusBarsPadding
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .statusBarsPadding()
                .padding(horizontal = ScreenPadding, vertical = 8.dp)
        ) {
            ScreenTitle(text = appStringResource(R.string.screen_title_guide))
        }

        // Search and Tabs Controls Header (pinned below title, does not move during pull)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Pill search field: "Search common or scientific name..."
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onUpdateSearch,
                placeholder = {
                    Text(
                        text = appStringResource(R.string.guide_search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSoft
                    )
                },
                leadingIcon = {
                    SolarIcon(
                        id = AppIcons.Magnifier,
                        size = SolarIconSize.Medium,
                        tint = colors.inkSoft
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onUpdateSearch("") }) {
                            SolarIcon(
                                id = AppIcons.Close,
                                size = SolarIconSize.Small,
                                tint = colors.inkSoft,
                                contentDescription = appStringResource(R.string.guide_clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = PillShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceMuted,
                    unfocusedContainerColor = colors.surfaceMuted,
                    focusedBorderColor = colors.hairline,
                    unfocusedBorderColor = colors.hairline,
                    cursorColor = colors.ink,
                    focusedTextColor = colors.ink,
                    unfocusedTextColor = colors.ink
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier.fillMaxWidth()
            )

            // SegmentedPillTabs (Edible / Not Edible) with sliding animated pill and continuous swipe tracking
            val tabOptions = listOf(
                appStringResource(R.string.guide_tab_edible),
                appStringResource(R.string.guide_tab_hazardous)
            )
            val pageOffset = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
            val continuousBias = pageOffset * 2f - 1f

            SegmentedPillTabs(
                options = tabOptions,
                selectedIndex = pagerState.currentPage,
                indicatorBias = continuousBias,
                onSelectIndex = { index ->
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                }
            )
        }

        // Pull-to-refresh box wraps grid content below the fixed header controls
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                coroutineScope.launch {
                    isRefreshing = true
                    try {
                        onReset()
                        if (edibleGridState.firstVisibleItemIndex > 0) {
                            edibleGridState.scrollToItem(0)
                        }
                        if (hazardousGridState.firstVisibleItemIndex > 0) {
                            hazardousGridState.scrollToItem(0)
                        }
                        onRefresh()
                    } catch (_: Exception) {
                    } finally {
                        delay(600) // Minimum 600ms rotation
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
            when {
                uiState.hasLoadError -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(ScreenPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        InfoCard {
                            Text(
                                text = appStringResource(R.string.guide_not_found),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSoft,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                else -> {
                    // Facebook-style horizontal swipeable pager between Edible (page 0) and Not Edible (page 1)
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val pageList = if (page == 0) uiState.edibleList else uiState.hazardousList
                        val displayList = remember(pageList, uiState.searchQuery) {
                            if (uiState.searchQuery.isBlank()) {
                                pageList
                            } else {
                                val normQuery = uiState.searchQuery.normalizeForSearch()
                                pageList.filter { sp ->
                                    sp.commonName.normalizeForSearch().contains(normQuery) ||
                                        sp.scientificName.normalizeForSearch().contains(normQuery) ||
                                        sp.localNames.ceb.any { it.normalizeForSearch().contains(normQuery) } ||
                                        sp.localNames.tl.any { it.normalizeForSearch().contains(normQuery) } ||
                                        sp.localNames.en.any { it.normalizeForSearch().contains(normQuery) }
                                }
                            }
                        }
                        val gridState = if (page == 0) edibleGridState else hazardousGridState

                        if (displayList.isEmpty() && uiState.searchQuery.isNotEmpty()) {
                            // Empty search state centered in the page
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = ScreenPadding)
                                    .padding(bottom = ScrollableBottomPadding),
                                contentAlignment = Alignment.Center
                            ) {
                                InfoCard {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SolarIcon(
                                            id = AppIcons.Magnifier,
                                            size = SolarIconSize.Large,
                                            tint = colors.inkSoft,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                        Text(
                                            text = appStringResource(R.string.guide_empty_search, uiState.searchQuery),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.inkSoft,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        TextButton(onClick = { onUpdateSearch("") }) {
                                            Text(
                                                text = appStringResource(R.string.guide_clear_search),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.ink
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                state = gridState,
                                horizontalArrangement = Arrangement.spacedBy(Gap),
                                verticalArrangement = Arrangement.spacedBy(Gap),
                                contentPadding = PaddingValues(
                                    start = ScreenPadding,
                                    end = ScreenPadding,
                                    top = 12.dp,
                                    bottom = ScrollableBottomPadding
                                ),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(
                                    items = displayList,
                                    key = { it.id },
                                    contentType = { "fish_card" }
                                ) { species ->
                                    FishCard(
                                        species = species,
                                        onClick = { onSpeciesClick(species.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Guide Screen - Populated Light", showBackground = true)
@Composable
fun GuideScreenPreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        GuideScreenContent(
            uiState = GuideUiState(
                selectedTab = GuideCategoryTab.EDIBLE,
                searchQuery = "",
                speciesList = PreviewSampleData.SampleSpeciesList,
                isLoading = false
            ),
            onSpeciesClick = {},
            onUpdateSearch = {},
            onSelectTab = {}
        )
    }
}

@Preview(name = "Guide Screen - Populated Dark", showBackground = true)
@Composable
fun GuideScreenPreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        GuideScreenContent(
            uiState = GuideUiState(
                selectedTab = GuideCategoryTab.HAZARDOUS,
                searchQuery = "",
                speciesList = listOf(PreviewSampleData.SampleStonefish),
                isLoading = false
            ),
            onSpeciesClick = {},
            onUpdateSearch = {},
            onSelectTab = {}
        )
    }
}
