package com.ediblefin.app.ui.identify

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ediblefin.app.R
import com.ediblefin.app.data.local.AppLanguage
import com.ediblefin.app.data.local.ThemeMode
import com.ediblefin.app.data.model.ClassificationUiState
import com.ediblefin.app.ui.LanguageViewModel
import com.ediblefin.app.ui.PreviewSampleData
import com.ediblefin.app.ui.appStringResource
import com.ediblefin.app.ui.components.AwarenessNoticeCard
import com.ediblefin.app.ui.components.CenteredLoadingState
import com.ediblefin.app.ui.components.DisclaimerCard
import com.ediblefin.app.ui.components.FishReferenceThumbnail
import com.ediblefin.app.ui.components.InfoCard
import com.ediblefin.app.ui.components.LocalNameChipsRow
import com.ediblefin.app.ui.components.MetaChip
import com.ediblefin.app.ui.components.NumberedRow
import com.ediblefin.app.ui.components.PrimaryPillButton
import com.ediblefin.app.ui.components.ScreenTitle
import com.ediblefin.app.ui.components.SecondaryPillButton
import com.ediblefin.app.ui.components.StatusChip
import com.ediblefin.app.ui.components.StatusChipType
import com.ediblefin.app.ui.theme.AppIcons
import com.ediblefin.app.ui.theme.EdibleFinTheme
import com.ediblefin.app.ui.theme.Gap
import com.ediblefin.app.ui.theme.OverlineStyle
import com.ediblefin.app.ui.theme.PillShape
import com.ediblefin.app.ui.theme.ScreenPadding
import com.ediblefin.app.ui.theme.SectionGap
import com.ediblefin.app.ui.theme.Shapes
import com.ediblefin.app.ui.theme.SolarIcon
import com.ediblefin.app.ui.theme.SolarIconSize
import kotlin.math.roundToInt

@Composable
fun ResultScreen(
    viewModel: IdentifyViewModel,
    languageViewModel: LanguageViewModel,
    onBackToIdentify: () -> Unit,
    onViewSpeciesDetail: (String) -> Unit = {},
    onOpenGuide: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val capturedBitmap by viewModel.selectedBitmap.collectAsState()
    val lang by languageViewModel.currentLanguage.collectAsState()
    val isCebuano by languageViewModel.isCebuano.collectAsState()

    ResultScreenContent(
        uiState = uiState,
        capturedBitmap = capturedBitmap,
        lang = lang,
        isCebuano = isCebuano,
        onBackToIdentify = onBackToIdentify,
        onViewSpeciesDetail = onViewSpeciesDetail,
        onOpenGuide = onOpenGuide,
        onClearAndScanAnother = {
            viewModel.clearSelection()
            onBackToIdentify()
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultScreenContent(
    uiState: ClassificationUiState,
    capturedBitmap: Bitmap?,
    lang: AppLanguage,
    isCebuano: Boolean,
    onBackToIdentify: () -> Unit,
    onViewSpeciesDetail: (String) -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onClearAndScanAnother: () -> Unit = onBackToIdentify
) {
    val colors = EdibleFinTheme.colors
    val species = uiState.primarySpecies

    if (uiState.isLoading) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.canvas)
                .padding(ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(SectionGap)
        ) {
            ScreenTitle(
                text = appStringResource(R.string.screen_title_result),
                onBack = onBackToIdentify
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CenteredLoadingState(text = appStringResource(R.string.identify_analyzing))
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(SectionGap)
    ) {
        // Screen title with back button
        ScreenTitle(
            text = appStringResource(R.string.screen_title_result),
            onBack = onBackToIdentify
        )

        // Side-by-side photo card
        if (capturedBitmap != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Gap)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = appStringResource(R.string.result_your_photo),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSoft
                    )
                    Image(
                        bitmap = capturedBitmap.asImageBitmap(),
                        contentDescription = appStringResource(R.string.result_your_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(Shapes.large)
                    )
                }

                if (!uiState.isUnableToIdentify && species != null) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = appStringResource(R.string.result_ref_photo),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSoft
                        )
                        FishReferenceThumbnail(
                            imageAssetName = species.imageAsset,
                            contentDescription = species.commonName,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        )
                    }
                }
            }
        }

        // Hazardous in top-3 warning
        if (uiState.hazardousInTop3Warning) {
            InfoCard {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SolarIcon(id = AppIcons.Warning, size = SolarIconSize.Medium, tint = colors.hazardFg)
                    Text(
                        text = appStringResource(
                            R.string.result_hazard_top3_warning,
                            uiState.hazardousCandidateName ?: "hazardous species"
                        ),
                        color = colors.hazardFg,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Result card or unable-to-identify
        if (uiState.isUnableToIdentify || species == null) {
            InfoCard {
                StatusChip(type = StatusChipType.Caution)
                Text(
                    text = appStringResource(R.string.result_unable_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink
                )
                Text(
                    text = appStringResource(R.string.result_unable_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSoft
                )
                PrimaryPillButton(
                    text = appStringResource(R.string.result_browse_guide),
                    onClick = onOpenGuide,
                    leadingIcon = AppIcons.Guide,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            InfoCard {
                // Overline
                Text(
                    text = appStringResource(R.string.result_overline).uppercase(),
                    style = OverlineStyle,
                    color = colors.inkSoft
                )

                // Name + scientific name
                Text(
                    text = species.commonName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink
                )
                Text(
                    text = species.scientificName,
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = colors.inkSoft
                )

                // Status chip row (Category chip + optional Caution chip)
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

                // Local names chips
                LocalNameChipsRow(names = species.localNames.ceb + species.localNames.tl)

                // Confidence bar
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = appStringResource(R.string.result_confidence),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.ink
                        )
                        Text(
                            text = "${(uiState.primaryConfidence * 100).roundToInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.ink
                        )
                    }
                    LinearProgressIndicator(
                        progress = { uiState.primaryConfidence.coerceIn(0f, 1f) },
                        color = if (species.isHazardous) colors.hazardFg else colors.edibleFg,
                        trackColor = colors.surfaceMuted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(PillShape)
                    )
                }

                // Description
                Text(
                    text = appStringResource(R.string.result_description),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink
                )
                Text(
                    text = species.localizedDescription(isCebuano),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSoft
                )

                // Habitat
                Text(
                    text = appStringResource(R.string.result_habitat),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink
                )
                MetaChip(icon = AppIcons.Info, text = species.localizedHabitat(isCebuano))

                // Safety info
                Text(
                    text = appStringResource(R.string.result_safety),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink
                )
                NumberedRow(
                    index = "!",
                    title = if (species.isHazardous) appStringResource(R.string.badge_hazardous) else appStringResource(R.string.badge_edible),
                    subtitle = species.localizedSafetyInfo(isCebuano)
                )

                if (species.verifiedSource.isNotBlank()) {
                    Text(
                        text = "${appStringResource(R.string.result_source)}: ${species.verifiedSource}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSoft
                    )
                }

                SecondaryPillButton(
                    text = appStringResource(R.string.result_view_full_profile),
                    onClick = { onViewSpeciesDetail(species.id) },
                    leadingIcon = AppIcons.ArrowRight,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Top 3 Possibilities
        if (uiState.top3.isNotEmpty()) {
            InfoCard {
                Text(
                    text = appStringResource(R.string.result_top3),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink
                )

                uiState.top3.forEach { candidate ->
                    val isNavigable = candidate.modelLabel != "unknown_not_in_dataset"
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(Shapes.small)
                            .then(
                                if (isNavigable) {
                                    Modifier.clickable { onViewSpeciesDetail(candidate.modelLabel) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = candidate.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.ink
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${(candidate.confidence * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSoft
                                )
                                if (isNavigable) {
                                    SolarIcon(
                                        id = AppIcons.ArrowRight,
                                        size = SolarIconSize.Small,
                                        tint = colors.inkSoft
                                    )
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { candidate.confidence.coerceIn(0f, 1f) },
                            color = colors.ink,
                            trackColor = colors.surfaceMuted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(PillShape)
                        )
                    }
                }
            }
        }

        // Awareness notice always shown
        AwarenessNoticeCard()

        // Bottom button row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Gap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SecondaryPillButton(
                text = appStringResource(R.string.back),
                onClick = onBackToIdentify,
                leadingIcon = AppIcons.ArrowRight,
                modifier = Modifier.weight(1f)
            )
            PrimaryPillButton(
                text = appStringResource(R.string.result_scan_another),
                onClick = onClearAndScanAnother,
                leadingIcon = AppIcons.Camera,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(name = "Result Screen - Edible (Light)", showBackground = true)
@Composable
fun ResultScreenEdiblePreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        ResultScreenContent(
            uiState = PreviewSampleData.SampleEdibleUiState,
            capturedBitmap = null,
            lang = AppLanguage.ENGLISH,
            isCebuano = false,
            onBackToIdentify = {}
        )
    }
}

@Preview(name = "Result Screen - Hazardous (Dark)", showBackground = true)
@Composable
fun ResultScreenHazardousPreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        ResultScreenContent(
            uiState = PreviewSampleData.SampleHazardousUiState,
            capturedBitmap = null,
            lang = AppLanguage.ENGLISH,
            isCebuano = false,
            onBackToIdentify = {}
        )
    }
}

@Preview(name = "Result Screen - Unable to Identify", showBackground = true)
@Composable
fun ResultScreenUnablePreview() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        ResultScreenContent(
            uiState = PreviewSampleData.SampleUnableToIdentifyUiState,
            capturedBitmap = null,
            lang = AppLanguage.ENGLISH,
            isCebuano = false,
            onBackToIdentify = {}
        )
    }
}
