package com.mla.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mla.core.registry.PluginRegistry
import com.mla.ui.icons.LucideIcons
import com.mla.ui.splash.AppLaunchCoordinator
import com.mla.ui.theme.AppFontFamily
import com.mla.ui.theme.AppTypography
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.EuthopiarHeaderTokens
import com.mla.ui.theme.LiquidBackdropController
import com.mla.ui.theme.LocalAmoledMode
import com.mla.ui.theme.LocalReduceMotion
import com.mla.ui.theme.adaptiveHorizontalSafePadding
import com.mla.ui.theme.liquidButtonIconMotion
import com.mla.ui.theme.rememberWindowDimensions
import dev.chrisbanes.haze.HazeState

/**
 * A plain header surface which can fade over large artwork while scrolling.
 */
@Composable
fun BoxScope.EuthopiarHeaderBackdrop(
    glassFraction: () -> Float,
    hazeState: HazeState?,
    liquidBackdropController: LiquidBackdropController? = null,
    showArtworkScrim: Boolean = false,
    pixelBannerKey: String? = null,
    modifier: Modifier = Modifier
) {
    val isAmoled = LocalAmoledMode.current
    val background = if (isAmoled) EuthopiarColors.AmoledBackground else EuthopiarColors.Background
    Box(
        modifier = modifier
            .matchParentSize()
            .drawBehind {
                val fraction = glassFraction().coerceIn(0f, 1f)
                if (showArtworkScrim && fraction < 1f) {
                    drawRect(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.50f * (1f - fraction)), Color.Transparent)
                        )
                    )
                }
                drawRect(background.copy(alpha = fraction))
            }
    )
}

/** Sticky screen header with safe-area padding and a simple fade. */
@Composable
fun EuthopiarStickyHeaderBar(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    glassFraction: () -> Float = { 1f },
    hazeState: HazeState? = null,
    liquidBackdropController: LiquidBackdropController? = null,
    showArtworkScrim: Boolean = false,
    pixelBannerKey: String? = null,
    horizontalBasePadding: Dp? = null,
    includeRailClearance: Boolean = true,
    maxContentWidth: Dp = Dp.Unspecified,
    extraBottomContent: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.(isFloatingOverArtwork: Boolean) -> Unit
) {
    val windowDimensions = rememberWindowDimensions()
    val reduceMotion = LocalReduceMotion.current
    val visibilityProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(160),
        label = "stickyHeaderAlpha"
    )

    if (!visible && visibilityProgress <= EuthopiarHeaderTokens.GlassActivationThreshold) return

    val resolvedHorizontalMargin = horizontalBasePadding ?: windowDimensions.horizontalMargin
    val isFloatingOverArtwork by remember(glassFraction) {
        derivedStateOf { glassFraction().coerceIn(0f, 1f) < EuthopiarHeaderTokens.FloatingButtonsThreshold }
    }
    val resolvedBarHeight = EuthopiarHeaderTokens.barHeight(windowDimensions.isCompactHeight)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = visibilityProgress }
    ) {
        EuthopiarHeaderBackdrop(
            glassFraction = glassFraction,
            hazeState = hazeState,
            liquidBackdropController = liquidBackdropController,
            showArtworkScrim = showArtworkScrim,
            pixelBannerKey = pixelBannerKey
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.statusBars.union(
                        WindowInsets.displayCutout.only(WindowInsetsSides.Top)
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(resolvedBarHeight)
                    .adaptiveHorizontalSafePadding(
                        baseStart = resolvedHorizontalMargin,
                        baseEnd = resolvedHorizontalMargin,
                        includeRailClearance = includeRailClearance
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = if (maxContentWidth != Dp.Unspecified) {
                        Modifier
                            .widthIn(max = maxContentWidth)
                            .fillMaxWidth()
                    } else {
                        Modifier.fillMaxWidth()
                    },
                    contentAlignment = Alignment.Center
                ) {
                    content(isFloatingOverArtwork)
                }
            }

            if (extraBottomContent != null) {
                extraBottomContent()
            }
        }
    }
}

/**
 * Top Header Bar over the Home feed.
 */
@Composable
fun TopHeaderBar(
    registry: PluginRegistry = PluginRegistry.Default,
    modifier: Modifier = Modifier,
    isScrolled: Boolean = false,
    scrollFraction: () -> Float = { if (isScrolled) 1f else 0f },
    hazeState: HazeState? = null,
    hasUpdateAvailable: Boolean = false,
    onUpdateBadgeClick: (() -> Unit)? = null,
    liquidBackdropController: LiquidBackdropController? = null
) {
    val density = LocalDensity.current
    val isIgnitionActive by AppLaunchCoordinator.isIgnitionActive.collectAsState()
    val isHeaderRevealReady by AppLaunchCoordinator.isHeaderRevealReady.collectAsState()

    val isAmoled = LocalAmoledMode.current
    val reduceMotion = LocalReduceMotion.current
    val headerRevealTarget = !isIgnitionActive || isHeaderRevealReady || reduceMotion
    val headerRevealAnim = remember { Animatable(if (headerRevealTarget) 1f else 0f) }

    LaunchedEffect(headerRevealTarget, reduceMotion) {
        if (!headerRevealTarget) {
            headerRevealAnim.snapTo(0f)
        } else if (reduceMotion || !isIgnitionActive) {
            headerRevealAnim.snapTo(1f)
        } else {
            headerRevealAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 190, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
            )
        }
    }

    EuthopiarStickyHeaderBar(
        modifier = modifier,
        visible = true,
        glassFraction = scrollFraction,
        hazeState = hazeState,
        liquidBackdropController = liquidBackdropController,
        showArtworkScrim = true,
        pixelBannerKey = null
    ) { isButtonsFloatingOverArtwork ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "mla",
                style = AppTypography.titleMedium.copy(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    letterSpacing = (-0.06).em
                ),
                color = com.mla.ui.theme.Accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        AppLaunchCoordinator.reportWordmarkTarget(pos)
                    }
                    .graphicsLayer {
                        val hp = headerRevealAnim.value
                        alpha = hp
                        translationY = if (!reduceMotion && hp < 0.999f) {
                            (1f - hp) * with(density) { -3.dp.toPx() }
                        } else {
                            0f
                        }
                    }
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8),
                modifier = if (isIgnitionActive && !reduceMotion) {
                    Modifier.graphicsLayer {
                        val hp = headerRevealAnim.value
                        alpha = hp
                        translationY = if (hp < 0.999f) {
                            (1f - hp) * with(density) { -3.dp.toPx() }
                        } else {
                            0f
                        }
                    }
                } else {
                    Modifier
                }
            ) {
                if (hasUpdateAvailable && onUpdateBadgeClick != null) {
                    HeaderGlassActionButton(
                        onClickLabel = "Update available",
                        onClick = onUpdateBadgeClick,
                        floatingOverArtwork = isButtonsFloatingOverArtwork,
                        hazeState = hazeState,
                        isAmoled = isAmoled,
                        reduceMotion = reduceMotion
                    ) { pressProgress ->
                        Icon(
                            imageVector = LucideIcons.Download,
                            contentDescription = "Update available",
                            tint = Color.White,
                            modifier = Modifier
                                .size(Dimens.iconS)
                                .liquidButtonIconMotion(
                                    pressProgress = pressProgress,
                                    nudgeY = 2.dp,
                                    scaleBoost = 0.16f,
                                    reduceMotion = reduceMotion
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }

            }
        }
    }
}

/** Simple header action with an accessible touch target and artwork contrast. */
@Composable
fun HeaderGlassActionButton(
    onClickLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    floatingOverArtwork: Boolean = false,
    hazeState: HazeState? = null,
    isAmoled: Boolean = LocalAmoledMode.current,
    reduceMotion: Boolean = LocalReduceMotion.current,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    cornerRadius: Dp = EuthopiarHeaderTokens.ActionButtonCornerRadius,
    size: Dp = EuthopiarHeaderTokens.ActionButtonSize,
    innerPadding: Dp = 0.dp,
    content: @Composable BoxScope.(Float) -> Unit
) {
    Box(
        modifier = modifier
            .size(Dimens.minTouchTarget)
            .clip(shape)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = onClickLabel, onClick = onClick)
            .tvFocusable(shape = shape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(if (floatingOverArtwork) Color.Black.copy(alpha = 0.48f) else Color.Transparent)
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
            content = { content(0f) }
        )
    }

}
