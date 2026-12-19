package com.cvby.chat.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.cvby.chat.data.Appearance

/**
 * Renders the user's custom chat wallpaper (if any) with a scrim on top, so that the message
 * bubbles stay readable. Draws nothing when no wallpaper is configured.
 */
@Composable
fun ChatWallpaper(modifier: Modifier = Modifier) {
    val path = Appearance.settings.wallpaperPath ?: return
    val dim = Appearance.settings.wallpaperDim
    val bitmap =
        remember(path) {
            runCatching { BitmapFactory.decodeFile(path) }.getOrNull()?.asImageBitmap()
        } ?: return

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier =
                Modifier.matchParentSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = dim.coerceIn(0f, 1f)))
        )
    }
}