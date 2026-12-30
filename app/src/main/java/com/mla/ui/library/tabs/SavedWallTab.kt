package com.mla.ui.library.tabs

import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.R
import com.mla.core.model.MediaType
import com.mla.data.local.PlaybackHistoryEntity
import com.mla.download.DownloadItem
import com.mla.download.DownloadState
import com.mla.ui.components.AppAsyncImage
import com.mla.ui.icons.LucideIcons
import com.mla.ui.library.LibraryColors
import com.mla.ui.library.LibraryFilter
import com.mla.ui.library.LibraryItem
import com.mla.ui.library.LibrarySortOrder
import com.mla.ui.library.LibraryTypography
import com.mla.ui.library.components.ContinueWatchingCard
import com.mla.ui.library.components.LibraryGlassDropdown
import com.mla.ui.library.components.LibraryGlassPill
import com.mla.ui.library.components.LibraryGlassToggle
import com.mla.ui.library.components.LibraryProgressBar
import com.mla.ui.library.components.OfflinePosterBadge
import com.mla.ui.library.components.SelectionIndicator
import com.mla.ui.library.components.libraryGlassSurface
import com.mla.ui.library.sanitizeTitle
import com.mla.ui.theme.AppFontFamily
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.EuthopiarGlassTokens
import com.mla.ui.theme.EuthopiarMotionTokens
import com.mla.ui.theme.ItemRemovalVisualState
import com.mla.ui.theme.LocalNavigationLayout
import com.mla.ui.theme.LocalReduceMotion
import com.mla.ui.theme.LocalUiBlurEnabled
import com.mla.ui.theme.LocalWindowDimensions
import com.mla.ui.theme.QuietRecedeMotionTokens
import com.mla.ui.theme.ShapeS
import com.mla.ui.theme.gpuStaggeredEntrance
import com.mla.ui.theme.isLowEndHardware
import com.mla.ui.theme.pressable
import com.mla.ui.theme.quietRecedeArtworkEffect
import com.mla.ui.theme.rememberAdaptiveHorizontalPadding
import com.mla.ui.theme.rememberQuietRecedeFrame
import com.mla.ui.theme.tabularNumbers
import dev.chrisbanes.haze.HazeState
import java.util.Locale

@Composable
fun SavedWallTab(
    items: List<LibraryItem>,
    downloadsMap: Map<String, DownloadItem>,
    continueWatchingItem: PlaybackHistoryEntity?,
    isOfflineOnly: Boolean,
    onToggleOfflineOnly: () -> Unit,
    sortOrder: LibrarySortOrder,
    onSelectSortOrder: (LibrarySortOrder) -> Unit,
    selectedFilter: LibraryFilter = LibraryFilter.ALL,
    onSelectFilter: (LibraryFilter) -> Unit = {},
    isSelectionMode: Boolean,
    selectedIds: Set<String>,
    onToggleSelect: (String) -> Unit,
    onStartSelect: (String) -> Unit,
    onItemClick: (LibraryItem) -> Unit,
    onPlayHistoryItem: (PlaybackHistoryEntity) -> Unit,
    onHistoryItemClick: ((PlaybackHistoryEntity) -> Unit)? = null,
    onExploreClick: (() -> Unit)?,
    gridState: LazyGridState,
    removalStates: Map<String, ItemRemovalVisualState> = emptyMap(),
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    var showSortMenu by remember { mutableStateOf(false) }
    val revealedKeys = remember { mutableSetOf<Any>() }
    val reduceMotion = LocalReduceMotion.current

    // Filter by offline only if toggled
    val displayedItems = remember(items, isOfflineOnly, downloadsMap) {
        if (!isOfflineOnly) {
            items
        } else {
            items.filter { item ->
                val dl = downloadsMap[item.mediaId] ?: downloadsMap[item.id]
                dl?.state == DownloadState.COMPLETED
            }
        }
    }

    val windowDimensions = LocalWindowDimensions.current
    val navLayout = LocalNavigationLayout.current
    val gridColumns = windowDimensions.posterGridColumns(
        minItemWidth = 300.dp,
        gap = Dimens.spacing12,
        minCols = 1,
        maxCols = 4,
        reservedStartDp = navLayout.sideRailStartClearance
    )

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(gridColumns),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacing8),
        contentPadding = rememberAdaptiveHorizontalPadding(
            baseStart = windowDimensions.horizontalMargin,
            baseEnd = windowDimensions.horizontalMargin,
            top = Dimens.spacing8,
            bottom = navLayout.recommendedBottomContentPadding
        ),
        modifier = modifier.fillMaxSize()
    ) {
        // Category filters
        item(
            key = "category_filters_row",
            span = { GridItemSpan(maxLineSpan) }
        ) {
            val filterCategories = listOf(
                LibraryFilter.ALL to stringResource(R.string.library_filter_all),
                LibraryFilter.WATCHLIST to stringResource(R.string.library_filter_watchlist),
                LibraryFilter.FAVORITES to stringResource(R.string.library_filter_favorites),
                LibraryFilter.COMPLETED to stringResource(R.string.library_filter_completed)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                filterCategories.forEach { (filter, label) ->
                    val isSelected = selectedFilter == filter
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = Dimens.minTouchTarget)
                            .semantics { selected = isSelected }
                            .pressable(
                                scaleDown = EuthopiarMotionTokens.PressScaleCompact,
                                role = Role.Tab,
                                onClick = { onSelectFilter(filter) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .then(
                                    if (isSelected) {
                                        Modifier.background(LibraryColors.Crimson)
                                    } else {
                                        Modifier
                                            .background(EuthopiarColors.SurfaceSubtle)
                                            .border(
                                                EuthopiarGlassTokens.HairlineWidth,
                                                EuthopiarGlassTokens.HairlineBorder,
                                                RoundedCornerShape(8.dp)
                                            )
                                    }
                                )
                                .padding(horizontal = Dimens.spacing16, vertical = Dimens.spacing8),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = TextStyle(
                                    fontFamily = AppFontFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 12.5.sp,
                                    color = if (isSelected) EuthopiarColors.TextDark else EuthopiarColors.TextWhite72
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item(
            key = "filter_row",
            span = { GridItemSpan(maxLineSpan) }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dimens.spacing4),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val sortPairs = LibrarySortOrder.entries.map { it to stringResource(it.labelRes) }
                val selectedSortLabel = sortPairs.firstOrNull { it.first == sortOrder }?.second ?: sortOrder.label
                LibraryGlassDropdown(
                    selectedLabel = selectedSortLabel,
                    options = sortPairs.map { it.second },
                    onSelect = { label ->
                        sortPairs.firstOrNull { it.second == label }?.first?.let(onSelectSortOrder)
                    },
                    isExpanded = showSortMenu,
                    onToggleExpand = { showSortMenu = !showSortMenu },
                    onDismiss = { showSortMenu = false },
                    hazeState = null
                )

                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = Dimens.minTouchTarget)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Switch,
                            onClick = onToggleOfflineOnly
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.library_offline_only),
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.5.sp,
                            color = if (isOfflineOnly) LibraryColors.TextWhite else EuthopiarColors.TextWhite54
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(Dimens.spacing4))
                    LibraryGlassToggle(
                        checked = isOfflineOnly,
                        onCheckedChange = { onToggleOfflineOnly() }
                    )
                }
            }
        }

        // 2. Continue Watching Card
        if (continueWatchingItem != null && (!isOfflineOnly || downloadsMap[continueWatchingItem.mediaId]?.state == DownloadState.COMPLETED)) {
            item(
                key = "continue_watching_card",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                val matchingDl = downloadsMap[continueWatchingItem.mediaId]
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (windowDimensions.isWideViewport) Alignment.Center else Alignment.CenterStart
                ) {
                    Box(modifier = Modifier.widthIn(max = 580.dp)) {
                        ContinueWatchingCard(
                            historyItem = continueWatchingItem,
                            downloadItem = matchingDl,
                            onPlay = { onPlayHistoryItem(continueWatchingItem) },
                            onCardClick = {
                                if (onHistoryItemClick != null) {
                                    onHistoryItemClick(continueWatchingItem)
                                } else {
                                    val matchingItem = items.firstOrNull { it.mediaId == continueWatchingItem.mediaId }
                                    if (matchingItem != null) {
                                        onItemClick(matchingItem)
                                    } else {
                                        onPlayHistoryItem(continueWatchingItem)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        // 3. Offline-only, filter-specific, and default empty states
        if (isOfflineOnly && displayedItems.isEmpty()) {
            item(
                key = "empty_offline_state",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .libraryGlassSurface(shape = RoundedCornerShape(12.dp), hazeState = hazeState)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Download,
                        contentDescription = null,
                        tint = LibraryColors.Crimson,
                        modifier = Modifier.size(28.dp)
                    )

                    Spacer(modifier = Modifier.height(Dimens.spacing8))

                    Text(
                        text = stringResource(R.string.library_empty_offline_title),
                        style = LibraryTypography.title15,
                        color = LibraryColors.TextWhite,
                        textAlign = TextAlign.Start
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacing8))
                    Text(
                        text = stringResource(R.string.library_empty_offline_subtitle),
                        style = LibraryTypography.metadata11,
                        color = EuthopiarColors.TextWhite54,
                        textAlign = TextAlign.Start
                    )
                }
            }
        } else if (!isOfflineOnly && displayedItems.isEmpty()) {
            item(
                key = "empty_saved_state",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                val (emptyTitle, emptySubtitle) = when (selectedFilter) {
                    LibraryFilter.WATCHLIST -> {
                        stringResource(R.string.library_empty_watchlist_title) to
                            stringResource(R.string.library_empty_watchlist_subtitle)
                    }
                    LibraryFilter.FAVORITES -> {
                        stringResource(R.string.library_empty_favorites_title) to
                            stringResource(R.string.library_empty_favorites_subtitle)
                    }
                    LibraryFilter.COMPLETED -> {
                        stringResource(R.string.library_empty_completed_title) to
                            stringResource(R.string.library_empty_completed_subtitle)
                    }
                    else -> {
                        stringResource(R.string.library_empty_saved_title) to
                            stringResource(R.string.library_empty_saved_subtitle)
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .libraryGlassSurface(shape = RoundedCornerShape(12.dp), hazeState = hazeState)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Icon(
                        imageVector = LucideIcons.Bookmark,
                        contentDescription = null,
                        tint = LibraryColors.Crimson,
                        modifier = Modifier.size(28.dp)
                    )

                    Spacer(modifier = Modifier.height(Dimens.spacing8))

                    Text(
                        text = emptyTitle,
                        style = LibraryTypography.title15,
                        color = LibraryColors.TextWhite,
                        textAlign = TextAlign.Start
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacing8))
                    Text(
                        text = emptySubtitle,
                        style = LibraryTypography.metadata11,
                        color = EuthopiarColors.TextWhite54,
                        textAlign = TextAlign.Start
                    )

                    if (onExploreClick != null && selectedFilter == LibraryFilter.ALL) {
                        Spacer(modifier = Modifier.height(Dimens.spacing20))
                        LibraryGlassPill(
                            text = stringResource(R.string.library_explore_titles),
                            onClick = onExploreClick,
                            hazeState = hazeState
                        )
                    }
                }
            }
        }

        // Saved titles
        itemsIndexed(
            items = displayedItems,
            key = { _, item -> item.id }
        ) { index, item ->
            val matchingDownload = downloadsMap[item.mediaId] ?: downloadsMap[item.id]
            val visualState = removalStates[item.id] ?: ItemRemovalVisualState.Idle
            Box(
                modifier = Modifier.animateItem(
                    fadeInSpec = null,
                    fadeOutSpec = null,
                    placementSpec = if (reduceMotion) {
                        QuietRecedeMotionTokens.ReduceMotionPlacementSpec
                    } else {
                        QuietRecedeMotionTokens.GridPlacementSpring
                    }
                )
            ) {
                SavedMediaRow(
                    index = index,
                    item = item,
                    downloadItem = matchingDownload,
                    isSelectionMode = isSelectionMode,
                    isSelected = item.id in selectedIds,
                    visualState = visualState,
                    revealedKeys = revealedKeys,
                    onToggleSelect = { onToggleSelect(item.id) },
                    onStartSelect = { onStartSelect(item.id) },
                    onItemClick = { onItemClick(item) }
                )
            }
        }
    }
}

@Composable
private fun SavedMediaRow(
    index: Int,
    item: LibraryItem,
    downloadItem: DownloadItem?,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    visualState: ItemRemovalVisualState = ItemRemovalVisualState.Idle,
    revealedKeys: MutableSet<Any>,
    onToggleSelect: () -> Unit,
    onStartSelect: () -> Unit,
    onItemClick: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val uiBlurEnabled = LocalUiBlurEnabled.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val isLowEnd = remember(context) { context.isLowEndHardware() }
    val recedeFrame = rememberQuietRecedeFrame(visualState = visualState)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) LibraryColors.Crimson.copy(alpha = 0.12f) else LibraryColors.Surface)
            .semantics { if (isSelectionMode) selected = isSelected }
            .gpuStaggeredEntrance(
                key = "saved_${item.id}",
                index = index,
                revealedKeys = revealedKeys
            )
            .pressable(
                enabled = visualState is ItemRemovalVisualState.Idle,
                scaleDown = EuthopiarMotionTokens.PressScaleLarge,
                onClick = {
                    if (isSelectionMode) onToggleSelect() else onItemClick()
                },
                onLongClick = {
                    if (!isSelectionMode) onStartSelect() else onToggleSelect()
                }
            )
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 2:3 Poster Box with 0.5dp hairline border decoupled from optical artwork recede
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 96.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .quietRecedeArtworkEffect(
                        frame = recedeFrame,
                        blurEnabled = uiBlurEnabled,
                        isLowEnd = isLowEnd
                    )
                    .clip(ShapeS)
                    .background(LibraryColors.Surface)
            ) {
                val posterUrl = item.posterUrl ?: item.backdropUrl
                AppAsyncImage(
                    model = posterUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    titleForFallback = sanitizeTitle(item.title),
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Crisp 0.5dp hairline border releasing cleanly before artwork fades
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (recedeFrame.isActive) {
                            Modifier.graphicsLayer { alpha = recedeFrame.hairlineAlpha }
                        } else {
                            Modifier
                        }
                    )
                    .border(EuthopiarGlassTokens.HairlineWidth, EuthopiarGlassTokens.HairlineBorder, ShapeS)
            )

            // Offline status badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .then(
                        if (recedeFrame.isActive) {
                            Modifier.graphicsLayer { alpha = recedeFrame.badgeAlpha }
                        } else {
                            Modifier
                        }
                    )
            ) {
                OfflinePosterBadge(downloadItem = downloadItem)
            }

            // Top-left: Selection circle (in select mode), sheds crisply in 0..85ms on removal
            androidx.compose.animation.AnimatedVisibility(
                visible = isSelectionMode,
                enter = if (reduceMotion) fadeIn(snap()) else (scaleIn(tween(160), initialScale = 0.85f) + fadeIn(tween(160))),
                exit = if (reduceMotion) fadeOut(snap()) else (scaleOut(tween(85), targetScale = 0.85f) + fadeOut(tween(85))),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(3.dp)
            ) {
                SelectionIndicator(isSelected = isSelected)
            }
        }

        Column(
            modifier = Modifier.weight(1f).then(if (recedeFrame.isActive) {
                val driftPx = with(density) { recedeFrame.metadataOffsetYDpx.dp.toPx() }
                Modifier.graphicsLayer {
                    alpha = recedeFrame.metadataAlpha
                    translationY = driftPx
                }
            } else {
                Modifier
            })
        ) {
            Text(
                text = sanitizeTitle(item.title),
                style = LibraryTypography.title15,
                color = LibraryColors.TextWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(Dimens.spacing2))

            val movieTypeLabel = stringResource(R.string.library_type_movie)
            val subline = buildString {
                if (item.mediaType == MediaType.TV_SERIES) {
                    val s = item.seasonNumber ?: 1
                    val e = item.episodeNumber ?: 1
                    append("S$s:E$e")
                    if (item.progress > 0f) {
                        val pct = (item.progress * 100).toInt()
                        append(" · $pct%")
                    }
                } else {
                    append(movieTypeLabel)
                    if (item.year != null) {
                        append(" · ${item.year}")
                    }
                }
                if (downloadItem != null && downloadItem.state == DownloadState.COMPLETED) {
                    val gb = downloadItem.bytesDownloaded / (1024.0 * 1024.0 * 1024.0)
                    if (gb >= 1.0) {
                        append(" · ${String.format(Locale.US, "%.1f GB", gb)}")
                    } else if (downloadItem.bytesDownloaded > 0) {
                        append(" · ${downloadItem.bytesDownloaded / (1024 * 1024)} MB")
                    }
                }
            }

            Text(
                text = subline,
                style = LibraryTypography.metadata11.tabularNumbers(),
                color = EuthopiarColors.TextWhite54,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (item.progress > 0f) {
                Spacer(modifier = Modifier.height(8.dp))
                LibraryProgressBar(
                    progress = item.progress.coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (!isSelectionMode) {
            Icon(
                imageVector = LucideIcons.ChevronRight,
                contentDescription = null,
                tint = LibraryColors.TextMutedReadable,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
