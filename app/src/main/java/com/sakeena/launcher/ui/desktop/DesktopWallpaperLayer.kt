package com.sakeena.launcher.ui.desktop

import android.graphics.BitmapFactory
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.ColorHexCodec
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.data.WallpaperConfig
import com.sakeena.launcher.data.WallpaperCropMode
import com.sakeena.launcher.data.WallpaperPreset
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders the desktop wallpaper layer:
 * 1. Transparent pass-through when useSystemWallpaper == true
 * 2. User-picked gallery image with parallax page scroll, Fill/Fit crop, blur & dim
 * 3. 10 built-in Windows 11 Bloom, Sakina Aura & user-customizable 2-color gradient wallpapers
 *    with optional subtle live breathing bloom motion.
 */
@Composable
fun DesktopWallpaperLayer(
    config: WallpaperConfig,
    scrollFraction: Float,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSakinaTokens.current
    val customBitmap = remember(config.customImagePath) {
        if (config.customImagePath.isNotBlank() && File(config.customImagePath).exists()) {
            runCatching { BitmapFactory.decodeFile(config.customImagePath)?.asImageBitmap() }.getOrNull()
        } else null
    }

    val blurMod = if (config.blurDp > 0.5f) Modifier.blur(config.blurDp.dp) else Modifier
    val parallaxOffset = if (config.scrollWithPages) (scrollFraction - 0.5f) * -72f else 0f

    Box(modifier = modifier.fillMaxSize()) {
        when {
            config.useSystemWallpaper -> {
                Box(modifier = Modifier.fillMaxSize())
            }

            customBitmap != null -> {
                Image(
                    bitmap = customBitmap,
                    contentDescription = null,
                    contentScale = when (config.cropMode) {
                        WallpaperCropMode.FILL -> ContentScale.Crop
                        WallpaperCropMode.FIT -> ContentScale.Fit
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurMod)
                        .graphicsLayer {
                            if (config.scrollWithPages) {
                                scaleX = 1.12f
                                scaleY = 1.12f
                                translationX = parallaxOffset
                            }
                        }
                )
            }

            else -> {
                Windows11BloomCanvas(
                    preset = config.preset,
                    customStartHex = config.customStartHex,
                    customEndHex = config.customEndHex,
                    accent = tokens.accent,
                    parallaxX = parallaxOffset,
                    ambientMotion = config.ambientMotion,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurMod)
                )
            }
        }

        if (config.dimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = config.dimAlpha.coerceIn(0f, 0.85f)))
            )
        }
    }
}

data class BloomPalette(
    val bgStart: Color,
    val bgMid: Color,
    val bgEnd: Color,
    val petalA: Color,
    val petalB: Color,
    val petalC: Color,
    val aura: Color
)

fun paletteForPreset(
    preset: WallpaperPreset,
    customStartHex: String = "#061634",
    customEndHex: String = "#0F766E"
): BloomPalette = when (preset) {
    WallpaperPreset.WIN11_BLOOM_DARK -> BloomPalette(
        Color(0xFF030816), Color(0xFF071632), Color(0xFF0B2447),
        Color(0xFF0078D4), Color(0xFF38BDF8), Color(0xFF1D4ED8), Color(0xFF2DD4BF)
    )

    WallpaperPreset.SAKINA_EMERALD_BLOOM -> BloomPalette(
        Color(0xFF031113), Color(0xFF072326), Color(0xFF0A3235),
        Color(0xFF0F766E), Color(0xFF2DD4BF), Color(0xFF0EA5E9), Color(0xFFA7F3D0)
    )

    WallpaperPreset.WIN11_BLOOM_LIGHT -> BloomPalette(
        Color(0xFFDBEAFE), Color(0xFFEFF6FF), Color(0xFFDCEEF5),
        Color(0xFF3B82F6), Color(0xFF60A5FA), Color(0xFF2563EB), Color(0xFF5EEAD4)
    )

    WallpaperPreset.MIDNIGHT_AURORA -> BloomPalette(
        Color(0xFF070517), Color(0xFF120C2E), Color(0xFF1E1348),
        Color(0xFF6366F1), Color(0xFFA855F7), Color(0xFF3B82F6), Color(0xFF38BDF8)
    )

    WallpaperPreset.WARM_SAND_HORIZON -> BloomPalette(
        Color(0xFF17110D), Color(0xFF271B14), Color(0xFF382419),
        Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFF5EEAD4)
    )

    WallpaperPreset.OCEAN_DEEP_GLASS -> BloomPalette(
        Color(0xFF020C17), Color(0xFF052136), Color(0xFF07364F),
        Color(0xFF0284C7), Color(0xFF22D3EE), Color(0xFF0369A1), Color(0xFF67E8F9)
    )

    WallpaperPreset.ROSE_QUARTZ_BLOOM -> BloomPalette(
        Color(0xFF190A14), Color(0xFF2B1224), Color(0xFF3D1934),
        Color(0xFFEC4899), Color(0xFFF472B6), Color(0xFF9D174D), Color(0xFFFBCFE8)
    )

    WallpaperPreset.ROYAL_GOLD_NOIR -> BloomPalette(
        Color(0xFF08080A), Color(0xFF121114), Color(0xFF1D1A14),
        Color(0xFFD97706), Color(0xFFFBBF24), Color(0xFF92400E), Color(0xFFFDE68A)
    )

    WallpaperPreset.FOREST_MIST_CALM -> BloomPalette(
        Color(0xFF05110B), Color(0xFF0B2217), Color(0xFF123324),
        Color(0xFF15803D), Color(0xFF4ADE80), Color(0xFF0F766E), Color(0xFF86EFAC)
    )

    WallpaperPreset.CUSTOM_GRADIENT -> {
        val c1 = ColorHexCodec.parseOrDefault(customStartHex, Color(0xFF061634))
        val c2 = ColorHexCodec.parseOrDefault(customEndHex, Color(0xFF0F766E))
        val mid = Color(
            red = (c1.red + c2.red) / 2f,
            green = (c1.green + c2.green) / 2f,
            blue = (c1.blue + c2.blue) / 2f,
            alpha = 1f
        )
        BloomPalette(c1, mid, c2, c2, c1.copy(alpha = 0.85f), mid, c2)
    }
}

@Composable
private fun Windows11BloomCanvas(
    preset: WallpaperPreset,
    customStartHex: String,
    customEndHex: String,
    accent: Color,
    parallaxX: Float,
    ambientMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val phase = if (ambientMotion) {
        val transition = rememberInfiniteTransition(label = "win11_bloom_motion")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bloom_phase"
        )
        animated
    } else {
        0f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val driftX = if (ambientMotion) sin(phase) * w * 0.025f else 0f
        val driftY = if (ambientMotion) cos(phase) * h * 0.022f else 0f
        val cx = w * 0.52f + parallaxX * 1.4f + driftX
        val cy = h * 0.50f + driftY

        val (bgStart, bgMid, bgEnd, petalA, petalB, petalC, aura) = paletteForPreset(
            preset,
            customStartHex,
            customEndHex
        )

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(bgStart, bgMid, bgEnd),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        val orb1 = Offset(cx + w * 0.14f - driftX * 1.4f, cy - h * 0.16f + driftY)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(aura.copy(alpha = 0.28f), Color.Transparent),
                center = orb1,
                radius = w * 0.45f
            ),
            radius = w * 0.45f,
            center = orb1
        )

        val orb2 = Offset(cx - w * 0.18f + driftX * 1.2f, cy + h * 0.18f - driftY)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.24f), Color.Transparent),
                center = orb2,
                radius = w * 0.42f
            ),
            radius = w * 0.42f,
            center = orb2
        )

        val petal1 = Path().apply {
            moveTo(cx - w * 0.30f, cy + h * 0.12f)
            cubicTo(cx - w * 0.18f, cy - h * 0.36f, cx + w * 0.18f, cy - h * 0.32f, cx + w * 0.28f, cy + h * 0.08f)
            cubicTo(cx + w * 0.14f, cy + h * 0.24f, cx - w * 0.14f, cy + h * 0.26f, cx - w * 0.30f, cy + h * 0.12f)
            close()
        }
        drawPath(
            path = petal1,
            brush = Brush.linearGradient(
                colors = listOf(petalC.copy(alpha = 0.65f), petalA.copy(alpha = 0.80f), petalB.copy(alpha = 0.35f)),
                start = Offset(cx - w * 0.28f, cy - h * 0.28f),
                end = Offset(cx + w * 0.28f, cy + h * 0.22f)
            ),
            style = Fill
        )

        val petal2 = Path().apply {
            moveTo(cx - w * 0.18f - driftX * 0.6f, cy + h * 0.22f)
            cubicTo(cx - w * 0.06f, cy - h * 0.22f - driftY * 0.8f, cx + w * 0.26f, cy - h * 0.22f, cx + w * 0.34f, cy + h * 0.16f)
            cubicTo(cx + w * 0.16f, cy + h * 0.30f, cx - w * 0.02f, cy + h * 0.30f, cx - w * 0.18f - driftX * 0.6f, cy + h * 0.22f)
            close()
        }
        drawPath(
            path = petal2,
            brush = Brush.linearGradient(
                colors = listOf(petalB.copy(alpha = 0.72f), petalA.copy(alpha = 0.55f), aura.copy(alpha = 0.28f)),
                start = Offset(cx - w * 0.12f, cy - h * 0.20f),
                end = Offset(cx + w * 0.34f, cy + h * 0.26f)
            ),
            style = Fill
        )

        val petal3 = Path().apply {
            moveTo(cx - w * 0.22f, cy + h * 0.18f)
            cubicTo(cx - w * 0.10f, cy - h * 0.06f, cx + w * 0.12f, cy - h * 0.12f, cx + w * 0.24f, cy + h * 0.18f)
            cubicTo(cx + w * 0.08f, cy + h * 0.34f, cx - w * 0.08f, cy + h * 0.34f, cx - w * 0.22f, cy + h * 0.18f)
            close()
        }
        drawPath(
            path = petal3,
            brush = Brush.radialGradient(
                colors = listOf(petalB.copy(alpha = 0.85f), petalC.copy(alpha = 0.40f), Color.Transparent),
                center = Offset(cx, cy + h * 0.10f),
                radius = w * 0.26f
            ),
            style = Fill
        )
    }
}
