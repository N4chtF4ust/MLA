package com.mla.ui.player

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.R
import com.mla.ui.theme.Accent
import com.mla.ui.components.tvFocusable
import com.mla.ui.player.subtitles.AnimatedCaptionCue
import com.mla.ui.player.subtitles.CaptionAnimationStyle
import com.mla.ui.player.subtitles.CaptionBackgroundStyle
import com.mla.ui.player.subtitles.CaptionEdgeStyle
import com.mla.ui.player.subtitles.CaptionFontStyle
import com.mla.ui.player.subtitles.CaptionHorizontalAlign
import com.mla.ui.player.subtitles.CaptionStyleConfig
import com.mla.ui.player.subtitles.CaptionVerticalPosition
import com.mla.ui.player.subtitles.SubtitlePreset
import com.mla.ui.theme.SubtitleColors
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.HairlineWidth
import com.mla.ui.theme.ShapeS
import com.mla.ui.theme.tabularNumbers

enum class PlayerSidePanelType {
    NONE,
    SPEED,
    AUDIO_SUBTITLES,
    AUDIO,
    SUBTITLES,
    SETTINGS,
    SLEEP_TIMER,
    SOURCES,
    VIDEO_QUALITY
}

enum class SidePanelTab(val label: String) {
    AUDIO_SUBTITLES("Audio & Subtitles"),
    VIDEO_QUALITY("Video Quality"),
    STREAM_SOURCES("Stream Sources"),
    SPEED("Speed"),
    SLEEP_TIMER("Sleep Timer")
}

/** Inset floating player options with a content-sized, scrollable body. */
@Composable
fun PlayerSidePanel(
    activePanel: PlayerSidePanelType,
    playbackSpeed: Float,
    onSelectSpeed: (Float) -> Unit,
    audioTracks: List<AudioTrackOption>,
    selectedAudioTrack: AudioTrackOption,
    onSelectAudioTrack: (AudioTrackOption) -> Unit,
    dialogueBoostLevel: DialogueBoostLevel = DialogueBoostLevel.OFF,
    onSelectDialogueBoost: (DialogueBoostLevel) -> Unit = {},
    isNightModeDrcEnabled: Boolean = false,
    onToggleNightModeDrc: (Boolean) -> Unit = {},
    selectedSleepTimer: SleepTimerOption = SleepTimerOption.OFF,
    sleepTimerRemainingSeconds: Int? = null,
    onSelectSleepTimer: (SleepTimerOption) -> Unit = {},
    subtitles: List<SubtitleOption>,
    selectedSubtitle: SubtitleOption,
    onSelectSubtitle: (SubtitleOption) -> Unit,
    subtitleOffsetMs: Long = 0L,
    onAdjustSubtitleOffset: (Long) -> Unit = {},
    onResetSubtitleOffset: () -> Unit = {},
    isSearchingExternalSubtitles: Boolean = false,
    onSearchExternalSubtitles: () -> Unit = {},
    subtitleSizeSp: Int = 18,
    subtitleColor: String = "WHITE",
    subtitleBackgroundEnabled: Boolean = false,
    subtitleOutline: Boolean = true,
    captionStyle: CaptionStyleConfig = CaptionStyleConfig(
        fontSizeSp = subtitleSizeSp,
        color = subtitleColor
    ),
    onApplySubtitlePreset: (SubtitlePreset) -> Unit = {},
    onSubtitleSizeChange: (Int) -> Unit = {},
    onSubtitleColorChange: (String) -> Unit = {},
    onCaptionFontStyleChange: (CaptionFontStyle) -> Unit = {},
    onCaptionBoldChange: (Boolean) -> Unit = {},
    onCaptionEdgeStyleChange: (CaptionEdgeStyle) -> Unit = {},
    onCaptionBackgroundStyleChange: (CaptionBackgroundStyle) -> Unit = {},
    onCaptionBackgroundOpacityChange: (Int) -> Unit = {},
    onCaptionAnimationStyleChange: (CaptionAnimationStyle) -> Unit = {},
    onCaptionVerticalPositionChange: (CaptionVerticalPosition) -> Unit = {},
    onCaptionHorizontalAlignChange: (CaptionHorizontalAlign) -> Unit = {},
    onCaptionVerticalOffsetChange: (Int) -> Unit = {},
    onResetCaptionStyle: () -> Unit = {},
    isSearchingStreams: Boolean = false,
    servers: List<ServerSourceOption>,
    selectedServer: ServerSourceOption?,
    onSelectServer: (ServerSourceOption) -> Unit,
    qualities: List<VideoQualityOption>,
    selectedQuality: VideoQualityOption? = null,
    onSelectQuality: (VideoQualityOption) -> Unit,
    aspectRatioMode: AspectRatioMode = AspectRatioMode.FIT,
    onSelectAspectRatio: (AspectRatioMode) -> Unit = {},
    videoDecoderMode: VideoDecoderMode = VideoDecoderMode.AUTO,
    activeVideoDecoderName: String? = null,
    onSelectVideoDecoderMode: (VideoDecoderMode) -> Unit = {},
    onOpenSleepTimer: () -> Unit = {},
    isPipSupported: Boolean = false,
    onEnterPip: () -> Unit = {},
    onLockScreen: () -> Unit = {},
    seekIntervalSeconds: Int = 10,
    onSelectSeekInterval: (Int) -> Unit = {},
    smartFailoverEnabled: Boolean = false,
    onToggleSmartFailover: (Boolean) -> Unit = {},
    onDismiss: () -> Unit,
    onInteraction: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (activePanel == PlayerSidePanelType.NONE) return

    val activeTitle = when (activePanel) {
        PlayerSidePanelType.AUDIO -> "Audio tracks"
        PlayerSidePanelType.SUBTITLES -> "Subtitles"
        PlayerSidePanelType.AUDIO_SUBTITLES -> "Audio & subtitles"
        PlayerSidePanelType.SOURCES -> "Sources"
        PlayerSidePanelType.SPEED -> "Speed"
        PlayerSidePanelType.SETTINGS -> "Playback settings"
        PlayerSidePanelType.SLEEP_TIMER -> "Sleep timer"
        PlayerSidePanelType.VIDEO_QUALITY -> "Video quality"
        else -> "Options"
    }
    val preferredWidth = when (activePanel) {
        PlayerSidePanelType.SOURCES -> 376.dp
        PlayerSidePanelType.SUBTITLES, PlayerSidePanelType.SETTINGS,
        PlayerSidePanelType.AUDIO_SUBTITLES -> 352.dp
        else -> 304.dp
    }
    val doneLabel = stringResource(R.string.action_done)
    val dismissPanel by rememberUpdatedState(onDismiss)

    BackHandler { onDismiss() }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PlayerTokens.SidePanelScrim)
                .pointerInput(Unit) {
                    detectTapGestures { dismissPanel() }
                }
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            val panelWidth = minOf(
                preferredWidth,
                maxWidth * if (maxWidth >= 600.dp) 0.55f else 0.94f
            )
            val panelHeight = maxHeight * if (maxWidth > maxHeight) 0.88f else 0.76f

            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(panelWidth)
                    .heightIn(max = panelHeight)
                    .sheetGlass(shape = RoundedCornerShape(18.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { }
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = activeTitle,
                        style = PlayerTokens.SheetHeadline.copy(
                            fontSize = 18.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).semantics { heading() }
                    )
                    Box(
                        modifier = Modifier
                            .heightIn(min = Dimens.minTouchTarget)
                            .widthIn(min = Dimens.minTouchTarget)
                            .tvFocusable(shape = ShapeS)
                            .playerPressable(
                                role = Role.Button,
                                onClickLabel = doneLabel,
                                onClick = onDismiss
                            )
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = doneLabel, style = PlayerTokens.PillText, color = Accent)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    when (activePanel) {
                        PlayerSidePanelType.AUDIO -> {
                            AudioOnlyTabContent(
                                audioTracks = audioTracks,
                                selectedAudioTrack = selectedAudioTrack,
                                onSelectAudioTrack = onSelectAudioTrack,
                                dialogueBoostLevel = dialogueBoostLevel,
                                onSelectDialogueBoost = onSelectDialogueBoost,
                                isNightModeDrcEnabled = isNightModeDrcEnabled,
                                onToggleNightModeDrc = onToggleNightModeDrc
                            )
                        }
                        PlayerSidePanelType.SUBTITLES -> {
                            SubtitlesOnlyTabContent(
                                subtitles = subtitles,
                                selectedSubtitle = selectedSubtitle,
                                onSelectSubtitle = onSelectSubtitle,
                                subtitleOffsetMs = subtitleOffsetMs,
                                onAdjustSubtitleOffset = onAdjustSubtitleOffset,
                                onResetSubtitleOffset = onResetSubtitleOffset,
                                isSearchingExternalSubtitles = isSearchingExternalSubtitles,
                                onSearchExternalSubtitles = onSearchExternalSubtitles,
                                captionStyle = captionStyle,
                                onApplySubtitlePreset = onApplySubtitlePreset,
                                onSubtitleSizeChange = onSubtitleSizeChange,
                                onSubtitleColorChange = onSubtitleColorChange,
                                onCaptionFontStyleChange = onCaptionFontStyleChange,
                                onCaptionBoldChange = onCaptionBoldChange,
                                onCaptionEdgeStyleChange = onCaptionEdgeStyleChange,
                                onCaptionBackgroundStyleChange = onCaptionBackgroundStyleChange,
                                onCaptionBackgroundOpacityChange = onCaptionBackgroundOpacityChange,
                                onCaptionAnimationStyleChange = onCaptionAnimationStyleChange,
                                onCaptionVerticalPositionChange = onCaptionVerticalPositionChange,
                                onCaptionHorizontalAlignChange = onCaptionHorizontalAlignChange,
                                onCaptionVerticalOffsetChange = onCaptionVerticalOffsetChange,
                                onResetCaptionStyle = onResetCaptionStyle,
                                onInteraction = onInteraction
                            )
                        }
                        PlayerSidePanelType.AUDIO_SUBTITLES -> {
                            AudioSubtitlesTabContent(
                                audioTracks = audioTracks,
                                selectedAudioTrack = selectedAudioTrack,
                                onSelectAudioTrack = onSelectAudioTrack,
                                subtitles = subtitles,
                                selectedSubtitle = selectedSubtitle,
                                onSelectSubtitle = onSelectSubtitle,
                                subtitleOffsetMs = subtitleOffsetMs,
                                onAdjustSubtitleOffset = onAdjustSubtitleOffset,
                                onResetSubtitleOffset = onResetSubtitleOffset
                            )
                        }
                        PlayerSidePanelType.SOURCES -> {
                            SourcesListContent(
                                servers = servers,
                                selectedServer = selectedServer,
                                isSearching = isSearchingStreams,
                                onSelectServer = { server ->
                                    onSelectServer(server)
                                    onDismiss()
                                }
                            )
                        }
                        PlayerSidePanelType.SPEED -> {
                            SpeedTabContent(
                                playbackSpeed = playbackSpeed,
                                onSelectSpeed = onSelectSpeed
                            )
                        }
                        PlayerSidePanelType.SETTINGS -> {
                            PlayerSettingsPanelContent(
                                aspectRatioMode = aspectRatioMode,
                                onSelectAspectRatio = onSelectAspectRatio,
                                videoDecoderMode = videoDecoderMode,
                                activeVideoDecoderName = activeVideoDecoderName,
                                onSelectVideoDecoderMode = onSelectVideoDecoderMode,
                                onOpenSleepTimer = onOpenSleepTimer,
                                isPipSupported = isPipSupported,
                                onEnterPip = onEnterPip,
                                onLockScreen = onLockScreen,
                                seekIntervalSeconds = seekIntervalSeconds,
                                onSelectSeekInterval = onSelectSeekInterval,
                                smartFailoverEnabled = smartFailoverEnabled,
                                onToggleSmartFailover = onToggleSmartFailover,
                                dialogueBoostLevel = dialogueBoostLevel,
                                onSelectDialogueBoost = onSelectDialogueBoost,
                                isNightModeDrcEnabled = isNightModeDrcEnabled,
                                onToggleNightModeDrc = onToggleNightModeDrc
                            )
                        }
                        PlayerSidePanelType.SLEEP_TIMER -> {
                            SleepTimerTabContent(
                                selectedSleepTimer = selectedSleepTimer,
                                sleepTimerRemainingSeconds = sleepTimerRemainingSeconds,
                                onSelectSleepTimer = onSelectSleepTimer
                            )
                        }
                        PlayerSidePanelType.VIDEO_QUALITY -> {
                            QualityTabContent(
                                qualities = qualities,
                                selectedQuality = selectedQuality ?: VideoQualityOption("auto", "Auto (Adaptive)", isAuto = true),
                                onSelectQuality = onSelectQuality
                            )
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}

/** Audio tracks and audio enhancement controls. */
@Composable
private fun AudioOnlyTabContent(
    audioTracks: List<AudioTrackOption>,
    selectedAudioTrack: AudioTrackOption,
    onSelectAudioTrack: (AudioTrackOption) -> Unit,
    dialogueBoostLevel: DialogueBoostLevel,
    onSelectDialogueBoost: (DialogueBoostLevel) -> Unit,
    isNightModeDrcEnabled: Boolean,
    onToggleNightModeDrc: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        contentPadding = PaddingValues(bottom = 8.dp)
    ) {
        // Section: Audio tracks
        val displayTracks = audioTracks.filter { it.displayName.isNotBlank() && !it.displayName.contains("Track -1", ignoreCase = true) }
        if (displayTracks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.spacing20, vertical = Dimens.spacing24),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No additional audio tracks found",
                        style = PlayerTokens.SheetSubtitle,
                        color = EuthopiarColors.TextWhite72
                    )
                }
            }
        } else {
            itemsIndexed(displayTracks) { idx, track ->
                val isSelected = track.id == selectedAudioTrack.id
                DrawerSelectionRow(
                    title = track.displayName,
                    meta = if (track.isAuto) "Default Track" else null,
                    isSelected = isSelected,
                    onClick = { onSelectAudioTrack(track) }
                )
            }
        }

        // Section: Audio enhancements
        item {
            Spacer(modifier = Modifier.height(Dimens.spacing16))
            Text(
                text = "Audio enhancements",
                style = PlayerTokens.SectionLabel,
                modifier = Modifier.padding(start = Dimens.spacing20, top = Dimens.spacing12, bottom = Dimens.spacing8)
            )
        }

        // Dialogue Boost Selection Row (Section 3.5)
        item {
            ResponsiveDialogueBoostControl(
                selectedLevel = dialogueBoostLevel,
                onSelectLevel = onSelectDialogueBoost
            )
        }

        // Night Mode DRC Row
        item {
            DrawerActionToggleRow(
                title = "Night Mode DRC",
                subtitle = "Compresses dynamic range so loud sounds are tempered",
                checked = isNightModeDrcEnabled,
                onCheckedChange = onToggleNightModeDrc
            )
        }
    }
}

/**
 * Dedicated Subtitles Only Tab Content with clean Tracks | Style & Place switcher.
 */
@Composable
private fun SubtitlesOnlyTabContent(
    subtitles: List<SubtitleOption>,
    selectedSubtitle: SubtitleOption,
    onSelectSubtitle: (SubtitleOption) -> Unit,
    subtitleOffsetMs: Long,
    onAdjustSubtitleOffset: (Long) -> Unit,
    onResetSubtitleOffset: () -> Unit,
    isSearchingExternalSubtitles: Boolean,
    onSearchExternalSubtitles: () -> Unit,
    captionStyle: CaptionStyleConfig,
    onApplySubtitlePreset: (SubtitlePreset) -> Unit,
    onSubtitleSizeChange: (Int) -> Unit,
    onSubtitleColorChange: (String) -> Unit,
    onCaptionFontStyleChange: (CaptionFontStyle) -> Unit,
    onCaptionBoldChange: (Boolean) -> Unit,
    onCaptionEdgeStyleChange: (CaptionEdgeStyle) -> Unit,
    onCaptionBackgroundStyleChange: (CaptionBackgroundStyle) -> Unit,
    onCaptionBackgroundOpacityChange: (Int) -> Unit,
    onCaptionAnimationStyleChange: (CaptionAnimationStyle) -> Unit,
    onCaptionVerticalPositionChange: (CaptionVerticalPosition) -> Unit,
    onCaptionHorizontalAlignChange: (CaptionHorizontalAlign) -> Unit,
    onCaptionVerticalOffsetChange: (Int) -> Unit,
    onResetCaptionStyle: () -> Unit,
    onInteraction: () -> Unit
) {
    var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Tracks, 1 = Style & Place
    var previewReplayKey by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Subtitle tracks and styling
        DrawerCaptionSegmentedRow(
            options = listOf(0, 1),
            selected = activeSubTab,
            labelFor = { if (it == 0) "Tracks" else "Style & place" },
            onSelect = {
                activeSubTab = it
                onInteraction()
            },
            modifier = Modifier.padding(horizontal = 12.dp),
            role = Role.Tab
        )

        if (activeSubTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacing4),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {

                val isOffSelected = selectedSubtitle.id == "off" || selectedSubtitle.label.equals("Off", ignoreCase = true)
                item {
                    DrawerSelectionRow(
                        title = "Off",
                        meta = "Disable subtitles",
                        isSelected = isOffSelected,
                        onClick = { onSelectSubtitle(SubtitleOption("off", "Off")) }
                    )
                }

                val displaySubs = subtitles.filter { it.id != "off" && !it.label.equals("Off", ignoreCase = true) }
                itemsIndexed(displaySubs) { _, sub ->
                    val isSelected = sub.id == selectedSubtitle.id
                    DrawerSelectionRow(
                        title = sub.label,
                        meta = sub.language ?: "Subtitles",
                        isSelected = isSelected,
                        onClick = { onSelectSubtitle(sub) }
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = Dimens.minTouchTarget)
                            .tvFocusable(shape = ShapeS)
                            .playerPressable(
                                enabled = !isSearchingExternalSubtitles,
                                role = Role.Button,
                                onClickLabel = "Search online subtitles",
                                onClick = onSearchExternalSubtitles
                            )
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isSearchingExternalSubtitles) {
                            BufferingSpinnerArc(modifier = Modifier.size(Dimens.iconM))
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_player_subtitles),
                                contentDescription = null,
                                tint = Accent,
                                modifier = Modifier.size(Dimens.iconM)
                            )
                        }
                        Text(
                            text = if (isSearchingExternalSubtitles) "Searching subtitles" else "Search online subtitles",
                            style = PlayerTokens.PillText,
                            color = Accent
                        )
                    }
                }

                // Subtitle Sync / Delay Adjustment
                item {
                    Spacer(modifier = Modifier.height(Dimens.spacing12))
                    Text(
                        text = "Subtitle synchronization",
                        style = PlayerTokens.SectionLabel,
                        modifier = Modifier.padding(start = Dimens.spacing20, top = Dimens.spacing8, bottom = Dimens.spacing8)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.spacing20, vertical = Dimens.spacing8)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Offset",
                                style = PlayerTokens.RowTitle
                            )
                            Text(
                                text = if (subtitleOffsetMs == 0L) "0 ms" else "${subtitleOffsetMs} ms",
                                style = PlayerTokens.Timecode,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(Dimens.spacing8))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                        ) {
                            listOf(
                                "-250ms" to { onAdjustSubtitleOffset(-250L) },
                                "-50ms" to { onAdjustSubtitleOffset(-50L) },
                                "Reset" to onResetSubtitleOffset,
                                "+50ms" to { onAdjustSubtitleOffset(50L) },
                                "+250ms" to { onAdjustSubtitleOffset(250L) }
                            ).forEach { (label, action) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(Dimens.minTouchTarget)
                                        .playerPressable(role = Role.Button, onClickLabel = label, onClick = action),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(Dimens.chipHeight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = PlayerTokens.PillText.copy(fontSize = 11.sp),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(Dimens.spacing8))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.spacing20)
                            .height(HairlineWidth)
                            .background(EuthopiarColors.HairlineDivider)
                    )
                }
            }
        } else {
            val activePreset = remember(captionStyle) { SubtitlePreset.matchingPreset(captionStyle) }
            val sampleLine = if (previewReplayKey % 2 == 0) {
                "We'll always have Paris."
            } else {
                "Here's looking at you, kid."
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacing12),
                contentPadding = PaddingValues(start = Dimens.spacing20, end = Dimens.spacing20, bottom = 28.dp)
            ) {
                // Live Compact Preview Stage
                item {
                    val stageShape = RoundedCornerShape(12.dp)
                    val previewAlignment = when (captionStyle.verticalPosition) {
                        CaptionVerticalPosition.TOP -> when (captionStyle.horizontalAlign) {
                            CaptionHorizontalAlign.START -> Alignment.TopStart
                            CaptionHorizontalAlign.CENTER -> Alignment.TopCenter
                            CaptionHorizontalAlign.END -> Alignment.TopEnd
                        }
                        CaptionVerticalPosition.LOWER_THIRD -> when (captionStyle.horizontalAlign) {
                            CaptionHorizontalAlign.START -> Alignment.CenterStart
                            CaptionHorizontalAlign.CENTER -> Alignment.Center
                            CaptionHorizontalAlign.END -> Alignment.CenterEnd
                        }
                        CaptionVerticalPosition.BOTTOM -> when (captionStyle.horizontalAlign) {
                            CaptionHorizontalAlign.START -> Alignment.BottomStart
                            CaptionHorizontalAlign.CENTER -> Alignment.BottomCenter
                            CaptionHorizontalAlign.END -> Alignment.BottomEnd
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(stageShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF141822), Color(0xFF0A0C12), Color(0xFF12151E))
                                )
                            )
                            .border(HairlineWidth, Color.White.copy(alpha = 0.14f), stageShape)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        AnimatedCaptionCue(
                            text = sampleLine,
                            config = captionStyle,
                            fontSizeOverrideSp = (captionStyle.safeFontSizeSp * 0.78f).toInt().coerceIn(12, 22),
                            maxLines = 2,
                            replayKey = previewReplayKey,
                            modifier = Modifier.align(previewAlignment)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .border(HairlineWidth, Color.White.copy(alpha = 0.16f), CircleShape)
                                .playerPressable(
                                    role = Role.Button,
                                    onClickLabel = "Replay caption animation",
                                    onClick = {
                                        previewReplayKey++
                                        onInteraction()
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Replay",
                                tint = EuthopiarColors.TextWhite82,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // 1-Tap Cinema Presets
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Presets", style = PlayerTokens.SectionLabel)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SubtitlePreset.entries.forEach { preset ->
                                val selected = activePreset == preset
                                DrawerCaptionOptionChip(
                                    label = preset.label,
                                    selected = selected,
                                    onClick = {
                                        onApplySubtitlePreset(preset)
                                        previewReplayKey++
                                        onInteraction()
                                    }
                                )
                            }
                        }
                    }
                }

                // Size & Bold
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Text size", style = PlayerTokens.RowTitle)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DrawerCaptionOptionChip(
                                label = "−",
                                selected = false,
                                onClick = {
                                    onSubtitleSizeChange((captionStyle.safeFontSizeSp - 2).coerceAtLeast(CaptionStyleConfig.MIN_FONT_SIZE_SP))
                                    onInteraction()
                                }
                            )
                            Text(
                                text = "${captionStyle.safeFontSizeSp}sp",
                                style = PlayerTokens.Timecode.tabularNumbers(),
                                color = Color.White
                            )
                            DrawerCaptionOptionChip(
                                label = "+",
                                selected = false,
                                onClick = {
                                    onSubtitleSizeChange((captionStyle.safeFontSizeSp + 2).coerceAtMost(CaptionStyleConfig.MAX_FONT_SIZE_SP))
                                    onInteraction()
                                }
                            )
                        }
                    }
                }

                // 6 Cinema Text Colors
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Text color", style = PlayerTokens.SectionLabel)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SubtitleColors.allPresets.forEach { (key, color) ->
                                val selected = captionStyle.color.equals(key, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .playerPressable(
                                            role = Role.RadioButton,
                                            onClickLabel = SubtitleColors.displayLabel(key),
                                            onClick = {
                                                onSubtitleColorChange(key)
                                                onInteraction()
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (selected) 30.dp else 24.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                width = if (selected) 2.dp else 0.75.dp,
                                                color = if (selected) Color.White else Color.White.copy(alpha = 0.28f),
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                // Font Style + Bold
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Font", style = PlayerTokens.SectionLabel)
                            DrawerCaptionOptionChip(
                                label = if (captionStyle.isBold) "Bold · On" else "Bold · Off",
                                selected = captionStyle.isBold,
                                onClick = {
                                    onCaptionBoldChange(!captionStyle.isBold)
                                    onInteraction()
                                }
                            )
                        }
                        DrawerCaptionSegmentedRow(
                            options = CaptionFontStyle.entries,
                            selected = captionStyle.fontStyle,
                            labelFor = { it.shortLabel },
                            onSelect = {
                                onCaptionFontStyleChange(it)
                                onInteraction()
                            }
                        )
                    }
                }

                // Edge / Outline Style
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Text edge", style = PlayerTokens.SectionLabel)
                        DrawerCaptionSegmentedRow(
                            options = CaptionEdgeStyle.entries,
                            selected = captionStyle.edgeStyle,
                            labelFor = { it.shortLabel },
                            onSelect = {
                                onCaptionEdgeStyleChange(it)
                                onInteraction()
                            }
                        )
                    }
                }

                // Background Style + Opacity
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Background", style = PlayerTokens.SectionLabel)
                        DrawerCaptionSegmentedRow(
                            options = CaptionBackgroundStyle.entries,
                            selected = captionStyle.backgroundStyle,
                            labelFor = { it.shortLabel },
                            onSelect = {
                                onCaptionBackgroundStyleChange(it)
                                onInteraction()
                            }
                        )
                        AnimatedVisibility(visible = captionStyle.backgroundStyle != CaptionBackgroundStyle.NONE) {
                            Column(modifier = Modifier.padding(top = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Backdrop opacity",
                                        style = PlayerTokens.SheetSubtitle,
                                        color = EuthopiarColors.TextWhite72
                                    )
                                    Text(
                                        text = "${captionStyle.safeBackgroundOpacityPercent}%",
                                        style = PlayerTokens.Timecode.tabularNumbers(),
                                        color = Color.White
                                    )
                                }
                                Slider(
                                    value = captionStyle.safeBackgroundOpacityPercent.toFloat(),
                                    onValueChange = {
                                        onCaptionBackgroundOpacityChange(it.toInt().coerceIn(15, 95))
                                        onInteraction()
                                    },
                                    valueRange = 15f..95f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color.White,
                                        activeTrackColor = Color.White.copy(alpha = 0.78f),
                                        inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(28.dp)
                                )
                            }
                        }
                    }
                }

                // Caption Animations (2 clean rows of 3)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Animation", style = PlayerTokens.SectionLabel)
                        val row1 = CaptionAnimationStyle.entries.take(3)
                        val row2 = CaptionAnimationStyle.entries.drop(3)
                        DrawerCaptionSegmentedRow(
                            options = row1,
                            selected = captionStyle.animationStyle,
                            labelFor = { it.shortLabel },
                            onSelect = {
                                onCaptionAnimationStyleChange(it)
                                previewReplayKey++
                                onInteraction()
                            }
                        )
                        DrawerCaptionSegmentedRow(
                            options = row2,
                            selected = captionStyle.animationStyle,
                            labelFor = { it.shortLabel },
                            onSelect = {
                                onCaptionAnimationStyleChange(it)
                                previewReplayKey++
                                onInteraction()
                            }
                        )
                    }
                }

                // Placement: Vertical Position + Horizontal Align + Height Offset
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(text = "Placement", style = PlayerTokens.SectionLabel)
                        DrawerCaptionSegmentedRow(
                            options = CaptionVerticalPosition.entries,
                            selected = captionStyle.verticalPosition,
                            labelFor = { it.shortLabel },
                            onSelect = {
                                onCaptionVerticalPositionChange(it)
                                onInteraction()
                            }
                        )
                        DrawerCaptionSegmentedRow(
                            options = CaptionHorizontalAlign.entries,
                            selected = captionStyle.horizontalAlign,
                            labelFor = { it.label },
                            onSelect = {
                                onCaptionHorizontalAlignChange(it)
                                onInteraction()
                            }
                        )
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (captionStyle.verticalPosition == CaptionVerticalPosition.TOP) {
                                        "Top distance"
                                    } else {
                                        "Height from bottom"
                                    },
                                    style = PlayerTokens.SheetSubtitle,
                                    color = EuthopiarColors.TextWhite72
                                )
                                Text(
                                    text = "${captionStyle.safeVerticalOffsetPercent}%",
                                    style = PlayerTokens.Timecode.tabularNumbers(),
                                    color = Color.White
                                )
                            }
                            Slider(
                                value = captionStyle.safeVerticalOffsetPercent.toFloat(),
                                onValueChange = {
                                    onCaptionVerticalOffsetChange(
                                        (it / 2f).toInt() * 2
                                    )
                                    onInteraction()
                                },
                                valueRange = 0f..CaptionStyleConfig.MAX_VERTICAL_OFFSET_PERCENT.toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = Color.White.copy(alpha = 0.78f),
                                    inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.fillMaxWidth().height(28.dp)
                            )
                        }
                    }
                }

                // Reset Caption Style
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = Dimens.minTouchTarget)
                            .tvFocusable(shape = ShapeS)
                            .playerPressable(
                                role = Role.Button,
                                onClickLabel = "Reset caption style",
                                onClick = {
                                    onResetCaptionStyle()
                                    previewReplayKey++
                                    onInteraction()
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Reset caption style",
                            style = PlayerTokens.PillText.copy(fontSize = 12.sp),
                            color = Accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerCaptionOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier = Modifier
            .heightIn(min = Dimens.minTouchTarget)
            .clip(shape)
            .semantics { this.selected = selected }
            .tvFocusable(shape = shape)
            .playerPressable(role = Role.RadioButton, onClickLabel = label, onClick = onClick)
            .padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = PlayerTokens.PillText.copy(
                fontSize = 11.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) Accent else EuthopiarColors.TextWhite88,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun <T> DrawerCaptionSegmentedRow(
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    role: Role = Role.RadioButton
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { option ->
            val isActive = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Dimens.minTouchTarget)
                    .semantics { this.selected = isActive }
                    .tvFocusable(shape = ShapeS)
                    .playerPressable(
                        role = role,
                        onClickLabel = labelFor(option),
                        onClick = { onSelect(option) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelFor(option),
                    style = PlayerTokens.PillText.copy(
                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isActive) Accent else EuthopiarColors.TextWhite72,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                if (isActive) {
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

/**
 * Audio & Subtitles Tab Content.
 */
@Composable
private fun AudioSubtitlesTabContent(
    audioTracks: List<AudioTrackOption>,
    selectedAudioTrack: AudioTrackOption,
    onSelectAudioTrack: (AudioTrackOption) -> Unit,
    subtitles: List<SubtitleOption>,
    selectedSubtitle: SubtitleOption,
    onSelectSubtitle: (SubtitleOption) -> Unit,
    subtitleOffsetMs: Long,
    onAdjustSubtitleOffset: (Long) -> Unit,
    onResetSubtitleOffset: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 8.dp)
    ) {
        item {
            Text(
                text = "Audio",
                style = PlayerTokens.SectionLabel,
                modifier = Modifier.padding(start = Dimens.spacing20, top = Dimens.spacing16, bottom = Dimens.spacing8)
            )
        }
        val displayTracks = audioTracks.filter { it.displayName.isNotBlank() && !it.displayName.contains("Track -1", ignoreCase = true) }
        itemsIndexed(displayTracks) { idx, track ->
            val isSelected = track.id == selectedAudioTrack.id
            DrawerSelectionRow(
                title = track.displayName,
                meta = if (track.isAuto) "Default" else null,
                isSelected = isSelected,
                onClick = { onSelectAudioTrack(track) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(Dimens.spacing16))
            Text(
                text = "Subtitles",
                style = PlayerTokens.SectionLabel,
                modifier = Modifier.padding(start = Dimens.spacing20, top = Dimens.spacing8, bottom = Dimens.spacing8)
            )
        }

        val isOffSelected = selectedSubtitle.id == "off" || selectedSubtitle.label.equals("Off", ignoreCase = true)
        item {
            DrawerSelectionRow(
                title = "Off",
                meta = null,
                isSelected = isOffSelected,
                onClick = { onSelectSubtitle(SubtitleOption("off", "Off")) }
            )
        }

        val displaySubs = subtitles.filter { it.id != "off" && !it.label.equals("Off", ignoreCase = true) }
        itemsIndexed(displaySubs) { idx, sub ->
            val isSelected = sub.id == selectedSubtitle.id
            DrawerSelectionRow(
                title = sub.label,
                meta = sub.language,
                isSelected = isSelected,
                onClick = { onSelectSubtitle(sub) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(Dimens.spacing16))
            Text(
                text = "Subtitle timing",
                style = PlayerTokens.SectionLabel,
                modifier = Modifier.padding(start = Dimens.spacing20, top = Dimens.spacing8, bottom = Dimens.spacing8)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = Dimens.spacing20),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Delay: ${subtitleOffsetMs}ms",
                    style = PlayerTokens.RowTitle.tabularNumbers(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = Dimens.minTouchTarget)
                            .playerPressable(role = Role.Button, onClickLabel = "-50ms", onClick = { onAdjustSubtitleOffset(-50L) }),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(Dimens.chipHeight)
                                .padding(horizontal = Dimens.spacing12),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "-50ms", style = PlayerTokens.PillText, maxLines = 1, softWrap = false)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .heightIn(min = Dimens.minTouchTarget)
                            .playerPressable(role = Role.Button, onClickLabel = "+50ms", onClick = { onAdjustSubtitleOffset(50L) }),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(Dimens.chipHeight)
                                .padding(horizontal = Dimens.spacing12),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "+50ms", style = PlayerTokens.PillText, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.spacing20)
                    .height(HairlineWidth)
                    .background(EuthopiarColors.HairlineDivider)
            )
        }
    }
}

/**
 * Video Quality Tab Content.
 */
@Composable
private fun QualityTabContent(
    qualities: List<VideoQualityOption>,
    selectedQuality: VideoQualityOption,
    onSelectQuality: (VideoQualityOption) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 8.dp)
    ) {
        items(items = qualities, key = { it.id }) { quality ->
            val (_, title) = resolveQualityFullTitle(quality)
            val meta = when {
                (quality.id == "auto" || quality.isAuto) && (quality.height ?: 0) <= 0 ->
                    "Adapts to available bandwidth"
                quality.bitrate != null && quality.bitrate > 0 -> "${quality.bitrate / 1000} kbps"
                quality.height != null -> "${quality.height}p video stream"
                else -> null
            }
            DrawerSelectionRow(
                title = title,
                meta = meta,
                isSelected = quality.id == selectedQuality.id,
                onClick = { onSelectQuality(quality) }
            )
        }
    }
}

/**
 * Playback Speed Tab Content.
 */
@Composable
private fun SpeedTabContent(
    playbackSpeed: Float,
    onSelectSpeed: (Float) -> Unit
) {
    val speeds = listOf(
        0.5f to "0.5x",
        0.75f to "0.75x",
        1.0f to "1.0x (Normal)",
        1.25f to "1.25x",
        1.5f to "1.5x",
        2.0f to "2.0x"
    )

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 8.dp)
    ) {
        itemsIndexed(speeds) { idx, (spd, label) ->
            val isSelected = playbackSpeed == spd
            DrawerSelectionRow(
                title = label,
                meta = null,
                isSelected = isSelected,
                onClick = { onSelectSpeed(spd) }
            )
        }
    }
}

/**
 * Sleep Timer Tab Content.
 */
@Composable
private fun SleepTimerTabContent(
    selectedSleepTimer: SleepTimerOption,
    sleepTimerRemainingSeconds: Int?,
    onSelectSleepTimer: (SleepTimerOption) -> Unit
) {
    val options: List<Pair<SleepTimerOption, String>> = listOf(
        SleepTimerOption.OFF to "Off",
        SleepTimerOption.MIN_15 to "15 minutes",
        SleepTimerOption.MIN_30 to "30 minutes",
        SleepTimerOption.MIN_45 to "45 minutes",
        SleepTimerOption.MIN_60 to "60 minutes",
        SleepTimerOption.END_OF_EPISODE to "End of episode"
    )

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 8.dp)
    ) {
        itemsIndexed(options) { idx, (opt, label) ->
            val isSelected = selectedSleepTimer == opt
            val meta = if (isSelected && sleepTimerRemainingSeconds != null && sleepTimerRemainingSeconds > 0) {
                "${sleepTimerRemainingSeconds / 60}m remaining"
            } else null

            DrawerSelectionRow(
                title = label,
                meta = meta,
                isSelected = isSelected,
                onClick = { onSelectSleepTimer(opt) }
            )
        }
    }
}

/**
 * Player Settings Panel Content.
 */
@Composable
private fun PlayerSettingsPanelContent(
    aspectRatioMode: AspectRatioMode,
    onSelectAspectRatio: (AspectRatioMode) -> Unit,
    videoDecoderMode: VideoDecoderMode,
    activeVideoDecoderName: String?,
    onSelectVideoDecoderMode: (VideoDecoderMode) -> Unit,
    onOpenSleepTimer: () -> Unit,
    isPipSupported: Boolean,
    onEnterPip: () -> Unit,
    onLockScreen: () -> Unit,
    seekIntervalSeconds: Int,
    onSelectSeekInterval: (Int) -> Unit,
    smartFailoverEnabled: Boolean,
    onToggleSmartFailover: (Boolean) -> Unit,
    dialogueBoostLevel: DialogueBoostLevel,
    onSelectDialogueBoost: (DialogueBoostLevel) -> Unit,
    isNightModeDrcEnabled: Boolean,
    onToggleNightModeDrc: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacing4),
        contentPadding = PaddingValues(bottom = 8.dp)
    ) {
        item {
            Text(
                text = "Playback preferences",
                style = PlayerTokens.SectionLabel,
                modifier = Modifier.padding(start = Dimens.spacing20, top = Dimens.spacing16, bottom = Dimens.spacing8)
            )
        }

        // Aspect Ratio Mode Segmented Row
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.spacing20, vertical = Dimens.spacing8)
            ) {
                Text(
                    text = "Aspect Ratio",
                    style = PlayerTokens.RowTitle
                )
                Spacer(modifier = Modifier.height(Dimens.spacing4))
                Text(
                    text = "Adjust video frame scaling and crop",
                    style = PlayerTokens.RowMeta
                )
                Spacer(modifier = Modifier.height(Dimens.spacing8))
                val modes = listOf(
                    AspectRatioMode.FIT to "Fit",
                    AspectRatioMode.ZOOM to "Fill",
                    AspectRatioMode.FIXED_16_9 to "16:9",
                    AspectRatioMode.STRETCH to "Stretch"
                )
                DrawerCaptionSegmentedRow(
                    options = modes.map { it.first },
                    selected = aspectRatioMode,
                    labelFor = { mode -> modes.first { it.first == mode }.second },
                    onSelect = onSelectAspectRatio
                )
            }
        }

        // Video Decoder Mode (Auto / HW / SW)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.spacing20, vertical = Dimens.spacing8)
            ) {
                Text(
                    text = "Video Decoder",
                    style = PlayerTokens.RowTitle
                )
                Spacer(modifier = Modifier.height(Dimens.spacing4))
                val activeCodecLabel = VideoDecoderSelectorPolicy.describeActiveDecoder(activeVideoDecoderName)
                val decoderHint = when {
                    activeCodecLabel != null -> "Active: $activeCodecLabel"
                    videoDecoderMode == VideoDecoderMode.SOFTWARE -> "Software decoding (best compatibility for downloads)"
                    videoDecoderMode == VideoDecoderMode.HARDWARE -> "Hardware acceleration (lower battery usage)"
                    else -> "Hardware preferred with automatic SW fallback"
                }
                Text(
                    text = decoderHint,
                    style = PlayerTokens.RowMeta,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(Dimens.spacing8))
                DrawerCaptionSegmentedRow(
                    options = VideoDecoderMode.entries,
                    selected = videoDecoderMode,
                    labelFor = { it.shortLabel },
                    onSelect = onSelectVideoDecoderMode
                )
            }
        }

        // Seek Interval
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.spacing20, vertical = Dimens.spacing8)
            ) {
                Text(
                    text = "Double Tap Seek Interval",
                    style = PlayerTokens.RowTitle
                )
                Spacer(modifier = Modifier.height(Dimens.spacing4))
                Text(
                    text = "Number of seconds to skip on double tap",
                    style = PlayerTokens.RowMeta
                )
                Spacer(modifier = Modifier.height(Dimens.spacing8))
                DrawerCaptionSegmentedRow(
                    options = listOf(5, 10, 15, 30),
                    selected = seekIntervalSeconds,
                    labelFor = { "${it}s" },
                    onSelect = onSelectSeekInterval
                )
            }
        }

        // Smart Failover Toggle
        item {
            DrawerActionToggleRow(
                title = "Smart Source Failover",
                subtitle = "Automatically switches to backup server if current stream stalls",
                checked = smartFailoverEnabled,
                onCheckedChange = onToggleSmartFailover
            )
        }

        // Section: Controls & display
        item {
            Spacer(modifier = Modifier.height(Dimens.spacing16))
            Text(
                text = "Controls & display",
                style = PlayerTokens.SectionLabel,
                modifier = Modifier.padding(start = Dimens.spacing20, top = Dimens.spacing12, bottom = Dimens.spacing8)
            )
        }

        item {
            DrawerSelectionRow(
                title = "Lock Screen Gestures",
                meta = "Disables on-screen taps and gestures",
                isSelected = false,
                onClick = onLockScreen
            )
        }

        item {
            DrawerSelectionRow(
                title = "Sleep Timer",
                meta = "Schedule playback shutdown",
                isSelected = false,
                onClick = onOpenSleepTimer
            )
        }

        if (isPipSupported) {
            item {
                DrawerSelectionRow(
                    title = "Picture-in-Picture",
                    meta = "Continue watching in a floating window",
                    isSelected = false,
                    onClick = onEnterPip
                )
            }
        }

        // Section: Audio enhancements
        item {
            Spacer(modifier = Modifier.height(Dimens.spacing16))
            Text(
                text = "Audio enhancements",
                style = PlayerTokens.SectionLabel,
                modifier = Modifier.padding(start = Dimens.spacing20, top = Dimens.spacing12, bottom = Dimens.spacing8)
            )
        }

        item {
            ResponsiveDialogueBoostControl(
                selectedLevel = dialogueBoostLevel,
                onSelectLevel = onSelectDialogueBoost
            )
        }

        item {
            DrawerActionToggleRow(
                title = "Night Mode DRC",
                subtitle = "Normalizes sudden loud sound effects",
                checked = isNightModeDrcEnabled,
                onCheckedChange = onToggleNightModeDrc
            )
        }
    }
}

/**
 * Toggle Row for Side Panel settings.
 */
@Composable
private fun DrawerActionToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .playerPressable(
                    role = Role.Switch,
                    onClickLabel = title,
                    onClick = { onCheckedChange(!checked) }
                )
                .padding(horizontal = Dimens.spacing20, vertical = Dimens.spacing12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = PlayerTokens.RowTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(Dimens.spacing4))
                Text(
                    text = subtitle,
                    style = PlayerTokens.RowMeta,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(Dimens.spacing16))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PlayerTokens.LabelDark,
                    checkedTrackColor = Color.White,
                    uncheckedThumbColor = Color.White.copy(alpha = 0.60f),
                    uncheckedTrackColor = PlayerTokens.VideoOverlayGlassBase,
                    uncheckedBorderColor = Color.White.copy(alpha = 0.20f)
                )
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.spacing20)
                .height(HairlineWidth)
                .background(EuthopiarColors.HairlineDivider)
        )
    }
}

@Composable
internal fun PlayerOptionMarker(isSelected: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(3.dp)
            .height(24.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(if (isSelected) Accent else Color.Transparent)
    )
}

/** Compact selection row with a leading accent marker. */
@Composable
private fun DrawerSelectionRow(
    title: String,
    meta: String?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics { selected = isSelected }
            .tvFocusable(shape = ShapeS)
            .playerPressable(
                role = Role.Button,
                onClickLabel = title,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PlayerOptionMarker(isSelected)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = PlayerTokens.RowTitle.tabularNumbers(),
                color = if (isSelected) Accent else Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!meta.isNullOrBlank()) {
                Text(
                    text = meta,
                    style = PlayerTokens.RowMeta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Dialogue boost uses the same flat choices as the other playback options. */
@Composable
fun ResponsiveDialogueBoostControl(
    selectedLevel: DialogueBoostLevel,
    onSelectLevel: (DialogueBoostLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(text = "Dialogue clarity boost", style = PlayerTokens.RowTitle)
        Text(
            text = selectedLevel.label,
            style = PlayerTokens.RowMeta,
            color = Accent
        )
        DrawerCaptionSegmentedRow(
            options = DialogueBoostLevel.entries,
            selected = selectedLevel,
            labelFor = { it.label.substringBefore(" (") },
            onSelect = onSelectLevel
        )
    }
}
