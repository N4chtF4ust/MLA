package com.mla.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.R
import com.mla.core.model.MediaItem
import com.mla.data.local.PlaybackHistoryEntity
import com.mla.ui.components.CardOptionsButton
import com.mla.ui.components.AppAsyncImage
import com.mla.ui.components.MlaPlaybackActions
import com.mla.ui.details.PlaybackTargetHelper
import com.mla.ui.details.localizedLabel
import com.mla.ui.theme.Accent
import com.mla.ui.theme.Background
import com.mla.ui.theme.LocalAmoledMode
import com.mla.ui.theme.LocalReduceMotion
import com.mla.ui.theme.SurfaceMid
import com.mla.ui.theme.TextPrimary
import com.mla.ui.theme.TextSecondary
import com.mla.ui.theme.adaptiveHorizontalSafePadding
import com.mla.ui.theme.mlaGlassPanel
import com.mla.ui.theme.rememberAdaptiveHorizontalPadding
import com.mla.ui.theme.rememberWindowDimensions
import kotlinx.coroutines.launch

@Composable
internal fun MlaBrowseHeader(onSearch: (() -> Unit)?, modifier: Modifier = Modifier) {
    val compact = rememberWindowDimensions().isCompactHeight
    val background = if (LocalAmoledMode.current) Color.Black else Background
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(background)
            .statusBarsPadding()
            .adaptiveHorizontalSafePadding(baseStart = 16.dp, baseEnd = 12.dp)
            .heightIn(min = if (compact) 48.dp else 52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.app_name),
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.5).sp,
            color = Accent,
            modifier = Modifier.weight(1f)
        )
        if (onSearch != null) {
            IconButton(onClick = onSearch) {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.nav_search),
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
internal fun MlaCategoryTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        contentPadding = rememberAdaptiveHorizontalPadding(baseStart = 16.dp, baseEnd = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        itemsIndexed(options) { index, label ->
            val selected = selectedIndex == index
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelected(index) })
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) Accent else TextSecondary,
                    maxLines = 1
                )
                if (selected) {
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .width(24.dp)
                            .height(2.dp)
                            .background(Accent)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MlaFeaturedShelf(
    items: List<MediaItem>,
    bookmarkedIds: Set<String>,
    playbackMap: Map<String, PlaybackHistoryEntity>,
    onPlayClick: (MediaItem, PlaybackHistoryEntity?) -> Unit,
    onDetailsClick: (MediaItem) -> Unit,
    onBookmarkClick: (MediaItem) -> Unit,
    playFocusRequester: FocusRequester
) {
    if (items.isEmpty()) return

    val pager = rememberPagerState(pageCount = { items.size })
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalReduceMotion.current
    val currentIndex = pager.currentPage.coerceIn(items.indices)
    val compact = rememberWindowDimensions().isCompactHeight

    LaunchedEffect(items.size) {
        if (pager.currentPage >= items.size) pager.scrollToPage(items.lastIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (compact) 2.dp else 8.dp, bottom = if (compact) 10.dp else 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .adaptiveHorizontalSafePadding(baseStart = 20.dp, baseEnd = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.mla_featured),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            if (items.size > 1) {
                IconButton(
                    enabled = currentIndex > 0,
                    onClick = {
                        scope.launch {
                            val next = (pager.currentPage - 1).coerceAtLeast(0)
                            if (reduceMotion) pager.scrollToPage(next) else pager.animateScrollToPage(next)
                        }
                    }
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.mla_previous_title)
                    )
                }
                Text(
                    text = "${currentIndex + 1} / ${items.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                IconButton(
                    enabled = currentIndex < items.lastIndex,
                    onClick = {
                        scope.launch {
                            val next = (pager.currentPage + 1).coerceAtMost(items.lastIndex)
                            if (reduceMotion) pager.scrollToPage(next) else pager.animateScrollToPage(next)
                        }
                    }
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = stringResource(R.string.mla_next_title)
                    )
                }
            }
        }

        HorizontalPager(
            state = pager,
            contentPadding = rememberAdaptiveHorizontalPadding(baseStart = 20.dp, baseEnd = 20.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val item = items.getOrNull(page) ?: return@HorizontalPager
            val playback = playbackMap[item.id]
            val isBookmarked = item.id in bookmarkedIds

            val shape = RoundedCornerShape(16.dp)
            Surface(
                color = Color.Transparent,
                shape = shape,
                modifier = Modifier.fillMaxWidth().mlaGlassPanel(shape)
            ) {
                BoxWithConstraints {
                    if (maxWidth >= 620.dp || (compact && maxWidth >= 410.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FeaturedArtwork(item, onDetailsClick, Modifier.weight(if (compact) 0.95f else 1.3f), compact = compact)
                            FeaturedInformation(
                                item, playback, isBookmarked, onPlayClick, onDetailsClick, onBookmarkClick,
                                if (page == currentIndex) Modifier.focusRequester(playFocusRequester) else Modifier,
                                modifier = Modifier.weight(1f),
                                compact = compact
                            )
                        }
                    } else {
                        Column {
                            FeaturedArtwork(item, onDetailsClick, Modifier.fillMaxWidth(), compact = compact)
                            FeaturedInformation(
                                item, playback, isBookmarked, onPlayClick, onDetailsClick, onBookmarkClick,
                                if (page == currentIndex) Modifier.focusRequester(playFocusRequester) else Modifier,
                                compact = compact
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedArtwork(
    item: MediaItem,
    onDetailsClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val hasBackdrop = !item.backdropUrl.isNullOrBlank()
    val artworkSize = if (compact) Modifier.height(148.dp) else Modifier.aspectRatio(16f / 9f)
    Box(modifier = modifier.then(artworkSize).background(SurfaceMid)) {
        AppAsyncImage(
            model = item.backdropUrl?.takeIf { it.isNotBlank() } ?: item.posterUrl,
            contentDescription = item.title,
            titleForFallback = item.title,
            contentScale = if (hasBackdrop) ContentScale.Crop else ContentScale.Fit,
            modifier = Modifier
                .matchParentSize()
                .clickable(role = Role.Button) { onDetailsClick(item) }
        )
    }
}

@Composable
private fun FeaturedInformation(
    item: MediaItem,
    playback: PlaybackHistoryEntity?,
    isBookmarked: Boolean,
    onPlayClick: (MediaItem, PlaybackHistoryEntity?) -> Unit,
    onDetailsClick: (MediaItem) -> Unit,
    onBookmarkClick: (MediaItem) -> Unit,
    playModifier: Modifier,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val playLabel = PlaybackTargetHelper.resolveActionState(playback, item.type).localizedLabel()
    val metadata = listOfNotNull(
        item.year?.toString(),
        item.contentRating?.takeIf { it.isNotBlank() },
        item.genres.firstOrNull()?.takeIf { it.isNotBlank() }
    ).joinToString(" · ")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(if (compact) 8.dp else 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = item.title,
            style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (metadata.isNotEmpty()) {
            Text(
                text = metadata,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        MlaPlaybackActions(
            playLabel = playLabel,
            watchlistLabel = stringResource(if (isBookmarked) R.string.details_in_watchlist else R.string.hero_add_to_watchlist),
            inWatchlist = isBookmarked,
            onPlay = { onPlayClick(item, playback) },
            onWatchlist = { onBookmarkClick(item) },
            playModifier = playModifier,
            onDetails = { onDetailsClick(item) },
            detailsLabel = stringResource(R.string.hero_details_for, item.title)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MlaTrendingShelf(
    title: String,
    items: List<MediaItem>,
    onItemClick: (MediaItem) -> Unit,
    onItemMoreClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val window = rememberWindowDimensions()
    val groupWidth = minOf(288.dp, (window.widthDp - 40.dp).coerceAtLeast(240.dp))
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .adaptiveHorizontalSafePadding(baseStart = 20.dp, baseEnd = 20.dp)
                .semantics { heading() }
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = rememberAdaptiveHorizontalPadding(baseStart = 20.dp, baseEnd = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(items.chunked(2)) { groupIndex, group ->
                Surface(color = Color.Transparent, shape = RoundedCornerShape(12.dp), modifier = Modifier.mlaGlassPanel(RoundedCornerShape(12.dp))) {
                    Column(modifier = Modifier.width(groupWidth)) {
                        group.forEachIndexed { index, item ->
                            if (index > 0) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(role = Role.Button) { onItemClick(item) }
                                    .padding(start = 10.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = (groupIndex * 2 + index + 1).toString().padStart(2, '0'),
                                    color = Accent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp
                                )
                                AppAsyncImage(
                                    model = item.posterUrl ?: item.backdropUrl,
                                    contentDescription = null,
                                    titleForFallback = item.title,
                                    modifier = Modifier
                                        .width(42.dp)
                                        .aspectRatio(2f / 3f)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    item.year?.let { year ->
                                        Text(
                                            text = year.toString(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                CardOptionsButton(onClick = { onItemMoreClick(item) })
                            }
                        }
                    }
                }
            }
        }
    }
}
