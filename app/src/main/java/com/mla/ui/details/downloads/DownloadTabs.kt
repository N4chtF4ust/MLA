package com.mla.ui.details.downloads

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.ui.theme.AppTypography
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.Motion

/**
 * Segmented source filters with comfortable touch targets.
 */
@Composable
fun DownloadTabs(
    tabs: List<DownloadTab>,
    selectedTab: DownloadTab,
    onTabSelected: (DownloadTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = isReduceMotion()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = DownloadTokens.tabGapAbove, bottom = DownloadTokens.tabGapBelow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = tab == selectedTab
                val backgroundColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White.copy(alpha = 0.12f) else Color.Transparent,
                    animationSpec = tween(
                        durationMillis = if (reduceMotion) 0 else DownloadTokens.TAB_TEXT_COLOR_DURATION_MS,
                        easing = Motion.EaseOutQuint
                    ),
                    label = "tabBackground_${tab.name}"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) DownloadTokens.textPrimary else DownloadTokens.textMuted,
                    animationSpec = tween(
                        durationMillis = if (reduceMotion) 0 else DownloadTokens.TAB_TEXT_COLOR_DURATION_MS,
                        easing = Motion.EaseOutQuint
                    ),
                    label = "tabTextColor_${tab.name}"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = Dimens.minTouchTarget)
                        .clip(RoundedCornerShape(999.dp))
                        .background(backgroundColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabSelected(tab) }
                        )
                        .semantics {
                            this.role = Role.Tab
                            this.selected = isSelected
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = Dimens.spacing8),
                        style = AppTypography.bodySmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor
                        )
                    )
                }
            }
        }
    }
}
