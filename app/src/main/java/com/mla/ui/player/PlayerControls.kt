package com.mla.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Forward10
import androidx.compose.material.icons.outlined.Forward30
import androidx.compose.material.icons.outlined.Forward5
import androidx.compose.material.icons.outlined.Replay10
import androidx.compose.material.icons.outlined.Replay30
import androidx.compose.material.icons.outlined.Replay5
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.R
import com.mla.ui.components.tvFocusable
import com.mla.ui.icons.LucideIcons
import com.mla.ui.theme.Accent
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.EuthopiarMotionTokens
import com.mla.ui.theme.LocalReduceMotion
import com.mla.ui.theme.rememberLiquidPressState
import com.mla.ui.theme.tabularNumbers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Formats milliseconds to "MM:SS" or "H:MM:SS" timecode.
 * If forceHours is true or hours > 0, formats as "H:MM:SS" (or "0:MM:SS") to ensure stable character width.
 */
fun formatTimecode(millis: Long, forceHours: Boolean = false): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0 || forceHours) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}

/**
 * Top Scrim Gradient (Section 1):
 * Black ~55% at top edge fading to 0 by 30% of screen height.
 */
@Composable
fun PlayerTopGradient(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeInMs else PlayerTokens.ControlsShowDuration, easing = PlayerTokens.EaseOut)),
        exit = fadeOut(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeOutMs else PlayerTokens.ControlsHideDuration, easing = PlayerTokens.EaseIn)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.35f)
                .background(PlayerTokens.TopScrim)
        )
    }
}

/**
 * Bottom Scrim Gradient (Section 1):
 * Black fading from 0 at ~50% height to ~78% at bottom edge.
 */
@Composable
fun PlayerBottomGradient(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeInMs else PlayerTokens.ControlsShowDuration, easing = PlayerTokens.EaseOut)),
        exit = fadeOut(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeOutMs else PlayerTokens.ControlsHideDuration, easing = PlayerTokens.EaseIn)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .background(PlayerTokens.BottomScrim)
        )
    }
}

/** Playback header and current media information. */
@Composable
fun PlayerTopBar(
    visible: Boolean,
    isScrubbing: Boolean,
    title: String,
    subtitle: String?,
    isTvSeries: Boolean,
    isLiveStream: Boolean = false,
    seasonNumber: Int?,
    episodeNumber: Int?,
    isEpisodeSelectorOpen: Boolean = false,
    isOfflinePlayback: Boolean = false,
    selectedServer: ServerSourceOption? = null,
    isScreenLocked: Boolean = false,
    sleepTimerRemainingSeconds: Int? = null,
    onToggleLock: (() -> Unit)? = null,
    onServerClick: () -> Unit = {},
    onToggleEpisodeSelector: () -> Unit = {},
    onAudioSubtitlesClick: () -> Unit = {},
    onCastClick: () -> Unit = {},
    onOverflowClick: () -> Unit = {},
    isPipSupported: Boolean = false,
    onEnterPip: (() -> Unit)? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val scrubAlpha by animateFloatAsState(
        if (isScrubbing) 0.04f else 1f,
        animationSpec = if (reduceMotion) snap() else tween(150),
        label = "headerAlpha"
    )
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeInMs else PlayerTokens.ControlsShowDuration)),
        exit = fadeOut(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeOutMs else PlayerTokens.ControlsHideDuration)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .graphicsLayer { alpha = scrubAlpha }
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MlaPlayerIcon(icon = Icons.AutoMirrored.Outlined.ArrowBack, description = "Back", onClick = onBack)
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val offline = stringResource(R.string.player_offline_badge)
                val live = stringResource(R.string.player_live_badge)
                val episode = if (isTvSeries && seasonNumber != null && episodeNumber != null) {
                    "S${seasonNumber} · E${episodeNumber}"
                } else null
                val status = listOfNotNull(
                    episode,
                    subtitle?.takeIf { it.isNotBlank() },
                    if (isOfflinePlayback) offline else null,
                    if (isLiveStream) live else selectedServer?.resolutionLabel
                ).distinct().joinToString("  ·  ")
                if (status.isNotBlank()) {
                    Text(
                        text = status,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (onToggleLock != null) {
                MlaPlayerIcon(
                    iconRes = if (isScreenLocked) R.drawable.ic_player_unlock else R.drawable.ic_player_lock,
                    description = stringResource(if (isScreenLocked) R.string.player_unlock_desc else R.string.player_lock_desc),
                    active = isScreenLocked,
                    onClick = onToggleLock
                )
            }
            if (sleepTimerRemainingSeconds != null && sleepTimerRemainingSeconds > 0) {
                Text(
                    text = formatTimecode(sleepTimerRemainingSeconds * 1000L),
                    color = Accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    style = PlayerTokens.Timecode
                )
            }
            MlaPlayerIcon(
                iconRes = R.drawable.ic_player_tuning,
                description = stringResource(R.string.player_settings_desc),
                active = sleepTimerRemainingSeconds != null && sleepTimerRemainingSeconds > 0,
                onClick = onOverflowClick
            )
        }
    }
}

@Composable
private fun MlaPlayerIcon(
    description: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    iconRes: Int? = null,
    enabled: Boolean = true,
    active: Boolean = false
) {
    val tint = if (active) Accent else Color.White.copy(alpha = if (enabled) 0.92f else 0.36f)
    Box(
        modifier = Modifier
            .size(48.dp)
            .playerPressable(enabled = enabled, onClickLabel = description, onClick = onClick)
            .tvFocusable(shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Icon(icon, description, tint = tint, modifier = Modifier.size(22.dp))
        } else if (iconRes != null) {
            Icon(painterResource(iconRes), description, tint = tint, modifier = Modifier.size(21.dp))
        }
    }
}

/** Centered transport controls for play, pause and episode navigation. */
@Composable
fun PlayerTransportControls(
    visible: Boolean,
    isScrubbing: Boolean,
    isPlaying: Boolean,
    isLoading: Boolean,
    isBuffering: Boolean,
    seekIntervalSeconds: Int,
    isLiveStream: Boolean = false,
    hasPreviousEpisode: Boolean = false,
    hasNextEpisode: Boolean = false,
    onPreviousEpisode: () -> Unit = {},
    onNextEpisode: () -> Unit = {},
    onTogglePlayPause: () -> Unit,
    onSeekRelative: (deltaMs: Long) -> Unit,
    onTryAnotherSource: (() -> Unit)? = null,
    playPauseFocusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    isP2p: Boolean = false,
    p2pPhaseLabel: String? = null,
    p2pPeers: Int = 0,
    p2pSeeds: Int = 0,
    p2pDownloadSpeed: Long = 0L,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val isSpinning = isLoading || isBuffering
    var showBufferingSpinner by remember { mutableStateOf(false) }
    LaunchedEffect(isSpinning) {
        if (isSpinning) {
            delay(PlayerTokens.BufferingDelayMs)
            showBufferingSpinner = true
        } else {
            showBufferingSpinner = false
        }
    }
    val scrubAlpha by animateFloatAsState(
        if (isScrubbing) 0.04f else 1f,
        animationSpec = if (reduceMotion) snap() else tween(150),
        label = "playbackAlpha"
    )
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeInMs else PlayerTokens.ControlsShowDuration)),
        exit = fadeOut(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeOutMs else PlayerTokens.ControlsHideDuration)),
        modifier = modifier
    ) {
        val controlGap = if (LocalConfiguration.current.screenWidthDp < 360) 4.dp else 10.dp
        Column(
            modifier = Modifier.graphicsLayer { alpha = scrubAlpha },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(controlGap)
            ) {
                val episodeNav = !isLiveStream && (hasPreviousEpisode || hasNextEpisode)
                if (episodeNav) {
                    MlaPlayerIcon(
                        icon = Icons.Outlined.SkipPrevious,
                        description = "Previous episode",
                        enabled = hasPreviousEpisode && !isSpinning,
                        onClick = onPreviousEpisode
                    )
                }
                if (!isLiveStream) {
                    SeekIntervalButton(false, 48.dp, seekIntervalSeconds, isSpinning) {
                        onSeekRelative(-seekIntervalSeconds * 1000L)
                    }
                }
                val playLabel = stringResource(if (isPlaying) R.string.library_action_pause else R.string.details_play)
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .then(if (playPauseFocusRequester != null) Modifier.focusRequester(playPauseFocusRequester) else Modifier)
                        .playerPressable(enabled = !showBufferingSpinner, onClickLabel = playLabel, onClick = onTogglePlayPause)
                        .tvFocusable(shape = RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (showBufferingSpinner) {
                        BufferingSpinnerArc()
                    } else {
                        Icon(
                            if (isPlaying) LucideIcons.Pause else LucideIcons.Play,
                            playLabel,
                            tint = Accent,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
                if (!isLiveStream) {
                    SeekIntervalButton(true, 48.dp, seekIntervalSeconds, isSpinning) {
                        onSeekRelative(seekIntervalSeconds * 1000L)
                    }
                }
                if (episodeNav) {
                    MlaPlayerIcon(
                        icon = Icons.Outlined.SkipNext,
                        description = stringResource(R.string.player_next_episode_desc),
                        enabled = hasNextEpisode && !isSpinning,
                        onClick = onNextEpisode
                    )
                }
            }
            if (showBufferingSpinner && isP2p) {
                P2pSwarmTelemetryBadge(
                    phaseLabel = p2pPhaseLabel,
                    peers = p2pPeers,
                    seeds = p2pSeeds,
                    downloadSpeed = p2pDownloadSpeed
                )
            }
        }
    }
}

/**
 * 20-degree feedback rotation on seek button taps.
 */
@Composable
private fun SeekIntervalButton(
    isForward: Boolean,
    size: androidx.compose.ui.unit.Dp,
    intervalSeconds: Int,
    dimmed: Boolean,
    onClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    val reduceMotion = LocalReduceMotion.current

    val icon = when (intervalSeconds) {
        5 -> if (isForward) Icons.Outlined.Forward5 else Icons.Outlined.Replay5
        30 -> if (isForward) Icons.Outlined.Forward30 else Icons.Outlined.Replay30
        else -> if (isForward) Icons.Outlined.Forward10 else Icons.Outlined.Replay10
    }

    val alpha by animateFloatAsState(
        targetValue = if (dimmed) 0.40f else 1f,
        animationSpec = if (reduceMotion) snap() else tween(PlayerTokens.BufferingFadeMs),
        label = "seekDimmedAlpha"
    )

    val labelText = stringResource(
        if (isForward) R.string.player_forward_seconds_desc else R.string.player_rewind_seconds_desc,
        intervalSeconds
    )
    val shortLabel = if (isForward) "Forward ${intervalSeconds}s" else "Rewind ${intervalSeconds}s"

    val seekPressState = rememberLiquidPressState()

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                clip = false
                this.alpha = alpha
            }
            .playerPressable(
                enabled = !dimmed,
                pressState = seekPressState,
                liquidSwellScale = EuthopiarMotionTokens.LiquidButtonSwellScaleCircle,
                role = Role.Button,
                onClickLabel = labelText,
                onClick = {
                    if (!reduceMotion) {
                        scope.launch {
                            val targetDeg = if (isForward) PlayerTokens.SeekRotateDegrees else -PlayerTokens.SeekRotateDegrees
                            rotation.animateTo(targetDeg, tween(100, easing = PlayerTokens.EaseOut))
                            rotation.animateTo(0f, tween(100, easing = PlayerTokens.EaseIn))
                        }
                    }
                    onClick()
                }
            )
            .tvFocusable(shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = shortLabel,
            tint = Color.White,
            modifier = Modifier
                .size(PlayerTokens.IconSeekButton)
                .graphicsLayer { rotationZ = rotation.value }
        )
    }
}

/**
 * Thin buffering spinner (2.5 dp stroke, 36 dp arc, 1.1s linear rotation).
 */
@Composable
fun BufferingSpinnerArc(
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val angle = if (reduceMotion) {
        0f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "bufferingSpinner")
        val anim by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(PlayerTokens.BufferingCycleMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "spinnerAngle"
        )
        anim
    }

    Canvas(modifier = modifier.size(30.dp)) {
        drawArc(
            color = Color.White,
            startAngle = angle,
            sweepAngle = 270f,
            useCenter = false,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

/**
 * Centered 56 dp Video-Overlay Glass Spinner for hidden controls buffering and startup.
 */
@Composable
fun BufferingSpinner(
    isStartup: Boolean = false,
    onTryAnotherSource: (() -> Unit)? = null,
    isP2p: Boolean = false,
    p2pPhaseLabel: String? = null,
    p2pPeers: Int = 0,
    p2pSeeds: Int = 0,
    p2pDownloadSpeed: Long = 0L,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.spacing56),
            contentAlignment = Alignment.Center
        ) {
            val angle = if (reduceMotion) {
                0f
            } else {
                val infiniteTransition = rememberInfiniteTransition(label = "glassSpinner")
                val anim by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(PlayerTokens.BufferingCycleMs, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "glassSpinnerAngle"
                )
                anim
            }

            Canvas(modifier = Modifier.size(36.dp)) {
                drawArc(
                    color = Color.White.copy(alpha = 0.90f),
                    startAngle = angle,
                    sweepAngle = 270f,
                    useCenter = false,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        if (isP2p) {
            Spacer(modifier = Modifier.height(Dimens.spacing12))
            P2pSwarmTelemetryBadge(
                phaseLabel = p2pPhaseLabel,
                peers = p2pPeers,
                seeds = p2pSeeds,
                downloadSpeed = p2pDownloadSpeed
            )
        }
    }
}

@Composable
fun P2pSwarmTelemetryBadge(
    phaseLabel: String?,
    peers: Int,
    seeds: Int,
    downloadSpeed: Long,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .widthIn(max = 320.dp)
            .padding(horizontal = Dimens.spacing8, vertical = Dimens.spacing4),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.spacing4)
        ) {
            val phase = phaseLabel ?: stringResource(R.string.player_torrent_searching)
            Text(
                text = phase,
                style = PlayerTokens.RowMeta.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                ),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val speedStr = com.mla.core.p2p.formatP2pSpeed(downloadSpeed)
            Text(
                text = stringResource(R.string.player_torrent_peers_status, peers, seeds, speedStr),
                style = PlayerTokens.RowMeta.copy(fontSize = 11.sp).tabularNumbers(),
                color = EuthopiarColors.TextWhite72,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Liquid Scrubber / Timeline (Section 3.4).
 * Full width between 24 dp side margins (plus insets).
 * Track: 3 dp (grows to 5 dp when touching).
 * Knob: 12 dp white circle (grows to 16 dp when touching).
 * Touch area: 44 dp tall.
 * Tap jumps, drag scrubs and commits on release.
 */
@Composable
fun PlayerScrubber(
    currentPositionMs: Long,
    durationMs: Long,
    bufferedPositionMs: Long,
    isScrubbing: Boolean,
    scrubPositionMs: Long,
    showRemainingTime: Boolean = true,
    onToggleRemainingTime: () -> Unit = {},
    onScrubStart: (positionMs: Long) -> Unit,
    onScrubProgress: (positionMs: Long) -> Unit,
    onScrubEnd: (positionMs: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val effectiveDuration = durationMs.coerceAtLeast(1L)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val currentEffectiveDuration by rememberUpdatedState(effectiveDuration)
    val currentOnScrubStart by rememberUpdatedState(onScrubStart)
    val currentOnScrubProgress by rememberUpdatedState(onScrubProgress)
    val currentOnScrubEnd by rememberUpdatedState(onScrubEnd)

    val activeFraction = if (isDragging) dragFraction else ((if (isScrubbing) scrubPositionMs else currentPositionMs).toFloat() / effectiveDuration).coerceIn(0f, 1f)
    val displayPositionMs = if (isDragging) (dragFraction * effectiveDuration).toLong() else (if (isScrubbing) scrubPositionMs else currentPositionMs)
    val bufferedFraction = (bufferedPositionMs.toFloat() / effectiveDuration).coerceIn(0f, 1f)

    val reduceMotion = LocalReduceMotion.current
    val trackHeight by animateDpAsState(
        targetValue = if (isDragging) 5.dp else 3.dp,
        animationSpec = if (reduceMotion) snap() else spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "timelineTrackHeight"
    )
    val knobSize by animateDpAsState(
        targetValue = if (isDragging) Dimens.spacing12 else 10.dp,
        animationSpec = if (reduceMotion) snap() else spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "timelineKnobSize"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(PlayerTokens.TouchTargetMin),
        contentAlignment = Alignment.CenterStart
    ) {
        val progressDesc = stringResource(
            R.string.player_progress_desc,
            formatTimecode(displayPositionMs),
            formatTimecode(effectiveDuration)
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(PlayerTokens.TouchTargetMin)
                .semantics {
                    this.progressBarRangeInfo = ProgressBarRangeInfo(activeFraction, 0f..1f)
                    this.contentDescription = progressDesc
                    setProgress { fraction ->
                        val target = (fraction.coerceIn(0f, 1f) * effectiveDuration).toLong()
                        onScrubStart(target)
                        onScrubProgress(target)
                        onScrubEnd(target)
                        true
                    }
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        isDragging = true
                        val w = size.width.toFloat()
                        dragFraction = if (w > 0f) (down.position.x / w).coerceIn(0f, 1f) else 0f
                        val dur = currentEffectiveDuration
                        val initialTarget = (dragFraction * dur).toLong()
                        currentOnScrubStart(initialTarget)
                        try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            change.consume()
                            val currentW = size.width.toFloat()
                            dragFraction = if (currentW > 0f) (change.position.x / currentW).coerceIn(0f, 1f) else 0f
                            val currentTarget = (dragFraction * currentEffectiveDuration).toLong()
                            currentOnScrubProgress(currentTarget)
                        }

                        isDragging = false
                        val finalTarget = (dragFraction * currentEffectiveDuration).toLong()
                        currentOnScrubEnd(finalTarget)
                    }
                }
        ) {
            val width = size.width
            val centerY = size.height / 2f
            val h = trackHeight.toPx()
            val radius = CornerRadius(h / 2f, h / 2f)

            // Unplayed track (white 18%)
            drawRoundRect(
                color = PlayerTokens.TrackUnplayed,
                topLeft = Offset(0f, centerY - h / 2f),
                size = Size(width, h),
                cornerRadius = radius
            )

            // Buffered range
            if (bufferedFraction > 0f) {
                drawRoundRect(
                    color = Accent.copy(alpha = 0.32f),
                    topLeft = Offset(0f, centerY - h / 2f),
                    size = Size(width * bufferedFraction, h),
                    cornerRadius = radius
                )
            }

            // Played range
            val playedWidth = (width * activeFraction).coerceIn(0f, width)
            if (playedWidth > 0f) {
                drawRoundRect(
                    color = Accent,
                    topLeft = Offset(0f, centerY - h / 2f),
                    size = Size(playedWidth, h),
                    cornerRadius = radius
                )
            }

            // Seek thumb grows while dragging
            val knobR = knobSize.toPx() / 2f
            val knobX = playedWidth.coerceIn(knobR.coerceAtMost(width / 2f), (width - knobR).coerceAtLeast(width / 2f))
            val thumbWidth = (knobR * 1.1f).coerceAtMost(width)
            drawRoundRect(
                color = Accent,
                topLeft = Offset(knobX - thumbWidth / 2f, centerY - knobR),
                size = Size(thumbWidth, knobR * 2f),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
        }
    }
}

@Composable
private fun MlaPlayerTool(
    label: String,
    onClick: () -> Unit,
    iconRes: Int? = null,
    icon: ImageVector? = null,
    active: Boolean = false,
    value: String? = null,
    shortLabel: String = label
) {
    val tint = if (active) Accent else EuthopiarColors.TextWhite88
    val description = if (value.isNullOrBlank()) label else "$label, $value"
    Column(
        modifier = Modifier
            .width(54.dp)
            .heightIn(min = 48.dp)
            .playerPressable(role = Role.Button, onClickLabel = description, onClick = onClick)
            .tvFocusable(shape = CircleShape),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        } else if (iconRes != null) {
            Icon(painterResource(iconRes), null, tint = tint, modifier = Modifier.size(20.dp))
        } else {
            Text(text = label.take(1), color = tint, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        Text(
            text = shortLabel,
            color = tint,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun <T> MlaPlayerMenu(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    iconRes: Int? = null,
    icon: ImageVector? = null
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        MlaPlayerTool(label, { expanded = true }, iconRes = iconRes, icon = icon)
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = { expanded = false; onSelect(value) },
                    trailingIcon = { if (value == selected) Icon(Icons.Outlined.Check, null, tint = Accent) }
                )
            }
        }
    }
}

/** Timeline and horizontally scrollable playback tools. */
@Composable
fun PlayerBottomControls(
    visible: Boolean,
    isScrubbing: Boolean,
    currentPositionMs: Long,
    durationMs: Long,
    bufferedPositionMs: Long,
    scrubPositionMs: Long,
    playbackSpeed: Float,
    isTvSeries: Boolean,
    isLiveStream: Boolean = false,
    hasNextEpisode: Boolean,
    mediaTitle: String = "",
    episodeTitle: String? = null,
    seasonNumber: Int? = null,
    episodeNumber: Int? = null,
    serverName: String? = null,
    logoUrl: String? = null,
    genres: List<String> = emptyList(),
    rating: String? = null,
    contentRating: String? = null,
    showRemainingTime: Boolean = true,
    aspectRatioMode: AspectRatioMode = AspectRatioMode.FIT,
    videoDecoderMode: VideoDecoderMode = VideoDecoderMode.AUTO,
    activeVideoDecoderName: String? = null,
    selectedServer: ServerSourceOption? = null,
    selectedQuality: VideoQualityOption? = null,
    availableServers: List<ServerSourceOption> = emptyList(),
    activeSidePanel: PlayerSidePanelType = PlayerSidePanelType.NONE,
    isEpisodeSelectorOpen: Boolean = false,
    sleepTimerRemainingSeconds: Int? = null,
    onToggleRemainingTime: () -> Unit = {},
    onScrubStart: (positionMs: Long) -> Unit,
    onScrubProgress: (positionMs: Long) -> Unit,
    onScrubEnd: (positionMs: Long) -> Unit,
    onOpenEpisodes: (() -> Unit)? = null,
    onOpenSources: (() -> Unit)? = null,
    onSelectServer: ((ServerSourceOption) -> Unit)? = null,
    onOpenSpeed: () -> Unit,
    onOpenAudioSubtitles: () -> Unit,
    onOpenQuality: (() -> Unit)? = null,
    onOpenAudio: (() -> Unit)? = null,
    onOpenSubtitles: (() -> Unit)? = null,
    onOpenExternalPlayer: (() -> Unit)? = null,
    onEnterPip: (() -> Unit)? = null,
    onOpenCast: (() -> Unit)? = null,
    onCycleAspectRatio: (() -> Unit)? = null,
    onSelectAspectRatio: ((AspectRatioMode) -> Unit)? = null,
    onSelectVideoDecoderMode: ((VideoDecoderMode) -> Unit)? = null,
    onSelectSpeed: ((Float) -> Unit)? = null,
    onLockScreen: (() -> Unit)? = null,
    onOpenSettings: () -> Unit,
    onNextEpisode: () -> Unit,
    subtitlesActive: Boolean = false,
    hideRightQuickPills: Boolean = false,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val toolsAlpha by animateFloatAsState(
        if (isScrubbing) 0.04f else 1f,
        animationSpec = if (reduceMotion) snap() else tween(150),
        label = "toolsAlpha"
    )
    val position = (if (isScrubbing) scrubPositionMs else currentPositionMs).coerceAtLeast(0L)
    val hasHours = durationMs >= 3600_000L
    val remaining = (durationMs - position).coerceAtLeast(0L)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeInMs else PlayerTokens.ControlsShowDuration)),
        exit = fadeOut(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeOutMs else PlayerTokens.ControlsHideDuration)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isLiveStream) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(Accent))
                    Text(stringResource(R.string.player_live_badge), color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                } else {
                    Text(formatTimecode(position, hasHours), color = Color.White, style = PlayerTokens.Timecode)
                    PlayerScrubber(
                        currentPositionMs, durationMs, bufferedPositionMs, isScrubbing, scrubPositionMs,
                        showRemainingTime, onToggleRemainingTime, onScrubStart, onScrubProgress, onScrubEnd,
                        modifier = Modifier.weight(1f)
                    )
                    val endLabel = if (showRemainingTime) "-${formatTimecode(remaining, hasHours)}" else formatTimecode(durationMs, hasHours)
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .playerPressable(onClickLabel = "Toggle remaining time", onClick = onToggleRemainingTime)
                            .tvFocusable(shape = RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(endLabel, color = Color.White.copy(alpha = 0.8f), style = PlayerTokens.Timecode)
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = toolsAlpha }
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onOpenSources != null) {
                    MlaPlayerTool(
                        label = stringResource(R.string.player_sources),
                        onClick = onOpenSources,
                        iconRes = R.drawable.ic_player_sources,
                        active = activeSidePanel == PlayerSidePanelType.SOURCES,
                        value = selectedServer?.primaryServer?.takeIf { it.isNotBlank() } ?: selectedServer?.serverName
                    )
                }
                if (!isLiveStream && onOpenQuality != null) {
                    val (icon, label) = resolveQualityIconAndLabel(selectedQuality)
                    MlaPlayerTool(
                        label = stringResource(R.string.player_quality),
                        onClick = onOpenQuality,
                        iconRes = icon,
                        active = activeSidePanel == PlayerSidePanelType.VIDEO_QUALITY,
                        value = label
                    )
                }
                if (isTvSeries && onOpenEpisodes != null) {
                    MlaPlayerTool(
                        label = stringResource(R.string.player_episodes),
                        onClick = onOpenEpisodes,
                        iconRes = R.drawable.ic_player_episodes,
                        active = isEpisodeSelectorOpen
                    )
                }
                MlaPlayerTool(
                    label = stringResource(R.string.player_audio_tracks_desc),
                    onClick = onOpenAudio ?: onOpenAudioSubtitles,
                    iconRes = R.drawable.ic_player_audio,
                    active = activeSidePanel == PlayerSidePanelType.AUDIO,
                    shortLabel = "Audio"
                )
                MlaPlayerTool(
                    label = stringResource(R.string.player_subtitles_desc),
                    onClick = onOpenSubtitles ?: onOpenAudioSubtitles,
                    iconRes = R.drawable.ic_player_subtitles,
                    active = subtitlesActive || activeSidePanel == PlayerSidePanelType.SUBTITLES
                )
                if (!hideRightQuickPills && !isLiveStream) {
                    val speedLabel = if (playbackSpeed == 1f) "1x" else "${playbackSpeed}x"
                    if (onSelectSpeed != null) {
                        MlaPlayerMenu(
                            label = speedLabel,
                            options = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).map { it to "${it}x" },
                            selected = playbackSpeed,
                            onSelect = onSelectSpeed,
                            icon = LucideIcons.Speed
                        )
                    } else {
                        MlaPlayerTool(speedLabel, onOpenSpeed, icon = LucideIcons.Speed)
                    }
                }
            }
        }
    }
}

/**
 * Screen Unlock Circle (48dp Video-Overlay Glass circle).
 */
@Composable
fun PlayerUnlockCircle(
    visible: Boolean,
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalReduceMotion.current
    var isUnlockedState by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeInMs else PlayerTokens.ControlsShowDuration)),
        exit = fadeOut(tween(if (reduceMotion) PlayerTokens.ReduceMotionFadeOutMs else PlayerTokens.ControlsHideDuration)),
        modifier = modifier
    ) {
        val unlockPressState = rememberLiquidPressState()
        val unlockPlayerDesc = stringResource(R.string.player_unlock_desc)
        Box(
            modifier = Modifier
                .size(PlayerTokens.SizeLockCircle)
                .playerPressable(
                    pressState = unlockPressState,
                    liquidSwellScale = EuthopiarMotionTokens.LiquidButtonSwellScaleCircle,
                    role = Role.Button,
                    onClickLabel = unlockPlayerDesc,
                    onClick = {
                        isUnlockedState = true
                        try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                        scope.launch {
                            delay(150L)
                            onUnlocked()
                            isUnlockedState = false
                        }
                    }
                )
                .tvFocusable(shape = RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.52f), RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isUnlockedState) LucideIcons.Unlock else LucideIcons.Lock,
                contentDescription = stringResource(R.string.player_unlock_short),
                tint = Color.White,
                modifier = Modifier.size(PlayerTokens.IconHeader)
            )
        }
    }
}

/**
 * Aspect Ratio & Quality HUD Pill Badge.
 * GPU-only positioning (`graphicsLayer { translationY; scaleX; scaleY; alpha }`),
 * zero layout-thrashing Dp animations, and full `LocalReduceMotion` support.
 */
@Composable
fun PinchAspectBadge(
    label: String?,
    controlsVisible: Boolean = false,
    onDismissed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val reduceMotion = LocalReduceMotion.current
    var currentDisplayLabel by remember { mutableStateOf<String?>(null) }
    val badgeAlpha = remember { Animatable(0.0f) }
    val badgeScale = remember { Animatable(0.92f) }
    val badgeOffsetY = remember { Animatable(-12f) }
    var dismissJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(label, reduceMotion) {
        if (!label.isNullOrBlank()) {
            dismissJob?.cancel()
            val isFirstEnter = currentDisplayLabel == null
            currentDisplayLabel = label

            if (reduceMotion) {
                badgeScale.snapTo(1.0f)
                badgeOffsetY.snapTo(0.0f)
                badgeAlpha.animateTo(1.0f, tween(PlayerTokens.ReduceMotionFadeInMs))
            } else if (isFirstEnter) {
                badgeAlpha.snapTo(0.0f)
                badgeScale.snapTo(0.92f)
                badgeOffsetY.snapTo(-12f)
                launch {
                    badgeAlpha.animateTo(1.0f, tween(140, easing = FastOutSlowInEasing))
                }
                launch {
                    badgeOffsetY.animateTo(
                        targetValue = 0.0f,
                        animationSpec = spring(dampingRatio = 0.76f, stiffness = 650f)
                    )
                }
                launch {
                    badgeScale.animateTo(
                        targetValue = 1.0f,
                        animationSpec = spring(dampingRatio = 0.76f, stiffness = 650f)
                    )
                }
            } else {
                launch {
                    badgeScale.animateTo(
                        targetValue = 1.04f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 750f)
                    )
                    badgeScale.animateTo(
                        targetValue = 1.0f,
                        animationSpec = spring(dampingRatio = 0.76f, stiffness = 650f)
                    )
                }
            }

            val holdDuration = when {
                label.contains("4K", ignoreCase = true) ||
                label.contains("1080", ignoreCase = true) ||
                label.contains("720", ignoreCase = true) ||
                label.contains("HD", ignoreCase = true) ||
                label.contains("Auto", ignoreCase = true) ||
                label.contains("SD", ignoreCase = true) -> 2400L
                else -> PlayerMotionMath.BADGE_DEBOUNCE_HOLD_MS
            }

            dismissJob = launch {
                delay(holdDuration)
                try {
                    if (reduceMotion) {
                        badgeAlpha.animateTo(0.0f, tween(PlayerTokens.ReduceMotionFadeOutMs))
                    } else {
                        launch {
                            badgeScale.animateTo(
                                targetValue = 0.92f,
                                animationSpec = tween(
                                    durationMillis = 180,
                                    easing = PlayerTokens.EaseIn
                                )
                            )
                        }
                        launch {
                            badgeOffsetY.animateTo(
                                targetValue = -6f,
                                animationSpec = tween(
                                    durationMillis = 180,
                                    easing = PlayerTokens.EaseIn
                                )
                            )
                        }
                        badgeAlpha.animateTo(
                            targetValue = 0.0f,
                            animationSpec = tween(
                                durationMillis = 180,
                                easing = PlayerTokens.EaseIn
                            )
                        )
                    }
                } finally {
                    withContext(NonCancellable) {
                        badgeAlpha.snapTo(0.0f)
                        currentDisplayLabel = null
                        onDismissed()
                    }
                }
            }
        } else {
            dismissJob?.cancel()
            if (badgeAlpha.value > 0.01f) {
                try {
                    badgeAlpha.animateTo(
                        targetValue = 0.0f,
                        animationSpec = tween(
                            durationMillis = if (reduceMotion) PlayerTokens.ReduceMotionFadeOutMs else 160,
                            easing = PlayerTokens.EaseIn
                        )
                    )
                } finally {
                    withContext(NonCancellable) {
                        badgeAlpha.snapTo(0.0f)
                        currentDisplayLabel = null
                        onDismissed()
                    }
                }
            } else {
                badgeAlpha.snapTo(0.0f)
                currentDisplayLabel = null
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            dismissJob?.cancel()
        }
    }

    if (badgeAlpha.value > 0.01f && !currentDisplayLabel.isNullOrBlank()) {
        val windowInsets = WindowInsets.displayCutout
        val statusInsets = WindowInsets.statusBars
        val baseTopDp = with(density) {
            maxOf(windowInsets.getTop(density), statusInsets.getTop(density), Dimens.spacing16.roundToPx()).toDp()
        }
        val targetShiftPx = with(density) { (if (controlsVisible) Dimens.spacing56 else 0.dp).toPx() }
        val animatedShiftPx by animateFloatAsState(
            targetValue = targetShiftPx,
            animationSpec = if (reduceMotion) snap() else spring(stiffness = 650f, dampingRatio = 0.76f),
            label = "badgeTopShiftPx"
        )
        val horizontalShiftPx = PlayerMotionMath.calculateBadgeCenterHorizontalShift(
            windowInsets.getLeft(density, androidx.compose.ui.unit.LayoutDirection.Ltr).toFloat(),
            windowInsets.getRight(density, androidx.compose.ui.unit.LayoutDirection.Ltr).toFloat()
        )

        val raw = currentDisplayLabel?.trim() ?: ""
        val rawUpper = raw.uppercase()

        val (badgeIconRes, formattedLabel) = when {
            rawUpper.contains("FIT") -> {
                R.drawable.ic_player_aspect to stringResource(R.string.player_aspect_fit_badge)
            }
            rawUpper.contains("FILL") || rawUpper.contains("ZOOM") -> {
                R.drawable.ic_player_aspect to stringResource(R.string.player_aspect_fill_badge)
            }
            rawUpper.contains("16:9") -> {
                R.drawable.ic_player_aspect_styled to stringResource(R.string.player_aspect_16_9_badge)
            }
            rawUpper.contains("STRETCH") -> {
                R.drawable.ic_player_aspect to stringResource(R.string.player_aspect_stretch_badge)
            }
            rawUpper.contains("4K") || rawUpper.contains("2160") -> {
                R.drawable.ic_quality_4k to raw
            }
            rawUpper.contains("1440") || rawUpper.contains("2K") -> {
                R.drawable.ic_quality_2k to raw
            }
            rawUpper.contains("1080") || rawUpper.contains("FHD") -> {
                R.drawable.ic_quality_fhd to raw
            }
            rawUpper.contains("720") || rawUpper.contains("HD") -> {
                R.drawable.ic_quality_hd to raw
            }
            rawUpper.contains("480") || rawUpper.contains("SD") -> {
                R.drawable.ic_quality_sd to raw
            }
            rawUpper.contains("AUTO") || rawUpper.contains("ADAPTIVE") -> {
                R.drawable.ic_quality_all to raw
            }
            else -> {
                R.drawable.ic_player_aspect to raw
            }
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = baseTopDp + Dimens.spacing16),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = badgeScale.value
                        scaleY = badgeScale.value
                        translationX = horizontalShiftPx
                        translationY = badgeOffsetY.value.dp.toPx() + animatedShiftPx
                        alpha = badgeAlpha.value
                    }
                    .height(40.dp)
                    .widthIn(max = 320.dp)
                    .floatingPlayerAlert()
                    .padding(horizontal = Dimens.spacing12),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = formattedLabel,
                    transitionSpec = {
                        if (reduceMotion) {
                            fadeIn(snap()) togetherWith fadeOut(snap())
                        } else {
                            (fadeIn(animationSpec = tween(140, easing = FastOutSlowInEasing)) +
                                scaleIn(initialScale = 0.94f, animationSpec = tween(140, easing = FastOutSlowInEasing)))
                                .togetherWith(
                                    fadeOut(animationSpec = tween(100, easing = LinearEasing)) +
                                        scaleOut(targetScale = 0.94f, animationSpec = tween(100, easing = LinearEasing))
                                )
                        }
                    },
                    label = "UnifiedHudBadgeContent"
                ) { textLabel ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                    ) {
                        Icon(
                            painter = painterResource(id = badgeIconRes),
                            contentDescription = null,
                            tint = Accent,
                            modifier = Modifier.size(Dimens.iconS)
                        )
                        Text(
                            text = textLabel,
                            style = PlayerTokens.AspectPillText.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/** Floating resume notice with a compact start-over action. */
@Composable
fun ResumeNoticeSnackbar(
    resumeNotice: String?,
    onStartOver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current

    AnimatedVisibility(
        visible = resumeNotice != null,
        enter = if (reduceMotion) {
            fadeIn(tween(PlayerTokens.ReduceMotionFadeInMs))
        } else {
            fadeIn(tween(PlayerTokens.ControlsShowDuration, easing = PlayerTokens.EaseOut)) +
                slideInVertically(tween(PlayerTokens.ControlsShowDuration, easing = PlayerTokens.EaseOut)) { it / 2 }
        },
        exit = if (reduceMotion) {
            fadeOut(tween(PlayerTokens.ReduceMotionFadeOutMs))
        } else {
            fadeOut(tween(PlayerTokens.ControlsHideDuration, easing = PlayerTokens.EaseIn)) +
                slideOutVertically(tween(PlayerTokens.ControlsHideDuration, easing = PlayerTokens.EaseIn)) { it / 2 }
        },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .floatingPlayerAlert()
                .padding(start = Dimens.spacing8, end = Dimens.spacing4),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = resumeNotice ?: "",
                style = PlayerTokens.RowTitle.copy(fontSize = 13.sp).tabularNumbers(),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.width(Dimens.spacing12))
            val startOverLabel = stringResource(R.string.player_start_over)
            Box(
                modifier = Modifier
                    .heightIn(min = Dimens.minTouchTarget)
                    .playerPressable(
                        isWhiteElement = true,
                        role = Role.Button,
                        onClickLabel = startOverLabel,
                        onClick = onStartOver
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = Dimens.spacing8, vertical = Dimens.spacing4),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = startOverLabel,
                        style = PlayerTokens.PillText,
                        color = Accent,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
