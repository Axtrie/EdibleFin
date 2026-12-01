package com.ediblefin.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ediblefin.app.R
import com.ediblefin.app.data.local.FishAssetMapper
import com.ediblefin.app.data.local.ThemeMode
import com.ediblefin.app.data.model.FishSpecies
import com.ediblefin.app.ui.LocalLanguageState
import com.ediblefin.app.ui.PreviewSampleData
import com.ediblefin.app.ui.appStringResource
import com.ediblefin.app.ui.navigation.BottomNavRoute
import com.ediblefin.app.ui.theme.AppIcons
import com.ediblefin.app.ui.theme.CardPadding
import com.ediblefin.app.ui.theme.EdibleFinTheme
import com.ediblefin.app.ui.theme.MinTouch
import com.ediblefin.app.ui.theme.OverlineStyle
import com.ediblefin.app.ui.theme.PillShape
import com.ediblefin.app.ui.theme.Shapes
import com.ediblefin.app.ui.theme.SolarIcon
import com.ediblefin.app.ui.theme.SolarIconSize

/**
 * 1. ScreenTitle(text): lowercase title with a trailing period (from string resources),
 * headlineMedium, centered, with an optional round back button on the left and optional trailing action.
 */
@Composable
fun ScreenTitle(
    text: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = MinTouch),
        contentAlignment = Alignment.Center
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                RoundIconButton(
                    icon = AppIcons.ArrowRight,
                    onClick = onBack,
                    contentDescription = appStringResource(R.string.back),
                    modifier = Modifier.graphicsLayer { rotationZ = 180f }
                )
            }
        }

        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium,
            color = EdibleFinTheme.colors.ink,
            textAlign = TextAlign.Center
        )

        if (trailing != null) {
            Box(
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                trailing()
            }
        }
    }
}

/**
 * 2. RoundIconButton(icon, onClick, contentDescription): 48.dp touch target,
 * 40.dp white circle, hairline or soft shadow, Large icon.
 */
@Composable
fun RoundIconButton(
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(MinTouch)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = EdibleFinTheme.colors.surface,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, EdibleFinTheme.colors.hairline)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                SolarIcon(
                    id = icon,
                    size = SolarIconSize.Large,
                    tint = EdibleFinTheme.colors.ink,
                    contentDescription = contentDescription
                )
            }
        }
    }
}

/**
 * 3. PrimaryPillButton: pill shape, min height 48.dp.
 * Ink background, onInk labelLarge text. Optional leading Medium icon.
 */
@Composable
fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes leadingIcon: Int? = null
) {
    val colors = EdibleFinTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.ink,
            contentColor = colors.onInk,
            disabledContainerColor = colors.ink.copy(alpha = 0.38f),
            disabledContentColor = colors.onInk.copy(alpha = 0.6f)
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        modifier = modifier.defaultMinSize(minHeight = MinTouch)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                SolarIcon(
                    id = leadingIcon,
                    size = SolarIconSize.Medium,
                    tint = if (enabled) colors.onInk else colors.onInk.copy(alpha = 0.6f),
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/**
 * 3. SecondaryPillButton: pill shape, min height 48.dp.
 * Surface background, thin Hairline border, Ink text. Optional leading Medium icon.
 */
@Composable
fun SecondaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes leadingIcon: Int? = null
) {
    val colors = EdibleFinTheme.colors
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
        shadowElevation = 1.dp,
        modifier = modifier.defaultMinSize(minHeight = MinTouch)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                SolarIcon(
                    id = leadingIcon,
                    size = SolarIconSize.Medium,
                    tint = if (enabled) colors.ink else colors.inkFaint,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) colors.ink else colors.inkFaint
            )
        }
    }
}

/**
 * 3b. AppLogo: Vector-smooth circular app logo.
 * Clips the logo image with CircleShape while applying a subtle 1.04f scale factor
 * so the vector circular path slices exclusively through solid opaque blue interior pixels,
 * eliminating any raster edge fringe or gray outline and ensuring smooth vector antialiasing.
 */
@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 36.dp,
    contentDescription: String? = null,
    @DrawableRes logoResId: Int = R.drawable.logo
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = logoResId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.04f
                    scaleY = 1.04f
                }
        )
    }
}

/**
 * 4. DarkHeroCard: extraLarge shape, vertical gradient (HeroTop to HeroBottom),
 * centered white text, one white pill button with navy text, optional overline label and logo.
 */
@Composable
fun DarkHeroCard(
    headline: String,
    ctaText: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier,
    overline: String? = null,
    @DrawableRes logoResId: Int = R.drawable.logo
) {
    val colors = EdibleFinTheme.colors
    val navyTextColor = Color(0xFF0B2A4A)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = Shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = colors.heroBottom)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(colors.heroTop, colors.heroBottom)))
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AppLogo(
                    size = 56.dp,
                    logoResId = logoResId
                )

                if (overline != null) {
                    Text(
                        text = overline.uppercase(),
                        style = OverlineStyle,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onCtaClick,
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = navyTextColor
                    ),
                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = MinTouch)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SolarIcon(
                            id = AppIcons.Camera,
                            size = SolarIconSize.Medium,
                            tint = navyTextColor
                        )
                        Text(
                            text = ctaText,
                            style = MaterialTheme.typography.labelLarge,
                            color = navyTextColor
                        )
                    }
                }
            }
        }
    }
}

/**
 * 5. InfoCard: large shape, surface color, soft shadow, 20.dp padding, optional dismiss (Close) top-right.
 */
@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = Shapes.large,
        colors = CardDefaults.cardColors(containerColor = EdibleFinTheme.colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.padding(CardPadding)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                content()
            }
            if (onDismiss != null) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(24.dp)
                ) {
                    SolarIcon(
                        id = AppIcons.Close,
                        size = SolarIconSize.Small,
                        tint = EdibleFinTheme.colors.inkFaint,
                        contentDescription = appStringResource(R.string.dismiss)
                    )
                }
            }
        }
    }
}

/**
 * 6. SectionHeader(title, actionText?, onAction?): title in titleMedium;
 * optional "See all" action in InkSoft followed by a Small ArrowRight.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = EdibleFinTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.ink
        )
        if (actionText != null && onAction != null) {
            Row(
                modifier = Modifier
                    .clip(PillShape)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inkSoft
                )
                SolarIcon(
                    id = AppIcons.ArrowRight,
                    size = SolarIconSize.Small,
                    tint = colors.inkSoft
                )
            }
        }
    }
}

/**
 * 7. StatusChip(type): pill with Small icon + text.
 * Edible = EdibleBg/EdibleFg + CheckCircle.
 * Not Edible = HazardBg/HazardFg + Warning.
 * Caution = CautionBg/CautionFg + Info.
 * Always shows text and icon.
 */
enum class StatusChipType {
    Edible,
    Hazardous,
    Caution
}

@Composable
fun StatusChip(
    type: StatusChipType,
    modifier: Modifier = Modifier,
    customLabel: String? = null,
    isCompact: Boolean = false
) {
    val colors = EdibleFinTheme.colors
    val (bgColor, fgColor, iconRes, defaultLabel) = when (type) {
        StatusChipType.Edible -> Quad(
            colors.edibleBg,
            colors.edibleFg,
            AppIcons.CheckCircle,
            appStringResource(R.string.badge_edible)
        )
        StatusChipType.Hazardous -> Quad(
            colors.hazardBg,
            colors.hazardFg,
            AppIcons.Warning,
            appStringResource(R.string.badge_hazardous)
        )
        StatusChipType.Caution -> Quad(
            colors.cautionBg,
            colors.cautionFg,
            AppIcons.Warning,
            appStringResource(R.string.badge_caution_toxic)
        )
    }
    val label = customLabel ?: defaultLabel
    val horizontalPad = if (isCompact) 8.dp else 10.dp
    val verticalPad = if (isCompact) 4.dp else 5.dp

    Surface(
        color = bgColor,
        shape = PillShape,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = horizontalPad, vertical = verticalPad)
        ) {
            SolarIcon(
                id = iconRes,
                size = SolarIconSize.Small,
                tint = fgColor,
                contentDescription = label
            )
            Text(
                text = label,
                color = fgColor,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun StatusChip(
    category: String,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false
) {
    val type = when {
        category.contains("Hazardous", ignoreCase = true) ||
            category.contains("Not Recommended", ignoreCase = true) ||
            category.contains("Not Edible", ignoreCase = true) ->
            StatusChipType.Hazardous
        category.contains("Edible", ignoreCase = true) ->
            StatusChipType.Edible
        else ->
            StatusChipType.Caution
    }
    StatusChip(type = type, modifier = modifier, isCompact = isCompact)
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * 8. MetaChip(icon?, text): neutral pill (SurfaceMuted, hairline) for habitat, local name, etc.
 */
@Composable
fun MetaChip(
    text: String,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null
) {
    val colors = EdibleFinTheme.colors
    Surface(
        color = colors.surfaceMuted,
        shape = PillShape,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            if (icon != null) {
                SolarIcon(
                    id = icon,
                    size = SolarIconSize.Small,
                    tint = colors.inkSoft
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSoft,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * 9. SegmentedPillTabs(options, selected): for Edible / Not Edible:
 * a SurfaceMuted pill track with a surface selected pill constrained to exactly half the track width.
 */
@Composable
fun SegmentedPillTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    indicatorBias: Float? = null
) {
    val colors = EdibleFinTheme.colors
    val targetBias = if (selectedIndex == 0) -1f else 1f
    val animatedBias by animateFloatAsState(
        targetValue = targetBias,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "pill_tab_bias"
    )
    val effectiveBias = indicatorBias ?: animatedBias

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(PillShape)
            .background(colors.surfaceMuted, PillShape)
            .padding(4.dp)
    ) {
        // Sliding indicator pill (exactly 50% of inner track width, always fully inside track)
        Surface(
            color = colors.surface,
            shape = PillShape,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.5f)
                .align(BiasAlignment(horizontalBias = effectiveBias, verticalBias = 0f))
        ) {}

        // Tab titles centered in their respective halves
        val activeIndex = if (indicatorBias != null) {
            if (indicatorBias >= 0f) 1 else 0
        } else {
            selectedIndex
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, title ->
                val isSelected = index == activeIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(PillShape)
                        .selectable(
                            selected = isSelected,
                            onClick = { onSelectIndex(index) },
                            role = Role.Tab
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) colors.ink else colors.inkSoft,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * 10. NumberedRow(index, title, subtitle): card row with a small surfaceMuted badge,
 * bold title, InkSoft subtitle.
 */
@Composable
fun NumberedRow(
    index: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val colors = EdibleFinTheme.colors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = Shapes.medium,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = colors.surfaceMuted,
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = index,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkSoft
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSoft
                )
            }
        }
    }
}

/**
 * Shared transparent fish placeholder rendered directly on the card/container surface
 * without extra tinted boxes, background fills, or artificial alpha.
 * Resolved from EdibleFinTheme.isDark (app theme, not system setting).
 */
@Composable
fun FishPlaceholderImage(
    modifier: Modifier = Modifier,
    fillFraction: Float = 0.5f,
    contentDescription: String? = null
) {
    val isDark = EdibleFinTheme.colors.isDark
    val resId = if (isDark) R.drawable.fish_placeholder_dark else R.drawable.fish_placeholder_light
    Image(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        modifier = modifier.fillMaxSize(fillFraction),
        contentScale = ContentScale.Fit
    )
}

/**
 * 11. FishCard(fish): large card with fish image area on top,
 * name in titleMedium, first Cebuano local name in bodySmall, and StatusChip in a FlowRow.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FishCard(
    species: FishSpecies,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCautionChip: Boolean = false
) {
    val context = LocalContext.current
    val drawableId = FishAssetMapper.resolveDrawableOrNull(context, species.imageAsset)
    val colors = EdibleFinTheme.colors
    val isCebuano = LocalLanguageState.current.isCebuano

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = Shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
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

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatusChip(category = species.category, isCompact = true)
                    if (showCautionChip) {
                        val cautionText = species.localizedCautionLabel(isCebuano)
                        if (!cautionText.isNullOrBlank()) {
                            StatusChip(
                                type = StatusChipType.Caution,
                                customLabel = cautionText,
                                isCompact = true
                            )
                        }
                    }
                }
                Text(
                    text = species.commonName,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // First Cebuano local name (fallback: first English name, then scientific name)
                val subtitle = species.localNames.ceb.firstOrNull()
                    ?: species.localNames.en.firstOrNull()
                    ?: species.scientificName
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 12. FloatingBottomBar: floating pill (extraLarge, soft shadow, 16.dp margin)
 * with 4 items (Home, Identify, Guide, Settings).
 */
@Composable
fun FloatingBottomBar(
    sections: List<BottomNavRoute>,
    currentRoute: String?,
    isHierarchyMatch: (String) -> Boolean,
    onSectionSelected: (BottomNavRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EdibleFinTheme.colors
    Surface(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth(),
        shape = Shapes.extraLarge,
        color = colors.surface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, colors.hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            sections.forEach { section ->
                val selected = isHierarchyMatch(section.screen.route)
                val label = appStringResource(section.labelResId)

                val animatedBg by animateColorAsState(
                    targetValue = if (selected) colors.surfaceMuted else Color.Transparent,
                    animationSpec = tween(durationMillis = 150),
                    label = "bottom_bar_bg"
                )
                val animatedTint by animateColorAsState(
                    targetValue = if (selected) colors.ink else colors.inkFaint,
                    animationSpec = tween(durationMillis = 150),
                    label = "bottom_bar_tint"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = MinTouch)
                        .clip(PillShape)
                        .background(animatedBg)
                        .clickable { onSectionSelected(section) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        SolarIcon(
                            id = section.iconResId,
                            size = SolarIconSize.Large,
                            tint = animatedTint,
                            contentDescription = label
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = animatedTint,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

/**
 * 13. SheetHandle: small drag handle for bottom sheets.
 */
@Composable
fun SheetHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(vertical = 12.dp)
            .size(width = 36.dp, height = 4.dp)
            .clip(PillShape)
            .background(EdibleFinTheme.colors.inkFaint)
    )
}

/**
 * 14. AwarenessNoticeCard: Single shared awareness notice card across Home, Fish detail, About, and Result.
 * Displays AppIcons.Info with "Species-Level Awareness Only" title and explanatory body.
 */
@Composable
fun AwarenessNoticeCard(modifier: Modifier = Modifier) {
    val colors = EdibleFinTheme.colors
    InfoCard(modifier = modifier, onDismiss = null) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SolarIcon(
                id = AppIcons.Info,
                size = SolarIconSize.Medium,
                tint = colors.cautionFg
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = appStringResource(R.string.awareness_notice_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink
                )
                Text(
                    text = appStringResource(R.string.awareness_notice_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft
                )
            }
        }
    }
}

@Composable
fun DisclaimerCard(modifier: Modifier = Modifier) {
    AwarenessNoticeCard(modifier = modifier)
}

/**
 * FishReferenceThumbnail with the placeholder rule.
 */
@Composable
fun FishReferenceThumbnail(
    imageAssetName: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val drawableId = FishAssetMapper.resolveDrawableOrNull(context, imageAssetName)
    val colors = EdibleFinTheme.colors

    Box(
        modifier = modifier
            .clip(Shapes.large)
            .background(colors.surfaceMuted),
        contentAlignment = Alignment.Center
    ) {
        if (drawableId != null) {
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            FishPlaceholderImage(fillFraction = 0.5f)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocalNameChipsRow(
    names: List<String>,
    modifier: Modifier = Modifier
) {
    if (names.isEmpty()) return
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        names.distinct().forEach { name ->
            MetaChip(text = name)
        }
    }
}

// ==========================================
// Stoic-Style Settings Components
// ==========================================

@Composable
fun SettingsGroup(
    overline: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = EdibleFinTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = overline.uppercase(),
            style = OverlineStyle,
            color = colors.inkSoft,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = Shapes.large,
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
fun SettingsRow(
    label: String,
    value: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EdibleFinTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = colors.ink
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.inkSoft
                )
            }
            SolarIcon(
                id = AppIcons.ArrowRight,
                size = SolarIconSize.Small,
                tint = colors.inkSoft,
                contentDescription = null
            )
        }
    }
}

@Composable
fun SelectionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EdibleFinTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = colors.ink
        )
        if (selected) {
            SolarIcon(
                id = AppIcons.CheckCircle,
                size = SolarIconSize.Medium,
                tint = colors.ink,
                contentDescription = label
            )
        } else {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(1.5.dp, colors.inkFaint, CircleShape)
            )
        }
    }
}

@Composable
fun SettingsDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = 16.dp),
        color = EdibleFinTheme.colors.hairline,
        thickness = 1.dp
    )
}

// ==========================================
// Jetpack Compose Previews for Components
// ==========================================

@Preview(name = "Screen Title - Light", showBackground = true)
@Composable
fun ScreenTitlePreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        ScreenTitle(text = "identify.", onBack = {})
    }
}

@Preview(name = "Screen Title - Dark", showBackground = true)
@Composable
fun ScreenTitlePreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        ScreenTitle(text = "identify.", onBack = {})
    }
}

@Preview(name = "Dark Hero Card - Light Mode", showBackground = true)
@Composable
fun DarkHeroCardPreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        Box(modifier = Modifier.padding(16.dp)) {
            DarkHeroCard(
                headline = "Know your fish.\nKnow what's safe.",
                ctaText = "Identify a fish",
                onCtaClick = {},
                overline = "EdibleFin"
            )
        }
    }
}

@Preview(name = "Dark Hero Card - Dark Mode", showBackground = true)
@Composable
fun DarkHeroCardPreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        Box(modifier = Modifier.padding(16.dp)) {
            DarkHeroCard(
                headline = "Know your fish.\nKnow what's safe.",
                ctaText = "Identify a fish",
                onCtaClick = {},
                overline = "EdibleFin"
            )
        }
    }
}

@Preview(name = "Status Chips - Light", showBackground = true)
@Composable
fun StatusChipsPreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusChip(type = StatusChipType.Edible)
            StatusChip(type = StatusChipType.Hazardous)
            StatusChip(type = StatusChipType.Caution)
        }
    }
}

@Preview(name = "Status Chips - Dark", showBackground = true)
@Composable
fun StatusChipsPreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusChip(type = StatusChipType.Edible)
            StatusChip(type = StatusChipType.Hazardous)
            StatusChip(type = StatusChipType.Caution)
        }
    }
}
