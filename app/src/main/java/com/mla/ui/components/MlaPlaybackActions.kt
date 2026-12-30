package com.mla.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.R
import com.mla.ui.theme.Accent
import com.mla.ui.theme.Background
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.TextPrimary
import com.mla.ui.theme.TextSecondary

/** Compact MLA title actions with full-size touch targets. */
@Composable
fun MlaPlaybackActions(
    playLabel: String,
    watchlistLabel: String,
    inWatchlist: Boolean,
    onPlay: () -> Unit,
    onWatchlist: () -> Unit,
    modifier: Modifier = Modifier,
    playModifier: Modifier = Modifier,
    hasStreamEngine: Boolean = true,
    onDetails: (() -> Unit)? = null,
    detailsLabel: String = stringResource(R.string.hero_details)
) {
    val shape = RoundedCornerShape(8.dp)
    val playFill = if (hasStreamEngine) Accent else EuthopiarColors.SurfaceHigh
    val playText = if (hasStreamEngine) Background else TextPrimary
    val watchlistTint = if (inWatchlist) Accent else TextSecondary
    val labelStyle = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, lineHeight = 16.sp)

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val availableWidth = maxWidth - if (onDetails != null) 52.dp else 0.dp
        val showWatchlistLabel = availableWidth >= 224.dp
        val showPlayLabel = availableWidth >= 132.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f, fill = false)
                    .then(playModifier)
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(shape)
                    .clickable(role = Role.Button, onClick = onPlay)
                    .tvFocusable(shape = shape),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.heightIn(min = 36.dp)
                        .background(playFill, shape)
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = if (showPlayLabel) null else playLabel,
                        tint = playText,
                        modifier = Modifier.size(18.dp)
                    )
                    if (showPlayLabel) {
                        Text(
                            playLabel,
                            style = labelStyle,
                            fontWeight = FontWeight.Bold,
                            color = playText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            val watchlistModifier = if (showWatchlistLabel) {
                Modifier.widthIn(min = 48.dp, max = availableWidth * 0.55f)
            } else Modifier.width(48.dp)
            Row(
                modifier = watchlistModifier.heightIn(min = 48.dp)
                    .clip(shape)
                    .clickable(role = Role.Button, onClick = onWatchlist)
                    .tvFocusable(shape = shape)
                    .semantics { selected = inWatchlist }
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (showWatchlistLabel) Arrangement.spacedBy(5.dp) else Arrangement.Center
            ) {
                Icon(
                    if (inWatchlist) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkAdd,
                    contentDescription = if (showWatchlistLabel) null else watchlistLabel,
                    tint = watchlistTint,
                    modifier = Modifier.size(18.dp)
                )
                if (showWatchlistLabel) {
                    Text(
                        watchlistLabel,
                        style = labelStyle,
                        color = watchlistTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }

            onDetails?.let { action ->
                IconButton(onClick = action) {
                    Icon(Icons.Outlined.Info, contentDescription = detailsLabel, tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
