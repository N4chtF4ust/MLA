package com.mla.ui.settings.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.ui.components.tvFocusable
import com.mla.ui.theme.Accent
import com.mla.ui.theme.TextSecondary
import com.mla.ui.theme.mlaGlassBackdrop
import com.mla.ui.theme.AppFontFamily
import com.mla.ui.theme.AppGlassTypography
import com.mla.ui.theme.AppTypography
import com.mla.ui.theme.Dimens
import com.mla.data.preferences.GlassStyle
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.EuthopiarGlassTokens
import com.mla.ui.theme.EuthopiarLiquidGlassTokens
import com.mla.ui.theme.EuthopiarMotionTokens
import com.mla.ui.theme.EuthopiarRadii
import com.mla.ui.theme.LiquidGlassVariant
import com.mla.ui.theme.LocalAmoledMode
import com.mla.ui.theme.LocalGlassStyle
import com.mla.ui.theme.LocalUiBlurEnabled
import com.mla.ui.theme.liquidGlassButtonEdgeOverlay
import com.mla.ui.theme.ShapeM
import com.mla.ui.theme.adaptiveHorizontalSafePadding
import com.mla.ui.theme.isLowEndHardware
import com.mla.ui.theme.liquidBackdropSource
import com.mla.ui.theme.pressable
import com.mla.ui.theme.rememberActiveScreenLiquidBackdropController
import com.mla.ui.theme.tabularNumbers
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Global Design Tokens for the Euthopiar Settings Overhaul.
 * Delegates internally to canonical `ui/theme/` tokens while preserving public tested API fields.
 */
object SettingsTokens {
    val LcdBackground = EuthopiarColors.LcdBackground
    val AmoledBackground = EuthopiarColors.AmoledBackground

    val GlassFillLcd = Color.White.copy(alpha = 0.07f)
    val GlassFillAmoled = EuthopiarColors.SurfaceSubtle
    val GlassFillPressed = EuthopiarColors.SurfaceElevated
    val GlassFillDisabled = EuthopiarColors.SurfaceDisabled

    val HairlineBorder = EuthopiarColors.HairlineBorder
    val HairlineBorderBright = Color.White.copy(alpha = 0.32f)
    val HairlineDivider = Color.White.copy(alpha = 0.14f)
    val HairlineDividerSubtle = EuthopiarColors.SurfacePressed

    val HairlineWidth = Dimens.HairlineWidth

    val LowEndFallback = EuthopiarColors.GlassFallbackDark
    val PopoverFallback = EuthopiarColors.GlassFallbackDark

    val PopoverFillLcd = EuthopiarColors.GlassBaseDark.copy(alpha = 0.72f)
    val PopoverFillAmoled = EuthopiarColors.GlassAmoledBase.copy(alpha = 0.78f)

    val TextWhite96 = EuthopiarColors.TextWhite96
    val TextWhite88 = EuthopiarColors.TextWhite88
    val TextWhite82 = EuthopiarColors.TextWhite82
    val TextWhite72 = EuthopiarColors.TextWhite72
    val TextWhite54 = EuthopiarColors.TextWhite54
    val TextWhite45 = EuthopiarColors.TextWhite45
    val TextWhite42 = EuthopiarColors.TextWhite42
    val TextWhite40 = Color.White.copy(alpha = 0.40f)
    val TextWhite30 = Color.White.copy(alpha = 0.30f)
    val TextDark = EuthopiarColors.TextDark

    // Corner Radii (preserving test-contract field values while aligning shared shapes to EuthopiarRadii)
    val RadiusChip = EuthopiarRadii.s
    val RadiusControl = EuthopiarRadii.m
    val RadiusTile = 13.dp
    val RadiusTileEmblem = 15.dp
    val RadiusPopover = 18.dp
    val RadiusPreviewCard = EuthopiarRadii.l
    val RadiusDialog = EuthopiarRadii.dialog
    val RadiusPill = 999.dp

    // Ambient Haze washes for LCD dark mode (delegated to EuthopiarColors)
    val HazeIndigoBlob = EuthopiarColors.AmbientIndigo
    val HazeVioletBlob = EuthopiarColors.AmbientViolet
    val HazeTealBlob = EuthopiarColors.AmbientTeal
}

/**
 * Universal frosted glass modifier with Haze blur, AMOLED true black, and low-end fallback.
 * Reserves Haze blur exclusively for elevated overlays/bars/popovers and avoids double-painting
 * opaque backgrounds on top of [hazeEffect].
 */
fun Modifier.settingsGlass(
    shape: Shape = RoundedCornerShape(SettingsTokens.RadiusControl),
    hazeState: HazeState? = null,
    blurRadius: Dp = EuthopiarGlassTokens.AppleFrostBlurRadius,
    customBorderColor: Color = SettingsTokens.HairlineBorder,
    borderWidth: Dp = SettingsTokens.HairlineWidth,
    customFill: Color? = null
): Modifier = composed {
    val isAmoled = LocalAmoledMode.current
    val isLiquidGlass = LocalGlassStyle.current == GlassStyle.LIQUID
    val uiBlurEnabled = LocalUiBlurEnabled.current
    val isLowEnd = LocalContext.current.isLowEndHardware()

    val canBlur = uiBlurEnabled && !isLowEnd && !isAmoled && hazeState != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val fallback = customFill ?: if (isLowEnd) EuthopiarGlassTokens.fallbackFill(isAmoled) else {
        if (isAmoled) SettingsTokens.GlassFillAmoled else SettingsTokens.GlassFillLcd
    }

    this
        .clip(shape)
        .then(
            if (canBlur) {
                Modifier.hazeEffect(state = hazeState) {
                    backgroundColor = EuthopiarGlassTokens.backdropBaseColor(isAmoled)
                    this.blurRadius = if (isLiquidGlass) {
                        EuthopiarLiquidGlassTokens.CrystalBlurRadius
                    } else {
                        blurRadius
                    }
                    tints = if (isLiquidGlass) {
                        EuthopiarLiquidGlassTokens.crystalHazeTints(
                            isAmoled = isAmoled,
                            variant = LiquidGlassVariant.DARK_CRYSTAL
                        )
                    } else {
                        EuthopiarGlassTokens.appleDarkTints(
                            material = EuthopiarGlassTokens.AppleHazeMaterial.THIN,
                            isAmoled = isAmoled,
                            customFill = customFill
                        )
                    }
                    noiseFactor = if (isLiquidGlass) 0f else EuthopiarGlassTokens.AppleFrostNoiseFactor
                    fallbackTint = HazeTint(EuthopiarGlassTokens.fallbackFill(isAmoled))
                }
            } else {
                Modifier.background(fallback, shape)
            }
        )
        .then(
            when {
                isLiquidGlass && canBlur && borderWidth > 0.dp -> Modifier.liquidGlassButtonEdgeOverlay(
                    shape = shape,
                    isAmoled = isAmoled
                )
                borderWidth > 0.dp -> Modifier.border(borderWidth, customBorderColor, shape)
                else -> Modifier
            }
        )
}

/**
 * Tactile physics press scale modifier for interactive rows, buttons, and settings surfaces.
 * Delegates to canonical [Modifier.pressable] in `ui/theme/Motion.kt`.
 */
fun Modifier.settingsPressable(
    enabled: Boolean = true,
    scaleDown: Float = EuthopiarMotionTokens.PressScaleLarge,
    pressedAlpha: Float = 0.90f,
    role: Role? = Role.Button,
    onClickLabel: String? = null,
    onClick: () -> Unit
): Modifier = pressable(
    enabled = enabled,
    scaleDown = scaleDown,
    pressedAlpha = pressedAlpha,
    role = role,
    onClickLabel = onClickLabel,
    onClick = onClick
)

/** Single baseline for editable text and search fields. */
fun Modifier.settingsInputUnderline(): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    drawLine(
        color = Accent.copy(alpha = 0.35f),
        start = Offset(0f, size.height - stroke / 2),
        end = Offset(size.width, size.height - stroke / 2),
        strokeWidth = stroke
    )
}

@Composable
fun MlaSettingsHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = Accent
            )
        }
        Text(
            text = title,
            style = AppTypography.titleLarge.copy(
                fontSize = 20.sp,
                lineHeight = 25.sp,
                fontWeight = FontWeight.SemiBold,
                color = SettingsTokens.TextWhite96
            ),
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        actions()
    }
}

@Composable
fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState = rememberHazeState(),
    overlay: @Composable (BoxScope.(HazeState) -> Unit)? = null,
    sections: List<String> = emptyList(),
    selectedSection: Int = 0,
    onSectionSelected: (Int) -> Unit = {},
    content: @Composable ColumnScope.(HazeState) -> Unit
) {
    val isAmoled = LocalAmoledMode.current
    val backdropController = rememberActiveScreenLiquidBackdropController()
    val ambientHazeState = rememberHazeState()

    Box(modifier = modifier.fillMaxSize().mlaGlassBackdrop(isAmoled)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
                .liquidBackdropSource(backdropController, active = backdropController != null)
        ) {
            Box(
                Modifier.fillMaxSize()
                    .hazeSource(state = ambientHazeState)
                    .mlaGlassBackdrop(isAmoled)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .adaptiveHorizontalSafePadding(
                        baseStart = 16.dp,
                        baseEnd = 16.dp,
                        includeRailClearance = false
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MlaSettingsHeader(
                    title = title,
                    onBack = onBack,
                    modifier = Modifier.widthIn(max = Dimens.maxContentWidth)
                )
                if (sections.isNotEmpty()) {
                    MlaSettingsTabs(
                        labels = sections,
                        selectedIndex = selectedSection,
                        onSelected = onSectionSelected,
                        modifier = Modifier.widthIn(max = Dimens.maxContentWidth)
                    )
                }
                HorizontalDivider(
                    modifier = Modifier.widthIn(max = Dimens.maxContentWidth),
                    color = EuthopiarColors.HairlineDivider
                )
                key(selectedSection) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = Dimens.maxContentWidth)
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .navigationBarsPadding()
                            .padding(top = 8.dp, bottom = 16.dp)
                    ) {
                        content(ambientHazeState)
                    }
                }
            }
        }
        overlay?.invoke(this, hazeState)
    }
}

@Composable
fun MlaSettingsTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val selected = selectedIndex == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelected(index) })
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = AppTypography.labelMedium.copy(
                        color = if (selected) Accent else TextSecondary,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .width(28.dp)
                            .height(2.dp)
                            .background(Accent)
                    )
                }
            }
        }
    }
}

@Composable
fun OpenSettingsSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = AppTypography.labelLarge.copy(
            color = Accent,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp)
            .semantics { heading() }
    )
}

/** A flat preference row with an optional action or trailing control. */
@Composable
fun OpenSettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    titleBadge: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val isClickable = onClick != null && enabled

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .then(
                    if (isClickable) {
                        Modifier
                            .tvFocusable(shape = ShapeM)
                            .settingsPressable(
                                enabled = enabled,
                                onClick = {
                                    try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                                    onClick?.invoke()
                                }
                            )
                    } else Modifier
                )
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Content Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = Dimens.spacing12)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                ) {
                    Text(
                        text = title,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            color = if (enabled) SettingsTokens.TextWhite96 else SettingsTokens.TextWhite40
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (titleBadge != null) {
                        titleBadge()
                    }
                }

                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = AppGlassTypography.caption.copy(
                            color = if (enabled) TextSecondary else SettingsTokens.TextWhite30
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right Accessory Column
            if (trailingContent != null) {
                Box(
                    modifier = Modifier.wrapContentSize(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    trailingContent()
                }
            }
        }
    }
}

/** A compact checkbox preference with one accessible toggle target. */
@Composable
fun OpenSettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    titleBadge: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") hazeState: HazeState? = null
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .tvFocusable(shape = ShapeM)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(it)
                }
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MlaSettingsCheckbox(checked = checked, onCheckedChange = null, enabled = enabled)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = AppTypography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = if (enabled) SettingsTokens.TextWhite96 else SettingsTokens.TextWhite40
                )
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = AppTypography.bodySmall.copy(
                        color = if (enabled) TextSecondary else SettingsTokens.TextWhite40
                    )
                )
            }
            titleBadge?.invoke()
        }
    }
}

@Composable
fun MlaSettingsCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Checkbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = CheckboxDefaults.colors(
            checkedColor = Accent,
            uncheckedColor = TextSecondary,
            checkmarkColor = EuthopiarColors.TextDark
        )
    )
}

/** Compact radio choices for a setting with a fixed set of values. */
@Composable
fun <T> MonochromeSegmentedPillRow(
    options: List<T>,
    selected: T,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") hazeState: HazeState? = null,
    labelProvider: (T) -> String = { it.toString() },
    isAllowed: (T) -> Boolean = { true }
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val enabled = isAllowed(option)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .selectable(
                        selected = isSelected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { if (!isSelected) onSelected(option) }
                    )
                    .padding(horizontal = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = null,
                    enabled = enabled,
                    modifier = Modifier.size(18.dp),
                    colors = RadioButtonDefaults.colors(
                        selectedColor = Accent,
                        unselectedColor = TextSecondary
                    )
                )
                Text(
                    text = labelProvider(option),
                    style = AppTypography.labelMedium.copy(
                        color = when {
                            !enabled -> SettingsTokens.TextWhite40
                            isSelected -> Accent
                            else -> TextSecondary
                        }
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Option item model for the Frosted Glass Floating Popover Menu.
 */
data class PopoverOption<T>(
    val value: T,
    val title: String,
    val description: String? = null,
    val colorSwatch: Color? = null
)

/** A compact native menu that preserves each option's label, description and color swatch. */
@Composable
fun <T> FrostedGlassDropdown(
    options: List<PopoverOption<T>>,
    selected: T,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") hazeState: HazeState? = null,
    popoverWidth: Dp = 240.dp
) {
    var expanded by remember { mutableStateOf(false) }
    val currentOption = options.firstOrNull { it.value == selected }
    val shape = RoundedCornerShape(6.dp)

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 44.dp)
                .clip(shape)
                .clickable(role = Role.Button) { expanded = true }
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            currentOption?.colorSwatch?.let { color ->
                Box(Modifier.size(12.dp).background(color, RoundedCornerShape(3.dp)))
            }
            Text(
                text = currentOption?.title ?: selected.toString(),
                style = AppTypography.labelMedium.copy(color = Accent),
                modifier = Modifier.widthIn(max = 108.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = Accent,
                modifier = Modifier.size(16.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.widthIn(min = 180.dp, max = popoverWidth)
        ) {
            options.forEach { option ->
                val isSelected = option.value == selected
                val swatch = option.colorSwatch
                DropdownMenuItem(
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = option.title,
                                style = AppTypography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) Accent else SettingsTokens.TextWhite96
                                )
                            )
                            if (!option.description.isNullOrBlank()) {
                                Text(
                                    text = option.description,
                                    style = AppTypography.bodySmall.copy(color = TextSecondary)
                                )
                            }
                        }
                    },
                    leadingIcon = if (swatch != null) {
                        { Box(Modifier.size(16.dp).background(swatch, RoundedCornerShape(4.dp))) }
                    } else null,
                    trailingIcon = if (isSelected) {
                        { Icon(Icons.Outlined.Check, contentDescription = null, tint = Accent, modifier = Modifier.size(18.dp)) }
                    } else null,
                    modifier = Modifier.semantics { this.selected = isSelected },
                    onClick = {
                        expanded = false
                        onSelected(option.value)
                    }
                )
            }
        }
    }
}

/** Compact stepper with individually accessible decrease and increase actions. */
@Composable
fun CustomGlassStepper(
    value: Int,
    unit: String,
    onValueChange: (Int) -> Unit,
    min: Int,
    max: Int,
    step: Int = 1,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") hazeState: HazeState? = null,
    enabled: Boolean = true
) {
    val canDecrease = enabled && value > min
    val canIncrease = enabled && value < max
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            enabled = canDecrease,
            onClick = { onValueChange(maxOf(min, value - step)) },
            modifier = Modifier.size(40.dp, 48.dp)
        ) {
            Icon(
                Icons.Outlined.Remove,
                contentDescription = "Decrease",
                tint = if (canDecrease) Accent else SettingsTokens.TextWhite30,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = "$value$unit",
            style = AppTypography.timeLabel.copy(color = if (enabled) SettingsTokens.TextWhite96 else SettingsTokens.TextWhite40),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 32.dp),
            maxLines = 1
        )
        IconButton(
            enabled = canIncrease,
            onClick = { onValueChange(minOf(max, value + step)) },
            modifier = Modifier.size(40.dp, 48.dp)
        ) {
            Icon(
                Icons.Outlined.Add,
                contentDescription = "Increase",
                tint = if (canIncrease) Accent else SettingsTokens.TextWhite30,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** Compact preference action for storage, updates and configuration. */
@Composable
fun SettingsPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSolidWhite: Boolean = false,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") hazeState: HazeState? = null,
    fillMaxWidth: Boolean = false
) {
    val shape = RoundedCornerShape(6.dp)
    val foreground = if (isSolidWhite && enabled) EuthopiarColors.TextDark else if (enabled) Accent else SettingsTokens.TextWhite40
    Box(
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(if (isSolidWhite && enabled) Accent else Color.Transparent)
            .clickable(enabled = enabled && !isLoading, role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Accent, strokeWidth = 2.dp)
        } else {
            Text(
                text = text,
                style = AppTypography.labelMedium.copy(color = foreground, fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SettingsResetPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") hazeState: HazeState? = null
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.padding(top = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = null,
            tint = Accent,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(text, color = Accent, style = AppTypography.labelMedium)
    }
}

/** Inline metadata text for current values and status. */
@Composable
fun SettingsMetadataChip(
    text: String,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") hazeState: HazeState? = null
) {
    Text(
        text = text,
        modifier = modifier,
        style = AppTypography.labelSmall.tabularNumbers().copy(color = TextSecondary),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
