package com.mla.ui.settings.pages

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Intent
import android.net.Uri
import com.mla.R
import com.mla.core.addons.ManagedAddon
import com.mla.core.addons.addonTransportBaseUrl
import com.mla.core.model.PluginManifest
import com.mla.core.js.computeCanonicalRepoId
import com.mla.ui.settings.PluginManagerViewModel
import com.mla.ui.settings.plugins.*
import com.mla.ui.settings.components.MlaSettingsHeader
import com.mla.ui.settings.components.OpenSettingsToggleRow
import com.mla.ui.settings.components.settingsInputUnderline
import com.mla.ui.theme.Accent
import com.mla.ui.theme.TextSecondary
import com.mla.ui.theme.AppGlassTypography
import com.mla.ui.theme.AppTypography
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.LocalAmoledMode
import com.mla.ui.theme.LocalReduceMotion
import com.mla.ui.theme.ShapeFull
import com.mla.ui.theme.adaptiveHorizontalSafePadding
import com.mla.ui.theme.rememberCenteredContentPadding
import com.mla.ui.theme.tabularNumbers
import com.mla.ui.walkthrough.WalkthroughCoordinator
import com.mla.ui.walkthrough.WalkthroughStep
import kotlinx.coroutines.launch
import java.net.URLEncoder

enum class PluginsTab(val label: String) {
    REPOSITORIES("Repositories"),
    ADDONS("Add-ons"),
    SCRAPERS("Scrapers")
}

@Composable
fun PluginsSettingsPage(
    onBack: () -> Unit,
    onNavigateToRepo: ((String) -> Unit)? = null,
    viewModel: PluginManagerViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val isAmoled = LocalAmoledMode.current
    val reduceMotion = LocalReduceMotion.current
    val scope = rememberCoroutineScope()

    val installedPlugins by viewModel.installedPlugins.collectAsState()
    val providerRepos by viewModel.providerRepos.collectAsState()
    val repositoryUrls by viewModel.repositoryUrls.collectAsState()
    val addonsUiState by viewModel.addonsUiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val testingIds by viewModel.testingPluginIds.collectAsState()
    val healthMap by viewModel.pluginHealthMap.collectAsState()
    val p2pStreamsEnabled by viewModel.p2pStreamsEnabled.collectAsState()
    val hasActiveDebrid by viewModel.hasActiveDebrid.collectAsState()

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { PluginsTab.entries.size })

    var repoUrlInput by rememberSaveable { mutableStateOf("") }
    var addonUrlInput by rememberSaveable { mutableStateOf("") }
    var scraperSearchQuery by rememberSaveable { mutableStateOf("") }
    var showRepoForm by rememberSaveable { mutableStateOf(false) }
    var showAddonForm by rememberSaveable { mutableStateOf(false) }
    val walkthroughStep by WalkthroughCoordinator.instance.currentStep.collectAsState()
    val isWalkthroughRepo = walkthroughStep == WalkthroughStep.STEP_2_INSTALL_REPO
    val repoFormExpanded = showRepoForm || isWalkthroughRepo

    var statusDialogState by remember { mutableStateOf<StatusDialogState?>(null) }
    var alreadyInstalledAlert by remember { mutableStateOf<Pair<String, String>?>(null) }
    var repoToDelete by remember { mutableStateOf<String?>(null) }
    var pluginToDelete by remember { mutableStateOf<PluginManifest?>(null) }
    var addonToDelete by remember { mutableStateOf<ManagedAddon?>(null) }
    var isSyncingOfficial by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    // Repository and scraper counts
    val totalAvailableScrapers = remember(providerRepos, installedPlugins) {
        val repoScraperIds = providerRepos.flatMap { it.plugins }.map { it.id }.toSet()
        val installedIds = installedPlugins.map { it.id }.toSet()
        (repoScraperIds + installedIds).size
    }
    val downloadedCount = installedPlugins.count { it.isEnabled }
    val disabledCount = installedPlugins.count { !it.isEnabled }
    val notDownloadedCount = (totalAvailableScrapers - installedPlugins.size).coerceAtLeast(0)

    val pageBg = if (isAmoled) PluginsGlassTokens.AmoledBackground else PluginsGlassTokens.BaseDarkBackground
    val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Live filtering for scrapers tab (matching name, description, types, and language)
    val filteredScrapers = remember(installedPlugins, scraperSearchQuery) {
        val base = installedPlugins.distinctBy { it.id }
        if (scraperSearchQuery.isBlank()) {
            base
        } else {
            val q = scraperSearchQuery.trim().lowercase()
            base.filter { p ->
                p.name.lowercase().contains(q) ||
                p.description.lowercase().contains(q) ||
                p.supportedTypes.any { it.lowercase().contains(q) } ||
                p.id.lowercase().contains(q)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(pageBg)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .adaptiveHorizontalSafePadding(baseStart = 16.dp, baseEnd = 16.dp, includeRailClearance = false),
                contentAlignment = Alignment.Center
            ) {
                MlaSettingsHeader(
                    title = stringResource(R.string.mla_sources),
                    onBack = onBack,
                    modifier = Modifier.widthIn(max = Dimens.maxWideContentWidth)
                ) {
                    IconButton(
                        enabled = !isRefreshing,
                        onClick = {
                            try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                            statusDialogState = StatusDialogState.Installing
                            viewModel.updateAllReposAndAddons { success, msg ->
                                statusDialogState = if (success) StatusDialogState.Success(msg) else StatusDialogState.Error(msg)
                            }
                        }
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Accent, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Outlined.Sync, contentDescription = "Update all repositories and addons", tint = Accent)
                        }
                    }
                }
            }

            SourceCategoryPicker(
                selectedTab = PluginsTab.entries[pagerState.currentPage],
                counts = mapOf(
                    PluginsTab.REPOSITORIES to "${repositoryUrls.size} installed",
                    PluginsTab.ADDONS to "${addonsUiState.addons.size} installed",
                    PluginsTab.SCRAPERS to "$downloadedCount active · $disabledCount disabled · $notDownloadedCount available"
                ),
                onSelectTab = { tab ->
                    scope.launch {
                        if (reduceMotion) pagerState.scrollToPage(tab.ordinal)
                        else pagerState.animateScrollToPage(tab.ordinal)
                    }
                }
            )

            // 4. Horizontal Pager (Virtualized per-page LazyColumns)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                when (page) {
                    0 -> {
                        // TAB 1: REPOSITORIES
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = rememberCenteredContentPadding(
                                maxContentWidth = Dimens.maxWideContentWidth,
                                baseStart = 20.dp,
                                baseEnd = 20.dp,
                                top = 16.dp,
                                bottom = 24.dp + navBarBottomInset,
                                includeRailClearance = false
                            ),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Section: ADD REPOSITORY
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onGloballyPositioned { coordinates ->
                                            val bounds = coordinates.boundsInRoot()
                                            val radiusPx = 0f
                                            com.mla.ui.walkthrough.WalkthroughCoordinator.instance.reportTarget(
                                                step = com.mla.ui.walkthrough.WalkthroughStep.STEP_2_INSTALL_REPO,
                                                bounds = bounds,
                                                cornerRadiusPx = radiusPx,
                                                isInteractive = true
                                            )
                                        }
                                        .padding(horizontal = 0.dp, vertical = 2.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SourceAddHeader(
                                        title = "Add repository",
                                        expanded = repoFormExpanded,
                                        enabled = !isWalkthroughRepo,
                                        onToggle = { showRepoForm = !showRepoForm }
                                    )
                                    if (repoFormExpanded) {
                                        Text(
                                            text = "Install only HTTPS repositories you trust. Plugins execute JavaScript and can make network requests. Updates require manual action.",
                                            style = TextStyle(
                                                color = PluginsGlassTokens.TextSecondary,
                                                fontSize = 12.sp
                                            )
                                        )

                                        PluginsGlassInputField(
                                            value = repoUrlInput,
                                            onValueChange = { repoUrlInput = it },
                                            placeholder = "https://example.com/repo.json",
                                            onPaste = {
                                                val text = clipboardManager.getText()?.text
                                                if (!text.isNullOrBlank()) {
                                                    repoUrlInput = text.trim()
                                                }
                                            },
                                            onClear = { repoUrlInput = "" },
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        val installButtonState = when {
                                            statusDialogState is StatusDialogState.Installing -> InstallButtonState.BUSY
                                            repoUrlInput.isNotBlank() -> InstallButtonState.READY
                                            else -> InstallButtonState.EMPTY
                                        }

                                        PluginsInstallButton(
                                            state = installButtonState,
                                            label = "Install repository",
                                            onClick = {
                                                val url = repoUrlInput.trim()
                                                if (url.isNotBlank()) {
                                                    if (repositoryUrls.contains(url)) {
                                                        alreadyInstalledAlert = "Repository Already Installed" to "The repository \"$url\" is already installed on your device."
                                                    } else {
                                                        try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                                                        statusDialogState = StatusDialogState.Installing
                                                        viewModel.addRepository(url) { success, msg ->
                                                            statusDialogState = if (success) {
                                                                repoUrlInput = ""
                                                                com.mla.ui.walkthrough.WalkthroughCoordinator.instance.complete(context)
                                                                StatusDialogState.Success(msg ?: url)
                                                            } else {
                                                                StatusDialogState.Error(
                                                                    message = msg ?: "Failed to add repository",
                                                                    onRetry = {
                                                                        statusDialogState = StatusDialogState.Installing
                                                                        viewModel.addRepository(url) { s, m ->
                                                                            statusDialogState = if (s) {
                                                                                repoUrlInput = ""
                                                                                StatusDialogState.Success(m ?: url)
                                                                            } else {
                                                                                StatusDialogState.Error(m ?: "Failed to add repository")
                                                                            }
                                                                        }
                                                                    }
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        )

                                        // Sync plugin repositories
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)

                                                .pluginsPressable(enabled = !isSyncingOfficial, scaleDown = 0.98f) {
                                                    try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                                                    isSyncingOfficial = true
                                                    statusDialogState = StatusDialogState.Installing
                                                    viewModel.syncCommunityRepository { success, msg ->
                                                        isSyncingOfficial = false
                                                        statusDialogState = if (success) {
                                                            com.mla.ui.walkthrough.WalkthroughCoordinator.instance.complete(context)
                                                            StatusDialogState.Success(msg ?: "Plugin repositories installed")
                                                        } else {
                                                            StatusDialogState.Error(msg ?: "Failed to sync repositories")
                                                        }
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (isSyncingOfficial) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp,
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        text = "Syncing...",
                                                        color = Color.White,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Refresh,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "Sync plugin repositories",
                                                        color = Color.White,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Stream Source Policy: Allow / Disable P2P Torrent Streams
                            item {
                                P2pStreamPreferenceCard(
                                    p2pEnabled = p2pStreamsEnabled,
                                    hasActiveDebrid = hasActiveDebrid,
                                    onToggle = { enabled ->
                                        try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                                        viewModel.setP2pStreamsEnabled(enabled)
                                    }
                                )
                            }

                            // Section: INSTALLED · X with Update all action
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Installed (${repositoryUrls.size})",
                                        style = AppGlassTypography.sectionLabel.copy(
                                            color = Accent
                                        ).tabularNumbers()
                                    )

                                    if (repositoryUrls.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = Dimens.minTouchTarget)
                                                .pluginsPressable(enabled = !isRefreshing, scaleDown = 0.98f) {
                                                    try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                                                    statusDialogState = StatusDialogState.Installing
                                                    viewModel.updateAllReposAndAddons { success, msg ->
                                                        statusDialogState = if (success) StatusDialogState.Success(msg) else StatusDialogState.Error(msg)
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .height(Dimens.spacing32)
                                                    .clip(ShapeFull)

                                                    .padding(horizontal = Dimens.spacing12),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing4)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Sync,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = "Update all",
                                                        style = AppTypography.labelSmall.copy(
                                                            color = EuthopiarColors.TextWhite96,
                                                            fontWeight = FontWeight.Medium
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (repositoryUrls.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Public,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                            Text(
                                                text = "No repositories yet",
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "Add a repository URL above to discover scrapers.",
                                                color = PluginsGlassTokens.TextSecondary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            } else {
                                val repoList = repositoryUrls.toList()
                                items(repoList.distinct(), key = { it }) { url ->
                                    val repoInfo = providerRepos.find { it.url == url }
                                    val repoScrapers = remember(installedPlugins, url) {
                                        val repoId = computeCanonicalRepoId(url)
                                        installedPlugins.filter {
                                            it.id.startsWith("$repoId:") ||
                                                it.siteUrl.isNotBlank() && computeCanonicalRepoId(it.siteUrl) == repoId
                                        }
                                    }
                                    val activeScrapers = repoScrapers.count { it.isEnabled }
                                    val repoName = repoInfo?.name ?: url.substringAfterLast("/").substringBefore(".json").ifBlank { url }
                                    val host = remember(url) {
                                        url.removePrefix("https://").removePrefix("http://").substringBefore("/")
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .pluginsPressable(scaleDown = 0.98f) {
                                                val encoded = URLEncoder.encode(url, "UTF-8")
                                                onNavigateToRepo?.invoke("settings/plugins/repo/$encoded")
                                            }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Public,
                                            contentDescription = null,
                                            tint = Accent,
                                            modifier = Modifier.size(Dimens.iconM)
                                        )

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(Dimens.spacing2)
                                        ) {
                                            Text(
                                                text = repoName,
                                                style = AppTypography.bodyLarge.copy(
                                                    color = EuthopiarColors.TextWhite96,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (repoScrapers.isNotEmpty()) {
                                                    "$activeScrapers/${repoScrapers.size} active"
                                                } else {
                                                    "${repoInfo?.plugins?.size ?: 0} scrapers — $host"
                                                },
                                                style = AppTypography.bodySmall.copy(
                                                    color = EuthopiarColors.TextWhite54
                                                ).tabularNumbers(),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        PluginsGlassToggle(
                                            checked = activeScrapers > 0,
                                            enabled = repoScrapers.isNotEmpty(),
                                            onCheckedChange = { viewModel.setPluginsEnabled(repoScrapers, it) },
                                            modifier = Modifier.semantics {
                                                contentDescription = "$repoName scrapers"
                                            }
                                        )

                                        // Outline update / sync (48dp touch target)
                                        Box(
                                            modifier = Modifier
                                                .size(Dimens.minTouchTarget)
                                                .clip(CircleShape)
                                                .pluginsPressable(scaleDown = 0.98f) {
                                                    try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                                                    statusDialogState = StatusDialogState.Installing
                                                    viewModel.updateRepositoryAndPlugins(url) { success, msg ->
                                                        statusDialogState = if (success) StatusDialogState.Success(msg) else StatusDialogState.Error(msg)
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Sync,
                                                contentDescription = "Update repository plugins",
                                                tint = EuthopiarColors.TextWhite72,
                                                modifier = Modifier.size(Dimens.iconM)
                                            )
                                        }

                                        // Outline trash (48dp touch target)
                                        Box(
                                            modifier = Modifier
                                                .size(Dimens.minTouchTarget)
                                                .clip(CircleShape)
                                                .pluginsPressable(scaleDown = 0.98f) {
                                                    repoToDelete = url
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Delete,
                                                contentDescription = "Delete",
                                                tint = EuthopiarColors.TextWhite45,
                                                modifier = Modifier.size(Dimens.iconM)
                                            )
                                        }

                                    }


                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(36.dp))
                            }
                        }
                    }

                    1 -> {
                        // TAB 2: STREMIO ADDONS
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = rememberCenteredContentPadding(
                                maxContentWidth = Dimens.maxWideContentWidth,
                                baseStart = 20.dp,
                                baseEnd = 20.dp,
                                top = 16.dp,
                                bottom = 24.dp + navBarBottomInset,
                                includeRailClearance = false
                            ),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Section: ADD STREMIO ADDON
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 0.dp, vertical = 2.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SourceAddHeader(
                                        title = "Add Stremio addon",
                                        expanded = showAddonForm,
                                        onToggle = { showAddonForm = !showAddonForm }
                                    )
                                    if (showAddonForm) {
                                        Text(
                                            text = "Install any Stremio HTTP addon (manifest.json or stremio://) for additional Movies, Series, Anime, Debrid, and Torrent catalogs & streams.",
                                            style = TextStyle(
                                                color = PluginsGlassTokens.TextSecondary,
                                                fontSize = 12.sp
                                            )
                                        )

                                        PluginsGlassInputField(
                                            value = addonUrlInput,
                                            onValueChange = { addonUrlInput = it },
                                            placeholder = "https://addon.example.com/manifest.json",
                                            onPaste = {
                                                val text = clipboardManager.getText()?.text
                                                if (!text.isNullOrBlank()) {
                                                    addonUrlInput = text.trim()
                                                }
                                            },
                                            onClear = { addonUrlInput = "" },
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        val installButtonState = when {
                                            statusDialogState is StatusDialogState.Installing -> InstallButtonState.BUSY
                                            addonUrlInput.isNotBlank() -> InstallButtonState.READY
                                            else -> InstallButtonState.EMPTY
                                        }

                                        PluginsInstallButton(
                                            state = installButtonState,
                                            label = "Install addon",
                                            onClick = {
                                                val url = addonUrlInput.trim()
                                                if (url.isNotBlank()) {
                                                    if (addonsUiState.addons.any { it.manifestUrl.trim().equals(url, ignoreCase = true) }) {
                                                        alreadyInstalledAlert = "Addon Already Installed" to "The addon from \"$url\" is already installed on your device."
                                                    } else {
                                                        try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                                                        statusDialogState = StatusDialogState.Installing
                                                        viewModel.installAddon(url) { success, msg ->
                                                            statusDialogState = if (success) {
                                                                addonUrlInput = ""
                                                                StatusDialogState.Success(msg ?: url)
                                                            } else {
                                                                StatusDialogState.Error(
                                                                    message = msg ?: "Failed to install addon",
                                                                    onRetry = {
                                                                        statusDialogState = StatusDialogState.Installing
                                                                        viewModel.installAddon(url) { s, m ->
                                                                            statusDialogState = if (s) {
                                                                                addonUrlInput = ""
                                                                                StatusDialogState.Success(m ?: url)
                                                                            } else {
                                                                                StatusDialogState.Error(m ?: "Failed to install addon")
                                                                            }
                                                                        }
                                                                    }
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            // Stream Source Policy: Allow / Disable P2P Torrent Streams
                            item {
                                P2pStreamPreferenceCard(
                                    p2pEnabled = p2pStreamsEnabled,
                                    hasActiveDebrid = hasActiveDebrid,
                                    onToggle = { enabled ->
                                        try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                                        viewModel.setP2pStreamsEnabled(enabled)
                                    }
                                )
                            }

                            // Section: INSTALLED · X with Update all action
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Installed (${addonsUiState.addons.size})",
                                        style = AppGlassTypography.sectionLabel.copy(
                                            color = Accent
                                        ).tabularNumbers()
                                    )

                                    if (addonsUiState.addons.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = Dimens.minTouchTarget)
                                                .pluginsPressable(enabled = !isRefreshing, scaleDown = 0.98f) {
                                                    try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                                                    statusDialogState = StatusDialogState.Installing
                                                    viewModel.updateAllAddons { success, msg ->
                                                        statusDialogState = if (success) StatusDialogState.Success(msg ?: "Addons updated") else StatusDialogState.Error(msg ?: "Failed to update addons")
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .height(Dimens.spacing32)
                                                    .clip(ShapeFull)

                                                    .padding(horizontal = Dimens.spacing12),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing4)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Sync,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = "Update all",
                                                        style = AppTypography.labelSmall.copy(
                                                            color = EuthopiarColors.TextWhite96,
                                                            fontWeight = FontWeight.Medium
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (addonsUiState.addons.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Widgets,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                            Text(
                                                text = "No Stremio addons installed",
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "Add a manifest URL above to install community addons.",
                                                color = PluginsGlassTokens.TextSecondary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(addonsUiState.addons.distinctBy { it.manifestUrl }, key = { it.manifestUrl }) { addon ->
                                    val isEnabled = addon.enabled

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem()
                                            .padding(vertical = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(Dimens.spacing4)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Widgets,
                                                contentDescription = null,
                                                tint = Accent,
                                                modifier = Modifier.size(Dimens.iconM)
                                            )

                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(Dimens.spacing2)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                                                ) {
                                                    Text(
                                                        text = addon.displayTitle,
                                                        style = AppTypography.bodyLarge.copy(
                                                            color = EuthopiarColors.TextWhite96,
                                                            fontWeight = FontWeight.Medium
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    val vStr = "v${addon.manifest?.version ?: "1.0"}"
                                                    Text(
                                                        text = vStr,
                                                        style = AppTypography.bodySmall.copy(
                                                            color = EuthopiarColors.TextWhite54
                                                        ).tabularNumbers(),
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }

                                                val desc = addon.manifest?.description
                                                if (!desc.isNullOrBlank()) {
                                                    Text(
                                                        text = desc,
                                                        style = AppTypography.bodySmall.copy(
                                                            color = EuthopiarColors.TextWhite54
                                                        ),
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            // Toggle Switch (full opacity)
                                            PluginsGlassToggle(
                                                checked = isEnabled,
                                                onCheckedChange = { viewModel.toggleAddon(addon.manifestUrl, it) },
                                                modifier = Modifier.semantics {
                                                    contentDescription = addon.displayTitle
                                                }
                                            )
                                        }

                                        // Secondary action row (48dp touch targets, never cramping addon title)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = Dimens.spacing32),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (addon.manifest?.behaviorHints?.configurable == true) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(Dimens.minTouchTarget)
                                                        .clip(CircleShape)
                                                        .pluginsPressable(scaleDown = 0.98f) {
                                                            try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                                                            val baseUrl = addonTransportBaseUrl(addon.manifestUrl)
                                                            val query = addon.manifestUrl.substringAfter("?", "")
                                                            val configUrl = if (query.isNotBlank()) "$baseUrl/configure?$query" else "$baseUrl/configure"
                                                            try {
                                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(configUrl)).apply {
                                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                                }
                                                                context.startActivity(intent)
                                                            } catch (e: Exception) {
                                                                toastMessage = "Could not open configuration: ${e.message}"
                                                            }
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Settings,
                                                        contentDescription = "Configure Addon",
                                                        tint = EuthopiarColors.TextWhite72,
                                                        modifier = Modifier.size(Dimens.iconM)
                                                    )
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .size(Dimens.minTouchTarget)
                                                    .clip(CircleShape)
                                                    .pluginsPressable(scaleDown = 0.98f) {
                                                        try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                                                        viewModel.refreshAddon(addon.manifestUrl)
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Sync,
                                                    contentDescription = "Update Addon",
                                                    tint = EuthopiarColors.TextWhite72,
                                                    modifier = Modifier.size(Dimens.iconM)
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .size(Dimens.minTouchTarget)
                                                    .clip(CircleShape)
                                                    .pluginsPressable(scaleDown = 0.98f) {
                                                        addonToDelete = addon
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Delete,
                                                    contentDescription = "Uninstall Addon",
                                                    tint = EuthopiarColors.TextWhite45,
                                                    modifier = Modifier.size(Dimens.iconM)
                                                )
                                            }
                                        }
                                    }

                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(36.dp))
                            }
                        }
                    }

                    2 -> {
                        // TAB 3: INSTALLED SCRAPERS (Virtualized LazyColumn for 120 FPS performance)
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = rememberCenteredContentPadding(
                                maxContentWidth = Dimens.maxWideContentWidth,
                                baseStart = 20.dp,
                                baseEnd = 20.dp,
                                top = 16.dp,
                                bottom = 24.dp + navBarBottomInset,
                                includeRailClearance = false
                            ),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Search installed scrapers
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = Dimens.minTouchTarget)
                                        .settingsInputUnderline()
                                        .padding(start = Dimens.spacing12, end = Dimens.spacing4),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Search,
                                            contentDescription = null,
                                            tint = EuthopiarColors.TextWhite45,
                                            modifier = Modifier.size(Dimens.iconM)
                                        )

                                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                            if (scraperSearchQuery.isEmpty()) {
                                                Text(
                                                    text = "Search ${installedPlugins.size} scrapers",
                                                    style = AppTypography.bodyMedium.copy(
                                                        color = EuthopiarColors.TextWhite45
                                                    ).tabularNumbers()
                                                )
                                            }
                                            BasicTextField(
                                                value = scraperSearchQuery,
                                                onValueChange = { scraperSearchQuery = it },
                                                singleLine = true,
                                                textStyle = AppTypography.bodyMedium.copy(
                                                    color = EuthopiarColors.TextWhite96
                                                ),
                                                cursorBrush = SolidColor(Color.White),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        if (scraperSearchQuery.isNotEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .size(Dimens.minTouchTarget)
                                                    .clip(CircleShape)
                                                    .pluginsPressable(scaleDown = 0.98f) {
                                                        scraperSearchQuery = ""
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = "Clear search",
                                                    tint = EuthopiarColors.TextWhite72,
                                                    modifier = Modifier.size(Dimens.iconS)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Section: Installed (X)
                            item {
                                Spacer(modifier = Modifier.height(Dimens.spacing2))
                                Text(
                                    text = "Installed (${filteredScrapers.size})",
                                    style = AppGlassTypography.sectionLabel.copy(
                                        color = EuthopiarColors.TextWhite45
                                    ).tabularNumbers()
                                )
                            }

                            if (installedPlugins.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Extension,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                            Text(
                                                text = "No scrapers installed",
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "Install community repositories to discover providers.",
                                                color = PluginsGlassTokens.TextSecondary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            } else if (filteredScrapers.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(
                                                text = "No scrapers matching \"$scraperSearchQuery\"",
                                                color = PluginsGlassTokens.TextSecondary,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Normal
                                            )
                                            PluginsGlassPillButton(
                                                text = "Clear search",
                                                onClick = { scraperSearchQuery = "" }
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(filteredScrapers.distinctBy { it.id }, key = { it.id }) { manifest ->
                                    val isTesting = testingIds.contains(manifest.id)
                                    val health = healthMap[manifest.id]
                                    val isEnabled = manifest.isEnabled

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem()
                                            .padding(vertical = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Extension,
                                                contentDescription = null,
                                                tint = Accent,
                                                modifier = Modifier.size(Dimens.iconM)
                                            )

                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(Dimens.spacing2)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                                                ) {
                                                    Text(
                                                        text = manifest.name,
                                                        style = AppTypography.bodyLarge.copy(
                                                            color = EuthopiarColors.TextWhite96,
                                                            fontWeight = FontWeight.Medium
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    val vStr = "v${manifest.versionName.ifBlank { manifest.version.toString() }}"
                                                    Text(
                                                        text = vStr,
                                                        style = AppTypography.bodySmall.copy(
                                                            color = EuthopiarColors.TextWhite54
                                                        ).tabularNumbers(),
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }

                                                Text(
                                                    text = "English — Concurrent scraper",
                                                    style = AppTypography.bodySmall.copy(
                                                        color = EuthopiarColors.TextWhite54
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            // Toggle Switch (full opacity)
                                            PluginsGlassToggle(
                                                checked = isEnabled,
                                                onCheckedChange = { viewModel.setPluginEnabled(manifest, it) },
                                                modifier = Modifier.semantics {
                                                    contentDescription = manifest.name
                                                }
                                            )

                                            // Outline trash (48dp touch target)
                                            Box(
                                                modifier = Modifier
                                                    .size(Dimens.minTouchTarget)
                                                    .clip(CircleShape)
                                                    .pluginsPressable(scaleDown = 0.98f) {
                                                        pluginToDelete = manifest
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Delete,
                                                    contentDescription = "Uninstall",
                                                    tint = EuthopiarColors.TextWhite45,
                                                    modifier = Modifier.size(Dimens.iconM)
                                                )
                                            }
                                        }

                                        if (manifest.description.isNotBlank()) {
                                            Text(
                                                text = manifest.description,
                                                style = AppTypography.bodySmall.copy(
                                                    color = EuthopiarColors.TextWhite54
                                                ),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(start = Dimens.spacing32)
                                            )
                                        }

                                        // Latency Diagnostic Probe Row
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = Dimens.spacing32),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Test Control Pill (48dp touch target wrapping 32dp pill)
                                            Box(
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = Dimens.minTouchTarget)
                                                    .pluginsPressable(enabled = !isTesting, scaleDown = 0.98f) {
                                                        try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                                                        viewModel.testPlugin(manifest)
                                                    },
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .height(Dimens.spacing32)
                                                        .clip(ShapeFull)

                                                        .padding(horizontal = Dimens.spacing12),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                                                    ) {
                                                        if (isTesting) {
                                                            CircularProgressIndicator(
                                                                modifier = Modifier.size(Dimens.iconXS),
                                                                strokeWidth = 2.dp,
                                                                color = Color.White
                                                            )
                                                            Text(
                                                                text = "Testing...",
                                                                style = AppTypography.labelMedium.copy(color = Color.White)
                                                            )
                                                        } else {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Speed,
                                                                contentDescription = null,
                                                                tint = EuthopiarColors.TextWhite72,
                                                                modifier = Modifier.size(Dimens.iconS)
                                                            )
                                                            Text(
                                                                text = if (health != null) "Retest" else "Test",
                                                                style = AppTypography.labelMedium.copy(color = Color.White)
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // Status indicator (monochrome outline check / error)
                                            if (health != null) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    if (health.isWorking) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.CheckCircle,
                                                            contentDescription = null,
                                                            tint = Color.White.copy(alpha = 0.85f),
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Text(
                                                            text = health.message,
                                                            color = Color.White.copy(alpha = 0.85f),
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Medium
                                                        )
                                                    } else {
                                                        Icon(
                                                            imageVector = Icons.Outlined.ErrorOutline,
                                                            contentDescription = null,
                                                            tint = Color.White.copy(alpha = 0.60f),
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Text(
                                                            text = "Not responding",
                                                            color = Color.White.copy(alpha = 0.60f),
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Medium
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(36.dp))
                            }
                        }
                    }
                }
            }
        }

        // Glass Toast for in-page notifications
        PluginsGlassToast(
            message = toastMessage,
            onDismiss = { toastMessage = null },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        )
    }

    // Modal: Install Status In-Place Dialog
    statusDialogState?.let { state ->
        PluginsInstallStatusDialog(
            state = state,
            onDismiss = { statusDialogState = null }
        )
    }

    // Modal: Already Installed Alert Dialog
    alreadyInstalledAlert?.let { (title, msg) ->
        com.mla.ui.components.EuthopiarGlassDialog(
            title = title,
            message = msg,
            confirmText = "Got it",
            dismissText = null,
            icon = Icons.Outlined.CheckCircle,
            onConfirm = { alreadyInstalledAlert = null },
            onDismiss = { alreadyInstalledAlert = null }
        )
    }

    // Modal: Delete Repository Confirmation
    repoToDelete?.let { url ->
        PluginsSharedGlassDialog(
            title = "Delete repository?",
            message = "This will remove repository \"$url\" and its registered scrapers.",
            confirmText = "Delete",
            dismissText = "Cancel",
            onConfirm = {
                viewModel.removeRepository(url)
                repoToDelete = null
            },
            onDismiss = { repoToDelete = null },
            itemPreview = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pluginsRowGlass(shape = RoundedCornerShape(PluginsGlassTokens.RadiusIcon))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Public,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = url,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        )
    }

    // Modal: Uninstall Scraper Confirmation
    pluginToDelete?.let { manifest ->
        PluginsSharedGlassDialog(
            title = "Uninstall ${manifest.name}?",
            message = "This will remove the provider from active resolution.",
            confirmText = "Uninstall",
            dismissText = "Cancel",
            onConfirm = {
                viewModel.uninstallPlugin(manifest) { _ -> }
                pluginToDelete = null
            },
            onDismiss = { pluginToDelete = null },
            itemPreview = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pluginsRowGlass(shape = RoundedCornerShape(PluginsGlassTokens.RadiusIcon))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Extension,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = manifest.name,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "v${manifest.versionName.ifBlank { manifest.version.toString() }}",
                            color = PluginsGlassTokens.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }
        )
    }

    // Modal: Uninstall Addon Confirmation
    addonToDelete?.let { addon ->
        PluginsSharedGlassDialog(
            title = "Uninstall ${addon.displayTitle}?",
            message = "This will remove the Stremio addon manifest.",
            confirmText = "Uninstall",
            dismissText = "Cancel",
            onConfirm = {
                viewModel.removeAddon(addon.manifestUrl)
                addonToDelete = null
            },
            onDismiss = { addonToDelete = null },
            itemPreview = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pluginsRowGlass(shape = RoundedCornerShape(PluginsGlassTokens.RadiusIcon))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Widgets,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = addon.displayTitle,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "v${addon.manifest?.version ?: "1.0"}",
                            color = PluginsGlassTokens.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun SourceCategoryPicker(
    selectedTab: PluginsTab,
    counts: Map<PluginsTab, String>,
    onSelectTab: (PluginsTab) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = Dimens.maxWideContentWidth)
                .fillMaxWidth()
                .adaptiveHorizontalSafePadding(
                    baseStart = 20.dp,
                    baseEnd = 20.dp,
                    includeRailClearance = false
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(role = Role.Button) { expanded = true }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = when (selectedTab) {
                        PluginsTab.REPOSITORIES -> Icons.Outlined.Public
                        PluginsTab.ADDONS -> Icons.Outlined.Widgets
                        PluginsTab.SCRAPERS -> Icons.Outlined.Extension
                    },
                    contentDescription = null,
                    tint = Accent,
                    modifier = Modifier.size(22.dp)
                )
                Column(Modifier.weight(1f)) {
                    Text(selectedTab.label, style = AppTypography.bodyLarge)
                    Text(counts[selectedTab].orEmpty(), style = AppTypography.bodySmall.copy(color = TextSecondary))
                }
                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Choose source category", tint = Accent)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.widthIn(min = 200.dp, max = 320.dp)
            ) {
                PluginsTab.entries.forEach { tab ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(tab.label, style = AppTypography.bodyMedium)
                                Text(counts[tab].orEmpty(), color = TextSecondary, style = AppTypography.bodySmall)
                            }
                        },
                        trailingIcon = if (tab == selectedTab) {
                            { Icon(Icons.Outlined.Check, contentDescription = null, tint = Accent) }
                        } else null,
                        onClick = {
                            expanded = false
                            onSelectTab(tab)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SourceAddHeader(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onToggle),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (expanded) Icons.Outlined.Remove else Icons.Outlined.Add,
            contentDescription = null,
            tint = Accent,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = AppTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = Accent),
            modifier = Modifier.weight(1f)
        )
        if (enabled) {
            Icon(
                imageVector = if (expanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun P2pStreamPreferenceCard(
    p2pEnabled: Boolean,
    hasActiveDebrid: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val subtitle = when {
        p2pEnabled -> "Streams torrents directly from peers (needs active seeds/Wi-Fi, or Debrid for instant speeds). Turn off for Direct servers only."
        hasActiveDebrid -> "Peer swarm off — Direct HTTPS & Debrid-cached torrents only"
        else -> "P2P off — Showing fast Direct HTTPS / HLS servers only"
    }

    OpenSettingsToggleRow(
        title = "Allow P2P torrent streams",
        subtitle = subtitle,
        checked = p2pEnabled,
        onCheckedChange = onToggle,
        modifier = modifier
    )
}
