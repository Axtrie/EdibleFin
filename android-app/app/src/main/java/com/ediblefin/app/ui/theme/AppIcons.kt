package com.ediblefin.app.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ediblefin.app.R

object AppIcons {
    // Navigation
    val Home = R.drawable.ic_solar_home
    val Magnifier = R.drawable.ic_solar_magnifier
    val Guide = R.drawable.ic_solar_guide
    val Settings = R.drawable.ic_solar_settings_outline

    // Actions
    val Camera = R.drawable.ic_solar_camera
    val FileImage = R.drawable.ic_solar_file_image
    val ArrowRight = R.drawable.ic_solar_alt_arrow_right_outline
    val Close = R.drawable.ic_solar_close_circle_bold
    val Loader = R.drawable.ic_solar_loader_broken

    // Status / Info / Notifications
    val CheckCircle = R.drawable.ic_solar_check_circle_bold
    val VerifiedCheck = R.drawable.ic_solar_verified_check_bold
    val Warning = R.drawable.ic_solar_danger_triangle_bold
    val Info = R.drawable.ic_solar_info_circle_bold
    val Lightbulb = R.drawable.ic_solar_lightbulb
}

enum class SolarIconSize(val value: Dp) { Small(16.dp), Medium(20.dp), Large(24.dp) }

@Composable
fun SolarIcon(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    size: SolarIconSize = SolarIconSize.Medium,
    tint: Color = LocalContentColor.current,
) {
    Icon(
        painter = painterResource(id),
        contentDescription = contentDescription,
        modifier = modifier.size(size.value),
        tint = tint
    )
}
