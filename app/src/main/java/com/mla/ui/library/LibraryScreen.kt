package com.mla.ui.library

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mla.R
import com.mla.core.model.MediaType
import com.mla.data.repository.Playlist
import com.mla.download.DownloadItem
import com.mla.download.DownloadState
import com.mla.download.StorageStats
import com.mla.ui.components.EuthopiarDialogMultiItemRow
import com.mla.ui.components.EuthopiarDialogSingleItemRow
import com.mla.ui.components.EuthopiarGlassDialog
import com.mla.ui.components.LocalSnackbarController
import com.mla.ui.components.MlaTabHeader
import com.mla.ui.components.MlaTabTitle
import com.mla.ui.components.rememberMlaTabPadding
import com.mla.ui.library.components.CreatePlaylistDialog
import com.mla.ui.library.components.libraryGlassSurface
import com.mla.ui.library.tabs.DownloadsLedgerTab
import com.mla.ui.library.tabs.PlaylistDetailView
import com.mla.ui.library.tabs.PlaylistsTab
import com.mla.ui.library.tabs.SavedWallTab
import com.mla.ui.theme.Accent
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.EuthopiarMotionTokens
import com.mla.ui.theme.LocalReduceMotion
import com.mla.ui.theme.LocalWindowDimensions
import com.mla.ui.theme.Motion
import com.mla.ui.theme.ShapeCard
import com.mla.ui.theme.adaptiveHorizontalSafePadding
import com.mla.ui.theme.performQuietRemovalHaptic
import com.mla.ui.theme.pressable
import com.mla.ui.theme.tabularNumbers
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(
    onMediaClick: (mediaId: String, type: MediaType, provider: String?) -> Unit,
    onPlayMedia: (mediaId: String, title: String, epTitle: String?, season: Int?, episode: Int?, type: MediaType) -> Unit,
    onExploreClick: (() -> Unit)? = null,
    initialFilter: LibraryFilter? = null,
    viewModel: LibraryViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    LibraryScreen(
        onMediaClick = onMediaClick,
        onPlayMedia = { mId, title, epTitle, season, episode, type, prov, epData ->
            onPlayMedia(mId, title, epTitle, season, episode, type)
        },
        onPlayDownload = null,
        onExploreClick = onExploreClick,
        initialFilter = initialFilter,
        viewModel = viewModel,
        modifier = modifier
    )
}

@Composable
fun LibraryScreen(
    onMediaClick: (mediaId: String, type: MediaType, provider: String?) -> Unit,
    onPlayMedia: (mediaId: String, title: String, epTitle: String?, season: Int?, episode: Int?, type: MediaType, provider: String?, episodeData: String?) -> Unit,
    onPlayDownload: ((DownloadItem) -> Unit)? = null,
    onExploreClick: (() -> Unit)? = null,
    initialFilter: LibraryFilter? = null,
    viewModel: LibraryViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val hapticFeedback = LocalHapticFeedback.current
    val view = LocalView.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val windowDimensions = LocalWindowDimensions.current
    val reduceMotion = LocalReduceMotion.current
    val snackbarController = LocalSnackbarController.current
    val navbarVisible = com.mla.ui.navigation.LocalNavbarVisible.current

    val hazeState = remember { HazeState() }

    // State collections
    val downloads by viewModel.downloads.collectAsState()
    val downloadsMap by viewModel.downloadsMap.collectAsState()
    val items by viewModel.items.collectAsState()
    val savedRemovalStates by viewModel.savedRemovalStates.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val historyMap by viewModel.historyMap.collectAsState()
    val continueWatchingList by viewModel.continueWatching.collectAsState(initial = emptyList())
    val isOfflineOnly by viewModel.isOfflineOnly.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val isSelectionMode by viewModel.isSelectionMode.collectAsState()
    val selectedItemIds by viewModel.selectedItemIds.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val persistedLastTab by viewModel.libraryLastTab.collectAsState(initial = 1)

    val storageStats by produceState<StorageStats?>(initialValue = null, downloads) {
        value = viewModel.getStorageStats()
    }

    // Determine initial tab from initialFilter if provided, else persisted last tab
    var initialTabApplied by rememberSaveable { mutableStateOf(false) }
    val initialPage = when (initialFilter) {
        LibraryFilter.DOWNLOADS -> 0
        LibraryFilter.HISTORY, LibraryFilter.WATCHING -> 1
        else -> 1
    }

    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { 3 })

    LaunchedEffect(persistedLastTab) {
        if (!initialTabApplied && initialFilter == null) {
            initialTabApplied = true
            if (persistedLastTab in 0..2 && pagerState.currentPage != persistedLastTab) {
                pagerState.scrollToPage(persistedLastTab)
            }
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        viewModel.saveLastTab(pagerState.currentPage)
        if (isSelectionMode) {
            viewModel.exitSelectionMode()
        }
    }

    LaunchedEffect(initialFilter) {
        if (initialFilter != null) {
            val target = when (initialFilter) {
                LibraryFilter.DOWNLOADS -> 0
                LibraryFilter.HISTORY, LibraryFilter.WATCHING -> 1
                else -> 1
            }
            if (pagerState.currentPage != target) {
                pagerState.scrollToPage(target)
            }
        }
    }

    // Preserve scroll positions per tab
    val downloadsListState = rememberLazyListState()
    val savedGridState = rememberLazyGridState()
    val playlistsGridState = rememberLazyGridState()

    // Active download indicator (subtle 5dp white dot next to Downloads tab)
    val hasActiveDownloads = remember(downloads) {
        downloads.any { it.state == DownloadState.DOWNLOADING || it.state == DownloadState.QUEUED }
    }

    // Playlist detail view state
    var selectedPlaylistForDetail by remember { mutableStateOf<Playlist?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showConfirmDeleteDialog by remember { mutableStateOf(false) }

    // Keep navbar hidden during selection mode (including Select All), inside a playlist detail view,
    // or while the New Playlist sheet / Delete confirmation dialog is open.
    val shouldHideNavbar = isSelectionMode ||
        selectedPlaylistForDetail != null ||
        showCreatePlaylistDialog ||
        showConfirmDeleteDialog

    androidx.compose.runtime.DisposableEffect(shouldHideNavbar, windowDimensions.useSideNavigationRail) {
        navbarVisible.value = !shouldHideNavbar
        onDispose {
            navbarVisible.value = true
        }
    }

    // Navbar scroll observation (paused while any navbar-hiding task is active so layout shifts cannot unhide it)
    if (!shouldHideNavbar) {
        when (pagerState.currentPage) {
            0 -> com.mla.ui.navigation.ObserveScrollForNavbar(downloadsListState)
            1 -> com.mla.ui.navigation.ObserveScrollForNavbar(savedGridState)
            2 -> com.mla.ui.navigation.ObserveScrollForNavbar(playlistsGridState)
        }
    }

    // First in-progress item for Continue Card
    val continueWatchingItem = remember(continueWatchingList) {
        continueWatchingList.firstOrNull { !it.isCompleted && it.currentPositionMs > 1000L }
    }

    // Back handling
    BackHandler(enabled = isSelectionMode || selectedPlaylistForDetail != null) {
        if (selectedPlaylistForDetail != null) {
            selectedPlaylistForDetail = null
        } else if (isSelectionMode) {
            viewModel.exitSelectionMode()
        }
    }

    CompositionLocalProvider(
        com.mla.ui.longpress.LocalLongPressHazeState provides hazeState
    ) {
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (com.mla.ui.theme.LocalAmoledMode.current) {
                        EuthopiarColors.AmoledBackground
                    } else {
                        EuthopiarColors.Background
                    }
                )
        ) {
        AnimatedContent(
            targetState = selectedPlaylistForDetail,
            transitionSpec = {
                if (reduceMotion) {
                    EnterTransition.None.togetherWith(ExitTransition.None)
                } else if (targetState != null) {
                    (slideInHorizontally(
                        animationSpec = tween(Motion.DurationEnter, easing = Motion.EaseOutQuint),
                        initialOffsetX = { fullWidth -> fullWidth }
                    ) + fadeIn(tween(Motion.DurationEnter, easing = Motion.EaseOutQuint))).togetherWith(
                        slideOutHorizontally(
                            animationSpec = tween(Motion.DurationEnter, easing = Motion.EaseOutQuint),
                            targetOffsetX = { fullWidth -> -fullWidth / 4 }
                        ) + fadeOut(tween(Motion.DurationExit, easing = Motion.EaseOutQuint))
                    )
                } else {
                    (slideInHorizontally(
                        animationSpec = tween(Motion.DurationEnter, easing = Motion.EaseOutQuint),
                        initialOffsetX = { fullWidth -> -fullWidth / 4 }
                    ) + fadeIn(tween(Motion.DurationEnter, easing = Motion.EaseOutQuint))).togetherWith(
                        slideOutHorizontally(
                            animationSpec = tween(Motion.DurationEnter, easing = Motion.DrawerCurve),
                            targetOffsetX = { fullWidth -> fullWidth }
                        ) + fadeOut(tween(Motion.DurationExit, easing = Motion.EaseOutQuint))
                    )
                }
            },
            label = "playlistTransition",
            modifier = Modifier.fillMaxSize()
        ) { currentPlaylist ->
            if (currentPlaylist != null) {
                // Full-screen Playlist Detail Screen
                PlaylistDetailView(
                    playlist = currentPlaylist,
                    historyMap = historyMap,
                    onBack = { selectedPlaylistForDetail = null },
                    onResumeAll = {
                        val firstUnfinished = currentPlaylist.items.firstOrNull { item ->
                            val h = historyMap[item.mediaId]
                            h == null || !h.isCompleted
                        } ?: currentPlaylist.items.firstOrNull()

                        if (firstUnfinished != null) {
                            val h = historyMap[firstUnfinished.mediaId]
                            val s = h?.seasonNumber ?: (if (firstUnfinished.isTvSeries) 1 else null)
                            val ep = h?.episodeNumber ?: (if (firstUnfinished.isTvSeries) 1 else null)
                            val epTitle = h?.episodeTitle ?: firstUnfinished.episodeTitle
                            val epData = h?.episodeData ?: firstUnfinished.episodeData ?: (if (firstUnfinished.isTvSeries) "${firstUnfinished.mediaId}:$s:$ep" else firstUnfinished.mediaId)
                            val type = if (firstUnfinished.isTvSeries) MediaType.TV_SERIES else MediaType.MOVIE

                            viewModel.updatePlaylistLastPlayed(currentPlaylist.id)
                            onPlayMedia(firstUnfinished.mediaId, firstUnfinished.title, epTitle, s, ep, type, firstUnfinished.provider, epData)
                        }
                    },
                    onDownloadAll = {
                        snackbarController.show(
                            context.getString(R.string.library_downloading_playlist, currentPlaylist.title)
                        )
                    },
                    onPlayItem = { item, history ->
                        val s = history?.seasonNumber ?: (if (item.isTvSeries) 1 else null)
                        val ep = history?.episodeNumber ?: (if (item.isTvSeries) 1 else null)
                        val epTitle = history?.episodeTitle ?: item.episodeTitle
                        val epData = history?.episodeData ?: item.episodeData ?: (if (item.isTvSeries) "${item.mediaId}:$s:$ep" else item.mediaId)
                        val type = if (item.isTvSeries) MediaType.TV_SERIES else MediaType.MOVIE

                        viewModel.updatePlaylistLastPlayed(currentPlaylist.id)
                        onPlayMedia(item.mediaId, item.title, epTitle, s, ep, type, item.provider, epData)
                    },
                    onDeletePlaylist = { id ->
                        viewModel.deletePlaylist(id)
                        selectedPlaylistForDetail = null
                    },
                    onRemoveItem = { itemKey ->
                        viewModel.removeItemFromPlaylist(currentPlaylist.id, itemKey)
                    },
                    hazeState = hazeState
                )
            } else {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. Pinned Header: "Library" left, "Select" right (or "{N} selected" / "Done")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(rememberMlaTabPadding())
                ) {
                    val isDownloadsTab = pagerState.currentPage == 0
                    val selectableIds = remember(isDownloadsTab, downloads, items, isOfflineOnly, downloadsMap) {
                        if (isDownloadsTab) {
                            downloads.map { it.id }.toSet()
                        } else if (isOfflineOnly) {
                            items.filter { item ->
                                val dl = downloadsMap[item.mediaId] ?: downloadsMap[item.id]
                                dl?.state == com.mla.download.DownloadState.COMPLETED
                            }.map { it.id }.toSet()
                        } else {
                            items.map { it.id }.toSet()
                        }
                    }
                    val canSelect = (pagerState.currentPage == 0 || pagerState.currentPage == 1) && selectableIds.isNotEmpty()

                    Crossfade(
                        targetState = isSelectionMode,
                        animationSpec = if (reduceMotion) snap() else tween(Motion.DurationEnter, easing = Motion.EaseOutQuint),
                        label = "headerCrossfade"
                    ) { selectionModeActive ->
                        if (!selectionModeActive) {
                            MlaTabHeader {
                                MlaTabTitle(
                                    title = stringResource(R.string.library_title),
                                    modifier = Modifier.weight(1f)
                                )

                                // Select action (Downloads and Saved only)
                                if (canSelect) {
                                    Spacer(modifier = Modifier.width(Dimens.spacing8))
                                    TextButton(
                                        onClick = {
                                            if (!reduceMotion) {
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                            viewModel.startSelectionMode()
                                        }
                                    ) {
                                        Text(stringResource(R.string.library_select), color = Accent)
                                    }
                                }
                            }
                        } else {
                            MlaTabHeader {
                                val count = selectedItemIds.size
                                val allSelected = selectableIds.isNotEmpty() && selectedItemIds.containsAll(selectableIds)

                                AnimatedContent(
                                    targetState = count,
                                    transitionSpec = {
                                        if (reduceMotion) {
                                            EnterTransition.None.togetherWith(ExitTransition.None)
                                        } else if (targetState > initialState) {
                                            (slideInVertically(tween(Motion.DurationEnter, easing = Motion.EaseOutQuint)) { it / 2 } + fadeIn(tween(Motion.DurationEnter)))
                                                .togetherWith(slideOutVertically(tween(Motion.DurationExit)) { -it / 2 } + fadeOut(tween(Motion.DurationExit)))
                                        } else {
                                            (slideInVertically(tween(Motion.DurationEnter, easing = Motion.EaseOutQuint)) { -it / 2 } + fadeIn(tween(Motion.DurationEnter)))
                                                .togetherWith(slideOutVertically(tween(Motion.DurationExit)) { it / 2 } + fadeOut(tween(Motion.DurationExit)))
                                        }
                                    },
                                    label = "selectedCountAnim",
                                    modifier = Modifier.weight(1f, fill = false)
                                ) { currentCount ->
                                    MlaTabTitle(
                                        title = stringResource(R.string.library_selected_count, currentCount)
                                    )
                                }

                                Spacer(modifier = Modifier.width(Dimens.spacing8))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (selectableIds.isNotEmpty()) {
                                        TextButton(
                                            onClick = {
                                                if (!reduceMotion) {
                                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                if (isDownloadsTab || isOfflineOnly) {
                                                    viewModel.selectAllIds(selectableIds)
                                                } else {
                                                    viewModel.selectAll(items)
                                                }
                                            }
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    if (allSelected) R.string.library_deselect_all
                                                    else R.string.library_select_all
                                                ),
                                                color = Accent
                                            )
                                        }
                                    }

                                    TextButton(onClick = { viewModel.exitSelectionMode() }) {
                                        Text(stringResource(R.string.action_done), color = Accent)
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Tabs Row: Isolated composable so pagerState.currentPageOffsetFraction never recomposes HorizontalPager tabs
                LibraryTabBar(
                    pagerState = pagerState,
                    downloadsCount = downloads.size,
                    savedCount = items.size,
                    playlistsCount = playlists.size,
                    hasActiveDownloads = hasActiveDownloads,
                    hazeState = hazeState,
                    onTabClick = { index ->
                        if (!reduceMotion) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        coroutineScope.launch {
                            if (reduceMotion) {
                                pagerState.scrollToPage(index)
                            } else {
                                pagerState.animateScrollToPage(index)
                            }
                        }
                    }
                )

                // 3. Horizontal Pager (Downloads, Saved, Playlists)
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { page ->
                    when (page) {
                        0 -> DownloadsLedgerTab(
                            downloads = downloads,
                            storageStats = storageStats,
                            isSelectionMode = isSelectionMode,
                            selectedIds = selectedItemIds,
                            onToggleSelect = { id ->
                                if (!reduceMotion) hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.toggleSelection(id)
                            },
                            onStartSelect = { id ->
                                if (!reduceMotion) hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.startSelectionMode(id)
                            },
                            onPlayDownload = { item ->
                                if (onPlayDownload != null) {
                                    onPlayDownload(item)
                                } else {
                                    val isTv = item.isTvSeries
                                    val epData = item.episodeId ?: item.id
                                    onPlayMedia(
                                        item.mediaId,
                                        item.title,
                                        item.subtitle,
                                        if (isTv) item.seasonNumber ?: 1 else null,
                                        if (isTv) item.episodeNumber ?: 1 else null,
                                        if (isTv) MediaType.TV_SERIES else MediaType.MOVIE,
                                        item.provider ?: "Offline",
                                        epData
                                    )
                                }
                            },
                            onPauseDownload = { viewModel.pauseDownload(it) },
                            onResumeDownload = { viewModel.resumeDownload(it) },
                            onExploreClick = onExploreClick,
                            listState = downloadsListState,
                            onMediaClick = { mediaId, isTv, provider ->
                                onMediaClick(mediaId, if (isTv) MediaType.TV_SERIES else MediaType.MOVIE, provider)
                            },
                            hazeState = hazeState
                        )

                        1 -> SavedWallTab(
                            items = items,
                            downloadsMap = downloadsMap,
                            continueWatchingItem = continueWatchingItem,
                            isOfflineOnly = isOfflineOnly,
                            onToggleOfflineOnly = { viewModel.toggleOfflineOnly() },
                            sortOrder = sortOrder,
                            onSelectSortOrder = { viewModel.setSortOrder(it) },
                            selectedFilter = selectedFilter,
                            onSelectFilter = { viewModel.selectFilter(it) },
                            isSelectionMode = isSelectionMode,
                            selectedIds = selectedItemIds,
                            onToggleSelect = { id ->
                                if (!reduceMotion) hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.toggleSelection(id)
                            },
                            onStartSelect = { id ->
                                if (!reduceMotion) hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.startSelectionMode(id)
                            },
                            onItemClick = { item ->
                                onMediaClick(item.mediaId, item.mediaType, item.provider)
                            },
                            onPlayHistoryItem = { h ->
                                val isTv = h.seasonNumber != null || h.episodeNumber != null || h.mediaType?.contains("tv", ignoreCase = true) == true
                                val s = h.seasonNumber ?: (if (isTv) 1 else null)
                                val ep = h.episodeNumber ?: (if (isTv) 1 else null)
                                val epData = h.episodeData ?: (if (isTv) "${h.mediaId}:$s:$ep" else h.mediaId)
                                val type = if (isTv) MediaType.TV_SERIES else MediaType.MOVIE

                                onPlayMedia(h.mediaId, h.title, h.episodeTitle, s, ep, type, h.provider, epData)
                            },
                            onHistoryItemClick = { h ->
                                val isTv = h.seasonNumber != null || h.episodeNumber != null || h.mediaType?.contains("tv", ignoreCase = true) == true
                                val type = if (isTv) MediaType.TV_SERIES else MediaType.MOVIE
                                onMediaClick(h.mediaId, type, h.provider)
                            },
                            onExploreClick = onExploreClick,
                            gridState = savedGridState,
                            removalStates = savedRemovalStates,
                            hazeState = hazeState
                        )

                        2 -> PlaylistsTab(
                            playlists = playlists,
                            onSelectPlaylist = { pl ->
                                selectedPlaylistForDetail = pl
                            },
                            onCreatePlaylistClick = {
                                showCreatePlaylistDialog = true
                            },
                            gridState = playlistsGridState,
                            onDeletePlaylist = { id ->
                                viewModel.deletePlaylist(id)
                            },
                            hazeState = hazeState
                        )
                    }
                }
            }
        }
    }

        // 4. Floating Glass Action Bar in Selection Mode (Replaces floating navbar)
        AnimatedVisibility(
            visible = isSelectionMode,
            enter = if (reduceMotion) {
                fadeIn(snap())
            } else {
                slideInVertically(
                    animationSpec = tween(Motion.DurationEnter, easing = Motion.EaseOutQuint),
                    initialOffsetY = { it }
                ) + fadeIn(tween(Motion.DurationEnter, easing = Motion.EaseOutQuint))
            },
            exit = if (reduceMotion) {
                fadeOut(snap())
            } else {
                slideOutVertically(
                    animationSpec = tween(Motion.DurationExit, easing = Motion.DrawerCurve),
                    targetOffsetY = { it }
                ) + fadeOut(tween(Motion.DurationExit, easing = Motion.EaseOutQuint))
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .adaptiveHorizontalSafePadding(baseStart = Dimens.spacing16, baseEnd = Dimens.spacing16)
                .navigationBarsPadding()
                .padding(bottom = Dimens.spacing20)
                .widthIn(max = 460.dp)
        ) {
            val count = selectedItemIds.size
            val actionLabel = if (pagerState.currentPage == 0) {
                when (count) {
                    0 -> stringResource(R.string.library_delete_downloads)
                    1 -> stringResource(R.string.library_delete_downloads_one)
                    else -> stringResource(R.string.library_delete_downloads_many, count)
                }
            } else {
                when (count) {
                    0 -> stringResource(R.string.library_remove_saved)
                    1 -> stringResource(R.string.library_remove_saved_one)
                    else -> stringResource(R.string.library_remove_saved_many, count)
                }
            }

            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = Dimens.minTouchTarget)
                    .libraryGlassSurface(
                        shape = ShapeCard,
                        hazeState = hazeState,
                        isActive = true
                    )
                    .pressable(
                        scaleDown = EuthopiarMotionTokens.PressScaleLarge,
                        role = Role.Button,
                        enabled = count > 0,
                        onClick = {
                            if (count > 0) {
                                showConfirmDeleteDialog = true
                            }
                        }
                    )
                    .padding(horizontal = Dimens.spacing24, vertical = Dimens.spacing12),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = if (count > 0) Color.White else EuthopiarColors.TextWhite42,
                        modifier = Modifier.size(Dimens.iconM)
                    )
                    Spacer(modifier = Modifier.width(Dimens.spacing8))
                    Text(
                        text = actionLabel,
                        style = LibraryTypography.title14.tabularNumbers(),
                        color = if (count > 0) Color.White else EuthopiarColors.TextWhite42,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    // 5. Destructive Action Confirmation Dialog
    if (showConfirmDeleteDialog) {
        val isDownloadsTab = pagerState.currentPage == 0
        val count = selectedItemIds.size
        val previewItems: List<Triple<String, String, String?>> = if (isDownloadsTab) {
            downloads.filter { it.id in selectedItemIds }.map { dl ->
                val meta = if (!dl.subtitle.isNullOrBlank()) {
                    dl.subtitle
                } else if (dl.seasonNumber != null && dl.episodeNumber != null) {
                    stringResource(R.string.library_season_episode_full, dl.seasonNumber, dl.episodeNumber)
                } else if (dl.isTvSeries) {
                    stringResource(R.string.library_type_tv_series)
                } else {
                    stringResource(R.string.library_type_movie)
                }
                Triple(dl.title, meta, dl.posterUrl)
            }
        } else {
            items.filter { it.id in selectedItemIds }.map { item ->
                val meta = if (item.seasonNumber != null && item.episodeNumber != null) {
                    stringResource(R.string.library_season_episode_full, item.seasonNumber, item.episodeNumber)
                } else if (item.mediaType == MediaType.TV_SERIES) {
                    stringResource(R.string.library_type_tv_series)
                } else {
                    stringResource(R.string.library_type_movie)
                }
                Triple(item.title, meta, item.posterUrl)
            }
        }

        EuthopiarGlassDialog(
            onDismissRequest = { showConfirmDeleteDialog = false },
            title = stringResource(
                if (isDownloadsTab) R.string.library_dialog_delete_downloads_title
                else R.string.library_dialog_remove_saved_title
            ),
            message = if (isDownloadsTab) {
                if (count == 1) {
                    stringResource(R.string.library_dialog_delete_downloads_one)
                } else {
                    stringResource(R.string.library_dialog_delete_downloads_many, count)
                }
            } else {
                if (count == 1) {
                    stringResource(R.string.library_dialog_remove_saved_one)
                } else {
                    stringResource(R.string.library_dialog_remove_saved_many, count)
                }
            },
            confirmText = stringResource(
                if (isDownloadsTab) R.string.library_action_delete else R.string.library_action_remove
            ),
            dismissText = stringResource(R.string.action_cancel),
            icon = Icons.Outlined.DeleteOutline,
            isDestructive = true,
            hazeState = hazeState,
            itemPreview = if (previewItems.isNotEmpty()) {
                {
                    if (previewItems.size == 1) {
                        val (itemTitle, itemMeta, itemPoster) = previewItems.first()
                        EuthopiarDialogSingleItemRow(
                            title = itemTitle,
                            metadata = itemMeta,
                            posterUrl = itemPoster
                        )
                    } else {
                        val posters = previewItems.mapNotNull { it.third }
                        val label = stringResource(
                            R.string.library_multi_preview,
                            previewItems.first().first,
                            previewItems.size - 1
                        )
                        EuthopiarDialogMultiItemRow(
                            posterUrls = posters,
                            label = label
                        )
                    }
                }
            } else null,
            onConfirm = {
                showConfirmDeleteDialog = false
                if (isDownloadsTab) {
                    viewModel.deleteSelectedDownloads()
                    snackbarController.show(
                        if (count == 1) {
                            context.getString(R.string.library_deleted_downloads_one)
                        } else {
                            context.getString(R.string.library_deleted_downloads_many, count)
                        }
                    )
                } else {
                    performQuietRemovalHaptic(view)
                    val toRemove = items.filter { it.id in selectedItemIds }
                    val visibleIdsInOrder = savedGridState.layoutInfo.visibleItemsInfo
                        .mapNotNull { it.key as? String }
                    viewModel.exitSelectionMode()
                    viewModel.requestRemoveFromCurrentFilterWithUndo(
                        itemsToRemove = toRemove,
                        visibleIdsInOrder = visibleIdsInOrder,
                        reduceMotion = reduceMotion
                    ) { undoAction ->
                        snackbarController.show(
                            message = if (count == 1) {
                                context.getString(R.string.library_removed_titles_one)
                            } else {
                                context.getString(R.string.library_removed_titles_many, count)
                            },
                            actionLabel = context.getString(R.string.action_undo),
                            durationMillis = 4500L
                        ) {
                            undoAction()
                        }
                    }
                }
            },
            onDismiss = { showConfirmDeleteDialog = false }
        )
    }

    // 6. Create Playlist Dialog
    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
            onConfirm = { name ->
                viewModel.createPlaylist(name)
                snackbarController.show(context.getString(R.string.library_created_playlist, name))
            },
            existingPlaylists = playlists,
            hazeState = hazeState
        )
    }
}
}
}

@Composable
private fun LibraryTabBar(
    pagerState: androidx.compose.foundation.pager.PagerState,
    downloadsCount: Int,
    savedCount: Int,
    playlistsCount: Int,
    hasActiveDownloads: Boolean,
    hazeState: HazeState?,
    onTabClick: (Int) -> Unit
) {
    val titles = listOf(
        stringResource(R.string.library_tab_downloads),
        stringResource(R.string.library_tab_saved),
        stringResource(R.string.library_tab_playlists)
    )
    val counts = listOf(downloadsCount, savedCount, playlistsCount)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(rememberMlaTabPadding())
            .libraryGlassSurface(shape = CircleShape, hazeState = hazeState)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        titles.forEachIndexed { index, title ->
            val active = pagerState.currentPage == index
            val tint = if (active) LibraryColors.TextWhite else LibraryColors.TextMutedReadable
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(if (active) Color.White.copy(alpha = 0.12f) else Color.Transparent)
                    .semantics { selected = active }
                    .pressable(role = Role.Tab, onClick = { onTabClick(index) }),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = LibraryTypography.sectionLabel11,
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = counts[index].toString(),
                    style = LibraryTypography.metadata11.tabularNumbers(),
                    color = tint.copy(alpha = 0.78f),
                    maxLines = 1
                )
                if (index == 0 && hasActiveDownloads) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(Modifier.size(5.dp).background(LibraryColors.Crimson, CircleShape))
                }
            }
        }
    }
}
