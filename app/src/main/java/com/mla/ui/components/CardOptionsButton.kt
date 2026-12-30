package com.mla.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mla.R

/** A visible overflow affordance with a full 48dp touch target on poster art and list rows. */
@Composable
fun CardOptionsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    overArtwork: Boolean = false,
    contentDescription: String = stringResource(R.string.card_more_options)
) {
    IconButton(onClick = onClick, modifier = modifier.size(48.dp)) {
        Box(
            modifier = Modifier.size(32.dp).then(
                if (overArtwork) Modifier.background(Color.Black.copy(alpha = 0.72f), CircleShape)
                else Modifier
            ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = contentDescription,
                tint = if (overArtwork) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
