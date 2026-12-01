package com.ediblefin.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.ediblefin.app.ui.theme.EdibleFinTheme
import com.ediblefin.app.ui.theme.PillShape
import com.ediblefin.app.ui.theme.Shapes

/**
 * Animated theme-aware shimmer modifier.
 * Creates an animated horizontal gradient between surfaceMuted and hairline with a 1.2s loop.
 */
@Composable
fun Modifier.shimmer(shape: Shape = Shapes.medium): Modifier {
    val colors = EdibleFinTheme.colors
    val transition = rememberInfiniteTransition(label = "shimmer_loop")
    val translateAnim by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    return this
        .clip(shape)
        .drawWithContent {
            val width = size.width
            val startX = width * translateAnim
            val brush = Brush.linearGradient(
                colors = listOf(
                    colors.surfaceMuted,
                    colors.hairline,
                    colors.surfaceMuted
                ),
                start = Offset(startX, 0f),
                end = Offset(startX + width * 0.8f, size.height * 0.2f)
            )
            drawRect(brush = brush)
        }
}

@Composable
fun SkeletonBox(
    modifier: Modifier,
    shape: Shape = Shapes.medium
) {
    Box(modifier = modifier.shimmer(shape))
}

/**
 * FishCardSkeleton used exclusively for the Home cold start fish-row skeleton.
 */
@Composable
fun FishCardSkeleton(modifier: Modifier = Modifier) {
    val colors = EdibleFinTheme.colors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = Shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            )
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SkeletonBox(
                    modifier = Modifier
                        .width(72.dp)
                        .height(22.dp),
                    shape = PillShape
                )
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(18.dp)
                )
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(14.dp)
                )
            }
        }
    }
}

