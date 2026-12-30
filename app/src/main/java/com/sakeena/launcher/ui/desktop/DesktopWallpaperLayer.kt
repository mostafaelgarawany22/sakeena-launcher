package com.sakeena.launcher.ui.desktop

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.data.WallpaperConfig
import com.sakeena.launcher.data.WallpaperCropMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun DesktopWallpaperLayer(
    config: WallpaperConfig,
    scrollFraction: Float,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSakinaTokens.current
    var bitmap by remember(config.customImagePath) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(config.customImagePath, config.useSystemWallpaper) {
        bitmap = if (!config.useSystemWallpaper && config.customImagePath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                val f = File(config.customImagePath)
                if (f.exists()) runCatching { BitmapFactory.decodeFile(f.absolutePath) }.getOrNull() else null
            }
        } else {
            null
        }
    }

    val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && config.blurDp > 0.5f) {
        Modifier.blur(config.blurDp.dp)
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (config.useSystemWallpaper) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = config.dimAlpha.coerceIn(0f, 0.75f)))
            )
        } else if (bitmap != null) {
            val scaleMode = if (config.cropMode == WallpaperCropMode.FILL) ContentScale.Crop else ContentScale.Fit
            val parallaxShift = if (config.scrollWithPages) (scrollFraction - 0.5f) * -90f else 0f
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = null,
                contentScale = scaleMode,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurMod)
                    .graphicsLayer {
                        if (config.scrollWithPages) {
                            scaleX = 1.12f
                            scaleY = 1.06f
                            translationX = parallaxShift
                        }
                    }
            )
            if (config.dimAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = config.dimAlpha.coerceIn(0f, 0.75f)))
                )
            }
        } else {
            // Crisp calm default desktop wallpaper matching the active theme
            val shift = if (config.scrollWithPages) (scrollFraction - 0.5f) * 160f else 0f
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurMod)
            ) {
                val top = if (tokens.isDark) Color(0xFF070C16) else Color(0xFFEDF2F7)
                val bot = if (tokens.isDark) Color(0xFF101B2E) else Color(0xFFE0EAEB)
                drawRect(Brush.verticalGradient(listOf(top, bot)))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.accent.copy(alpha = if (tokens.isDark) 0.24f else 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.28f + shift, size.height * 0.24f),
                        radius = size.maxDimension * 0.48f
                    ),
                    radius = size.maxDimension * 0.48f,
                    center = Offset(size.width * 0.28f + shift, size.height * 0.24f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE7C27D).copy(alpha = if (tokens.isDark) 0.16f else 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.78f - shift, size.height * 0.72f),
                        radius = size.maxDimension * 0.44f
                    ),
                    radius = size.maxDimension * 0.44f,
                    center = Offset(size.width * 0.78f - shift, size.height * 0.72f)
                )
            }
            if (config.dimAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            (if (tokens.isDark) Color.Black else Color.White)
                                .copy(alpha = (config.dimAlpha * 0.5f).coerceIn(0f, 0.55f))
                        )
                )
            }
        }
    }
}
