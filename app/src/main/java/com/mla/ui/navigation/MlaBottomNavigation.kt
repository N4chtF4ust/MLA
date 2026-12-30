package com.mla.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.ui.theme.Accent
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.TextSecondary
import com.mla.ui.theme.adaptiveGlassSurface

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MlaBottomNavigation(
    currentRoute: String,
    onTabSelected: (NavTab) -> Unit,
    onTabReselected: ((NavTab) -> Unit)?,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isVisible || WindowInsets.isImeVisible) return
    val route = normalizeNavTabRoute(currentRoute)
    val shape = RoundedCornerShape(20.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .height(62.dp)
            .adaptiveGlassSurface(
                shape = shape,
                cornerRadius = 20.dp,
                hazeState = LocalNavbarHazeState.current
            )
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavTab.entries.forEach { tab ->
            MlaNavigationItem(
                tab = tab,
                selected = route == tab.route,
                onTabSelected = onTabSelected,
                onTabReselected = onTabReselected,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MlaNavigationRail(
    currentRoute: String,
    onTabSelected: (NavTab) -> Unit,
    onTabReselected: ((NavTab) -> Unit)?,
    isCompactHeight: Boolean,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isVisible || WindowInsets.isImeVisible) return
    val route = normalizeNavTabRoute(currentRoute)
    val width = if (isCompactHeight) Dimens.navRailWidthCompact else Dimens.navRailWidthTablet
    val radius = if (isCompactHeight) 14.dp else 20.dp
    val shape = RoundedCornerShape(radius)

    Column(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical)
            )
            .width(width)
            .fillMaxHeight()
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .adaptiveGlassSurface(
                shape = shape,
                cornerRadius = radius,
                hazeState = LocalNavbarHazeState.current
            )
            .selectableGroup()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NavTab.entries.forEach { tab ->
            MlaNavigationItem(
                tab = tab,
                selected = route == tab.route,
                onTabSelected = onTabSelected,
                onTabReselected = onTabReselected,
                compactRail = isCompactHeight,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompactHeight) 56.dp else 70.dp)
            )
        }
    }
}

@Composable
private fun MlaNavigationItem(
    tab: NavTab,
    selected: Boolean,
    onTabSelected: (NavTab) -> Unit,
    onTabReselected: ((NavTab) -> Unit)?,
    modifier: Modifier = Modifier,
    compactRail: Boolean = false
) {
    val tint = if (selected) Accent else TextSecondary

    Box(
        modifier = modifier
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = {
                    if (selected) onTabReselected?.invoke(tab) else onTabSelected(tab)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .padding(horizontal = 2.dp, vertical = 3.dp)
                .fillMaxWidth()
                .background(
                    if (selected) Accent.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent,
                    RoundedCornerShape(12.dp)
                )
                .padding(vertical = if (compactRail) 4.dp else 6.dp)
        ) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(if (compactRail) 21.dp else 23.dp)
            )
            Text(
                text = stringResource(tab.labelRes),
                color = tint,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = if (compactRail) 10.sp else 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
