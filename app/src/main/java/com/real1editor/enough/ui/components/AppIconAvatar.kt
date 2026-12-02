package com.real1editor.enough.ui.components

import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.real1editor.enough.ui.theme.SurfaceElevated
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Presentation-only icon cache. Bounded so a long tracked-app list cannot grow
 * memory without limit; keys are package names, never usage data.
 */
private object AppIconCache {
    private val cache = LruCache<String, ImageBitmap>(128)

    fun get(packageName: String): ImageBitmap? = cache.get(packageName)

    fun put(packageName: String, icon: ImageBitmap) {
        cache.put(packageName, icon)
    }
}

private fun Drawable.toImageBitmap(): ImageBitmap? {
    val bitmapDrawable = this as? BitmapDrawable
    val source = if (bitmapDrawable?.bitmap != null) {
        bitmapDrawable.bitmap
    } else {
        val width = intrinsicWidth.coerceIn(1, 192)
        val height = intrinsicHeight.coerceIn(1, 192)
        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { created ->
            val canvas = Canvas(created)
            bounds = Rect(0, 0, width, height)
            draw(canvas)
        }
    }
    return source.asImageBitmap()
}

/** Loads a locally installed app icon off the main thread, or null if unavailable. */
@Composable
fun rememberAppIcon(packageName: String): ImageBitmap? {
    val context = LocalContext.current
    var icon by remember(packageName) { mutableStateOf(AppIconCache.get(packageName)) }

    LaunchedEffect(packageName) {
        if (icon != null) return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) {
            try {
                context.packageManager.getApplicationIcon(packageName).toImageBitmap()
            } catch (_: PackageManager.NameNotFoundException) {
                null
            } catch (_: Exception) {
                null
            }
        }
        if (loaded != null) AppIconCache.put(packageName, loaded)
        icon = loaded
    }

    return icon
}

/**
 * Shows the real launcher icon in a neutral rounded container. Falls back to
 * the styled letter avatar when the app is uninstalled or its icon is missing.
 */
@Composable
fun AppIconAvatar(
    packageName: String,
    glyph: String,
    tone: StatusTone = StatusTone.Accent,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val icon = rememberAppIcon(packageName)
    if (icon != null) {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.28f))
                .background(SurfaceElevated)
                .padding(6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = icon,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size - 12.dp),
            )
        }
    } else {
        GlyphAvatar(glyph = glyph, tone = tone, size = size, modifier = modifier)
    }
}
