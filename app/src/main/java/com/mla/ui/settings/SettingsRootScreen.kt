package com.mla.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mla.R
import com.mla.ui.components.MlaTabHeader
import com.mla.ui.components.MlaTabTitle
import com.mla.ui.components.rememberMlaTabPadding
import com.mla.ui.settings.models.SettingsPage
import com.mla.ui.theme.Accent
import com.mla.ui.theme.LocalAmoledMode
import com.mla.ui.theme.LocalNavigationLayout
import com.mla.ui.theme.TextSecondary
import com.mla.ui.theme.mlaGlassBackdrop
import com.mla.ui.walkthrough.WalkthroughCoordinator
import com.mla.ui.walkthrough.WalkthroughStep

@Composable
fun SettingsRootScreen(
    onNavigateToPage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val walkthrough = WalkthroughCoordinator.instance
    val walkthroughStep = walkthrough.currentStep.collectAsState().value
    val navLayout = LocalNavigationLayout.current
    val headerPadding = rememberMlaTabPadding()
    val contentPadding = rememberMlaTabPadding(
        bottom = navLayout.recommendedBottomContentPadding + 12.dp
    )
    val version = remember(context) {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull().orEmpty()
    }
    val pages = listOf(
        SettingsPage.Plugins,
        SettingsPage.Playback,
        SettingsPage.Appearance,
        SettingsPage.Storage,
        SettingsPage.About
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .mlaGlassBackdrop(LocalAmoledMode.current)
            .statusBarsPadding()
    ) {
        MlaTabHeader(modifier = Modifier.padding(headerPadding)) {
            MlaTabTitle(stringResource(R.string.settings_title))
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(pages, key = { it.route }) { page ->
                val isWalkthroughTarget = page == SettingsPage.Plugins &&
                    walkthroughStep == WalkthroughStep.STEP_1_PLUGINS_TILE
                SettingsEntry(
                    page = page,
                    modifier = if (isWalkthroughTarget) {
                        Modifier.onGloballyPositioned { coordinates ->
                            walkthrough.reportTarget(
                                step = WalkthroughStep.STEP_1_PLUGINS_TILE,
                                bounds = coordinates.boundsInRoot(),
                                cornerRadiusPx = 0f
                            )
                        }
                    } else Modifier,
                    onClick = {
                        if (isWalkthroughTarget) {
                            walkthrough.onTargetTapped(WalkthroughStep.STEP_1_PLUGINS_TILE)
                        } else {
                            onNavigateToPage(page.route)
                        }
                    }
                )
            }

            item(key = "version") {
                Text(
                    text = if (version.isNotBlank()) "mla $version" else stringResource(R.string.app_name),
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsEntry(
    page: SettingsPage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = page.icon,
            contentDescription = null,
            tint = Accent,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = stringResource(if (page == SettingsPage.Plugins) R.string.mla_sources else page.titleRes),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            Icons.AutoMirrored.Outlined.ArrowForward,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}
