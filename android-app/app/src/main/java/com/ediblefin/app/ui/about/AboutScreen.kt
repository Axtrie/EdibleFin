package com.ediblefin.app.ui.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ediblefin.app.R
import com.ediblefin.app.data.local.ThemeMode
import com.ediblefin.app.ui.appStringResource
import com.ediblefin.app.ui.components.AppLogo
import com.ediblefin.app.ui.components.AwarenessNoticeCard
import com.ediblefin.app.ui.components.DisclaimerCard
import com.ediblefin.app.ui.components.InfoCard
import com.ediblefin.app.ui.components.MetaChip
import com.ediblefin.app.ui.components.ScreenTitle
import com.ediblefin.app.ui.components.SecondaryPillButton
import com.ediblefin.app.ui.theme.AppIcons
import com.ediblefin.app.ui.theme.EdibleFinTheme
import com.ediblefin.app.ui.theme.OverlineStyle
import com.ediblefin.app.ui.theme.ScreenPadding
import com.ediblefin.app.ui.theme.ScrollableBottomPadding
import com.ediblefin.app.ui.theme.SectionGap

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onNavigateToGuide: () -> Unit = {}
) {
    AboutScreenContent(
        onBack = onBack,
        onNavigateToGuide = onNavigateToGuide
    )
}

@Composable
fun AboutScreenContent(
    onBack: () -> Unit,
    onNavigateToGuide: () -> Unit = {}
) {
    val colors = EdibleFinTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        // Pinned fixed header: centered title with back button
        ScreenTitle(
            text = appStringResource(R.string.screen_title_about),
            onBack = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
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
            // Header Hero Card: Logo, App Title, Academic Tagline & Metadata Badges
            InfoCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AppLogo(
                        size = 44.dp,
                        contentDescription = appStringResource(R.string.app_name)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = appStringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = appStringResource(R.string.about_headline_tag),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSoft
                        )
                    }
                }

                Text(
                    text = appStringResource(R.string.about_academic_title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSoft,
                    fontWeight = FontWeight.Medium
                )
            }

            // Scope & Technology Facts Card (plain rows without pill UI)
            InfoCard {
                val facts = listOf(
                    appStringResource(R.string.about_badge_species_scope),
                    appStringResource(R.string.about_badge_database),
                    appStringResource(R.string.about_badge_ai_model)
                )
                facts.forEachIndexed { index, fact ->
                    val parts = fact.split("|").map { it.trim() }
                    val primary = parts.firstOrNull().orEmpty()
                    val secondary = parts.getOrNull(1).orEmpty()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = primary,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.ink,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (secondary.isNotEmpty()) {
                            Text(
                                text = secondary,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSoft
                            )
                        }
                    }
                    if (index < facts.lastIndex) {
                        HorizontalDivider(
                            color = colors.hairline,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }

            // Mission & Purpose Card
            InfoCard {
                Text(
                    text = appStringResource(R.string.about_mission_overline).uppercase(),
                    style = OverlineStyle,
                    color = colors.inkSoft
                )
                Text(
                    text = appStringResource(R.string.about_mission_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Text(
                    text = appStringResource(R.string.about_mission_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSoft
                )
            }

            // Cloud AI Architecture Card
            InfoCard {
                Text(
                    text = appStringResource(R.string.about_architecture_overline).uppercase(),
                    style = OverlineStyle,
                    color = colors.inkSoft
                )
                Text(
                    text = appStringResource(R.string.about_architecture_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Text(
                    text = appStringResource(R.string.about_architecture_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSoft
                )
            }

            // Marine Conservation Card
            InfoCard {
                Text(
                    text = appStringResource(R.string.about_conservation_overline).uppercase(),
                    style = OverlineStyle,
                    color = colors.inkSoft
                )
                Text(
                    text = appStringResource(R.string.about_conservation_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Text(
                    text = appStringResource(R.string.about_conservation_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSoft
                )
            }

            // Destination Scope Card
            InfoCard {
                Text(
                    text = appStringResource(R.string.about_destination_overline).uppercase(),
                    style = OverlineStyle,
                    color = colors.inkSoft
                )
                Text(
                    text = appStringResource(R.string.about_location_desc),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Text(
                    text = appStringResource(R.string.about_destination_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSoft
                )
            }

            // Educational & Awareness Disclaimer
            AwarenessNoticeCard()

            // Browse Guide Secondary Button
            SecondaryPillButton(
                text = appStringResource(R.string.home_cta_guide),
                onClick = onNavigateToGuide,
                leadingIcon = AppIcons.Guide,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "About Screen - Light", showBackground = true)
@Composable
fun AboutScreenPreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        AboutScreenContent(onBack = {})
    }
}

@Preview(name = "About Screen - Dark", showBackground = true)
@Composable
fun AboutScreenPreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        AboutScreenContent(onBack = {})
    }
}
