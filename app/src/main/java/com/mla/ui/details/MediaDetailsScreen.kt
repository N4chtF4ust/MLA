package com.mla.ui.details

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import android.net.ConnectivityManager
import android.os.PowerManager
import androidx.compose.material.icons.Icons
import com.mla.ui.icons.LucideIcons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.CastConnected
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.MoreVert
import com.mla.download.DownloadItem
import com.mla.download.DownloadRepository
import com.mla.download.DownloadState
import com.mla.ui.details.downloads.BatchDownloadState
import com.mla.ui.details.downloads.MultiEpisodeDownloadSheet
import com.mla.ui.theme.LocalReduceMotion
import com.mla.ui.details.sheets.MediaDetailsActionSheet
import com.mla.ui.details.sheets.SheetScreen
import com.mla.ui.library.components.AddToPlaylistSheet
import com.mla.ui.library.sanitizeTitle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.transformations
import com.mla.R
import com.mla.core.model.CastMember
import com.mla.core.model.EpisodeItem
import com.mla.core.model.MediaDetail
import com.mla.core.model.MediaItem
import com.mla.core.model.MediaType
import com.mla.data.local.PlaybackHistoryEntity
import com.mla.data.preferences.GlassStyle
import com.mla.ui.components.AnchoredInWindowGlassPopup
import com.mla.ui.components.AppAsyncImage
import com.mla.ui.components.HeaderGlassActionButton
import com.mla.ui.components.LocalSnackbarController
import com.mla.ui.components.ErrorState
import com.mla.ui.components.MlaPlaybackActions
import com.mla.ui.components.PosterCard
import com.mla.ui.components.ProgressBarThin
import com.mla.ui.components.tvFocusable
import com.mla.ui.components.TrailerPlayerSurface
import com.mla.ui.theme.adaptiveGlassSurface
import com.mla.ui.theme.appleFrostedEdgeIllumination
import com.mla.ui.theme.Accent
import com.mla.ui.theme.AppFontFamily
import com.mla.ui.theme.AppTypography
import com.mla.ui.theme.Background
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.EuthopiarGlassTokens
import com.mla.ui.theme.EuthopiarLiquidGlassTokens
import com.mla.ui.theme.EuthopiarMotionTokens
import com.mla.ui.theme.LiquidGlassVariant
import com.mla.ui.theme.LocalGlassStyle
import com.mla.ui.theme.LocalUiBlurEnabled
import com.mla.ui.theme.euthopiarGlassCard
import com.mla.ui.theme.liquidBackdropSource
import com.mla.ui.theme.liquidButtonIconMotion
import com.mla.ui.theme.liquidGlassButtonEdgeOverlay
import com.mla.ui.theme.rememberActiveScreenLiquidBackdropController
import com.mla.ui.theme.Motion
import com.mla.ui.theme.ShapeFull
import com.mla.ui.theme.ShapeM
import com.mla.ui.theme.TextPrimary
import com.mla.ui.theme.TextSecondary
import com.mla.ui.theme.TextWhite54
import com.mla.ui.theme.TextWhite72
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import com.mla.ui.theme.LocalAmoledMode
import com.mla.ui.theme.LocalWindowDimensions
import com.mla.ui.theme.TextTertiary
import com.mla.ui.theme.adaptiveHorizontalSafePadding
import com.mla.ui.theme.isLowEndHardware
import com.mla.ui.theme.pressable
import com.mla.ui.theme.rememberWindowDimensions
import com.mla.ui.theme.tabularNumbers
import com.mla.ui.util.TrimTransparentTransformation
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import com.mla.ui.longpress.LocalLongPressHazeState
import android.os.Build
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MediaDetailsScreen(
    mediaId: String,
    provider: String? = null,
    type: String? = null,
    initialTitle: String? = null,
    initialPosterUrl: String? = null,
    initialLogoUrl: String? = null,
    depth: Int = 1,
    onBack: () -> Unit,
    onCloseToRoot: (() -> Unit)? = null,
    onPlayMedia: (detail: MediaDetail, episode: EpisodeItem?) -> Unit = { _, _ -> },
    onNavigateToMedia: ((MediaItem) -> Unit)? = null,
    onNavigateToPluginManager: (() -> Unit)? = null,
    viewModel: MediaDetailsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pluginService = remember { com.mla.app.plugin.PluginRepositoryService.getInstance(context) }
    val installedPlugins by pluginService.installedPluginsFlow.collectAsState()
    val addonRepo = remember { com.mla.core.addons.AddonRepository.getInstance(context) }
    val addonState by addonRepo.uiState.collectAsState()
    var showNoPluginsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        com.mla.core.p2p.P2pStreamingEngine.prewarmEngine(context)
    }

    val hasAnyStreamProviders = remember(installedPlugins, addonState.addons) {
        installedPlugins.any { it.isEnabled } || addonState.addons.any { addon ->
            addon.enabled &&
                addon.manifestUrl != com.mla.core.addons.AddonRepository.DEFAULT_CATALOG_MANIFEST_URL &&
                addon.manifestUrl != com.mla.core.addons.AddonRepository.DEFAULT_OPENSUBTITLES_MANIFEST_URL
        }
    }

    var isNavigatingAway by remember { mutableStateOf(false) }
    val lastNavTime = remember { longArrayOf(0L) }
    val safeNavigate: (() -> Unit) -> Unit = remember {
        { action ->
            val now = android.os.SystemClock.elapsedRealtime()
            if (now - lastNavTime[0] >= 500L) {
                lastNavTime[0] = now
                isNavigatingAway = true
                action()
            }
        }
    }

    val handlePlayRequest: (detail: MediaDetail, episode: EpisodeItem?) -> Unit = remember(hasAnyStreamProviders, onPlayMedia) {
        { d, ep ->
            if (!hasAnyStreamProviders) {
                showNoPluginsDialog = true
            } else {
                safeNavigate { onPlayMedia(d, ep) }
            }
        }
    }
    BackHandler(onBack = { safeNavigate(onBack) })
    val windowDims = rememberWindowDimensions()
    val parsedType = remember(type) {
        when (type?.uppercase()) {
            "TV_SERIES" -> MediaType.TV_SERIES
            "ANIME" -> MediaType.ANIME
            "LIVE_TV", "CHANNEL", "TV_CHANNEL", "LIVE" -> MediaType.LIVE_TV
            else -> MediaType.MOVIE
        }
    }

    LaunchedEffect(mediaId, provider, parsedType, initialTitle, initialPosterUrl, initialLogoUrl) {
        viewModel.loadDetails(
            mediaId = mediaId,
            provider = provider,
            type = parsedType,
            fallbackTitle = initialTitle,
            fallbackPosterUrl = initialPosterUrl,
            fallbackLogoUrl = initialLogoUrl
        )
    }

    val uiState by viewModel.uiState.collectAsState()
    val selectedSeason by viewModel.selectedSeason.collectAsState()
    val isWatchlist by viewModel.isWatchlist.collectAsState()
    val watchlistStatus by viewModel.watchlistStatus.collectAsState()
    val latestPlayback by viewModel.latestPlayback.collectAsState()
    val episodePlaybackMap by viewModel.episodePlaybackMap.collectAsState()
    val castMembers by viewModel.cast.collectAsState()
    val batchDownloadState by viewModel.batchDownloadState.collectAsState()
    val selectedAudioType by viewModel.selectedAudioType.collectAsState()
    val isInPlaylist by viewModel.isInPlaylist.collectAsState()
    val snackbarController = LocalSnackbarController.current
    LaunchedEffect(viewModel, snackbarController) {
        viewModel.batchNotices.collect { msg ->
            snackbarController.show(msg)
        }
    }
    val downloadRepository = remember { DownloadRepository.getInstance(context) }
    val downloads by downloadRepository.downloads.collectAsState()

    val detailsHazeState = rememberHazeState()
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    var showSeasonSheet by remember { mutableStateOf(false) }
    var showDownloadSheet by remember { mutableStateOf(false) }
    var showBatchDownloadSheet by remember { mutableStateOf(false) }
    var showWatchlistSheet by remember { mutableStateOf(false) }
    var showAddToPlaylistSheet by remember { mutableStateOf(false) }
    var selectedEpisodeForPlaylist by remember { mutableStateOf<EpisodeItem?>(null) }
    var selectedRelatedMediaForPlaylist by remember { mutableStateOf<com.mla.core.model.MediaItem?>(null) }
    var showTrailerDialog by remember { mutableStateOf(false) }
    var episodeToDownload by remember { mutableStateOf<EpisodeItem?>(null) }

    var showTvCompanionSheet by remember { mutableStateOf(false) }
    var pendingTvHandoff by remember { mutableStateOf<com.mla.data.tv.TvHandoffPayload?>(null) }
    val tvCoroutineScope = rememberCoroutineScope()
    val tvManager = remember { com.mla.data.tv.TvCompanionManager.getInstance(context) }
    val tvConnState by tvManager.connectionState.collectAsState()
    val connectedTv by tvManager.connectedTv.collectAsState()
    val isTvConnected = tvConnState == com.mla.data.tv.TvConnectionState.CONNECTED
    val openPlayOnTv: (
        com.mla.core.model.MediaDetail,
        EpisodeItem?,
        com.mla.data.local.PlaybackHistoryEntity?,
        Boolean
    ) -> Unit = { detailItem, targetEp, resumePlayback, autoSendIfConnected ->
        val activeProfileId = com.mla.data.profile.ProfileManager
            .getInstance(context)
            .activeProfile
            .value
            .id
            .ifBlank { "default_user" }
        val payload = com.mla.data.tv.TvHandoffPayload(
            action = "play",
            mediaId = detailItem.id,
            title = detailItem.title,
            mediaType = detailItem.type.name,
            provider = provider,
            episodeData = targetEp?.data,
            episodeTitle = targetEp?.title,
            seasonNumber = targetEp?.seasonNumber,
            episodeNumber = targetEp?.episodeNumber,
            positionMs = resumePlayback?.currentPositionMs ?: 0L,
            durationMs = resumePlayback?.durationMs ?: 0L,
            posterUrl = detailItem.posterUrl ?: detailItem.backdropUrl,
            backdropUrl = detailItem.backdropUrl ?: detailItem.posterUrl,
            profileId = activeProfileId
        )
        val epTag = com.mla.data.tv.TvCompanionProtocol.formatEpisodeTag(
            targetEp?.seasonNumber,
            targetEp?.episodeNumber
        )
        val handoffLabel = if (epTag != null) "${detailItem.title} · $epTag" else detailItem.title
        if (autoSendIfConnected && isTvConnected) {
            pendingTvHandoff = null
            tvCoroutineScope.launch {
                val res = tvManager.playOnTv(payload)
                if (res.isSuccess) {
                    val tvName = connectedTv?.name ?: "mla TV"
                    snackbarController.show("Playing \"$handoffLabel\" on $tvName")
                } else {
                    pendingTvHandoff = payload
                    snackbarController.show(res.exceptionOrNull()?.message ?: "Could not reach mla TV")
                    showTvCompanionSheet = true
                }
            }
        } else {
            pendingTvHandoff = payload
            showTvCompanionSheet = true
        }
    }

    val connectivityManager = remember { context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager }
    val isMetered = try { connectivityManager?.isActiveNetworkMetered == true } catch (_: Exception) { false }
    val powerManager = remember { context.getSystemService(Context.POWER_SERVICE) as? PowerManager }
    val isPowerSaver = try { powerManager?.isPowerSaveMode == true } catch (_: Exception) { false }

    var isAmbientMuted by remember { mutableStateOf(true) }
    var isTrailerPlaybackActive by remember { mutableStateOf(false) }
    var isBackdropTrailerEnabled by remember(mediaId) { mutableStateOf(true) }
    var hasTrailerFailed by remember(mediaId) { mutableStateOf(false) }
    var isManualTrailerPlayback by remember(mediaId) { mutableStateOf(false) }

    LaunchedEffect(mediaId) {
        isTrailerPlaybackActive = false
        isBackdropTrailerEnabled = true
        hasTrailerFailed = false
        isManualTrailerPlayback = false
        isAmbientMuted = true
    }

    val coroutineScope = rememberCoroutineScope()

    val isAmoled = LocalAmoledMode.current
    val screenBg = if (isAmoled) Color.Black else Background

    val rootReduceMotion = LocalReduceMotion.current

    CompositionLocalProvider(LocalLongPressHazeState provides detailsHazeState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(screenBg)
        ) {
            Crossfade(
                targetState = uiState,
                animationSpec = if (rootReduceMotion) {
                    snap()
                } else {
                    tween(
                        durationMillis = Motion.DurationEnter,
                        easing = Motion.EaseOutQuint
                    )
                },
                label = "MediaDetailsTransition"
            ) { state ->
            when (state) {
                is MediaDetailsUiState.Loading -> {
                    val resolvedLogo = state.logoUrl
                        ?: initialLogoUrl
                        ?: com.mla.core.util.TmdbBridge.getCachedLogo(
                            mediaId,
                            parsedType == MediaType.TV_SERIES || parsedType == MediaType.ANIME
                        )
                    MediaDetailsLoadingView(
                        title = state.title ?: initialTitle,
                        posterUrl = state.posterUrl ?: initialPosterUrl,
                        logoUrl = resolvedLogo,
                        screenBg = screenBg,
                        onBack = onBack
                    )
                }

                is MediaDetailsUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorState(
                            error = state.error,
                            onRetry = { viewModel.retry() }
                        )
                    }
                }

                is MediaDetailsUiState.Success -> {
                    val detail = state.detail
                    val isLiveTv = detail.type == MediaType.LIVE_TV ||
                        detail.url.contains("stremio_type:channel", ignoreCase = true) ||
                        detail.url.contains("stremio_type:tv_channel", ignoreCase = true) ||
                        detail.url.contains("stremio_type:live", ignoreCase = true)
                    val isTv = !isLiveTv && (detail.type == MediaType.TV_SERIES || detail.type == MediaType.ANIME)

                    // Target episode and resume point calculation
                    val (targetEpisodeForPlay, resumePlaybackForPlay) = remember(detail, selectedSeason, episodePlaybackMap, latestPlayback) {
                        PlaybackTargetHelper.resolveDetailsPlaybackTarget(
                            detail = detail,
                            selectedSeason = selectedSeason,
                            episodePlaybackMap = episodePlaybackMap,
                            latestPlayback = latestPlayback
                        )
                    }

                    // Episode pagination / chunking (max 20 episodes displayed at a time)
                    val lazySeasonEpisodes = remember(detail.episodes, selectedSeason) {
                        detail.episodes.filter { it.seasonNumber == (selectedSeason ?: 1) }
                    }
                    val chunkSize = 20
                    val totalEpisodes = lazySeasonEpisodes.size
                    val isChunked = totalEpisodes > chunkSize
                    val chunkCount = if (isChunked) (totalEpisodes + chunkSize - 1) / chunkSize else 1
                    var selectedChunkIndex by remember(detail.id, selectedSeason) { mutableIntStateOf(0) }
                    val safeChunkIndex = selectedChunkIndex.coerceIn(0, (chunkCount - 1).coerceAtLeast(0))
                    val displayedEpisodes = remember(lazySeasonEpisodes, safeChunkIndex, isChunked) {
                        if (!isChunked) lazySeasonEpisodes
                        else {
                            val s = safeChunkIndex * chunkSize
                            lazySeasonEpisodes.subList(s, minOf(s + chunkSize, totalEpisodes))
                        }
                    }

                    val episodeDownloadMap = remember(downloads, detail.id, detail.title) {
                        val byId = HashMap<String, DownloadItem>()
                        val bySeasonEp = HashMap<Pair<Int, Int>, DownloadItem>()
                        for (d in downloads) {
                            if (d.episodeId != null) byId[d.episodeId] = d
                            if (d.seasonNumber != null && d.episodeNumber != null &&
                                (d.mediaId == detail.id || d.title.contains(detail.title, ignoreCase = true))
                            ) {
                                bySeasonEp[d.seasonNumber to d.episodeNumber] = d
                            }
                        }
                        byId to bySeasonEp
                    }

                    if (windowDims.isWideViewport) {
                        val leftScrollState = rememberScrollState()
                        val isTrailerAtTop by remember {
                            derivedStateOf { leftScrollState.value < 120 }
                        }
                        val canPlayAmbientTrailer = !hasTrailerFailed &&
                            isBackdropTrailerEnabled &&
                            !detail.trailerUrl.isNullOrBlank() &&
                            (isManualTrailerPlayback || (!isMetered && !isPowerSaver)) &&
                            isTrailerAtTop &&
                            !showTrailerDialog &&
                            !isNavigatingAway

                        val splitPadding = if (windowDims.isCompactHeight) Dimens.spacing12 else Dimens.spacing24
                        val detailsBackdropController = rememberActiveScreenLiquidBackdropController()

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(screenBg)
                                .hazeSource(state = detailsHazeState)
                                .liquidBackdropSource(detailsBackdropController, active = detailsBackdropController != null)
                        ) {
                            MlaDetailsToolbar(
                                title = detail.title,
                                onBack = { safeNavigate(onBack) },
                                onClose = if (depth >= 3 && onCloseToRoot != null) {
                                    { safeNavigate { onCloseToRoot() } }
                                } else null,
                            )
                            val isCompactSplit = windowDims.widthDp < 840.dp
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .adaptiveHorizontalSafePadding(includeRailClearance = false)
                                    .navigationBarsPadding()
                            ) {
                                // Left Column: Artwork, Header, Play, Overview
                                Column(
                                    modifier = Modifier
                                        .weight(if (isCompactSplit) 0.42f else 0.44f)
                                        .fillMaxHeight()
                                        .verticalScroll(leftScrollState)
                                        .padding(horizontal = splitPadding)
                                ) {
                                    DetailsBackdropHero(
                                        backgroundColor = screenBg,
                                        backdropUrl = detail.backdropUrl ?: detail.posterUrl,
                                        title = detail.title,
                                        trailerUrl = detail.trailerUrl,
                                        canPlayTrailer = canPlayAmbientTrailer,
                                        isMuted = isAmbientMuted,
                                        onPlaybackActive = { isTrailerPlaybackActive = it },
                                        onPlaybackError = {
                                            hasTrailerFailed = true
                                            isTrailerPlaybackActive = false
                                        },
                                        onHeroClick = if (!detail.trailerUrl.isNullOrBlank() && !hasTrailerFailed) {
                                            {
                                                isBackdropTrailerEnabled = !canPlayAmbientTrailer
                                                if (isBackdropTrailerEnabled) isManualTrailerPlayback = true
                                            }
                                        } else null,
                                        showMuteButton = !hasTrailerFailed && isBackdropTrailerEnabled && isTrailerPlaybackActive,
                                        onToggleMute = { isAmbientMuted = !isAmbientMuted },
                                        hasFailed = hasTrailerFailed
                                    )

                                    DetailsIdentityCard(detail = detail, hazeState = detailsHazeState)

                                    Spacer(modifier = Modifier.height(10.dp))

                                    DetailsActionBlock(
                                        detail = detail,
                                        targetEpisode = targetEpisodeForPlay,
                                        latestPlayback = resumePlaybackForPlay,
                                        isInWatchlist = isWatchlist,
                                        watchlistStatus = watchlistStatus,
                                        isInPlaylist = isInPlaylist,
                                        downloads = downloads,
                                        hasStreamEngine = hasAnyStreamProviders,
                                        onPlay = { handlePlayRequest(detail, targetEpisodeForPlay) },
                                        onWatchlist = { showWatchlistSheet = true },
                                        onDownload = {
                                            episodeToDownload = if (isTv) {
                                                targetEpisodeForPlay ?: selectedSeason?.let { s ->
                                                    detail.episodes.firstOrNull { it.seasonNumber == s }
                                                } ?: detail.episodes.firstOrNull() ?: EpisodeItem(
                                                    id = "${detail.id}:1:1",
                                                    title = context.getString(R.string.details_episode_number, 1),
                                                    seasonNumber = 1,
                                                    episodeNumber = 1,
                                                    data = "${detail.id}:1:1"
                                                )
                                            } else null
                                            showDownloadSheet = true
                                        },
                                        onShare = {
                                            val shareYear = if (detail.year != null && detail.year != 0) " (${detail.year})" else ""
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                setType("text/plain")
                                                putExtra(Intent.EXTRA_SUBJECT, detail.title)
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    context.getString(R.string.details_share_text, detail.title, shareYear)
                                                )
                                            }
                                            context.startActivity(
                                                Intent.createChooser(
                                                    shareIntent,
                                                    context.getString(R.string.details_share_chooser, detail.title)
                                                )
                                            )
                                        },
                                        onTrailer = if (!detail.trailerUrl.isNullOrBlank()) {
                                            {
                                                if (hasTrailerFailed) {
                                                    showTrailerDialog = true
                                                } else {
                                                    isManualTrailerPlayback = true
                                                    isBackdropTrailerEnabled = true
                                                    isAmbientMuted = false
                                                    coroutineScope.launch { leftScrollState.animateScrollTo(0) }
                                                }
                                            }
                                        } else null,
                                        onPlaylist = { showAddToPlaylistSheet = true },
                                        onPlayOnTv = {
                                            openPlayOnTv(
                                                detail,
                                                targetEpisodeForPlay,
                                                resumePlaybackForPlay,
                                                !isTv
                                            )
                                        },
                                        isTvConnected = isTvConnected,
                                        onShowMessage = { snackbarController.show(it) }
                                    )

                                    Spacer(modifier = Modifier.height(Dimens.spacing16))

                                    ExpandableOverview(overview = detail.synopsis)
                                }

                                // Right Column: Prime Video Style Tabs
                                val rightScrollState = rememberScrollState()
                                Column(
                                    modifier = Modifier
                                        .weight(if (isCompactSplit) 0.58f else 0.56f)
                                        .fillMaxHeight()
                                        .verticalScroll(rightScrollState)
                                        .padding(
                                            top = splitPadding,
                                            end = splitPadding,
                                            bottom = splitPadding
                                        )
                                ) {
                                    DetailsTabsContent(
                                        detail = detail,
                                        isTv = isTv,
                                        selectedSeason = selectedSeason ?: 1,
                                        castMembers = castMembers,
                                        episodePlaybackMap = episodePlaybackMap,
                                        downloads = downloads,
                                        onSelectSeason = { showSeasonSheet = true },
                                        onPlayEpisode = { ep -> handlePlayRequest(detail, ep) },
                                        onDownloadEpisode = { ep ->
                                            episodeToDownload = ep
                                            showDownloadSheet = true
                                        },
                                        onToggleWatched = { ep -> viewModel.toggleEpisodeWatched(detail, ep) },
                                        onNavigateToMedia = onNavigateToMedia?.let { nav -> { item -> safeNavigate { nav(item) } } },
                                        onAddToPlaylistEpisode = { selectedEpisodeForPlaylist = it },
                                        onAddToPlaylistMedia = { selectedRelatedMediaForPlaylist = it },
                                        isTvConnected = isTvConnected,
                                        connectedTvName = connectedTv?.name,
                                        onPlayOnTvEpisode = { ep ->
                                            openPlayOnTv(
                                                detail,
                                                ep,
                                                episodePlaybackMap[ep.seasonNumber to ep.episodeNumber],
                                                true
                                            )
                                        },
                                        selectedTabIndex = selectedTabIndex,
                                        onTabSelected = { selectedTabIndex = it },
                                        hazeState = detailsHazeState,
                                        isTabRowVisible = true,
                                        displayedEpisodes = displayedEpisodes,
                                        totalEpisodesCount = totalEpisodes,
                                        chunkCount = chunkCount,
                                        selectedChunkIndex = safeChunkIndex,
                                        chunkSize = chunkSize,
                                        onSelectChunk = { selectedChunkIndex = it },
                                        onScrollToEpisodesHeader = {
                                            coroutineScope.launch {
                                                rightScrollState.animateScrollTo(0)
                                            }
                                        },
                                        renderEpisodes = true,
                                        batchDownloadState = batchDownloadState,
                                        onOpenBatchDownload = if (totalEpisodes > 0) {
                                            { showBatchDownloadSheet = true }
                                        } else null,
                                    )
                                }
                            }

                        }
                    } else {
                        val lazyListState = rememberLazyListState()
                        val detailsBackdropController = rememberActiveScreenLiquidBackdropController()
                        val isAtTop by remember {
                            derivedStateOf {
                                lazyListState.firstVisibleItemIndex == 0 &&
                                    lazyListState.firstVisibleItemScrollOffset < 120
                            }
                        }

                        val canPlayAmbientTrailer = !hasTrailerFailed &&
                            isBackdropTrailerEnabled &&
                            !detail.trailerUrl.isNullOrBlank() &&
                            (isManualTrailerPlayback || (!isMetered && !isPowerSaver)) && isAtTop &&
                            !showTrailerDialog && !isNavigatingAway

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(screenBg)
                                .hazeSource(state = detailsHazeState)
                                .liquidBackdropSource(detailsBackdropController, active = detailsBackdropController != null)
                        ) {
                            var expandedEpisodeId by remember(selectedSeason, safeChunkIndex) { mutableStateOf<String?>(null) }
                            LazyColumn(
                                state = lazyListState,
                                modifier = Modifier.weight(1f).fillMaxWidth().statusBarsPadding().navigationBarsPadding(),
                                contentPadding = PaddingValues(bottom = 20.dp)
                            ) {
                                item(key = "hero") {
                                    DetailsBackdropHero(
                                        backgroundColor = screenBg,
                                        backdropUrl = detail.backdropUrl ?: detail.posterUrl,
                                        title = detail.title,
                                        trailerUrl = detail.trailerUrl,
                                        canPlayTrailer = canPlayAmbientTrailer,
                                        isMuted = isAmbientMuted,
                                        onPlaybackActive = { isTrailerPlaybackActive = it },
                                        onPlaybackError = {
                                            hasTrailerFailed = true
                                            isTrailerPlaybackActive = false
                                        },
                                        onHeroClick = if (!detail.trailerUrl.isNullOrBlank() && !hasTrailerFailed) {
                                            {
                                                isBackdropTrailerEnabled = !canPlayAmbientTrailer
                                                if (isBackdropTrailerEnabled) isManualTrailerPlayback = true
                                            }
                                        } else null,
                                        showMuteButton = !hasTrailerFailed && isBackdropTrailerEnabled && isTrailerPlaybackActive && isAtTop,
                                        onToggleMute = { isAmbientMuted = !isAmbientMuted },
                                        hasFailed = hasTrailerFailed,
                                        onBack = { safeNavigate(onBack) },
                                        onClose = if (depth >= 3 && onCloseToRoot != null) {
                                            { safeNavigate { onCloseToRoot() } }
                                        } else null
                                    )
                                }

                                item(key = "meta_actions") {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .adaptiveHorizontalSafePadding(
                                                baseStart = 16.dp, baseEnd = 16.dp, includeRailClearance = false
                                            )
                                            .padding(top = 2.dp, bottom = 10.dp)
                                    ) {
                                        DetailsIdentityCard(detail = detail, hazeState = detailsHazeState)
                                        Spacer(Modifier.height(10.dp))

                                        DetailsActionBlock(
                                            detail = detail,
                                            targetEpisode = targetEpisodeForPlay,
                                            latestPlayback = resumePlaybackForPlay,
                                            isInWatchlist = isWatchlist,
                                            watchlistStatus = watchlistStatus,
                                            isInPlaylist = isInPlaylist,
                                            downloads = downloads,
                                            hasStreamEngine = hasAnyStreamProviders,
                                            onPlay = { handlePlayRequest(detail, targetEpisodeForPlay) },
                                            onWatchlist = { showWatchlistSheet = true },
                                            onDownload = {
                                                episodeToDownload = if (isTv) {
                                                    targetEpisodeForPlay ?: selectedSeason?.let { s ->
                                                        detail.episodes.firstOrNull { it.seasonNumber == s }
                                                    } ?: detail.episodes.firstOrNull() ?: EpisodeItem(
                                                        id = "${detail.id}:1:1",
                                                        title = context.getString(R.string.details_episode_number, 1),
                                                        seasonNumber = 1,
                                                        episodeNumber = 1,
                                                        data = "${detail.id}:1:1"
                                                    )
                                                } else null
                                                showDownloadSheet = true
                                            },
                                            onShare = {
                                                val shareYear = if (detail.year != null && detail.year != 0) " (${detail.year})" else ""
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    setType("text/plain")
                                                    putExtra(Intent.EXTRA_SUBJECT, detail.title)
                                                    putExtra(
                                                        Intent.EXTRA_TEXT,
                                                        context.getString(R.string.details_share_text, detail.title, shareYear)
                                                    )
                                                }
                                                context.startActivity(
                                                    Intent.createChooser(
                                                        shareIntent,
                                                        context.getString(R.string.details_share_chooser, detail.title)
                                                    )
                                                )
                                            },
                                            onTrailer = if (!detail.trailerUrl.isNullOrBlank()) {
                                                {
                                                    if (hasTrailerFailed) {
                                                        showTrailerDialog = true
                                                    } else {
                                                        isManualTrailerPlayback = true
                                                        isBackdropTrailerEnabled = true
                                                        isAmbientMuted = false
                                                        coroutineScope.launch { lazyListState.animateScrollToItem(0) }
                                                    }
                                                }
                                            } else null,
                                            onPlaylist = { showAddToPlaylistSheet = true },
                                            onPlayOnTv = {
                                                openPlayOnTv(
                                                    detail,
                                                    targetEpisodeForPlay,
                                                    resumePlaybackForPlay,
                                                    !isTv
                                                )
                                            },
                                            isTvConnected = isTvConnected,
                                            hazeState = detailsHazeState,
                                            onShowMessage = { snackbarController.show(it) }
                                        )

                                        Spacer(modifier = Modifier.height(Dimens.spacing16))

                                        ExpandableOverview(overview = detail.synopsis)
                                    }
                                }

                                stickyHeader(key = "detail_tabs") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(screenBg)
                                            .adaptiveHorizontalSafePadding(baseStart = 12.dp, baseEnd = 12.dp, includeRailClearance = false)
                                    ) {
                                        val tabsPinned = lazyListState.firstVisibleItemIndex >= 2
                                        MlaDetailTabs(
                                            isTv = isTv,
                                            selectedTabIndex = selectedTabIndex,
                                            onTabSelected = { selectedTabIndex = it },
                                            onBack = if (tabsPinned) { { safeNavigate(onBack) } } else null,
                                            onClose = if (tabsPinned && depth >= 3 && onCloseToRoot != null) {
                                                { safeNavigate { onCloseToRoot() } }
                                            } else null
                                        )
                                    }
                                }
                                item(key = "tabs_content") {
                                    Box {
                                        DetailsTabsContent(
                                            detail = detail,
                                            isTv = isTv,
                                            selectedSeason = selectedSeason ?: 1,
                                            castMembers = castMembers,
                                            episodePlaybackMap = episodePlaybackMap,
                                            downloads = downloads,
                                            onSelectSeason = { showSeasonSheet = true },
                                            onPlayEpisode = { ep -> handlePlayRequest(detail, ep) },
                                            onDownloadEpisode = { ep ->
                                                episodeToDownload = ep
                                                showDownloadSheet = true
                                            },
                                            onToggleWatched = { ep -> viewModel.toggleEpisodeWatched(detail, ep) },
                                            onNavigateToMedia = onNavigateToMedia?.let { nav -> { item -> safeNavigate { nav(item) } } },
                                            onAddToPlaylistEpisode = { selectedEpisodeForPlaylist = it },
                                            onAddToPlaylistMedia = { selectedRelatedMediaForPlaylist = it },
                                            isTvConnected = isTvConnected,
                                            connectedTvName = connectedTv?.name,
                                            onPlayOnTvEpisode = { ep ->
                                                openPlayOnTv(
                                                    detail,
                                                    ep,
                                                    episodePlaybackMap[ep.seasonNumber to ep.episodeNumber],
                                                    true
                                                )
                                            },
                                            selectedTabIndex = selectedTabIndex,
                                            onTabSelected = { selectedTabIndex = it },
                                            hazeState = detailsHazeState,
                                            isTabRowVisible = false,
                                        )
                                    }
                                }

                                // 3b. Episodes: virtualized as real LazyColumn items so that series with
                                // hundreds/thousands of episodes only compose the visible rows.
                                if (isTv && selectedTabIndex == 0) {
                                    item(key = "episodes_header") {
                                        Box(modifier = Modifier.background(screenBg)) {
                                            EpisodesTabContent(
                                                selectedSeason = selectedSeason ?: 1,
                                                episodeCount = totalEpisodes,
                                                onSelectSeason = { showSeasonSheet = true },
                                                hazeState = detailsHazeState,
                                                chunkCount = chunkCount,
                                                selectedChunkIndex = safeChunkIndex,
                                                chunkSize = chunkSize,
                                                onSelectChunk = { idx ->
                                                    selectedChunkIndex = idx
                                                },
                                                batchDownloadState = batchDownloadState,
                                                onOpenBatchDownload = if (totalEpisodes > 0) {
                                                    { showBatchDownloadSheet = true }
                                                } else null
                                            )
                                        }
                                    }
                                    if (displayedEpisodes.isEmpty()) {
                                        item(key = "episodes_empty") {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(screenBg)
                                                    .padding(vertical = 32.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.details_no_episodes_season),
                                                    style = TextStyle(
                                                        fontFamily = AppFontFamily,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Normal,
                                                        color = Color.White.copy(alpha = 0.50f)
                                                    )
                                                )
                                            }
                                        }
                                    } else {
                                        itemsIndexed(
                                            items = displayedEpisodes,
                                            key = { index, ep -> "${ep.id}#${safeChunkIndex * chunkSize + index}" },
                                            contentType = { _, _ -> "episode_row" }
                                        ) { index, episode ->
                                            val playback = episodePlaybackMap[episode.seasonNumber to episode.episodeNumber]
                                            val progress = if (playback != null && playback.durationMs > 0) {
                                                (playback.currentPositionMs.toFloat() / playback.durationMs.toFloat()).coerceIn(0f, 1f)
                                            } else 0f
                                            val isWatched = playback?.isCompleted == true || (playback != null && playback.durationMs > 0 && playback.currentPositionMs >= (playback.durationMs * 0.9f).toLong())
                                            val isExpanded = expandedEpisodeId == episode.id
                                            val epDownload = episodeDownloadMap.first[episode.id] ?: episodeDownloadMap.second[episode.seasonNumber to episode.episodeNumber]
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(screenBg)
                                                    .padding(horizontal = 16.dp)
                                            ) {
                                                EpisodeRowItem(
                                                    episode = episode,
                                                    detail = detail,
                                                    progress = progress,
                                                    isWatched = isWatched,
                                                    isExpanded = isExpanded,
                                                    downloadItem = epDownload,
                                                    staggerIndex = index,
                                                    hazeState = detailsHazeState,
                                                    onRowClick = { expandedEpisodeId = if (isExpanded) null else episode.id },
                                                    onPlayClick = { handlePlayRequest(detail, episode) },
                                                    onDownloadClick = {
                                                        episodeToDownload = episode
                                                        showDownloadSheet = true
                                                    },
                                                    onToggleWatched = { viewModel.toggleEpisodeWatched(detail, episode) },
                                                    onAddToPlaylist = { selectedEpisodeForPlaylist = episode },
                                                    isTvConnected = isTvConnected,
                                                    connectedTvName = connectedTv?.name,
                                                    onPlayOnTvEpisode = {
                                                        openPlayOnTv(detail, episode, playback, true)
                                                    },
                                                    onShowMessage = { snackbarController.show(it) }
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(0.5.dp)
                                                        .background(Color.White.copy(alpha = 0.14f))
                                                )
                                            }
                                        }

                                        if (isChunked) {
                                            item(key = "episodes_chunk_pagination") {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(screenBg)
                                                        .padding(horizontal = 16.dp)
                                                ) {
                                                    EpisodesPaginationButtons(
                                                        safeChunkIndex = safeChunkIndex,
                                                        chunkCount = chunkCount,
                                                        chunkSize = chunkSize,
                                                        totalEpisodes = totalEpisodes,
                                                        hazeState = detailsHazeState,
                                                        onSelectChunk = { selectedChunkIndex = it },
                                                        onScrolled = {
                                                            coroutineScope.launch {
                                                                lazyListState.animateScrollToItem(4)
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "bottom_spacer") {
                                    Spacer(modifier = Modifier.height(24.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        val successDetail = (uiState as? MediaDetailsUiState.Success)?.detail

        if (showNoPluginsDialog) {
            NoStreamingEngineDialog(
                onDismiss = { showNoPluginsDialog = false },
                onNavigateToPlugins = {
                    showNoPluginsDialog = false
                    onNavigateToPluginManager?.invoke()
                },
                hazeState = detailsHazeState
            )
        }

        // Season Selector Sheet (Frosted Glass, Fix 2)
        if (showSeasonSheet && successDetail != null) {
            val detail = successDetail
            val availableSeasons = remember(detail.episodes) {
                detail.episodes.map { it.seasonNumber }.distinct().sorted()
            }
            SeasonSheet(
                seriesTitle = detail.title,
                availableSeasons = availableSeasons,
                selectedSeason = selectedSeason ?: availableSeasons.firstOrNull() ?: 1,
                episodes = detail.episodes,
                onSelectSeason = { seasonNum ->
                    viewModel.selectSeason(seasonNum)
                },
                onDismiss = {
                    showSeasonSheet = false
                },
                hazeState = detailsHazeState
            )
        }

        // Download Quality Bottom Sheet
        if (showDownloadSheet && successDetail != null) {
            val detail = successDetail
            DownloadQualitySheet(
                detail = detail,
                episode = episodeToDownload,
                provider = provider,
                onDismiss = {
                    showDownloadSheet = false
                    episodeToDownload = null
                },
                onDownloadStarted = { msg -> snackbarController.show(msg) }
            )
        }

        // Series Multi-Episode Batch Download Sheet
        if (showBatchDownloadSheet && successDetail != null) {
            val detail = successDetail
            MultiEpisodeDownloadSheet(
                detail = detail,
                initialSeason = selectedSeason ?: 1,
                episodePlaybackMap = episodePlaybackMap,
                downloads = downloads,
                batchState = batchDownloadState,
                onStartBatchDownload = { selectedEpisodes, preferredQuality, preferSameProvider ->
                    viewModel.startBatchEpisodeDownload(
                        detail = detail,
                        episodes = selectedEpisodes,
                        preferredQuality = preferredQuality,
                        preferSameProvider = preferSameProvider
                    )
                },
                onCancelBatchDownload = { viewModel.cancelBatchEpisodeDownload() },
                onDismiss = { showBatchDownloadSheet = false },
                hazeState = detailsHazeState
            )
        }

        // Watchlist Category Bottom Sheet
        if (showWatchlistSheet && successDetail != null) {
            val detail = successDetail
            val isTv = detail.type == MediaType.TV_SERIES || detail.type == MediaType.ANIME
            val currentEp = if (isTv) {
                selectedSeason?.let { s ->
                    detail.episodes.firstOrNull { it.seasonNumber == s }
                } ?: detail.episodes.firstOrNull()
            } else null

            MediaDetailsActionSheet(
                mediaId = detail.id,
                title = detail.title,
                posterUrl = detail.posterUrl ?: detail.backdropUrl,
                backdropUrl = detail.backdropUrl ?: detail.posterUrl,
                isTvSeries = isTv,
                year = detail.year,
                provider = provider,
                seasonNumber = currentEp?.seasonNumber,
                episodeNumber = currentEp?.episodeNumber,
                episodeTitle = currentEp?.title,
                episodeData = currentEp?.data,
                initialScreen = SheetScreen.WATCHLIST_CATEGORY,
                watchlistStatus = watchlistStatus,
                hazeState = detailsHazeState,
                onSelectWatchlistCategory = { statusKey, label ->
                    val isMove = !watchlistStatus.isNullOrBlank() && watchlistStatus != statusKey
                    val toastMsg = if (isMove) {
                        context.getString(R.string.home_moved_to_status, label)
                    } else {
                        context.getString(R.string.home_added_to_status, label)
                    }
                    viewModel.setWatchlistCategory(statusKey) { err -> snackbarController.show(err) }
                    snackbarController.show(toastMsg)
                },
                onRemoveFromWatchlist = {
                    val previousStatus = watchlistStatus ?: "TO_BE_WATCHED"
                    viewModel.setWatchlistCategory("REMOVE") { err -> snackbarController.show(err) }
                    snackbarController.show(
                        message = context.getString(R.string.home_removed_from_watchlist),
                        actionLabel = context.getString(R.string.action_undo),
                        durationMillis = 4000L
                    ) {
                        viewModel.setWatchlistCategory(previousStatus) { err -> snackbarController.show(err) }
                    }
                },
                onPlaylistAction = { msg -> snackbarController.show(msg) },
                onDismiss = { showWatchlistSheet = false }
            )
        }

        // Euthopiar TV Companion Sheet
        if (showTvCompanionSheet) {
            com.mla.ui.tv.TvCompanionSheet(
                pendingHandoff = pendingTvHandoff,
                availableEpisodes = successDetail?.episodes.orEmpty(),
                episodePlaybackMap = episodePlaybackMap,
                onHandoffSent = { pendingTvHandoff = null },
                onDismiss = { showTvCompanionSheet = false }
            )
        }

        // Playlist Bottom Sheet
        if (showAddToPlaylistSheet && successDetail != null) {
            val detail = successDetail
            val isTv = detail.type == MediaType.TV_SERIES || detail.type == MediaType.ANIME
            val currentEp = if (isTv) {
                selectedSeason?.let { s ->
                    detail.episodes.firstOrNull { it.seasonNumber == s }
                } ?: detail.episodes.firstOrNull()
            } else null

            AddToPlaylistSheet(
                mediaId = detail.id,
                title = detail.title,
                posterUrl = detail.posterUrl ?: detail.backdropUrl,
                backdropUrl = detail.backdropUrl ?: detail.posterUrl,
                isTvSeries = isTv,
                year = detail.year,
                provider = provider,
                seasonNumber = currentEp?.seasonNumber,
                episodeNumber = currentEp?.episodeNumber,
                episodeTitle = currentEp?.title,
                episodeData = currentEp?.data,
                hazeState = detailsHazeState,
                onDismiss = { showAddToPlaylistSheet = false },
                onPlaylistAction = { msg -> snackbarController.show(msg) }
            )
        }

        if (selectedEpisodeForPlaylist != null && successDetail != null) {
            val ep = selectedEpisodeForPlaylist!!
            val detail = successDetail
            AddToPlaylistSheet(
                mediaId = detail.id,
                title = detail.title,
                posterUrl = detail.posterUrl ?: detail.backdropUrl,
                backdropUrl = detail.backdropUrl ?: detail.posterUrl,
                isTvSeries = true,
                year = detail.year,
                provider = provider,
                seasonNumber = ep.seasonNumber,
                episodeNumber = ep.episodeNumber,
                episodeTitle = ep.title,
                episodeData = ep.data ?: "${detail.id}:${ep.seasonNumber}:${ep.episodeNumber}",
                hazeState = detailsHazeState,
                onDismiss = { selectedEpisodeForPlaylist = null },
                onPlaylistAction = { msg -> snackbarController.show(msg) }
            )
        }

        if (selectedRelatedMediaForPlaylist != null) {
            val related = selectedRelatedMediaForPlaylist!!
            AddToPlaylistSheet(
                mediaId = related.id,
                title = related.title,
                posterUrl = related.posterUrl ?: related.backdropUrl,
                backdropUrl = related.backdropUrl ?: related.posterUrl,
                isTvSeries = related.type == MediaType.TV_SERIES,
                year = related.year,
                provider = related.provider,
                hazeState = detailsHazeState,
                onDismiss = { selectedRelatedMediaForPlaylist = null },
                onPlaylistAction = { msg -> snackbarController.show(msg) }
            )
        }

        // Full Trailer Interactive In-Window Overlay
        AnimatedVisibility(
            visible = showTrailerDialog && successDetail != null,
            enter = if (rootReduceMotion) {
                fadeIn(snap())
            } else {
                fadeIn(tween(Motion.DurationEnter, easing = Motion.EaseOutQuint)) +
                    scaleIn(tween(Motion.DurationEnter, easing = Motion.EaseOutQuint), initialScale = 0.96f)
            },
            exit = if (rootReduceMotion) {
                fadeOut(snap())
            } else {
                fadeOut(tween(Motion.DurationExit, easing = Motion.DrawerCurve)) +
                    scaleOut(tween(Motion.DurationExit, easing = Motion.DrawerCurve), targetScale = 0.96f)
            },
            modifier = Modifier.zIndex(100f)
        ) {
            val trailerDetail = successDetail
            val tUrl = trailerDetail?.trailerUrl
            if (trailerDetail != null && !tUrl.isNullOrBlank()) {
                val context = LocalContext.current
                val configuration = LocalConfiguration.current
                val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                val activity = remember(context) {
                    var c: Context? = context
                    while (c is ContextWrapper) {
                        if (c is Activity) break
                        c = c.baseContext
                    }
                    c as? Activity
                }

                var isForcedLandscape by remember { mutableStateOf(false) }
                var isChromeVisible by remember { mutableStateOf(true) }
                var dragOffsetY by remember { mutableFloatStateOf(0f) }
                val overlayScope = rememberCoroutineScope()

                fun closeTrailerOverlay() {
                    if (isForcedLandscape) {
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        isForcedLandscape = false
                    }
                    showTrailerDialog = false
                }

                DisposableEffect(Unit) {
                    onDispose {
                        if (isForcedLandscape) {
                            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        }
                    }
                }

                BackHandler { closeTrailerOverlay() }

                val dragProgress = (dragOffsetY / 600f).coerceIn(0f, 1f)
                val cardScale = 1f - (dragProgress * 0.06f)
                val uiBlurEnabled = LocalUiBlurEnabled.current
                val isLiquidTrailer = LocalGlassStyle.current == GlassStyle.LIQUID
                val canBlurTrailer = uiBlurEnabled &&
                    !context.isLowEndHardware() &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                val trailerBackdropColor = if (isAmoled) Color.Black else EuthopiarColors.Background

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (canBlurTrailer) {
                                Modifier.hazeEffect(state = detailsHazeState) {
                                    backgroundColor = trailerBackdropColor
                                    blurRadius = if (isLiquidTrailer) {
                                        EuthopiarLiquidGlassTokens.OverlayCrystalBlurRadius
                                    } else {
                                        EuthopiarGlassTokens.AppleFrostBlurRadius
                                    }
                                    tints = if (isLiquidTrailer) {
                                        EuthopiarLiquidGlassTokens.crystalHazeTints(
                                            isAmoled = isAmoled,
                                            variant = LiquidGlassVariant.DARK_CRYSTAL
                                        )
                                    } else {
                                        EuthopiarGlassTokens.appleDarkTints(
                                            material = EuthopiarGlassTokens.AppleHazeMaterial.THICK,
                                            isAmoled = isAmoled,
                                            customFill = trailerBackdropColor.copy(alpha = 0.84f * (1f - dragProgress * 0.4f))
                                        )
                                    }
                                    noiseFactor = if (isLiquidTrailer) 0f else EuthopiarGlassTokens.AppleFrostNoiseFactor
                                    fallbackTint = HazeTint(EuthopiarGlassTokens.fallbackFill(isAmoled))
                                }
                            } else {
                                Modifier.background(
                                    trailerBackdropColor.copy(alpha = 0.94f * (1f - dragProgress * 0.4f))
                                )
                            }
                        )
                        .draggable(
                            orientation = Orientation.Vertical,
                            state = rememberDraggableState { delta ->
                                val next = dragOffsetY + if (dragOffsetY + delta < 0f) delta * 0.18f else delta
                                dragOffsetY = next.coerceAtLeast(-24f)
                            },
                            onDragStopped = { velocity ->
                                val projected = dragOffsetY + velocity * 0.15f
                                if (dragOffsetY > 140f || (dragOffsetY > 28f && velocity > 900f) || projected > 240f) {
                                    closeTrailerOverlay()
                                } else {
                                    overlayScope.launch {
                                        Animatable(dragOffsetY).animateTo(
                                            targetValue = 0f,
                                            initialVelocity = velocity,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        ) {
                                            dragOffsetY = value
                                        }
                                    }
                                }
                            }
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { closeTrailerOverlay() }
                        )
                ) {
                    // Floating 16:9 Cinema Frame
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = if (isLandscape) {
                                Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        translationY = dragOffsetY
                                        scaleX = cardScale
                                        scaleY = cardScale
                                    }
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .aspectRatio(16f / 9f)
                                    .graphicsLayer {
                                        translationY = dragOffsetY
                                        scaleX = cardScale
                                        scaleY = cardScale
                                    }
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { /* prevent backdrop dismissal when clicking video frame */ }
                            )
                        ) {
                            TrailerPlayerSurface(
                                trailerUrl = tUrl,
                                startMuted = false,
                                autoPlay = true,
                                posterUrl = trailerDetail.backdropUrl ?: trailerDetail.posterUrl,
                                showBuiltInTopChrome = false,
                                isFullscreen = isLandscape || isForcedLandscape,
                                onToggleFullscreen = {
                                    val target = if (isLandscape || isForcedLandscape) {
                                        isForcedLandscape = false
                                        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                    } else {
                                        isForcedLandscape = true
                                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                    }
                                    activity?.requestedOrientation = target
                                },
                                onControlsVisibilityChanged = { visible -> isChromeVisible = visible },
                                onPlaybackFailure = {
                                    snackbarController.show(context.getString(R.string.details_trailer_unavailable))
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Auto-Hiding Frosted Glass Top Bar
                    AnimatedVisibility(
                        visible = isChromeVisible,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(220)),
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .adaptiveHorizontalSafePadding(baseStart = 16.dp, baseEnd = 16.dp, includeRailClearance = false)
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left Side (Logo or Clean Title)
                            if (!trailerDetail.logoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(trailerDetail.logoUrl)
                                        .crossfade(200)
                                        .transformations(TrimTransparentTransformation())
                                        .build(),
                                    contentDescription = trailerDetail.title,
                                    modifier = Modifier
                                        .heightIn(max = 32.dp)
                                        .widthIn(max = 180.dp),
                                    contentScale = ContentScale.Fit,
                                    alignment = Alignment.CenterStart
                                )
                            } else {
                                Text(
                                    text = sanitizeTitle(trailerDetail.title),
                                    style = TextStyle(
                                        fontFamily = AppFontFamily,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        letterSpacing = (-0.2).sp,
                                        color = Color.White
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Right Side (Glass Action Buttons, Arrangement.spacedBy(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MediaDetailsGlassIconButton(
                                    icon = Icons.Outlined.OpenInNew,
                                    contentDescription = stringResource(R.string.details_open_trailer_external_desc),
                                    onClick = {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(tUrl)))
                                        } catch (_: Exception) {}
                                    },
                                    size = 40.dp,
                                    radius = 12.dp,
                                    iconSize = 18.dp,
                                    hazeState = detailsHazeState,
                                    isOverArtwork = true
                                )
                                MediaDetailsGlassIconButton(
                                    icon = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.details_close_trailer_desc),
                                    onClick = { closeTrailerOverlay() },
                                    size = 40.dp,
                                    radius = 12.dp,
                                    iconSize = 18.dp,
                                    hazeState = detailsHazeState,
                                    isOverArtwork = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }
}


/**
 * Small frosted glass mute/unmute button for the ambient backdrop trailer.
 */
@Composable
fun FrostedMuteButton(
    isMuted: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    val isAmoled = LocalAmoledMode.current
    val muteLabel = stringResource(
        if (isMuted) R.string.details_unmute_trailer_desc else R.string.details_mute_trailer_desc
    )
    Box(
        modifier = modifier
            .sizeIn(minWidth = Dimens.minTouchTarget, minHeight = Dimens.minTouchTarget)
            .pressable(
                role = Role.Button,
                onClickLabel = muteLabel,
                debounceIntervalMs = 0L,
                onClick = onToggle
            )
            .tvFocusable(shape = ShapeFull),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .adaptiveGlassSurface(
                    shape = ShapeFull,
                    cornerRadius = 18.dp,
                    hazeState = hazeState,
                    appleHazeMaterial = EuthopiarGlassTokens.AppleHazeMaterial.THIN,
                    isAmoled = isAmoled
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isMuted) LucideIcons.VolumeMute else LucideIcons.VolumeUp,
                contentDescription = muteLabel,
                tint = TextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Glass surface modifier matching Fix 3:
 * - Small controls: translucent fill (white ~7%), backdrop blur ~18px, 0.5px hairline border (white ~16%).
 * - Over hero artwork: backdrop blur 16-20px, black ~36% luminance anchor + white ~6%, 1dp hairline with vertical gradient (white 32% top, 10% 1/3, 6% 2/3, 16% bottom).
 * - On plain black page: very subtle faint surface (white ~7%) with 0.5px hairline.
 */
@Composable
fun Modifier.mediaDetailsGlassSurface(
    shape: Shape = ShapeM,
    hazeState: HazeState? = null,
    isOverArtwork: Boolean = false,
    alphaFill: Float = 0.07f
): Modifier {
    val context = LocalContext.current
    val isAmoled = LocalAmoledMode.current
    val uiBlurEnabled = LocalUiBlurEnabled.current
    val canBlur = uiBlurEnabled &&
        !context.isLowEndHardware() &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        isOverArtwork &&
        hazeState != null

    val isLiquidGlass = LocalGlassStyle.current == GlassStyle.LIQUID

    return this
        .clip(shape)
        .then(
            if (canBlur) {
                Modifier.hazeEffect(state = hazeState!!) {
                    backgroundColor = EuthopiarGlassTokens.backdropBaseColor(isAmoled)
                    blurRadius = if (isLiquidGlass) {
                        EuthopiarLiquidGlassTokens.CrystalBlurRadius
                    } else {
                        EuthopiarGlassTokens.AppleFrostBlurRadius
                    }
                    tints = if (isLiquidGlass) {
                        EuthopiarLiquidGlassTokens.crystalHazeTints(
                            isAmoled = isAmoled,
                            variant = LiquidGlassVariant.DARK_CRYSTAL
                        )
                    } else {
                        EuthopiarGlassTokens.appleDarkTints(
                            material = EuthopiarGlassTokens.AppleHazeMaterial.ULTRA_THIN,
                            isAmoled = isAmoled
                        )
                    }
                    noiseFactor = if (isLiquidGlass) 0f else EuthopiarGlassTokens.AppleFrostNoiseFactor
                    fallbackTint = HazeTint(EuthopiarGlassTokens.fallbackFill(isAmoled))
                }
            } else {
                Modifier.background(
                    when {
                        isOverArtwork && isAmoled -> EuthopiarColors.GlassFallbackAmoled
                        isOverArtwork -> Color(0xFF0B0D13).copy(alpha = 0.56f)
                        isLiquidGlass && isAmoled -> EuthopiarLiquidGlassTokens.GlazeAmoled.copy(alpha = 0.44f)
                        isLiquidGlass -> EuthopiarLiquidGlassTokens.GlazeDark.copy(alpha = 0.38f)
                        isAmoled -> EuthopiarColors.SurfaceLow.copy(alpha = (alphaFill + 0.04f).coerceAtMost(0.9f))
                        else -> Color.White.copy(alpha = alphaFill)
                    },
                    shape
                )
            }
        )
        .then(
            if (isLiquidGlass) {
                Modifier.liquidGlassButtonEdgeOverlay(shape = shape, isAmoled = isAmoled)
            } else {
                Modifier.appleFrostedEdgeIllumination(
                    shape = shape,
                    isAmoled = isAmoled,
                    borderWidth = if (isOverArtwork) 0.85.dp else EuthopiarGlassTokens.HairlineWidth,
                    borderColorOverride = if (isOverArtwork) null else EuthopiarGlassTokens.HairlineBorder,
                    showBodySheen = canBlur,
                    showInnerTopGlow = canBlur && isOverArtwork
                )
            }
        )
}

/**
 * Monochromatic Glass Chip (Fix 4):
 * 24dp tall, 8dp radius (not fully rounded), 8dp horizontal padding, 12sp medium white text.
 * No yellow badge, no red tomato, no logos, no colors.
 */
@Composable
fun MediaDetailsGlassChip(
    text: String,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    Box(
        modifier = modifier
            .height(20.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            ).tabularNumbers(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Header circle Back / Close button aligned to Home Header glass tokens.
 */
@Composable
fun MediaDetailsGlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    radius: Dp = 20.dp,
    iconSize: Dp = 20.dp,
    hazeState: HazeState? = null,
    isOverArtwork: Boolean = false
) {
    val reduceMotion = LocalReduceMotion.current
    HeaderGlassActionButton(
        onClickLabel = contentDescription.orEmpty(),
        onClick = onClick,
        modifier = modifier,
        floatingOverArtwork = isOverArtwork,
        hazeState = hazeState,
        reduceMotion = reduceMotion,
        size = size,
        cornerRadius = radius
    ) { pressProgress ->
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.96f),
            modifier = Modifier
                .size(iconSize)
                .liquidButtonIconMotion(
                    pressProgress = pressProgress,
                    nudgeX = if (icon == Icons.AutoMirrored.Filled.ArrowBack) (-2).dp else 0.dp,
                    scaleBoost = 0.16f,
                    reduceMotion = reduceMotion
                )
        )
    }
}

/**
 * 16:9 Backdrop Hero with clean bottom dissolve and ambient trailer player.
 * Dark bottom fade and dark HUD scrim are drawn INSIDE the layer the glass blurs (Fix 3).
 */
@Composable
private fun DetailsBackdropHero(
    backgroundColor: Color,
    backdropUrl: String?,
    title: String,
    trailerUrl: String? = null,
    canPlayTrailer: Boolean = false,
    isMuted: Boolean = true,
    onPlaybackActive: (Boolean) -> Unit = {},
    onPlaybackError: () -> Unit = {},
    onHeroClick: (() -> Unit)? = null,
    showMuteButton: Boolean = false,
    onToggleMute: () -> Unit = {},
    hasFailed: Boolean = false,
    onBack: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val compact = LocalWindowDimensions.current.isCompactHeight
    val heroArtworkHazeState = remember { HazeState() }
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val heroHeight = if (compact) {
            (maxWidth * 0.57f).coerceIn(110.dp, 180.dp)
        } else {
            (maxWidth * 0.64f).coerceIn(180.dp, 340.dp)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight)
                .clipToBounds()
                .background(backgroundColor)
                .then(
                    if (onHeroClick != null) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = stringResource(if (canPlayTrailer) R.string.library_action_pause else R.string.details_trailer),
                            onClick = onHeroClick
                        )
                    } else Modifier
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (showMuteButton) Modifier.hazeSource(state = heroArtworkHazeState) else Modifier)
            ) {
                AppAsyncImage(
                    model = backdropUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    titleForFallback = title,
                    modifier = Modifier.fillMaxSize()
                )
                if (!trailerUrl.isNullOrBlank() && !hasFailed) {
                    AmbientBackdropPlayer(
                        trailerUrl = trailerUrl,
                        canPlay = canPlayTrailer,
                        isMuted = isMuted,
                        onPlaybackActive = onPlaybackActive,
                        onPlaybackError = onPlaybackError,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                // Dissolve the video and artwork into the exact page background.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to Color.Black.copy(alpha = 0.38f),
                                    0.24f to Color.Transparent,
                                    0.53f to Color.Transparent,
                                    0.76f to backgroundColor.copy(alpha = 0.50f),
                                    0.90f to backgroundColor.copy(alpha = 0.92f),
                                    1f to backgroundColor
                                )
                            )
                        )
                )
            }
            if (onBack != null || onClose != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .adaptiveHorizontalSafePadding(baseStart = 8.dp, baseEnd = 8.dp, includeRailClearance = false)
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Box(
                                modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.46f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.onboarding_back), tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    } else Spacer(Modifier.size(48.dp))
                    if (onClose != null) {
                        IconButton(onClick = onClose) {
                            Box(
                                modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.46f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Close, stringResource(R.string.details_close_to_root_desc), tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = showMuteButton,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .adaptiveHorizontalSafePadding(baseEnd = 12.dp, includeRailClearance = false)
                    .padding(bottom = 8.dp)
            ) {
                FrostedMuteButton(
                    isMuted = isMuted,
                    onToggle = onToggleMute,
                    hazeState = heroArtworkHazeState
                )
            }
        }
    }
}

/**
 * Cinematic loading view with content logo (or clean title + calm progress fallback),
 * motion-safe breathing animation, atmospheric backdrop, and escapable back button.
 */
@Composable
private fun MediaDetailsLoadingView(
    title: String?,
    posterUrl: String?,
    logoUrl: String?,
    screenBg: Color,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val cleanTitle = remember(title) { title?.let { sanitizeTitle(it) }.orEmpty() }

    val breatheAlpha: Float
    val breatheScale: Float
    if (reduceMotion) {
        breatheAlpha = 1f
        breatheScale = 1f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "LoadingBreathe")
        breatheAlpha = infiniteTransition.animateFloat(
            initialValue = 0.82f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = EaseInOutCubic),
                repeatMode = RepeatMode.Reverse
            ),
            label = "BreatheAlpha"
        ).value
        breatheScale = infiniteTransition.animateFloat(
            initialValue = 0.985f,
            targetValue = 1.015f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = EaseInOutCubic),
                repeatMode = RepeatMode.Reverse
            ),
            label = "BreatheScale"
        ).value
    }

    val loadingBackdropHaze = remember { HazeState() }

    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = loadingBackdropHaze)
                .background(screenBg)
        ) {
        // 1. Atmospheric Ambient Backdrop (Dimmed & Scrimmed)
        if (!posterUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(posterUrl)
                    .crossfade(250)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.16f },
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                screenBg.copy(alpha = 0.82f),
                                screenBg.copy(alpha = 0.94f),
                                screenBg
                            )
                        )
                    )
            )
        }
        }

        // 2. Optical Center Breathing Content Custom Logo (with title/spinner fallback)
        var isLogoFailed by remember(logoUrl) { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .padding(horizontal = Dimens.spacing32)
                .graphicsLayer {
                    scaleX = breatheScale
                    scaleY = breatheScale
                    alpha = breatheAlpha
                },
            contentAlignment = Alignment.Center
        ) {
            if (!logoUrl.isNullOrBlank() && !isLogoFailed) {
                Box(
                    modifier = Modifier
                        .size(width = 300.dp, height = 130.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.04f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(logoUrl)
                        .crossfade(260)
                        .transformations(TrimTransparentTransformation())
                        .build(),
                    contentDescription = cleanTitle,
                    onError = { isLogoFailed = true },
                    modifier = Modifier
                        .heightIn(min = 40.dp, max = 76.dp)
                        .widthIn(max = 260.dp),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.Center
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacing16)
                ) {
                    if (cleanTitle.isNotBlank()) {
                        Text(
                            text = cleanTitle,
                            style = AppTypography.headlineMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = TextWhite72,
                        trackColor = Color.White.copy(alpha = 0.14f)
                    )
                }
            }
        }

        // 3. Persistent escapable Back Button during slow metadata/provider loads
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = Dimens.spacing8)
                .adaptiveHorizontalSafePadding(baseStart = Dimens.spacing16, includeRailClearance = false)
                .zIndex(10f)
        ) {
            MediaDetailsGlassIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.onboarding_back),
                onClick = onBack,
                hazeState = loadingBackdropHaze,
                size = 40.dp,
                radius = 14.dp,
                iconSize = 20.dp,
                isOverArtwork = true
            )
        }
    }
}

/**
 * Title Header: Clear PNG logo or styled heading title (medium weight, no bold).
 */
@Composable
private fun DetailsIdentityCard(detail: MediaDetail, hazeState: HazeState?) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = sanitizeTitle(detail.title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(4.dp))
        DetailsMetaBlock(detail = detail, hazeState = hazeState)
    }
}

@Composable
private fun MlaDetailsToolbar(
    title: String,
    onBack: () -> Unit,
    onClose: (() -> Unit)?,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .adaptiveHorizontalSafePadding(baseStart = 12.dp, baseEnd = 12.dp, includeRailClearance = false)
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.onboarding_back), tint = Accent)
            }
            Text(
                text = sanitizeTitle(title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (onClose != null) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.details_close_to_root_desc), tint = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun MlaDetailTabs(
    isTv: Boolean,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onBack: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null
) {
    val titles = if (isTv) {
        listOf(R.string.details_episodes, R.string.details_tab_details_cast, R.string.details_tab_more_like_this)
    } else {
        listOf(R.string.details_tab_details_cast, R.string.details_tab_more_like_this)
    }
    Row(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.onboarding_back), tint = TextPrimary)
            }
        }
        titles.forEachIndexed { index, titleRes ->
            val selected = index == selectedTabIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onTabSelected(index) })
                    .tvFocusable(shape = RoundedCornerShape(6.dp))
                    .padding(horizontal = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(titleRes),
                    color = if (selected) Accent else TextSecondary,
                    style = AppTypography.labelMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (selected) {
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .width(32.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(Accent)
                    )
                }
            }
        }
        if (onClose != null) {
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, stringResource(R.string.details_close_to_root_desc), tint = TextSecondary)
            }
        }
    }
}

/**
 * Metadata Block (Fix 4):
 * Line 1: Meta text items (year · seasons/duration · genres)
 * Line 2: One wrapping row directly under the metadata line and above the Play button,
 * containing four plain glass chips: content rating (TV-14), quality (4K), IMDb 7.0, RT 72%.
 * Chips: 24dp tall, 8dp radius, 8dp horizontal padding, 12sp medium white text, 6dp gaps.
 * No yellow badge, no red tomato, no logos, no colors. Hide any chip whose data is missing.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsMetaBlock(
    detail: MediaDetail,
    hazeState: HazeState? = null
) {
    val isLiveTv = detail.type == MediaType.LIVE_TV ||
        detail.url.contains("stremio_type:channel", ignoreCase = true) ||
        detail.url.contains("stremio_type:tv_channel", ignoreCase = true) ||
        detail.url.contains("stremio_type:live", ignoreCase = true)
    val isTv = !isLiveTv && (detail.type == MediaType.TV_SERIES || detail.type == MediaType.ANIME)
    val liveTvLabel = stringResource(R.string.search_type_live_tv)
    val totalSeasons = if (isTv && detail.episodes.isNotEmpty()) {
        detail.episodes.map { it.seasonNumber }.distinct().size
    } else 0
    val seasonsLabel = if (totalSeasons > 1) {
        stringResource(R.string.details_seasons_many, totalSeasons)
    } else if (totalSeasons == 1) {
        stringResource(R.string.details_season_one)
    } else null
    val metaTextItems = remember(detail, isLiveTv, liveTvLabel, seasonsLabel) {
        buildList {
            if (isLiveTv) {
                add(liveTvLabel)
            } else {
                detail.year?.let { if (it > 0) add("$it") }
                val durationOrSeasons = if (isTv && detail.episodes.isNotEmpty()) {
                    seasonsLabel
                } else {
                    detail.duration
                }
                durationOrSeasons?.takeIf { it.isNotBlank() }?.let { add(it) }
            }
            if (detail.genres.isNotEmpty()) {
                add(detail.genres.take(2).joinToString(", "))
            }
        }
    }

    val contentRating = detail.contentRating?.takeIf { it.isNotBlank() }
    val qualityLabel = when {
        detail.episodes.any { it.title.contains("4K", ignoreCase = true) } || detail.title.contains("4K", ignoreCase = true) -> "4K"
        detail.episodes.any { it.title.contains("1080", ignoreCase = true) } || detail.title.contains("1080", ignoreCase = true) -> "1080p"
        else -> null
    }

    val imdbRating = detail.rating?.toDoubleOrNull()?.let { imdbVal ->
        if (imdbVal > 0.0) String.format(java.util.Locale.US, "%.1f", imdbVal) else null
    }
    val rtScore = detail.rottenTomatoesRating?.takeIf { it.isNotBlank() }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Line 1: Metadata line
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacing4),
            modifier = Modifier.fillMaxWidth()
        ) {
            metaTextItems.forEachIndexed { index, item ->
                if (index > 0) {
                    Text(
                        text = "·",
                        style = AppTypography.labelSmall,
                        color = TextWhite54,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
                Text(
                    text = item,
                    style = AppTypography.labelSmall.tabularNumbers(),
                    color = TextWhite54,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }

        // Line 2: One wrapping row directly under the metadata line and above the Play button
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        ) {
            if (!contentRating.isNullOrBlank()) {
                MediaDetailsGlassChip(
                    text = contentRating,
                    hazeState = hazeState
                )
            }
            if (!qualityLabel.isNullOrBlank()) {
                MediaDetailsGlassChip(
                    text = qualityLabel,
                    hazeState = hazeState
                )
            }
            if (!imdbRating.isNullOrBlank()) {
                MediaDetailsGlassChip(
                    text = stringResource(R.string.details_imdb_badge, imdbRating),
                    hazeState = hazeState
                )
            }
            if (!rtScore.isNullOrBlank()) {
                val formattedRt = if (rtScore.endsWith("%")) rtScore else "$rtScore%"
                MediaDetailsGlassChip(
                    text = stringResource(R.string.details_rt_badge, formattedRt),
                    hazeState = hazeState
                )
            }
        }
    }
}

/** Playback and watchlist controls, followed by secondary title actions and resume progress. */
@Composable
private fun DetailsActionBlock(
    detail: MediaDetail,
    targetEpisode: EpisodeItem?,
    latestPlayback: PlaybackHistoryEntity?,
    isInWatchlist: Boolean,
    watchlistStatus: String? = null,
    isInPlaylist: Boolean = false,
    downloads: List<DownloadItem> = emptyList(),
    hasStreamEngine: Boolean = true,
    onPlay: () -> Unit,
    onWatchlist: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onTrailer: (() -> Unit)? = null,
    onPlaylist: (() -> Unit)? = null,
    onPlayOnTv: (() -> Unit)? = null,
    isTvConnected: Boolean = false,
    hazeState: HazeState? = null,
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val isLiveTv = detail.type == MediaType.LIVE_TV ||
        detail.url.contains("stremio_type:channel", ignoreCase = true) ||
        detail.url.contains("stremio_type:tv_channel", ignoreCase = true) ||
        detail.url.contains("stremio_type:live", ignoreCase = true)
    val isTv = !isLiveTv && (detail.type == MediaType.TV_SERIES || detail.type == MediaType.ANIME || detail.episodes.isNotEmpty())
    val actionState = remember(latestPlayback, detail.type) {
        PlaybackTargetHelper.resolveActionState(latestPlayback, detail.type)
    }

    val playFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val windowDimensions = rememberWindowDimensions()

    LaunchedEffect(windowDimensions.isTV, detail.id) {
        if (windowDimensions.isTV) {
            kotlinx.coroutines.delay(120)
            try {
                playFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    val mediaDownload = remember(downloads, detail.id, detail.title) {
        downloads.firstOrNull {
            (it.mediaId == detail.id || it.title.equals(detail.title, ignoreCase = true)) && it.episodeId == null
        }
    }

    val seriesDownloads = remember(downloads, detail.id, detail.title, detail.episodes) {
        if (!isTv) emptyList()
        else downloads.filter { item ->
            item.mediaId == detail.id ||
            item.title.contains(detail.title, ignoreCase = true) ||
            detail.episodes.any { ep -> ep.id == item.episodeId }
        }
    }

    val activeDownloadingEp = remember(seriesDownloads) {
        seriesDownloads.firstOrNull { it.state == DownloadState.DOWNLOADING || it.state == DownloadState.QUEUED }
    }
    val activePausedEp = remember(seriesDownloads) {
        seriesDownloads.firstOrNull { it.state == DownloadState.PAUSED }
    }
    val activeFailedEp = remember(seriesDownloads) {
        seriesDownloads.firstOrNull { it.state == DownloadState.FAILED }
    }
    val targetEpDownload = remember(seriesDownloads, targetEpisode) {
        if (targetEpisode == null) null
        else seriesDownloads.firstOrNull {
            it.episodeId == targetEpisode.id ||
            (it.seasonNumber == targetEpisode.seasonNumber && it.episodeNumber == targetEpisode.episodeNumber)
        }
    }

    val (resolvedDownloadState, resolvedProgressFraction) = remember(
        isTv, mediaDownload, seriesDownloads, activeDownloadingEp, activePausedEp, activeFailedEp, targetEpDownload
    ) {
        if (isTv) {
            when {
                activeDownloadingEp != null -> {
                    val p = (activeDownloadingEp.progressPercentage / 100f).coerceIn(0f, 1f)
                    DownloadState.DOWNLOADING to p
                }
                activePausedEp != null -> {
                    val p = (activePausedEp.progressPercentage / 100f).coerceIn(0f, 1f)
                    DownloadState.PAUSED to p
                }
                targetEpDownload != null -> {
                    val p = (targetEpDownload.progressPercentage / 100f).coerceIn(0f, 1f)
                    targetEpDownload.state to p
                }
                activeFailedEp != null -> {
                    DownloadState.FAILED to 0f
                }
                seriesDownloads.isNotEmpty() && seriesDownloads.all { it.state == DownloadState.COMPLETED } -> {
                    DownloadState.COMPLETED to 1f
                }
                else -> null to 0f
            }
        } else {
            if (mediaDownload != null) {
                val p = (mediaDownload.progressPercentage / 100f).coerceIn(0f, 1f)
                mediaDownload.state to p
            } else {
                null to 0f
            }
        }
    }

    val isDownloading = resolvedDownloadState == DownloadState.DOWNLOADING || resolvedDownloadState == DownloadState.QUEUED
    val isPaused = resolvedDownloadState == DownloadState.PAUSED
    val isDownloaded = resolvedDownloadState == DownloadState.COMPLETED
    val isDownloadFailed = resolvedDownloadState == DownloadState.FAILED

    val downloadLabel = when {
        isDownloaded -> stringResource(R.string.details_downloaded)
        isDownloading -> stringResource(R.string.details_downloading)
        isPaused -> stringResource(R.string.library_status_paused)
        isDownloadFailed -> stringResource(R.string.action_retry)
        else -> stringResource(R.string.details_download)
    }
    val downloadIcon = when {
        isDownloaded -> Icons.Outlined.Check
        isDownloading -> LucideIcons.Pause
        isPaused -> LucideIcons.Play
        isDownloadFailed -> Icons.Outlined.Refresh
        else -> Icons.Outlined.Download
    }

    val handleDownloadClick: () -> Unit = {
        val downloadRepo = DownloadRepository.getInstance(context)
        when {
            isLiveTv -> {
                onShowMessage(context.getString(R.string.details_live_no_download))
            }
            isDownloading -> {
                val activeItem = if (isTv) activeDownloadingEp else mediaDownload
                if (activeItem != null) downloadRepo.pauseDownload(activeItem.id)
            }
            isPaused -> {
                val pausedItem = if (isTv) (activePausedEp ?: targetEpDownload) else mediaDownload
                if (pausedItem != null) downloadRepo.resumeDownload(pausedItem.id)
            }
            isDownloadFailed -> {
                val failedItem = if (isTv) (activeFailedEp ?: targetEpDownload) else mediaDownload
                if (failedItem != null) downloadRepo.resumeDownload(failedItem.id) else onDownload()
            }
            isDownloaded -> {
                onShowMessage(context.getString(R.string.details_already_downloaded))
            }
            else -> onDownload()
        }
    }

    val primaryLabel = if (isLiveTv) {
        stringResource(R.string.playback_watch_live)
    } else {
        actionState.localizedLabel()
    }
    val watchlistLabel = when {
        !isInWatchlist -> stringResource(R.string.hero_add_to_watchlist)
        watchlistStatus == "WATCHING" -> stringResource(R.string.details_status_watching)
        watchlistStatus == "COMPLETED" -> stringResource(R.string.details_status_completed)
        watchlistStatus == "TO_BE_WATCHED" -> stringResource(R.string.details_status_to_watch)
        else -> stringResource(R.string.details_status_saved)
    }
    val trailerLabel = stringResource(R.string.details_trailer)
    val playlistLabel = stringResource(R.string.details_playlist)
    val shareLabel = stringResource(R.string.details_share)
    val tvLabel = stringResource(if (isTvConnected) R.string.details_on_tv else R.string.details_tv)
    val actions = buildList {
        onTrailer?.let {
            add(DetailAction(Icons.Outlined.Movie, trailerLabel, it))
        }
        add(DetailAction(
            icon = downloadIcon,
            label = downloadLabel,
            onClick = handleDownloadClick,
            active = isDownloaded || isDownloading || isPaused,
            progress = if (isDownloading || isPaused) resolvedProgressFraction else null,
            downloading = isDownloading
        ))
        onPlaylist?.let {
            add(DetailAction(Icons.Outlined.PlaylistAdd, playlistLabel, it, isInPlaylist))
        }
        add(DetailAction(Icons.Outlined.Share, shareLabel, onShare))
        onPlayOnTv?.let {
            add(DetailAction(
                icon = if (isTvConnected) Icons.Outlined.CastConnected else Icons.Outlined.Tv,
                label = tvLabel,
                onClick = it,
                active = isTvConnected
            ))
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        MlaPlaybackActions(
            playLabel = primaryLabel,
            watchlistLabel = watchlistLabel,
            inWatchlist = isInWatchlist,
            onPlay = onPlay,
            onWatchlist = onWatchlist,
            playModifier = Modifier.focusRequester(playFocusRequester),
            hasStreamEngine = hasStreamEngine
        )

        if (!isLiveTv && actionState is PlaybackActionState.Resume) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ProgressBarThin(
                    progress = actionState.progress,
                    modifier = Modifier.weight(1f),
                    color = Accent,
                    trackColor = Color.White.copy(alpha = 0.14f)
                )
                Text(
                    text = stringResource(R.string.hero_minutes_left, actionState.minutesLeft),
                    style = AppTypography.timeLabel,
                    color = TextSecondary
                )
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = minOf(actions.size, (maxWidth.value / 58f).toInt().coerceAtLeast(2))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                actions.chunked(columns).forEach { group ->
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        group.forEach { action ->
                            ActionButtonItem(action, modifier = Modifier.weight(1f))
                        }
                        repeat(columns - group.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private data class DetailAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
    val active: Boolean = false,
    val progress: Float? = null,
    val downloading: Boolean = false
)

@Composable
private fun ActionButtonItem(action: DetailAction, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(6.dp)
    val tint = if (action.active) Accent else TextSecondary
    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(role = Role.Button, onClick = action.onClick)
            .tvFocusable(shape = shape)
            .padding(horizontal = 2.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (action.progress != null) {
            Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                if (action.downloading && action.progress <= 0.001f) {
                    CircularProgressIndicator(
                        modifier = Modifier.fillMaxSize(),
                        color = Accent,
                        strokeWidth = 2.dp
                    )
                } else {
                    CircularProgressIndicator(
                        progress = { action.progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxSize(),
                        color = Accent,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        strokeWidth = 2.dp
                    )
                }
                Icon(action.icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
            }
        } else {
            Icon(action.icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Text(
            text = action.label,
            style = AppTypography.labelSmall.copy(fontSize = 11.sp, lineHeight = 13.sp),
            color = if (action.active) Accent else TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Expandable Synopsis Block (medium font weight, no bold).
 */
@Composable
private fun ExpandableOverview(overview: String?) {
    if (overview.isNullOrBlank()) return
    val reduceMotion = LocalReduceMotion.current
    var expanded by remember(overview) { mutableStateOf(false) }
    var canExpand by remember(overview) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.details_overview),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Accent
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = overview,
            style = AppTypography.bodyLarge,
            color = TextWhite72,
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { textLayoutResult ->
                if (!expanded) {
                    canExpand = textLayoutResult.hasVisualOverflow || textLayoutResult.lineCount > 3
                }
            },
            modifier = Modifier.animateContentSize(
                animationSpec = if (reduceMotion) snap() else EuthopiarMotionTokens.SpringAccordionSize
            )
        )
        if (canExpand) {
            Box(
                modifier = Modifier
                    .heightIn(min = Dimens.minTouchTarget)
                    .pressable { expanded = !expanded },
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = stringResource(if (expanded) R.string.details_less else R.string.details_more),
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            }
        }
    }
}

/**
 * Details Tabs: Episodes, Details & Cast, More Like This (Fix 7).
 * Transparent background on black page, 0.5px hairline underneath.
 */
@Composable
private fun DetailsTabsContent(
    detail: MediaDetail,
    isTv: Boolean,
    selectedSeason: Int,
    castMembers: List<CastMember>,
    episodePlaybackMap: Map<Pair<Int, Int>, PlaybackHistoryEntity>,
    downloads: List<DownloadItem> = emptyList(),
    onSelectSeason: () -> Unit,
    onPlayEpisode: (EpisodeItem) -> Unit,
    onDownloadEpisode: (EpisodeItem) -> Unit,
    onToggleWatched: (EpisodeItem) -> Unit,
    onNavigateToMedia: ((MediaItem) -> Unit)?,
    onAddToPlaylistEpisode: (EpisodeItem) -> Unit = {},
    onAddToPlaylistMedia: ((MediaItem) -> Unit)? = null,
    isTvConnected: Boolean = false,
    connectedTvName: String? = null,
    onPlayOnTvEpisode: ((EpisodeItem) -> Unit)? = null,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    hazeState: HazeState? = null,
    isTabRowVisible: Boolean = true,
    displayedEpisodes: List<EpisodeItem> = emptyList(),
    totalEpisodesCount: Int = 0,
    chunkCount: Int = 1,
    selectedChunkIndex: Int = 0,
    chunkSize: Int = 20,
    onSelectChunk: (Int) -> Unit = {},
    onScrollToEpisodesHeader: (() -> Unit)? = null,
    renderEpisodes: Boolean = false,
    batchDownloadState: BatchDownloadState = BatchDownloadState(),
    onOpenBatchDownload: (() -> Unit)? = null,
) {
    val episodesTabTitle = stringResource(R.string.details_episodes)
    val detailsCastTabTitle = stringResource(R.string.details_tab_details_cast)
    val moreLikeThisTabTitle = stringResource(R.string.details_tab_more_like_this)
    val tabTitles = if (isTv) {
        listOf(episodesTabTitle, detailsCastTabTitle, moreLikeThisTabTitle)
    } else {
        listOf(detailsCastTabTitle, moreLikeThisTabTitle)
    }

    val episodeDownloadMap = remember(downloads, detail.id, detail.title) {
        val byId = HashMap<String, DownloadItem>()
        val bySeasonEp = HashMap<Pair<Int, Int>, DownloadItem>()
        for (d in downloads) {
            if (d.episodeId != null) byId[d.episodeId] = d
            if (d.seasonNumber != null && d.episodeNumber != null &&
                (d.mediaId == detail.id || d.title.contains(detail.title, ignoreCase = true))
            ) {
                bySeasonEp[d.seasonNumber to d.episodeNumber] = d
            }
        }
        byId to bySeasonEp
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (isTabRowVisible) {
            MlaDetailTabs(isTv, selectedTabIndex, onTabSelected)
        }

        Spacer(modifier = Modifier.height(8.dp))

        val reduceMotion = LocalReduceMotion.current
        val density = LocalDensity.current
        val slideOffsetPx = with(density) { 6.dp.roundToPx() }
        val safeSelectedIndex = selectedTabIndex.coerceIn(0, tabTitles.lastIndex.coerceAtLeast(0))
        val tabSnackbarController = LocalSnackbarController.current
        AnimatedContent(
            targetState = safeSelectedIndex,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    val slideDirection = if (targetState >= initialState) 1 else -1
                    (fadeIn(tween(180)) + slideInHorizontally(tween(180)) { slideOffsetPx * slideDirection })
                        .togetherWith(fadeOut(tween(140)) + slideOutHorizontally(tween(140)) { -slideOffsetPx * slideDirection })
                }
            },
            label = "tabContentAnim"
        ) { tabIdx ->
            val episodesIdx = if (isTv) 0 else -1
            val detailsIdx = if (isTv) 1 else 0
            val recsIdx = if (isTv) 2 else 1
            when (tabIdx) {
                episodesIdx -> {
                    // Rendered here for tablet two-column layout. On phone, LazyColumn virtualizes below tabs_content.
                    if (renderEpisodes || displayedEpisodes.isNotEmpty() || totalEpisodesCount > 0) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            var expandedEpId by remember(selectedSeason, selectedChunkIndex) { mutableStateOf<String?>(null) }
                            EpisodesTabContent(
                                selectedSeason = selectedSeason,
                                episodeCount = totalEpisodesCount,
                                onSelectSeason = onSelectSeason,
                                hazeState = hazeState,
                                chunkCount = chunkCount,
                                selectedChunkIndex = selectedChunkIndex,
                                chunkSize = chunkSize,
                                onSelectChunk = onSelectChunk,
                                batchDownloadState = batchDownloadState,
                                onOpenBatchDownload = onOpenBatchDownload
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            if (displayedEpisodes.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.details_no_episodes_season),
                                        style = TextStyle(
                                            fontFamily = AppFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Normal,
                                            color = Color.White.copy(alpha = 0.50f)
                                        )
                                    )
                                }
                            } else {
                                displayedEpisodes.forEachIndexed { index, episode ->
                                    val playback = episodePlaybackMap[episode.seasonNumber to episode.episodeNumber]
                                    val progress = if (playback != null && playback.durationMs > 0) {
                                        (playback.currentPositionMs.toFloat() / playback.durationMs.toFloat()).coerceIn(0f, 1f)
                                    } else 0f
                                    val isWatched = playback?.isCompleted == true || (playback != null && playback.durationMs > 0 && playback.currentPositionMs >= (playback.durationMs * 0.9f).toLong())
                                    val isExpanded = expandedEpId == episode.id
                                    val epDownload = episodeDownloadMap.first[episode.id] ?: episodeDownloadMap.second[episode.seasonNumber to episode.episodeNumber]
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                    ) {
                                        EpisodeRowItem(
                                            episode = episode,
                                            detail = detail,
                                            progress = progress,
                                            isWatched = isWatched,
                                            isExpanded = isExpanded,
                                            downloadItem = epDownload,
                                            staggerIndex = index,
                                            hazeState = hazeState,
                                            onRowClick = {
                                                expandedEpId = if (isExpanded) null else episode.id
                                            },
                                            onPlayClick = { onPlayEpisode(episode) },
                                            onDownloadClick = { onDownloadEpisode(episode) },
                                            onToggleWatched = { onToggleWatched(episode) },
                                            onAddToPlaylist = { onAddToPlaylistEpisode(episode) },
                                            isTvConnected = isTvConnected,
                                            connectedTvName = connectedTvName,
                                            onPlayOnTvEpisode = onPlayOnTvEpisode?.let { handler -> { handler(episode) } },
                                            onShowMessage = { tabSnackbarController.show(it) }
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(0.5.dp)
                                                .background(Color.White.copy(alpha = 0.14f))
                                        )
                                    }
                                }

                                if (chunkCount > 1) {
                                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                        EpisodesPaginationButtons(
                                            safeChunkIndex = selectedChunkIndex,
                                            chunkCount = chunkCount,
                                            chunkSize = chunkSize,
                                            totalEpisodes = totalEpisodesCount,
                                            hazeState = hazeState,
                                            onSelectChunk = onSelectChunk,
                                            onScrolled = {
                                                onScrollToEpisodesHeader?.invoke()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                detailsIdx -> {
                    DetailsMetaTabContent(
                        detail = detail,
                        castMembers = castMembers
                    )
                }
                recsIdx -> {
                    RecommendationsTabContent(
                        recommendations = detail.recommendations,
                        onNavigateToMedia = onNavigateToMedia,
                        onAddToPlaylistMedia = onAddToPlaylistMedia,
                    )
                }
            }
        }
    }
}

/**
 * Episodes Tab Content (Fix 6):
 * - Season dropdown: 34dp tall visually (48dp tap target), 12dp radius, 13sp text, outline chevron icon.
 * - Right side: episode count for selected season in 11sp muted.
 * - Hairline under season control row.
 * - Episode rows: 104x60dp thumbnail (10dp radius, 0.5px hairline border, 2dp progress bar, tiny outline check when watched).
 * - Title: 15sp, Medium weight (not bold), single line with ellipsis.
 * - Description: 12sp, white 62%, line height 1.4, clamped to 2 lines, smooth expand/collapse.
 * - Glass download tile (32x32dp, 11dp radius, 16dp icon) + 40dp overflow menu.
 * - Hairline between every row and after the last one. Vertical padding 12dp.
 */
@Composable
private fun EpisodesTabContent(
    selectedSeason: Int,
    episodeCount: Int,
    onSelectSeason: () -> Unit,
    hazeState: HazeState? = null,
    chunkCount: Int = 1,
    selectedChunkIndex: Int = 0,
    chunkSize: Int = 20,
    onSelectChunk: (Int) -> Unit = {},
    batchDownloadState: BatchDownloadState = BatchDownloadState(),
    onOpenBatchDownload: (() -> Unit)? = null
) {
    val reduceMotion = LocalReduceMotion.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        val isCompactHeader = maxWidth < 340.dp
        Column(modifier = Modifier.fillMaxWidth()) {
            // Season control row — FlowRow cleanly prevents collision on narrow horizontal split panes
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                // Glass dropdown
                val dropdownInteractionSource = remember { MutableInteractionSource() }
                val isDropdownPressed by dropdownInteractionSource.collectIsPressedAsState()
                val dropdownHaptic = LocalHapticFeedback.current
                val dropdownScale by animateFloatAsState(
                    targetValue = if (isDropdownPressed && !reduceMotion) 0.96f else 1f,
                    animationSpec = if (reduceMotion) snap() else EuthopiarMotionTokens.SpringPress,
                    label = "dropdownScale"
                )

                Box(
                    modifier = Modifier
                        .height(Dimens.minTouchTarget)
                        .graphicsLayer {
                            scaleX = dropdownScale
                            scaleY = dropdownScale
                        }
                        .clickable(
                            interactionSource = dropdownInteractionSource,
                            indication = null,
                            role = Role.Button,
                            onClickLabel = "Select season, currently Season $selectedSeason",
                            onClick = {
                                try {
                                    dropdownHaptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                } catch (_: Throwable) {}
                                onSelectSeason()
                            }
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .mediaDetailsGlassSurface(
                                shape = ShapeM,
                                hazeState = hazeState,
                                alphaFill = 0.08f
                            )
                            .padding(horizontal = Dimens.spacing12),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing4)
                        ) {
                            AnimatedContent(
                                targetState = selectedSeason,
                                transitionSpec = {
                                    if (reduceMotion) fadeIn(snap()) togetherWith fadeOut(snap())
                                    else fadeIn(tween(Motion.DurationFast)) togetherWith fadeOut(tween(Motion.DurationFast))
                                },
                                label = "seasonLabelCrossfade"
                            ) { s ->
                                Text(
                                    text = stringResource(R.string.details_season_number, s),
                                    style = TextStyle(
                                        fontFamily = AppFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    ).tabularNumbers(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextPrimary.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = episodeCount,
                    transitionSpec = {
                        if (reduceMotion) fadeIn(snap()) togetherWith fadeOut(snap())
                        else fadeIn(tween(Motion.DurationFast)) togetherWith fadeOut(tween(Motion.DurationFast))
                    },
                    label = "epCountCrossfade"
                ) { count ->
                    Text(
                        text = if (onOpenBatchDownload != null) {
                            if (count == 1) {
                                stringResource(R.string.details_ep_one_short)
                            } else {
                                stringResource(R.string.details_ep_many_short, count)
                            }
                        } else {
                            if (count == 1) {
                                stringResource(R.string.details_episodes_one)
                            } else {
                                stringResource(R.string.details_episodes_many, count)
                            }
                        },
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = TextWhite54
                        ).tabularNumbers(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (onOpenBatchDownload != null) {
                val batchInteractionSource = remember { MutableInteractionSource() }
                val isBatchPressed by batchInteractionSource.collectIsPressedAsState()
                val batchHaptic = LocalHapticFeedback.current
                val batchScale by animateFloatAsState(
                    targetValue = if (isBatchPressed && !reduceMotion) 0.96f else 1f,
                    animationSpec = if (reduceMotion) snap() else EuthopiarMotionTokens.SpringPress,
                    label = "batchDownloadScale"
                )

                val downloadMultipleDesc = stringResource(R.string.details_download_multiple_desc)
                Box(
                    modifier = Modifier
                        .height(Dimens.minTouchTarget)
                        .graphicsLayer {
                            scaleX = batchScale
                            scaleY = batchScale
                        }
                        .clickable(
                            interactionSource = batchInteractionSource,
                            indication = null,
                            role = Role.Button,
                            onClickLabel = downloadMultipleDesc,
                            onClick = {
                                try {
                                    batchHaptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                } catch (_: Throwable) {}
                                onOpenBatchDownload()
                            }
                        ),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .mediaDetailsGlassSurface(
                                shape = ShapeM,
                                hazeState = hazeState,
                                alphaFill = 0.08f
                            )
                            .padding(horizontal = Dimens.spacing12),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing4)
                        ) {
                            if (batchDownloadState.isRunning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(13.dp),
                                    strokeWidth = 1.75.dp,
                                    color = TextPrimary,
                                    trackColor = Color.White.copy(alpha = 0.2f)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Download,
                                    contentDescription = null,
                                    tint = TextPrimary.copy(alpha = 0.90f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = if (batchDownloadState.isRunning && batchDownloadState.totalCount > 0) {
                                    stringResource(
                                        R.string.details_resolving_count,
                                        batchDownloadState.processedCount,
                                        batchDownloadState.totalCount
                                    )
                                } else if (batchDownloadState.isRunning) {
                                    stringResource(R.string.details_resolving)
                                } else if (isCompactHeader) {
                                    stringResource(R.string.details_download_all)
                                } else {
                                    stringResource(R.string.details_download_episodes)
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = AppFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                ).tabularNumbers()
                            )
                        }
                    }
                }
            }
        }

        // Frosted range pills for seasons with > 20 episodes
        if (chunkCount > 1) {
            Spacer(modifier = Modifier.height(Dimens.spacing4))
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dimens.spacing4),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
            ) {
                items(chunkCount) { chunkIdx ->
                    val startEp = chunkIdx * chunkSize + 1
                    val endEp = minOf((chunkIdx + 1) * chunkSize, episodeCount)
                    val isSelected = chunkIdx == selectedChunkIndex
                    val pillLabel = "Episodes $startEp–$endEp"

                    Box(
                        modifier = Modifier
                            .heightIn(min = Dimens.minTouchTarget)
                            .mediaDetailsGlassSurface(
                                shape = ShapeM,
                                hazeState = hazeState,
                                alphaFill = if (isSelected) 0.22f else 0.08f
                            )
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        width = Dimens.HairlineWidth,
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.60f),
                                                Color.White.copy(alpha = 0.20f)
                                            )
                                        ),
                                        shape = ShapeM
                                    )
                                } else Modifier
                            )
                            .pressable {
                                onSelectChunk(chunkIdx)
                            }
                            .padding(horizontal = Dimens.spacing12, vertical = Dimens.spacing8),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pillLabel,
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) TextPrimary else TextWhite72
                            ).tabularNumbers(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Hairline under season control row (0.5dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.HairlineWidth)
                .background(EuthopiarGlassTokens.HairlineDivider)
        )

        Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
internal fun EpisodesPaginationButtons(
    safeChunkIndex: Int,
    chunkCount: Int,
    chunkSize: Int,
    totalEpisodes: Int,
    hazeState: HazeState? = null,
    onSelectChunk: (Int) -> Unit,
    onScrolled: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (chunkCount <= 1) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (safeChunkIndex > 0) {
            val prevStart = (safeChunkIndex - 1) * chunkSize + 1
            val prevEnd = safeChunkIndex * chunkSize
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(Dimens.minTouchTarget)
                    .mediaDetailsGlassSurface(
                        shape = ShapeM,
                        hazeState = hazeState,
                        alphaFill = 0.08f
                    )
                    .pressable {
                        onSelectChunk(safeChunkIndex - 1)
                        onScrolled()
                    }
                    .padding(horizontal = Dimens.spacing12),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.details_prev_episodes_range, prevStart, prevEnd),
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        ).tabularNumbers(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (safeChunkIndex < chunkCount - 1) {
            val nextStart = (safeChunkIndex + 1) * chunkSize + 1
            val nextEnd = minOf((safeChunkIndex + 2) * chunkSize, totalEpisodes)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(Dimens.minTouchTarget)
                    .mediaDetailsGlassSurface(
                        shape = ShapeM,
                        hazeState = hazeState,
                        alphaFill = 0.12f
                    )
                    .border(
                        width = Dimens.HairlineWidth,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.45f),
                                Color.White.copy(alpha = 0.15f)
                            )
                        ),
                        shape = ShapeM
                    )
                    .pressable {
                        onSelectChunk(safeChunkIndex + 1)
                        onScrolled()
                    }
                    .padding(horizontal = Dimens.spacing12),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                ) {
                    Text(
                        text = stringResource(R.string.details_next_episodes_range, nextStart, nextEnd),
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        ).tabularNumbers(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EpisodeRowItem(
    episode: EpisodeItem,
    detail: MediaDetail,
    progress: Float,
    isWatched: Boolean,
    isExpanded: Boolean,
    downloadItem: DownloadItem? = null,
    staggerIndex: Int,
    hazeState: HazeState?,
    onRowClick: () -> Unit,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onToggleWatched: () -> Unit,
    onAddToPlaylist: () -> Unit,
    isTvConnected: Boolean = false,
    connectedTvName: String? = null,
    onPlayOnTvEpisode: (() -> Unit)? = null,
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val rowInteractionSource = remember { MutableInteractionSource() }
    val isRowPressed by rowInteractionSource.collectIsPressedAsState()

    val rowScale by animateFloatAsState(
        targetValue = if (isRowPressed && !reduceMotion) 0.96f else 1f,
        animationSpec = if (reduceMotion) snap() else EuthopiarMotionTokens.SpringPress,
        label = "epRowScale"
    )

    var showOptions by remember { mutableStateOf(false) }

    // Stagger animation for first 8 rows on enter
    val enterAnimProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(episode.id) {
        if (!reduceMotion && staggerIndex < 8) {
            delay(staggerIndex * Motion.DurationStaggerStep.toLong())
            enterAnimProgress.animateTo(1f, animationSpec = tween(Motion.DurationEnter, easing = Motion.EaseOutQuint))
        } else {
            enterAnimProgress.snapTo(1f)
        }
    }

    // 80ms delayed fade for expanded description
    val descFadeAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0.85f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            tween(
                durationMillis = if (isExpanded) Motion.DurationFast else Motion.DurationExit,
                delayMillis = if (isExpanded) 80 else 0,
                easing = Motion.EaseOutQuint
            )
        },
        label = "descFadeAnim"
    )

    // Episode download state
    val epDownloadState = downloadItem?.state
    val epDownloadProgress = if (downloadItem != null && downloadItem.progressPercentage > 0f) {
        (downloadItem.progressPercentage / 100f).coerceIn(0f, 1f)
    } else 0f
    val isEpDownloading = epDownloadState == DownloadState.DOWNLOADING || epDownloadState == DownloadState.QUEUED
    val isEpPaused = epDownloadState == DownloadState.PAUSED
    val isEpDownloaded = epDownloadState == DownloadState.COMPLETED
    val isEpDownloadFailed = epDownloadState == DownloadState.FAILED

    val animatedEpProgress by animateFloatAsState(
        targetValue = epDownloadProgress,
        animationSpec = if (reduceMotion) snap() else tween(Motion.DurationEnter, easing = Motion.EaseOutQuint),
        label = "epProgress"
    )

    val epDownloadIcon = when {
        isEpDownloaded -> Icons.Outlined.Check
        isEpDownloadFailed -> Icons.Outlined.Refresh
        else -> Icons.Outlined.Download
    }

    // Clean title to avoid "1. 1. Title" or duplicate numbering
    val rawTitle = episode.title.trim()
    val episodeNumberFallback = stringResource(R.string.details_episode_number, episode.episodeNumber)
    val displayTitle = remember(episode.episodeNumber, rawTitle, episodeNumberFallback) {
        if (rawTitle.matches(Regex("""^(?:Episode\s+)?${episode.episodeNumber}[:.\s\-]+.*""", RegexOption.IGNORE_CASE))) {
            rawTitle
        } else if (rawTitle.isBlank()) {
            episodeNumberFallback
        } else {
            "${episode.episodeNumber}. $rawTitle"
        }
    }

    val window = rememberWindowDimensions()
    val isNarrowRow = window.widthDp < 400.dp || (window.isWideViewport && window.widthDp < 840.dp)
    val thumbWidth = if (isNarrowRow) 84.dp else 104.dp
    val thumbHeight = if (isNarrowRow) 48.dp else 60.dp
    val thumbGap = if (isNarrowRow) Dimens.spacing8 else Dimens.spacing12
    val actionsGap = if (isNarrowRow) Dimens.spacing2 else Dimens.spacing4
    val downloadTapWidth = Dimens.minTouchTarget
    val overflowTapWidth = Dimens.minTouchTarget

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = rowScale
                scaleY = rowScale
                val enterP = enterAnimProgress.value
                translationY = (1f - enterP) * 10f
                alpha = enterP
            }
            .clip(RoundedCornerShape(6.dp))
            .background(if (isRowPressed || isExpanded) Accent.copy(alpha = 0.06f) else Color.Transparent)
            .clickable(
                interactionSource = rowInteractionSource,
                indication = null,
                onClick = onRowClick
            )
            .padding(horizontal = 3.dp, vertical = 7.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Thumbnail: responsive up to 104x60dp, 10dp radius, with a 0.5px hairline border
                val playEpDesc = stringResource(R.string.details_play_episode_desc, episode.episodeNumber)
                Box(
                    modifier = Modifier
                        .size(width = thumbWidth, height = thumbHeight)
                        .clip(RoundedCornerShape(10.dp))
                        .border(0.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                        .background(Color(0xFF0F101A))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = playEpDesc,
                            onClick = onPlayClick
                        )
                ) {
                    AppAsyncImage(
                        model = episode.thumbnail ?: detail.backdropUrl ?: detail.posterUrl,
                        contentDescription = episode.title,
                        contentScale = ContentScale.Crop,
                        titleForFallback = stringResource(R.string.details_episode_fallback_short, episode.episodeNumber),
                        modifier = Modifier.fillMaxSize()
                    )

                    // 2 dp white progress line runs along bottom edge
                    if (progress > 0f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth(progress)
                                .height(3.dp)
                                .background(Accent)
                        )
                    }

                    // Watched indicator: crisp frosted check chip (zero per-row Haze GPU blur)
                    if (isWatched) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(18.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xB80E1017))
                                .border(0.5.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = stringResource(R.string.details_watched_desc),
                                tint = Accent,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(thumbGap))

                // Title and Description
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = displayTitle,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = if (isNarrowRow) 14.sp else 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isWatched) TextWhite72 else TextPrimary
                        ).tabularNumbers(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    val epDuration = episode.duration
                    if (!epDuration.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = epDuration,
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color.White.copy(alpha = if (isWatched) 0.50f else 0.60f)
                            ).tabularNumbers(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val epDescription = episode.description
                    if (!epDescription.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = epDescription,
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 16.8.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color.White.copy(alpha = (if (isWatched) 0.50f else 0.62f) * if (isExpanded) descFadeAlpha else 1f)
                            ),
                            maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.animateContentSize(
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = 400f)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(actionsGap))

                if (isTvConnected && onPlayOnTvEpisode != null) {
                    Box(
                        modifier = Modifier
                            .size(width = 40.dp, height = 48.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button,
                                onClickLabel = "Play episode on ${connectedTvName ?: "mla TV"}",
                                onClick = onPlayOnTvEpisode
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .mediaDetailsGlassSurface(
                                    shape = RoundedCornerShape(11.dp),
                                    hazeState = hazeState,
                                    alphaFill = 0.12f
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CastConnected,
                                contentDescription = "Play on TV",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Right side: glass download tile (32 by 32 dp, 11 dp radius, outline icon at 16 dp)
                val handleEpDownloadClick: () -> Unit = {
                    val downloadRepo = DownloadRepository.getInstance(context)
                    when {
                        isEpDownloading && downloadItem != null -> downloadRepo.pauseDownload(downloadItem.id)
                        isEpPaused && downloadItem != null -> downloadRepo.resumeDownload(downloadItem.id)
                        isEpDownloadFailed && downloadItem != null -> downloadRepo.resumeDownload(downloadItem.id)
                        isEpDownloaded -> {
                            onShowMessage(context.getString(R.string.details_episode_downloaded_msg))
                        }
                        else -> onDownloadClick()
                    }
                }

                val epDownloadA11yLabel = when {
                    isEpDownloaded -> stringResource(R.string.details_episode_downloaded_desc)
                    isEpDownloading -> stringResource(R.string.details_episode_downloading_pct, (animatedEpProgress * 100).toInt())
                    isEpPaused -> stringResource(R.string.details_episode_paused_pct, (animatedEpProgress * 100).toInt())
                    isEpDownloadFailed -> stringResource(R.string.details_episode_retry_desc)
                    else -> stringResource(R.string.details_episode_download_desc)
                }

                Box(
                    modifier = Modifier
                        .size(width = downloadTapWidth, height = 48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = epDownloadA11yLabel,
                            onClick = handleEpDownloadClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .mediaDetailsGlassSurface(
                                shape = RoundedCornerShape(11.dp),
                                hazeState = hazeState,
                                alphaFill = if (isEpDownloaded) 0.16f else 0.08f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isEpDownloading) {
                            Box(contentAlignment = Alignment.Center) {
                                if (epDownloadProgress <= 0.001f) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 1.75.dp,
                                        color = Color.White,
                                        trackColor = Color.White.copy(alpha = 0.20f),
                                        strokeCap = StrokeCap.Round
                                    )
                                } else {
                                    CircularProgressIndicator(
                                        progress = { animatedEpProgress.coerceAtLeast(0.04f) },
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 1.75.dp,
                                        color = Color.White,
                                        trackColor = Color.White.copy(alpha = 0.20f),
                                        strokeCap = StrokeCap.Round
                                    )
                                }
                                Icon(
                                    imageVector = LucideIcons.Pause,
                                    contentDescription = stringResource(R.string.library_action_pause),
                                    tint = Color.White,
                                    modifier = Modifier.size(9.dp)
                                )
                            }
                        } else if (isEpPaused) {
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    progress = { animatedEpProgress.coerceAtLeast(0.04f) },
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 1.75.dp,
                                    color = Color.White.copy(alpha = 0.50f),
                                    trackColor = Color.White.copy(alpha = 0.20f),
                                    strokeCap = StrokeCap.Round
                                )
                                Icon(
                                    imageVector = LucideIcons.Play,
                                    contentDescription = stringResource(R.string.details_resume),
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        } else {
                            AnimatedContent(
                                targetState = epDownloadIcon,
                                transitionSpec = {
                                    if (reduceMotion) {
                                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                    } else {
                                        (scaleIn(tween(160), initialScale = 0.94f) + fadeIn(tween(160)))
                                            .togetherWith(scaleOut(tween(140), targetScale = 0.94f) + fadeOut(tween(140)))
                                    }
                                },
                                label = "epDownloadIconAnim"
                            ) { targetIcon ->
                                Icon(
                                    imageVector = targetIcon,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = if (isEpDownloaded) 1f else 0.90f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Overflow menu icon as a small outline three-dot button with accessible tap area
                var overflowBounds by remember { mutableStateOf<Rect?>(null) }
                val isAmoledOptions = LocalAmoledMode.current
                val densityOptions = LocalDensity.current
                val epOptionsDesc = stringResource(R.string.details_episode_options_desc)
                Box(
                    modifier = Modifier
                        .size(width = overflowTapWidth, height = 48.dp)
                        .onGloballyPositioned { overflowBounds = it.boundsInRoot() }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = epOptionsDesc,
                            onClick = { showOptions = true }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = epOptionsDesc,
                        tint = Color.White.copy(alpha = 0.70f),
                        modifier = Modifier.size(18.dp)
                    )

                    AnchoredInWindowGlassPopup(
                        overlayKey = "episode_options_${episode.id}",
                        visible = showOptions,
                        triggerBoundsInRoot = overflowBounds,
                        alignment = Alignment.TopEnd,
                        verticalOffsetPx = with(densityOptions) { Dimens.spacing40.roundToPx() },
                        onDismissRequest = { showOptions = false }
                    ) { inWindowHaze ->
                        Column(
                            modifier = Modifier
                                .width(IntrinsicSize.Max)
                                .widthIn(min = 196.dp, max = 260.dp)
                                .euthopiarGlassCard(
                                    shape = RoundedCornerShape(14.dp),
                                    hazeState = inWindowHaze,
                                    isAmoled = isAmoledOptions,
                                    useSpecularBrush = true
                                )
                                .padding(vertical = Dimens.spacing4)
                        ) {
                            if (onPlayOnTvEpisode != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = Dimens.minTouchTarget)
                                        .pressable(scaleDown = 0.98f, role = Role.Button) {
                                            showOptions = false
                                            onPlayOnTvEpisode()
                                        }
                                        .padding(horizontal = Dimens.spacing16),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CastConnected,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(Dimens.iconM)
                                    )
                                    Text(
                                        text = "Play on ${connectedTvName ?: "TV"}",
                                        style = AppTypography.bodyMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = Dimens.minTouchTarget)
                                    .pressable(scaleDown = 0.98f, role = Role.Button) {
                                        showOptions = false
                                        onToggleWatched()
                                    }
                                    .padding(horizontal = Dimens.spacing16),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                            ) {
                                Icon(
                                    imageVector = if (isWatched) Icons.Filled.CheckCircleOutline else Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isWatched) Color.White.copy(alpha = 0.70f) else Color.White,
                                    modifier = Modifier.size(Dimens.iconM)
                                )
                                Text(
                                    text = stringResource(
                                        if (isWatched) R.string.details_mark_unwatched else R.string.details_mark_watched
                                    ),
                                    style = AppTypography.bodyMedium,
                                    color = Color.White
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = Dimens.minTouchTarget)
                                    .pressable(scaleDown = 0.98f, role = Role.Button) {
                                        showOptions = false
                                        onAddToPlaylist()
                                    }
                                    .padding(horizontal = Dimens.spacing16),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlaylistAdd,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(Dimens.iconM)
                                )
                                Text(
                                    text = stringResource(R.string.details_add_to_playlist_ellipsis),
                                    style = AppTypography.bodyMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Play action button inside expanded area (Fix 6 requirement)
            if (isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = thumbWidth + thumbGap),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .mediaDetailsGlassSurface(
                                shape = RoundedCornerShape(10.dp),
                                hazeState = null,
                                alphaFill = 0.14f
                            )
                            .pressable(onClick = onPlayClick)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = LucideIcons.Play,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (progress > 0f && !isWatched) {
                                    stringResource(R.string.details_resume_episode_pct, (progress * 100).toInt())
                                } else {
                                    stringResource(R.string.details_play_episode)
                                },
                                style = TextStyle(
                                    fontFamily = AppFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                ).tabularNumbers(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendationsTabContent(
    recommendations: List<MediaItem>,
    onNavigateToMedia: ((MediaItem) -> Unit)?,
    onAddToPlaylistMedia: ((MediaItem) -> Unit)? = null
) {
    if (recommendations.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.spacing32),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.details_no_related),
                style = AppTypography.bodyMedium,
                color = TextTertiary
            )
        }
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = Dimens.spacing16),
            horizontalArrangement = Arrangement.spacedBy(Dimens.posterGap),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(recommendations, key = { index, item -> "${item.id}_$index" }) { _, item ->
                PosterCard(
                    posterUrl = item.posterUrl ?: item.backdropUrl,
                    title = item.title,
                    onClick = { onNavigateToMedia?.invoke(item) },
                    onMoreClick = onAddToPlaylistMedia?.let { cb -> { cb(item) } }
                )
            }
        }
    }
}

@Composable
private fun DetailsMetaTabContent(
    detail: MediaDetail,
    castMembers: List<CastMember>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.spacing16)
    ) {
        // Cast Gallery
        if (castMembers.isNotEmpty()) {
            Text(
                text = stringResource(R.string.details_cast_and_crew),
                style = AppTypography.titleMedium,
                color = TextPrimary,
                modifier = Modifier
                    .padding(bottom = Dimens.spacing8)
                    .semantics { heading() }
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(castMembers, key = { index, it -> "${it.name}_${it.character}_$index" }) { _, cast ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(80.dp)
                    ) {
                        AppAsyncImage(
                            model = cast.profileUrl,
                            contentDescription = cast.name,
                            contentScale = ContentScale.Crop,
                            titleForFallback = cast.name,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(Dimens.spacing4))
                        Text(
                            text = cast.name,
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val character = cast.character
                        if (!character.isNullOrBlank()) {
                            Text(
                                text = character,
                                style = AppTypography.labelSmall.copy(fontSize = 10.sp),
                                color = TextTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(Dimens.spacing16))
        }

        // Additional Metadata
        Text(
            text = stringResource(R.string.details_information),
            style = AppTypography.titleMedium,
            color = TextPrimary,
            modifier = Modifier
                .padding(bottom = Dimens.spacing8)
                .semantics { heading() }
        )

        detail.genres.takeIf { it.isNotEmpty() }?.let { genres ->
            MetaRow(
                label = stringResource(R.string.details_meta_genres),
                value = genres.joinToString(", ")
            )
        }

        detail.contentRating?.let { rating ->
            MetaRow(
                label = stringResource(R.string.details_meta_content_rating),
                value = rating
            )
        }

        MetaRow(
            label = stringResource(R.string.details_meta_source_provider),
            value = detail.provider ?: stringResource(R.string.details_provider_default)
        )
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spacing4),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing16),
        verticalAlignment = Alignment.Top
    ) {
        Text(text = label, style = AppTypography.bodyMedium, color = TextTertiary)
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = AppTypography.bodyMedium.tabularNumbers(),
            color = TextPrimary,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}


private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
