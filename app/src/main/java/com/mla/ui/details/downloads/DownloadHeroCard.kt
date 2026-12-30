package com.mla.ui.details.downloads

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mla.core.streams.StreamItem
import com.mla.ui.theme.AppFontFamily
import com.mla.ui.theme.Dimens
import com.mla.ui.theme.EuthopiarGlassTokens

@Composable
fun DownloadHeroCard(
    stream: StreamItem,
    downloadState: StreamDownloadState,
    enabled: Boolean,
    isInitialEntrance: Boolean,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier,
    fallbackEstimate: String = "2.00 GB"
) {
    val reduceMotion = isReduceMotion()
    val cardAlpha = remember { Animatable(if (reduceMotion || !isInitialEntrance) 1f else 0f) }
    LaunchedEffect(isInitialEntrance) {
        if (reduceMotion || !isInitialEntrance) {
            cardAlpha.snapTo(1f)
        } else {
            cardAlpha.animateTo(1f, animationSpec = tween(180))
        }
    }

    val parsedSize = remember(stream.size, fallbackEstimate) {
        DownloadTokens.parseStreamSize(stream.size, fallbackEstimate)
    }
    val sourceLabel = stream.sourceName?.takeIf { it.isNotBlank() } ?: stream.addonName
    val hierarchyTitle = remember(stream.server, stream.subServer, stream.name, stream.sourceName, stream.addonName) {
        DownloadTokens.formatStreamHierarchyLabel(stream).ifBlank { sourceLabel }
    }
    val metadata = remember(stream) {
        DownloadTokens.buildStreamMetadataPills(stream, includeResolution = true)
    }
    val accessibilityLabel = "Best match: " + DownloadTokens.getStreamAccessibilityDescription(
        stream = stream,
        displaySize = "${parsedSize.formattedNumeral} ${parsedSize.unit}"
    )
    val cardShape = RoundedCornerShape(DownloadTokens.heroCornerRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = cardAlpha.value }
            .clip(cardShape)
            .background(DownloadTokens.heroSurface)
            .border(EuthopiarGlassTokens.HairlineWidth, DownloadTokens.heroBorder, cardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BEST MATCH",
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp,
                        color = DownloadTokens.textMuted
                    )
                )
                Text(
                    text = if (stream.isTorrentStream) "${stream.seeders ?: 0} seeds" else "Direct",
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = if (stream.isTorrentStream) DownloadTokens.accentCrimson else DownloadTokens.textSecondary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = hierarchyTitle,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = DownloadTokens.textPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val metadataLine = remember(parsedSize, metadata) {
                (listOf("${parsedSize.formattedNumeral} ${parsedSize.unit}") + metadata)
                    .distinct()
                    .joinToString("  ·  ")
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = metadataLine,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    color = DownloadTokens.textMuted
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(Dimens.spacing12))
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(DownloadTokens.heroActionSurface)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = enabled && downloadState != StreamDownloadState.ADDED,
                    onClick = onDownloadClick
                )
                .semantics {
                    role = Role.Button
                    contentDescription = accessibilityLabel
                },
            contentAlignment = Alignment.Center
        ) {
            EditorialDownloadIndicator(
                state = downloadState,
                tintColor = DownloadTokens.textPrimary,
                iconSize = 18.dp
            )
        }
    }
}
