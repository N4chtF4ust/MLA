package com.mla.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.ui.theme.AppTypography
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.LocalWindowDimensions
import com.mla.ui.theme.rememberCenteredContentPadding
import com.mla.ui.theme.tabularNumbers

/** Identical safe gutters for the three top-level management screens. */
@Composable
fun rememberMlaTabPadding(bottom: Dp = 0.dp): PaddingValues {
    val margin = LocalWindowDimensions.current.horizontalMargin
    return rememberCenteredContentPadding(
        maxContentWidth = Dimens.maxContentWidth,
        baseStart = margin,
        baseEnd = margin,
        bottom = bottom
    )
}

@Composable
fun MlaTabHeader(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .heightIn(min = Dimens.minTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        content = content
    )
}

@Composable
fun MlaTabTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        modifier = modifier.semantics { heading() },
        style = AppTypography.displaySmall.copy(
            fontSize = 24.sp,
            lineHeight = 30.sp
        ).tabularNumbers(),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
