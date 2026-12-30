package com.mla.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

fun Modifier.mlaGlassBackdrop(isAmoled: Boolean): Modifier =
    background(if (isAmoled) EuthopiarColors.AmoledBackground else Background)

fun Modifier.mlaGlassPanel(shape: Shape = RoundedCornerShape(16.dp)): Modifier =
    clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(Color(0xD9354941), Color(0xD9192823))
            ),
            shape
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.08f))
            ),
            shape = shape
        )
