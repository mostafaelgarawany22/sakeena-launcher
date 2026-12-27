package com.sakeena.launcher.ui.wallpaper

import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import com.sakeena.launcher.data.WallpaperPreset
import com.sakeena.launcher.ui.theme.LocalSakeenaPalette
import com.sakeena.launcher.ui.theme.SakeenaPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SakeenaWallpaperBackground(
    preset: WallpaperPreset,
    customPhotoPath: String,
    dimAlpha: Float,
    modifier: Modifier = Modifier
) {
    val palette = LocalSakeenaPalette.current
    var customBitmap by remember(customPhotoPath) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(preset, customPhotoPath) {
        if (preset == WallpaperPreset.CUSTOM_PHOTO && customPhotoPath.isNotBlank()) {
            customBitmap = withContext(Dispatchers.IO) {
                val f = File(customPhotoPath)
                if (f.exists()) runCatching { BitmapFactory.decodeFile(f.absolutePath) }.getOrNull() else null
            }
        } else {
            customBitmap = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (preset) {
            WallpaperPreset.SYSTEM_WALLPAPER -> {
                // Transparent to reveal Android's live system wallpaper underneath
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            (if (palette.isDark) Color.Black else Color.White)
                                .copy(alpha = (dimAlpha + 0.10f).coerceIn(0.05f, 0.80f))
                        )
                )
            }

            WallpaperPreset.CUSTOM_PHOTO -> {
                val bmp = customBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = dimAlpha.coerceIn(0f, 0.78f)))
                    )
                } else {
                    ProceduralWallpaperCanvas(WallpaperPreset.AURORA_DAWN, palette, Modifier.fillMaxSize())
                }
            }

            else -> {
                ProceduralWallpaperCanvas(preset, palette, Modifier.fillMaxSize())
                if (dimAlpha > 0.02f) {
                    val scrimColor = if (palette.isDark) Color.Black else Color.White
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(scrimColor.copy(alpha = (dimAlpha * 0.55f).coerceIn(0f, 0.45f)))
                    )
                }
            }
        }
    }
}

@Composable
fun ProceduralWallpaperCanvas(
    preset: WallpaperPreset,
    palette: SakeenaPalette,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        when (preset) {
            WallpaperPreset.THEME_GRADIENT -> drawThemeGradient(palette)
            WallpaperPreset.AURORA_DAWN -> drawAuroraDawn(palette)
            WallpaperPreset.CALM_DUNES -> drawCalmDunes(palette)
            WallpaperPreset.MISTY_PEAKS -> drawMistyPeaks(palette)
            WallpaperPreset.ISLAMIC_GEOMETRIC -> drawIslamicGeometric(palette)
            WallpaperPreset.STARRY_NIGHT -> drawStarryNight(palette)
            WallpaperPreset.OCEAN_SILK -> drawOceanSilk(palette)
            WallpaperPreset.BOTANICAL_LIGHT -> drawBotanicalLight(palette)
            else -> drawThemeGradient(palette)
        }
    }
}

private fun DrawScope.drawThemeGradient(p: SakeenaPalette) {
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(p.bgTop, p.bgBottom),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(p.accent.copy(alpha = if (p.isDark) 0.16f else 0.14f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.16f),
            radius = size.maxDimension * 0.55f
        ),
        radius = size.maxDimension * 0.55f,
        center = Offset(size.width * 0.5f, size.height * 0.16f)
    )
}

private fun DrawScope.drawAuroraDawn(p: SakeenaPalette) {
    val top = if (p.isDark) Color(0xFF07111E) else Color(0xFFEDF6F5)
    val mid = if (p.isDark) Color(0xFF0D2132) else Color(0xFFE3F0F5)
    val bot = if (p.isDark) Color(0xFF101929) else Color(0xFFF6EFE6)
    drawRect(Brush.verticalGradient(listOf(top, mid, bot)))

    // Soft aurora sweeping waves
    val wave1 = Path().apply {
        moveTo(0f, size.height * 0.36f)
        cubicTo(
            size.width * 0.28f, size.height * 0.10f,
            size.width * 0.62f, size.height * 0.55f,
            size.width, size.height * 0.22f
        )
        lineTo(size.width, size.height * 0.62f)
        cubicTo(
            size.width * 0.65f, size.height * 0.80f,
            size.width * 0.30f, size.height * 0.42f,
            0f, size.height * 0.68f
        )
        close()
    }
    drawPath(
        wave1,
        brush = Brush.horizontalGradient(
            listOf(
                p.accent.copy(alpha = if (p.isDark) 0.24f else 0.18f),
                Color(0xFF38BDF8).copy(alpha = if (p.isDark) 0.18f else 0.14f),
                p.gold.copy(alpha = if (p.isDark) 0.16f else 0.15f)
            )
        )
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(p.accent.copy(alpha = if (p.isDark) 0.26f else 0.20f), Color.Transparent),
            center = Offset(size.width * 0.22f, size.height * 0.25f),
            radius = size.maxDimension * 0.45f
        ),
        radius = size.maxDimension * 0.45f,
        center = Offset(size.width * 0.22f, size.height * 0.25f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(p.gold.copy(alpha = if (p.isDark) 0.18f else 0.16f), Color.Transparent),
            center = Offset(size.width * 0.82f, size.height * 0.28f),
            radius = size.maxDimension * 0.40f
        ),
        radius = size.maxDimension * 0.40f,
        center = Offset(size.width * 0.82f, size.height * 0.28f)
    )
}

private fun DrawScope.drawCalmDunes(p: SakeenaPalette) {
    val skyTop = if (p.isDark) Color(0xFF1A1416) else Color(0xFFFAF0E1)
    val skyBot = if (p.isDark) Color(0xFF33231D) else Color(0xFFF3DEC0)
    drawRect(Brush.verticalGradient(listOf(skyTop, skyBot)))

    // Soft serene horizon sun/moon
    val sunCenter = Offset(size.width * 0.72f, size.height * 0.30f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFDE68A).copy(alpha = if (p.isDark) 0.32f else 0.55f), Color.Transparent),
            center = sunCenter,
            radius = size.minDimension * 0.35f
        ),
        radius = size.minDimension * 0.35f,
        center = sunCenter
    )
    drawCircle(
        color = Color(0xFFFEF3C7).copy(alpha = if (p.isDark) 0.55f else 0.85f),
        radius = size.minDimension * 0.08f,
        center = sunCenter
    )

    val layers = if (p.isDark) {
        listOf(Color(0xFF3E2920), Color(0xFF2B1C16), Color(0xFF1C120E))
    } else {
        listOf(Color(0xFFE7C8A0), Color(0xFFD6AC7D), Color(0xFFC29060))
    }
    val heights = listOf(0.56f, 0.70f, 0.84f)
    layers.forEachIndexed { idx, color ->
        val y = size.height * heights[idx]
        val path = Path().apply {
            moveTo(0f, y)
            cubicTo(
                size.width * (0.28f + idx * 0.06f), y - size.height * (0.11f - idx * 0.02f),
                size.width * (0.64f - idx * 0.05f), y + size.height * 0.09f,
                size.width, y - size.height * 0.03f
            )
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(path, color = color)
    }
}

private fun DrawScope.drawMistyPeaks(p: SakeenaPalette) {
    val sky = if (p.isDark) listOf(Color(0xFF0A1422), Color(0xFF1A2D42)) else listOf(Color(0xFFE5EFF5), Color(0xFFF4F7F9))
    drawRect(Brush.verticalGradient(sky))

    // Moon glow
    val moon = Offset(size.width * 0.24f, size.height * 0.24f)
    drawCircle(
        brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Transparent), moon, size.minDimension * 0.28f),
        radius = size.minDimension * 0.28f,
        center = moon
    )
    drawCircle(color = Color.White.copy(alpha = 0.75f), radius = size.minDimension * 0.055f, center = moon)

    val ridgeColors = if (p.isDark) {
        listOf(Color(0xFF1B3047), Color(0xFF132436), Color(0xFF0C1826), Color(0xFF07101A))
    } else {
        listOf(Color(0xFFC4D7E2), Color(0xFFA7C1D1), Color(0xFF8AA8BC), Color(0xFF6B8DA3))
    }
    ridgeColors.forEachIndexed { i, c ->
        val baseY = size.height * (0.48f + i * 0.11f)
        val path = Path().apply {
            moveTo(0f, size.height)
            lineTo(0f, baseY)
            lineTo(size.width * (0.18f + i * 0.03f), baseY - size.height * (0.13f - i * 0.015f))
            lineTo(size.width * (0.40f - i * 0.02f), baseY + size.height * 0.03f)
            lineTo(size.width * (0.64f + i * 0.02f), baseY - size.height * (0.16f - i * 0.02f))
            lineTo(size.width * 0.84f, baseY - size.height * 0.02f)
            lineTo(size.width, baseY - size.height * 0.08f)
            lineTo(size.width, size.height)
            close()
        }
        drawPath(path, color = c)
    }
}

private fun DrawScope.drawIslamicGeometric(p: SakeenaPalette) {
    drawThemeGradient(p)
    val lineColor = (if (p.isDark) p.gold else p.accent).copy(alpha = if (p.isDark) 0.11f else 0.10f)
    val tile = (size.minDimension / 5.5f).coerceIn(72f, 180f)
    val cols = (size.width / tile).toInt() + 2
    val rows = (size.height / tile).toInt() + 2

    for (r in 0..rows) {
        for (c in 0..cols) {
            val cx = c * tile + if (r % 2 == 1) tile / 2f else 0f
            val cy = r * tile * 0.86f
            val radius = tile * 0.34f
            // Crisp 8-point Khatam star (two rotated squares)
            for (rot in listOf(0.0, PI / 4.0)) {
                val star = Path()
                for (k in 0 until 4) {
                    val angle = rot + k * (PI / 2.0)
                    val x = cx + (cos(angle) * radius).toFloat()
                    val y = cy + (sin(angle) * radius).toFloat()
                    if (k == 0) star.moveTo(x, y) else star.lineTo(x, y)
                }
                star.close()
                drawPath(star, color = lineColor, style = Stroke(width = 1.4f))
            }
            drawCircle(color = lineColor, radius = radius * 0.30f, center = Offset(cx, cy), style = Stroke(width = 1.1f))
        }
    }
}

private fun DrawScope.drawStarryNight(p: SakeenaPalette) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF040814), Color(0xFF0B152A), Color(0xFF13223D))
        )
    )
    // Soft golden crescent upper-right
    val cx = size.width * 0.82f
    val cy = size.height * 0.20f
    val r = size.minDimension * 0.075f
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFE7C27D).copy(alpha = 0.25f), Color.Transparent), Offset(cx, cy), r * 3.5f),
        radius = r * 3.5f,
        center = Offset(cx, cy)
    )
    drawCircle(color = Color(0xFFF3DCA4), radius = r, center = Offset(cx, cy))
    drawCircle(color = Color(0xFF070F20), radius = r * 0.85f, center = Offset(cx - r * 0.38f, cy - r * 0.14f))

    // Deterministic gentle star dust (zero allocations/random jitter)
    for (i in 1..68) {
        val sx = ((i * 73 % 97) / 97f) * size.width
        val sy = ((i * 41 % 89) / 89f) * size.height * 0.85f
        val sr = if (i % 7 == 0) 2.6f else if (i % 3 == 0) 1.7f else 1.1f
        val alpha = if (i % 5 == 0) 0.72f else 0.34f
        drawCircle(color = Color.White.copy(alpha = alpha), radius = sr, center = Offset(sx, sy))
    }
}

private fun DrawScope.drawOceanSilk(p: SakeenaPalette) {
    val bg = if (p.isDark) listOf(Color(0xFF041421), Color(0xFF0B2C42)) else listOf(Color(0xFFE3F4F8), Color(0xFFCDE8F0))
    drawRect(Brush.verticalGradient(bg))

    val silkColors = if (p.isDark) {
        listOf(Color(0x332DD4BF), Color(0x2B38BDF8), Color(0x246366F1))
    } else {
        listOf(Color(0x330D9488), Color(0x290284C7), Color(0x226366F1))
    }
    silkColors.forEachIndexed { i, col ->
        val y = size.height * (0.28f + i * 0.20f)
        val path = Path().apply {
            moveTo(0f, y)
            cubicTo(
                size.width * 0.35f, y - size.height * 0.16f,
                size.width * 0.65f, y + size.height * 0.16f,
                size.width, y - size.height * 0.05f
            )
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(path, color = col)
    }
}

private fun DrawScope.drawBotanicalLight(p: SakeenaPalette) {
    val bg = if (p.isDark) listOf(Color(0xFF0A1714), Color(0xFF142A23)) else listOf(Color(0xFFF3F8F4), Color(0xFFE6F0E8))
    drawRect(Brush.verticalGradient(bg))

    val orbs = listOf(
        Triple(0.18f, 0.22f, p.accent),
        Triple(0.78f, 0.26f, p.gold),
        Triple(0.50f, 0.68f, p.accent),
        Triple(0.86f, 0.80f, Color(0xFF34D399)),
        Triple(0.15f, 0.78f, Color(0xFF38BDF8))
    )
    orbs.forEachIndexed { idx, (fx, fy, col) ->
        val center = Offset(size.width * fx, size.height * fy)
        val radius = size.minDimension * (0.30f + (idx % 3) * 0.09f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(col.copy(alpha = if (p.isDark) 0.22f else 0.18f), Color.Transparent),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )
    }
}
