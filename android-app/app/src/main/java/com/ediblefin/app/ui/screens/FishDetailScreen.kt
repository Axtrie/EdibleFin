package com.ediblefin.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ediblefin.app.R
import com.ediblefin.app.data.local.FishAssetMapper
import com.ediblefin.app.data.local.ThemeMode
import com.ediblefin.app.data.model.FishSpecies
import com.ediblefin.app.ui.LanguageViewModel
import com.ediblefin.app.ui.PreviewSampleData
import com.ediblefin.app.ui.appStringResource
import com.ediblefin.app.ui.components.AwarenessNoticeCard
import com.ediblefin.app.ui.components.FishPlaceholderImage
import com.ediblefin.app.ui.components.InfoCard
import com.ediblefin.app.ui.components.LocalNameChipsRow
import com.ediblefin.app.ui.components.ScreenTitle
import com.ediblefin.app.ui.components.SecondaryPillButton
import com.ediblefin.app.ui.components.StatusChip
import com.ediblefin.app.ui.components.StatusChipType
import com.ediblefin.app.ui.guide.GuideViewModel
import com.ediblefin.app.ui.theme.EdibleFinTheme
import com.ediblefin.app.ui.theme.ScreenPadding
import com.ediblefin.app.ui.theme.ScrollableBottomPadding
import com.ediblefin.app.ui.theme.SectionGap
import com.ediblefin.app.ui.theme.Shapes

@Composable
fun FishDetailScreen(
    fishId: String,
    viewModel: GuideViewModel,
    languageViewModel: LanguageViewModel,
    onBack: () -> Unit
) {
    val isCebuano by languageViewModel.isCebuano.collectAsState()
    val guideState by viewModel.uiState.collectAsState()
    val species = viewModel.findById(fishId)

    FishDetailContent(
        species = species,
        isCebuano = isCebuano,
        isLoading = guideState.isLoading,
        onBack = onBack
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FishDetailContent(
    species: FishSpecies?,
    isCebuano: Boolean,
    isLoading: Boolean = false,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val colors = EdibleFinTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        // Pinned fixed header: centered fish name with back button on left
        ScreenTitle(
            text = species?.commonName ?: "",
            onBack = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .statusBarsPadding()
                .padding(horizontal = ScreenPadding, vertical = 8.dp)
        )

        if (species == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(SectionGap)
            ) {
                InfoCard {
                    Text(
                        text = appStringResource(R.string.guide_not_found),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink
                    )
                    SecondaryPillButton(
                        text = appStringResource(R.string.guide_back),
                        onClick = onBack
                    )
                }
            }
        } else {
            // Scrolling content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding)
                    .padding(top = 4.dp, bottom = ScrollableBottomPadding),
                verticalArrangement = Arrangement.spacedBy(SectionGap)
            ) {
                // Large edge-to-edge image card with 1:1 aspect ratio
                val drawableId = FishAssetMapper.resolveDrawableOrNull(context, species.imageAsset)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = Shapes.large,
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.0f)
                            .clip(Shapes.large)
                            .background(colors.surfaceMuted),
                        contentAlignment = Alignment.Center
                    ) {
                        if (drawableId != null) {
                            Image(
                                painter = painterResource(id = drawableId),
                                contentDescription = species.commonName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            FishPlaceholderImage(fillFraction = 0.5f)
                        }
                    }
                }

                // Details InfoCard
                InfoCard {
                    // Category chip + optional Caution chip (for pufferfish and other caution species)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusChip(category = species.category)
                        val cautionText = species.localizedCautionLabel(isCebuano)
                        if (!cautionText.isNullOrBlank()) {
                            StatusChip(
                                type = StatusChipType.Caution,
                                customLabel = cautionText
                            )
                        }
                    }

                    Text(
                        text = species.scientificName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = colors.inkSoft
                    )

                    // Local names
                    Text(
                        text = appStringResource(R.string.guide_local_names),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    LocalNameChipsRow(
                        names = species.localNames.ceb + species.localNames.tl + species.localNames.en
                    )

                    // Habitat
                    Text(
                        text = appStringResource(R.string.result_habitat),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Text(
                        text = species.localizedHabitat(isCebuano),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.inkSoft
                    )

                    // Description
                    val primaryDesc = species.localizedDescription(isCebuano)
                    val primarySafety = species.localizedSafetyInfo(isCebuano)

                    Text(
                        text = appStringResource(R.string.result_description),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Text(
                        text = primaryDesc,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.inkSoft
                    )

                    // Safety Information (Hazardous warning sentence prepended for Not Edible fish)
                    Text(
                        text = appStringResource(R.string.result_safety),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink,
                        modifier = Modifier.padding(top = 12.dp)
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (species.isHazardous) {
                            Text(
                                text = appStringResource(R.string.detail_hazardous_warning_sentence),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.hazardFg
                            )
                        }
                        val safetyParagraphs = primarySafety
                            .split("\n\n")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                        safetyParagraphs.forEach { paragraph ->
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.inkSoft
                            )
                        }
                    }

                    if (species.verifiedSource.isNotBlank()) {
                        Text(
                            text = "${appStringResource(R.string.result_source)}: ${species.verifiedSource}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSoft,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }

                // AwarenessNoticeCard always shown
                AwarenessNoticeCard()
            }
        }
    }
}

@Preview(name = "Fish Detail - Edible Light", showBackground = true)
@Composable
fun FishDetailEdiblePreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        FishDetailContent(
            species = PreviewSampleData.SampleParrotfish,
            isCebuano = false,
            onBack = {}
        )
    }
}

@Preview(name = "Fish Detail - Hazardous Dark", showBackground = true)
@Composable
fun FishDetailHazardousPreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        FishDetailContent(
            species = PreviewSampleData.SampleStonefish,
            isCebuano = false,
            onBack = {}
        )
    }
}
