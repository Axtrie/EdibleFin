package com.ediblefin.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.ediblefin.app.ui.theme.AppIcons
import com.ediblefin.app.ui.theme.EdibleFinTheme
import com.ediblefin.app.ui.theme.SolarIcon
import com.ediblefin.app.ui.theme.SolarIconSize

/**
 * Custom rotating pull-to-refresh indicator using the broken loader icon (AppIcons.Loader).
 * The loader icon (Large size) fades in and scales from 0.6 to 1.0 while pulling,
 * rotating with pull distance (progress * 270 deg). On release past threshold (~72.dp),
 * it spins continuously (800ms per turn, linear) in a 40.dp circular surface badge.
 */
@Composable
fun RefreshIndicator(
    progress: Float,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = EdibleFinTheme.colors
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    // Trigger subtle haptic tick once when threshold (1.0f) is crossed
    var hasTicked by remember { mutableStateOf(false) }
    LaunchedEffect(progress >= 1f) {
        if (progress >= 1f && !hasTicked) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            hasTicked = true
        } else if (progress < 0.2f) {
            hasTicked = false
        }
    }

    // Continuous rotation while refreshing (800ms per turn, linear)
    val infiniteTransition = rememberInfiniteTransition(label = "refresh_spin")
    val spinningRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin_angle"
    )

    // Animated fade and scale out when refreshing finishes
    val animatedAlpha by animateFloatAsState(
        targetValue = if (isRefreshing) 1f else (progress * 1.5f).coerceIn(0f, 1f),
        animationSpec = tween(150),
        label = "indicator_alpha"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (isRefreshing) 1f else (0.6f + 0.4f * progress.coerceIn(0f, 1f)),
        animationSpec = tween(150),
        label = "indicator_scale"
    )

    if (animatedAlpha <= 0f) return

    val thresholdPx = with(density) { 72.dp.toPx() }
    val translationY = if (isRefreshing) {
        thresholdPx * 0.60f
    } else {
        (progress.coerceAtMost(1.3f) * thresholdPx * 0.60f)
    }

    val currentRotation = if (isRefreshing) spinningRotation else (progress * 270f)

    Box(
        modifier = modifier
            .graphicsLayer {
                this.translationY = translationY
                this.alpha = animatedAlpha
                this.scaleX = animatedScale
                this.scaleY = animatedScale
            },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = colors.surface,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, colors.hairline)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                SolarIcon(
                    id = AppIcons.Loader,
                    size = SolarIconSize.Large,
                    tint = colors.ink,
                    contentDescription = null,
                    modifier = Modifier.graphicsLayer { rotationZ = currentRotation }
                )
            }
        }
    }
}

/**
 * Reusable rotating loader icon for loading states (e.g. analyzing).
 */
@Composable
fun RotatingLoader(
    modifier: Modifier = Modifier,
    size: SolarIconSize = SolarIconSize.Medium,
    tint: Color = EdibleFinTheme.colors.ink
) {
    val infiniteTransition = rememberInfiniteTransition(label = "rotating_loader")
    val spinningRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin_angle"
    )

    SolarIcon(
        id = AppIcons.Loader,
        size = size,
        tint = tint,
        contentDescription = null,
        modifier = modifier.graphicsLayer { rotationZ = spinningRotation }
    )
}

/**
 * Centered analyzing / loading state using the rotating loader icon and text.
 */
@Composable
fun CenteredLoadingState(
    text: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .size(160.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        RotatingLoader(
            size = SolarIconSize.Large,
            tint = EdibleFinTheme.colors.ink
        )
        Box(modifier = Modifier.size(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = EdibleFinTheme.colors.inkSoft
        )
    }
}

