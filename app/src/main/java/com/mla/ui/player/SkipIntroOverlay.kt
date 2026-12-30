package com.mla.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.ui.icons.LucideIcons
import com.mla.ui.theme.Accent
import com.mla.ui.theme.LocalReduceMotion
import kotlin.math.roundToInt

/**
 * Floating Skip Intro / Skip Outro capsule with a 6-second perimeter countdown line.
 * Compact 36dp visual pill centered inside a 48dp accessible hit box, outline icons,
 * tabular countdown numerals, and Reduce Motion support.
 */
@Composable
fun SkipIntroOverlay(
    visible: Boolean,
    isOutro: Boolean = false,
    skipLabel: String = if (isOutro) "Skip Outro" else "Skip Intro",
    onSkip: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animProgress = remember { Animatable(1f) }
    val reduceMotion = LocalReduceMotion.current

    LaunchedEffect(visible) {
        if (visible) {
            animProgress.snapTo(1f)
            animProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 6000, easing = LinearEasing)
            )
            onDismiss()
        }
    }

    val remainingSeconds = (animProgress.value * 6f).roundToInt().coerceIn(0, 6)

    AnimatedVisibility(
        visible = visible,
        enter = if (reduceMotion) {
            fadeIn(tween(PlayerTokens.ReduceMotionFadeInMs))
        } else {
            fadeIn(tween(PlayerTokens.ControlsShowDuration, easing = PlayerTokens.EaseOut)) +
                slideInHorizontally(tween(PlayerTokens.ControlsShowDuration, easing = PlayerTokens.EaseOut)) { -it / 2 }
        },
        exit = if (reduceMotion) {
            fadeOut(tween(PlayerTokens.ReduceMotionFadeOutMs))
        } else {
            fadeOut(tween(PlayerTokens.ControlsHideDuration, easing = PlayerTokens.EaseIn)) +
                slideOutHorizontally(tween(PlayerTokens.ControlsHideDuration, easing = PlayerTokens.EaseIn)) { -it / 2 }
        },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .floatingPlayerAlert()
                .drawWithContent {
                    drawContent()
                    val stroke = 2.dp.toPx()
                    drawLine(
                        color = Accent,
                        start = Offset(0f, size.height - stroke / 2f),
                        end = Offset(size.width * animProgress.value, size.height - stroke / 2f),
                        strokeWidth = stroke
                    )
                }
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onSkip) {
                Icon(
                    imageVector = LucideIcons.FastForward,
                    contentDescription = null,
                    tint = Accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = skipLabel,
                    color = Accent,
                    style = PlayerTokens.RowTitle.copy(fontSize = 13.sp)
                )
            }
            Text(
                text = "${remainingSeconds.coerceAtLeast(1)}s",
                color = Color.White,
                style = PlayerTokens.PillText.copy(fontSize = 11.sp)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Dismiss",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
