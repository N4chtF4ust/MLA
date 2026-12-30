package com.mla.ui.settings.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mla.R
import com.mla.core.model.ContentRegionPreset
import com.mla.data.preferences.AppLanguage
import com.mla.data.preferences.CardScaleMode
import com.mla.ui.components.EuthopiarGlassDialog
import com.mla.ui.settings.components.*
import com.mla.ui.theme.Accent
import com.mla.ui.theme.AppFontFamily


@Composable
fun AppearanceSettingsPage(
    onBack: () -> Unit,
    onOpenCatalogRegions: () -> Unit = {},
    viewModel: AppearanceSettingsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    val contentRegionPresets by viewModel.contentRegionPresets.collectAsState()
    val cardScale by viewModel.cardScaleMode.collectAsState()
    val reduceMotion by viewModel.reduceMotion.collectAsState()
    val amoledMode by viewModel.amoledMode.collectAsState()
    val appLanguageTag by viewModel.appLanguageTag.collectAsState()

    var showResetDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val activeLanguage = AppLanguage.fromTag(appLanguageTag)
    val languageSummary = if (activeLanguage == AppLanguage.SYSTEM) {
        stringResource(R.string.language_system_default)
    } else {
        activeLanguage.nativeName
    }

    SettingsScaffold(
        title = stringResource(R.string.settings_appearance_title),
        onBack = onBack,
        modifier = modifier
    ) { hazeState ->

        OpenSettingsSectionHeader(title = stringResource(R.string.settings_appearance_section_cards))

        // Poster card scale
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_card_scale_title),
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    color = SettingsTokens.TextWhite96
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = cardScale.description,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = SettingsTokens.TextWhite54
                )
            )
            MonochromeSegmentedPillRow(
                options = CardScaleMode.entries,
                selected = cardScale,
                onSelected = { viewModel.setCardScaleMode(it) },
                hazeState = hazeState,
                labelProvider = { it.label.substringBefore(" (") }
            )
        }

        OpenSettingsToggleRow(
            title = stringResource(R.string.settings_reduce_motion_title),
            subtitle = stringResource(R.string.settings_reduce_motion_appearance_subtitle),
            checked = reduceMotion,
            onCheckedChange = { viewModel.setReduceMotion(it) },
            hazeState = hazeState
        )

        OpenSettingsToggleRow(
            title = stringResource(R.string.settings_amoled_title),
            subtitle = stringResource(R.string.settings_amoled_subtitle),
            checked = amoledMode,
            onCheckedChange = { viewModel.setAmoledMode(it) },
            hazeState = hazeState
        )

        // Content and language preferences
        OpenSettingsSectionHeader(title = stringResource(R.string.settings_appearance_section_catalog))

        OpenSettingsRow(
            title = stringResource(R.string.settings_app_language_title),
            subtitle = stringResource(R.string.settings_app_language_subtitle),
            onClick = { showLanguageDialog = true },
            trailingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = languageSummary,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = Accent
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 148.dp)
                    )
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = SettingsTokens.TextWhite42,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        )

        val regionSummary = remember(contentRegionPresets) {
            ContentRegionPreset.formatSelectionSummary(contentRegionPresets)
        }
        val multiRegionSubtitle = stringResource(R.string.settings_catalog_regions_multi_subtitle, contentRegionPresets.size)
        val regionSubtitle = remember(contentRegionPresets, multiRegionSubtitle) {
            if (contentRegionPresets.size <= 1) {
                contentRegionPresets.firstOrNull()?.subtitle ?: ContentRegionPreset.GLOBAL.subtitle
            } else {
                multiRegionSubtitle
            }
        }

        OpenSettingsRow(
            title = stringResource(R.string.settings_catalog_regions_title),
            subtitle = regionSubtitle,
            onClick = onOpenCatalogRegions,
            trailingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = regionSummary,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = Accent
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 148.dp)
                    )
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = SettingsTokens.TextWhite42,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        )

        // Bottom "Reset interface defaults" pill
        SettingsResetPill(
            text = stringResource(R.string.settings_appearance_reset_pill),
            onClick = { showResetDialog = true },
            hazeState = hazeState
        )

        if (showLanguageDialog) {
            AppLanguagePickerDialog(
                selectedTag = appLanguageTag,
                onSelect = { chosen ->
                    viewModel.setAppLanguageTag(chosen.tag)
                    showLanguageDialog = false
                },
                onDismiss = { showLanguageDialog = false },
                hazeState = hazeState
            )
        }

        // Shared Glass Confirmation Dialog
        if (showResetDialog) {
            EuthopiarGlassDialog(
                title = stringResource(R.string.settings_appearance_reset_title),
                message = stringResource(R.string.settings_appearance_reset_message),
                confirmText = stringResource(R.string.settings_appearance_reset_confirm),
                dismissText = stringResource(R.string.action_cancel),
                onConfirm = {
                    try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                    viewModel.resetDefaults()
                    showResetDialog = false
                },
                onDismiss = { showResetDialog = false }
            )
        }
    }
}
