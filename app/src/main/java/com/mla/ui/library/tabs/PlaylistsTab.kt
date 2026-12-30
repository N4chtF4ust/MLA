package com.mla.ui.library.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mla.R
import com.mla.data.repository.Playlist
import com.mla.ui.components.EuthopiarGlassDialog
import com.mla.ui.library.LibraryColors
import com.mla.ui.library.LibraryTypography
import com.mla.ui.library.components.LibraryGlassPill
import com.mla.ui.library.components.PlaylistMosaic
import com.mla.ui.library.components.libraryGlassSurface
import com.mla.ui.library.sanitizeTitle
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.EuthopiarColors
import com.mla.ui.theme.EuthopiarGlassTokens
import com.mla.ui.theme.EuthopiarMotionTokens
import com.mla.ui.theme.LocalNavigationLayout
import com.mla.ui.theme.LocalWindowDimensions
import com.mla.ui.theme.ShapeCard
import com.mla.ui.theme.gpuStaggeredEntrance
import com.mla.ui.theme.pressable
import com.mla.ui.theme.rememberAdaptiveHorizontalPadding
import com.mla.ui.theme.tabularNumbers
import dev.chrisbanes.haze.HazeState

@Composable
fun PlaylistsTab(
    playlists: List<Playlist>,
    onSelectPlaylist: (Playlist) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    gridState: LazyGridState,
    onDeletePlaylist: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    var playlistToDelete by remember { mutableStateOf<Playlist?>(null) }
    val revealedKeys = remember { mutableSetOf<Any>() }

    if (playlistToDelete != null) {
        val target = playlistToDelete!!
        EuthopiarGlassDialog(
            onDismissRequest = { playlistToDelete = null },
            title = stringResource(R.string.library_delete_playlist_title),
            message = stringResource(R.string.library_delete_playlist_message, sanitizeTitle(target.title)),
            confirmText = stringResource(R.string.library_action_delete),
            dismissText = stringResource(R.string.action_cancel),
            icon = Icons.Outlined.DeleteOutline,
            isDestructive = true,
            hazeState = hazeState,
            onConfirm = {
                val id = target.id
                playlistToDelete = null
                onDeletePlaylist?.invoke(id)
            },
            onDismiss = { playlistToDelete = null }
        )
    }

    val windowDimensions = LocalWindowDimensions.current
    val navLayout = LocalNavigationLayout.current
    val gridColumns = windowDimensions.posterGridColumns(
        minItemWidth = 150.dp,
        gap = 12.dp,
        minCols = 2,
        maxCols = 6,
        reservedStartDp = navLayout.sideRailStartClearance
    )

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(gridColumns),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacing12),
        contentPadding = rememberAdaptiveHorizontalPadding(
            baseStart = windowDimensions.horizontalMargin,
            baseEnd = windowDimensions.horizontalMargin,
            top = Dimens.spacing12,
            bottom = navLayout.recommendedBottomContentPadding
        ),
        modifier = modifier.fillMaxSize()
    ) {
        if (playlists.isEmpty()) {
            item(
                key = "empty_playlists_state",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .libraryGlassSurface(shape = ShapeCard, hazeState = hazeState)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VideoLibrary,
                        contentDescription = null,
                        tint = LibraryColors.Crimson,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacing8))
                    Text(
                        text = stringResource(R.string.library_playlists_empty_title),
                        style = LibraryTypography.title15,
                        color = LibraryColors.TextWhite
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacing8))
                    Text(
                        text = stringResource(R.string.library_playlists_empty_subtitle),
                        style = LibraryTypography.metadata11,
                        color = EuthopiarColors.TextWhite54,
                        textAlign = TextAlign.Start
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacing20))
                    LibraryGlassPill(
                        text = stringResource(R.string.library_create_playlist),
                        icon = Icons.Outlined.Add,
                        isPrimary = true,
                        onClick = onCreatePlaylistClick,
                        hazeState = hazeState
                    )
                }
            }
        }

        itemsIndexed(
            items = playlists,
            key = { _, pl -> "playlist_${pl.id}" }
        ) { index, playlist ->
            StaggeredPlaylistTile(
                index = index,
                playlist = playlist,
                revealedKeys = revealedKeys,
                onClick = { onSelectPlaylist(playlist) },
                onLongClick = if (!playlist.isSystem && onDeletePlaylist != null) {
                    { playlistToDelete = playlist }
                } else null
            )
        }

        if (playlists.isNotEmpty()) {
            item(key = "new_playlist_tile") {
                NewPlaylistTile(onClick = onCreatePlaylistClick)
            }
        }
    }
}

@Composable
private fun StaggeredPlaylistTile(
    index: Int,
    playlist: Playlist,
    revealedKeys: MutableSet<Any>,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val posters = remember(playlist.items) {
        playlist.items.mapNotNull { it.posterUrl ?: it.backdropUrl }.take(4)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .gpuStaggeredEntrance(
                key = "pl_${playlist.id}",
                index = index,
                revealedKeys = revealedKeys
            )
            .pressable(
                scaleDown = EuthopiarMotionTokens.PressScaleLarge,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(ShapeCard)
                .border(EuthopiarGlassTokens.HairlineWidth, EuthopiarGlassTokens.HairlineBorder, ShapeCard)
                .background(LibraryColors.Surface)
        ) {
            PlaylistMosaic(
                posters = posters,
                cornerRadius = 0.dp,
                overlayAlpha = 0.08f,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = sanitizeTitle(playlist.title),
                style = LibraryTypography.title15,
                color = LibraryColors.TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(Dimens.spacing4))
            val countLabel = if (playlist.items.size == 1) {
                stringResource(R.string.library_titles_one)
            } else {
                stringResource(R.string.library_titles_many, playlist.items.size)
            }
            Text(
                text = countLabel,
                style = LibraryTypography.rowSubline.copy(color = EuthopiarColors.TextWhite54).tabularNumbers(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Trailing "New playlist" tile with dashed 0.5dp hairline border.
 */
@Composable
private fun NewPlaylistTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val createPlaylistLabel = stringResource(R.string.library_new_playlist_desc)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .pressable(
                scaleDown = EuthopiarMotionTokens.PressScaleLarge,
                role = Role.Button,
                onClickLabel = createPlaylistLabel,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(ShapeCard)
                .background(LibraryColors.Crimson.copy(alpha = 0.08f))
                .drawBehind {
                    val strokeWidth = EuthopiarGlassTokens.HairlineWidth.toPx()
                    val cornerRadiusPx = 16.dp.toPx()
                    drawRoundRect(
                        color = LibraryColors.Crimson.copy(alpha = 0.6f),
                        style = Stroke(
                            width = strokeWidth,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        ),
                        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                tint = LibraryColors.Crimson,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.library_new_playlist),
                style = LibraryTypography.title15,
                color = LibraryColors.TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(Dimens.spacing4))
            Text(
                text = stringResource(R.string.library_create_collection),
                style = LibraryTypography.rowSubline.copy(color = EuthopiarColors.TextWhite54),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
