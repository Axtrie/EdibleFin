package com.ediblefin.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small      = RoundedCornerShape(12.dp),
    medium     = RoundedCornerShape(20.dp),
    large      = RoundedCornerShape(24.dp),   // cards
    extraLarge = RoundedCornerShape(32.dp),   // hero card, floating nav
)
val PillShape = RoundedCornerShape(percent = 50)
val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
