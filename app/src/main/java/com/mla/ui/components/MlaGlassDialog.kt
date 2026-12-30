package com.mla.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mla.data.preferences.GlassStyle
import com.mla.ui.icons.LucideIcons
import com.mla.ui.theme.AppGlassTypography
import com.mla.ui.theme.Accent
import com.mla.ui.theme.AppTypography
import com.mla.ui.theme.ApplyWindowBlurEffect
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.EuthopiarGlassTokens
import com.mla.ui.theme.EuthopiarLiquidGlassTokens
import com.mla.ui.theme.EuthopiarMotionTokens
import com.mla.ui.theme.HudExitEasing
import com.mla.ui.theme.LocalAmoledMode
import com.mla.ui.theme.LocalGlassStyle
import com.mla.ui.theme.LocalReduceMotion
import com.mla.ui.theme.LocalUiBlurEnabled
import com.mla.ui.theme.Motion
import com.mla.ui.theme.ShapeM
import com.mla.ui.theme.ShapeS
import com.mla.ui.theme.adaptiveHorizontalSafePadding
import com.mla.ui.theme.euthopiarGlassCard
import com.mla.ui.theme.glassElevationShadow
import com.mla.ui.theme.isLowEndHardware
import com.mla.ui.theme.pressable
import com.mla.ui.theme.rememberWindowDimensions
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch

/** Shared alert and confirmation dialog, including its in-window and separate-window hosts. */
@Composable
fun EuthopiarGlassDialog(
    title: String,
    message: String = "",
    confirmText: String = "Confirm",
    dismissText: String? = "Cancel",
    icon: ImageVector? = null,
    isDestructive: Boolean = false,
    itemPreview: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    useInWindowHost: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit = {},
    onDismissRequest: () -> Unit = onDismiss,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val cancelFocusRequester = remember { FocusRequester() }
    val isAmoled = LocalAmoledMode.current
    val uiBlurEnabled = LocalUiBlurEnabled.current
    val reduceMotion = LocalReduceMotion.current
    val isLiquidGlass = LocalGlassStyle.current == GlassStyle.LIQUID
    val density = LocalDensity.current
    val isLowEnd = remember(context) { context.isLowEndHardware() }

    val dialogProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    var isDismissing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (reduceMotion) {
            dialogProgress.snapTo(1f)
        } else {
            dialogProgress.animateTo(
                targetValue = 1f,
                animationSpec = if (isLiquidGlass) {
                    EuthopiarMotionTokens.SpringLiquidDialogEnter
                } else {
                    EuthopiarMotionTokens.SpringDialogScale
                }
            )
        }
        try {
            cancelFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    val dismissWithAnim: (() -> Unit) -> Unit = { action ->
        if (!isDismissing) {
            isDismissing = true
            if (reduceMotion) {
                action()
            } else {
                coroutineScope.launch {
                    dialogProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = Motion.DurationExit, easing = HudExitEasing)
                    )
                    action()
                }
            }
        }
    }

    val animValue = dialogProgress.value.coerceIn(0f, 1.05f)
    val initialScale = if (isLiquidGlass) {
        EuthopiarMotionTokens.LiquidDialogInitialScale
    } else {
        EuthopiarMotionTokens.DialogInitialScale
    }
    val cardScale = if (reduceMotion) 1f else initialScale + (1f - initialScale) * animValue
    val cardTranslationY = if (reduceMotion || !isLiquidGlass) 0f else {
        (1f - animValue).coerceIn(0f, 1f) * with(density) { 12.dp.toPx() }
    }
    val cardAlpha = if (reduceMotion) 1f else animValue.coerceIn(0f, 1f)
    val targetScrimAlpha = if (isLiquidGlass) {
        EuthopiarLiquidGlassTokens.DialogScrimAlpha
    } else {
        EuthopiarGlassTokens.ScrimAlpha
    }
    val scrimColor = if (isLiquidGlass) EuthopiarLiquidGlassTokens.DialogScrimTint else Color.Black
    val scrimAlpha = if (reduceMotion) targetScrimAlpha else {
        (targetScrimAlpha * animValue).coerceIn(0f, targetScrimAlpha)
    }

    val renderModalBody: @Composable (HazeState?) -> Unit = { activeHazeState ->
        val cardShape = ShapeM
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimColor.copy(alpha = scrimAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { dismissWithAnim(onDismissRequest) }
                ),
            contentAlignment = Alignment.Center
        ) {
            val windowDims = rememberWindowDimensions()
            Box(
                modifier = modifier
                    .adaptiveHorizontalSafePadding(baseStart = Dimens.spacing16, baseEnd = Dimens.spacing16, includeRailClearance = false)
                    .widthIn(max = Dimens.maxDialogWidth)
                    .fillMaxWidth()
                    .heightIn(max = windowDims.dialogMaxHeight())
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                        translationY = cardTranslationY
                        alpha = cardAlpha
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Intercept clicks inside card
                    )
                    .glassElevationShadow(
                        cornerRadius = 12.dp,
                        elevationAlpha = if (isLiquidGlass) 0.36f else 0.24f,
                        ambientBlur = 20.dp,
                        ambientDrop = 10.dp
                    )
                    .euthopiarGlassCard(
                        shape = cardShape,
                        hazeState = activeHazeState ?: hazeState,
                        isAmoled = isAmoled,
                        blurRadius = EuthopiarGlassTokens.AppleFrostBlurRadius,
                        useSpecularBrush = false,
                        cornerRadius = 12.dp
                    )
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    val actionColor = if (isDestructive) EuthopiarColors.Error else Accent
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = actionColor,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(ShapeS)
                                    .background(actionColor.copy(alpha = 0.12f))
                                    .padding(9.dp)
                            )
                        }
                        Text(
                            text = title,
                            style = AppGlassTypography.sheetTitle,
                            modifier = Modifier.weight(1f),
                            color = EuthopiarColors.TextWhite96
                        )
                    }

                    if (message.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = message, style = AppGlassTypography.body)
                    }

                    if (itemPreview != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        itemPreview()
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Box(Modifier.fillMaxWidth().height(Dimens.HairlineWidth).background(EuthopiarColors.HairlineDivider))
                    Spacer(modifier = Modifier.height(12.dp))

                    val hasDismiss = !dismissText.isNullOrBlank()
                    DialogActionButton(
                        label = confirmText,
                        fill = actionColor,
                        textColor = EuthopiarColors.TextDark,
                        modifier = if (hasDismiss) Modifier else Modifier.focusRequester(cancelFocusRequester),
                        onClick = {
                            try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                            dismissWithAnim(onConfirm)
                        }
                    )
                    if (hasDismiss) {
                        Spacer(modifier = Modifier.height(8.dp))
                        DialogActionButton(
                            label = dismissText!!,
                            fill = EuthopiarColors.SurfaceSubtle,
                            textColor = EuthopiarColors.TextWhite96,
                            modifier = Modifier.focusRequester(cancelFocusRequester),
                            onClick = {
                                try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                                dismissWithAnim(onDismiss)
                            }
                        )
                    }
                }
            }
        }
    }

    val overlayHost = if (useInWindowHost) rememberWindowSafeGlassOverlayHost() else null
    val overlayKey = remember { Any() }

    if (overlayHost != null) {
        BackHandler { dismissWithAnim(onDismissRequest) }
        RegisterInWindowGlassOverlay(
            host = overlayHost,
            key = overlayKey,
            visible = true
        ) { hostHaze ->
            renderModalBody(hostHaze)
        }
    } else {
        Dialog(
            onDismissRequest = { dismissWithAnim(onDismissRequest) },
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
                usePlatformDefaultWidth = false
            )
        ) {
            IsolateSeparateWindowOverlayLocals {
                ApplyWindowBlurEffect(
                    enabled = uiBlurEnabled && !isLowEnd,
                    blurRadiusPx = 76,
                    dismissing = isDismissing
                )
                renderModalBody(null)
            }
        }
    }
}

@Composable
private fun DialogActionButton(
    label: String,
    fill: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.buttonHeight)
            .clip(ShapeS)
            .background(fill)
            .pressable(scaleDown = 0.98f, onClickLabel = label, onClick = onClick)
            .tvFocusable(shape = ShapeS, focusedScale = 1.02f)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = AppGlassTypography.primaryButton,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Item row bounded by two 0.5dp hairlines (white 10%) with 12dp vertical padding.
 * Displays a single poster preview (36x52dp, 8dp radius), title, and metadata.
 */
@Composable
fun EuthopiarDialogSingleItemRow(
    title: String,
    metadata: String? = null,
    posterUrl: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.HairlineWidth)
                .background(EuthopiarColors.HairlineDivider)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.spacing12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!posterUrl.isNullOrBlank()) {
                AppAsyncImage(
                    model = posterUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 36.dp, height = 52.dp)
                        .clip(ShapeS)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 52.dp)
                        .clip(ShapeS)
                        .background(EuthopiarColors.SurfaceSubtle)
                        .border(Dimens.HairlineWidth, EuthopiarColors.HairlineBorder, ShapeS),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = LucideIcons.Film,
                        contentDescription = null,
                        tint = EuthopiarColors.TextWhite54,
                        modifier = Modifier.size(Dimens.iconM)
                    )
                }
            }

            Spacer(modifier = Modifier.width(Dimens.spacing12))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = AppTypography.labelLarge,
                    color = EuthopiarColors.TextWhite96,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!metadata.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(Dimens.spacing2))
                    Text(
                        text = metadata,
                        style = AppGlassTypography.caption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.HairlineWidth)
                .background(EuthopiarColors.HairlineDivider)
        )
    }
}

/**
 * Item row bounded by two 0.5dp hairlines (white 10%) with 12dp vertical padding.
 * Displays up to 3 overlapping posters (28x40dp, 8dp radius) and a summary label.
 */
@Composable
fun EuthopiarDialogMultiItemRow(
    posterUrls: List<String>,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.HairlineWidth)
                .background(EuthopiarColors.HairlineDivider)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.spacing12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val displayPosters = posterUrls.take(3)
            val stackWidth = if (displayPosters.isNotEmpty()) {
                (28 + (displayPosters.size - 1) * 16).dp
            } else {
                28.dp
            }
            Box(
                modifier = Modifier.size(width = stackWidth, height = 40.dp)
            ) {
                displayPosters.forEachIndexed { index, url ->
                    Box(
                        modifier = Modifier
                            .padding(start = (index * 16).dp)
                            .size(width = 28.dp, height = 40.dp)
                            .clip(ShapeS)
                            .border(Dimens.HairlineWidth, EuthopiarColors.HairlineBorder, ShapeS)
                    ) {
                        AppAsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(Dimens.spacing12))

            Text(
                text = label,
                style = AppTypography.labelLarge,
                color = EuthopiarColors.TextWhite96,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.HairlineWidth)
                .background(EuthopiarColors.HairlineDivider)
        )
    }
}
