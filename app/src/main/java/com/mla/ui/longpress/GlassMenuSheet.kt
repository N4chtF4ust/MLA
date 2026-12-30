package com.mla.ui.longpress

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.R
import com.mla.core.model.MediaType
import com.mla.ui.components.AppAsyncImage
import com.mla.ui.components.IsolateSeparateWindowOverlayLocals
import com.mla.ui.components.MlaPlaybackActions
import com.mla.ui.components.ProgressBarThin
import com.mla.ui.library.sanitizeTitle
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.LocalAmoledMode
import com.mla.ui.theme.SurfaceLow
import com.mla.ui.theme.SurfaceMid
import com.mla.ui.theme.TextPrimary
import com.mla.ui.theme.TextSecondary

/** Compact MLA card menu with title context above the primary playback actions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassMenuSheet(
    item: SheetItem,
    actions: SheetActions,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    var inWatchlist by remember(item.id, item.inWatchlist) { mutableStateOf(item.inWatchlist) }
    val isResume = item.progressPercent > 0
    val title = remember(item.title) { sanitizeTitle(item.title) }
    val typeLabel = stringResource(when (item.type) {
        MediaType.MOVIE -> R.string.library_type_movie
        MediaType.TV_SERIES -> R.string.library_type_tv_series
        MediaType.ANIME -> R.string.home_tab_anime
        MediaType.LIVE_TV -> R.string.search_type_live_tv
    })
    val metadata = listOfNotNull(item.year?.takeIf { it > 0 }?.toString(), typeLabel, item.rating?.takeIf { it.isNotBlank() }).joinToString(" Â· ")
    val playlistLabel = stringResource(R.string.details_playlist)
    val detailsLabel = stringResource(R.string.hero_details)
    val shareLabel = stringResource(R.string.details_share)
    val notInterestedLabel = stringResource(R.string.card_not_interested)
    val menuActions = buildList {
        actions.onAddToPlaylist?.let { add(MenuAction(playlistLabel, Icons.AutoMirrored.Outlined.PlaylistAdd, it)) }
        add(MenuAction(detailsLabel, Icons.Outlined.Info, actions.onOpenDetails))
        add(MenuAction(shareLabel, Icons.Outlined.Share, actions.onShare))
        add(MenuAction(notInterestedLabel, Icons.Outlined.Block, actions.onNotInterested))
    }

    fun openAction(action: () -> Unit) {
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
        onDismiss()
        action()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        sheetMaxWidth = 420.dp,
        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
        containerColor = if (LocalAmoledMode.current) Color.Black else SurfaceLow,
        contentColor = TextPrimary,
        tonalElevation = 0.dp,
        scrimColor = Color.Black.copy(alpha = 0.68f),
        dragHandle = {
            Box(
                modifier = Modifier.padding(top = 6.dp, bottom = 4.dp).size(width = 28.dp, height = 3.dp)
                    .background(EuthopiarColors.HairlineBorderBright, RoundedCornerShape(2.dp))
            )
        }
    ) {
        IsolateSeparateWindowOverlayLocals {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppAsyncImage(
                        model = item.posterUrl ?: item.backdropUrl,
                        titleForFallback = title,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.width(46.dp).aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(5.dp)).background(SurfaceMid)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(metadata, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (isResume) {
                            ProgressBarThin(progress = item.progressPercent / 100f)
                            Text(
                                text = item.runtimeMinutes?.takeIf { it > 0 }?.let { stringResource(R.string.hero_minutes_left, it) }
                                    ?: "${item.progressPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.card_close_options), tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                MlaPlaybackActions(
                    playLabel = stringResource(if (isResume) R.string.details_resume else R.string.details_play),
                    watchlistLabel = stringResource(if (inWatchlist) R.string.details_in_watchlist else R.string.hero_add_to_watchlist),
                    inWatchlist = inWatchlist,
                    onPlay = { openAction(if (isResume) actions.onResume else actions.onPlay) },
                    onWatchlist = {
                        runCatching { haptic.performHapticFeedback(HapticFeedbackType.Confirm) }
                        inWatchlist = !inWatchlist
                        actions.onToggleWatchlist()
                    }
                )

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = minOf(menuActions.size, (maxWidth.value / 58f).toInt().coerceAtLeast(2))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        menuActions.chunked(columns).forEach { group ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                group.forEach { action ->
                                    QuickMenuButton(action = action, onClick = { openAction(action.onClick) }, modifier = Modifier.weight(1f))
                                }
                                repeat(columns - group.size) { Spacer(modifier = Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class MenuAction(val label: String, val icon: ImageVector, val onClick: () -> Unit)

@Composable
private fun QuickMenuButton(action: MenuAction, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.heightIn(min = 48.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(action.icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
        Text(
            action.label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 13.sp),
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
