package com.mla.ui.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mla.R
import com.mla.data.local.PlaybackHistoryEntity
import com.mla.download.DownloadItem
import com.mla.ui.components.AppAsyncImage
import com.mla.ui.icons.LucideIcons
import com.mla.ui.library.LibraryColors
import com.mla.ui.library.LibraryTypography
import com.mla.ui.library.sanitizeTitle
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.EuthopiarMotionTokens
import com.mla.ui.theme.ShapeCard
import com.mla.ui.theme.ShapeS
import com.mla.ui.theme.playButtonSpringPress
import com.mla.ui.theme.pressable

@Composable
fun ContinueWatchingCard(
    historyItem: PlaybackHistoryEntity,
    downloadItem: DownloadItem?,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    onCardClick: () -> Unit = onPlay
) {
    val isAnime = historyItem.mediaType?.contains("anime", ignoreCase = true) == true
    val isTv = historyItem.seasonNumber != null || historyItem.episodeNumber != null ||
        historyItem.mediaType?.contains("tv", ignoreCase = true) == true ||
        historyItem.mediaType?.contains("series", ignoreCase = true) == true ||
        isAnime
    val isSeries = isTv && (historyItem.seasonNumber != null || historyItem.episodeNumber != null || !historyItem.mediaType.equals("movie", ignoreCase = true))

    val effectiveDurationMs = if (historyItem.durationMs > 0L) {
        historyItem.durationMs
    } else {
        if (isSeries) 50L * 60000L else 110L * 60000L
    }

    val progress = if (effectiveDurationMs > 0L) {
        (historyItem.currentPositionMs.toFloat() / effectiveDurationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val remainingMs = (effectiveDurationMs - historyItem.currentPositionMs).coerceAtLeast(0L)
    val remainingMinutes = (remainingMs / (1000 * 60)).coerceAtLeast(1)
    val remainingText = if (remainingMinutes >= 60) {
        val h = remainingMinutes / 60
        val m = remainingMinutes % 60
        "${h}h ${m}m left"
    } else {
        "${remainingMinutes}m left"
    }

    val epInfo = when {
        historyItem.seasonNumber != null && historyItem.episodeNumber != null -> "S${historyItem.seasonNumber}:E${historyItem.episodeNumber}"
        historyItem.seasonNumber != null -> "Season ${historyItem.seasonNumber}"
        historyItem.episodeNumber != null -> "Ep ${historyItem.episodeNumber}"
        else -> if (isSeries) "Series" else "Movie"
    }

    val displaySubtitle = buildString {
        append(epInfo)
        historyItem.episodeTitle?.takeIf { it.isNotBlank() }?.let {
            append(" · ${sanitizeTitle(it)}")
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ShapeCard)
            .libraryGlassSurface(shape = ShapeCard)
            .pressable(
                scaleDown = EuthopiarMotionTokens.PressScaleCard,
                role = Role.Button,
                onClickLabel = "View ${historyItem.title} details",
                onClick = onCardClick
            )
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 96.dp)
                .clip(ShapeS)
                .background(LibraryColors.Surface)
        ) {
            AppAsyncImage(
                model = historyItem.posterUrl ?: historyItem.backdropUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                titleForFallback = sanitizeTitle(historyItem.title),
                modifier = Modifier.fillMaxSize()
            )
            OfflinePosterBadge(
                downloadItem = downloadItem,
                modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_continue_watching),
                style = LibraryTypography.sectionLabel,
                color = LibraryColors.Crimson
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = sanitizeTitle(historyItem.title),
                style = LibraryTypography.title15,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = displaySubtitle,
                style = LibraryTypography.rowSubline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            LibraryProgressBar(progress = progress, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(4.dp))
            Text(text = remainingText, style = LibraryTypography.metadata11)
        }
        Box(
            modifier = Modifier
                .size(Dimens.minTouchTarget)
                .clip(CircleShape)
                .background(LibraryColors.Crimson)
                .playButtonSpringPress(role = Role.Button, onClickLabel = "Play", onClick = onPlay),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = LucideIcons.Play,
                contentDescription = null,
                tint = EuthopiarColors.TextDark,
                modifier = Modifier.size(Dimens.iconL)
            )
        }
    }
}
