package com.sakeena.launcher.ui.desktop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.core.ui.ArefRuqaaFamily
import com.sakeena.core.ui.ColorHexCodec
import com.sakeena.core.ui.JetBrainsMonoFamily
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.core.ui.OrbitronFamily
import com.sakeena.core.ui.ReemKufiFamily
import com.sakeena.core.ui.fontFamilyFor
import com.sakeena.launcher.data.ClockConfig
import com.sakeena.launcher.data.ClockStyle
import com.sakeena.launcher.islamic.PrayerTimesCalculator
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Nova / Windows 11 Customizable Desktop Clock supporting 12 distinct visual styles,
 * 11 fonts, primary + secondary custom colors, scale factor, transparent vs. glass mode,
 * seconds toggle, and 12h/24h format. Always renders Western English digits (0-9).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CustomizableDesktopClock(
    clock: ClockConfig,
    nowTime: LocalTime,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSakinaTokens.current
    val baseColor = if (clock.useAccentColor) {
        tokens.accent
    } else {
        ColorHexCodec.parseOrDefault(clock.customColorHex, tokens.textPrimary)
    }
    val secondaryColor = if (clock.useAccentColor) {
        tokens.accent
    } else {
        ColorHexCodec.parseOrDefault(clock.secondaryColorHex, tokens.accent)
    }
    val chosenFont = fontFamilyFor(clock.fontChoice)
    val scale = clock.scale.coerceIn(0.75f, 1.45f)

    val hourVal = if (clock.use24Hour) nowTime.hour else ((nowTime.hour % 12).let { if (it == 0) 12 else it })
    val hh = String.format(Locale.US, "%02d", hourVal)
    val mm = String.format(Locale.US, "%02d", nowTime.minute)
    val ss = String.format(Locale.US, "%02d", nowTime.second)
    val amPm = if (!clock.use24Hour) (if (nowTime.hour < 12) " AM" else " PM") else ""
    val timeText = if (clock.showSeconds) "$hh:$mm:$ss$amPm" else "$hh:$mm$amPm"

    val today = LocalDate.now()
    val dateFmt = remember {
        DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())
            .withDecimalStyle(DecimalStyle.STANDARD)
    }
    val shortDateFmt = remember {
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
            .withDecimalStyle(DecimalStyle.STANDARD)
    }
    val weekdayFmt = remember { DateTimeFormatter.ofPattern("EEEE", Locale.getDefault()) }
    val dateText = today.format(dateFmt)
    val arabic = Locale.getDefault().language.startsWith("ar", ignoreCase = true)
    val hijri = remember(today, arabic) { PrayerTimesCalculator.formatHijriDate(today, arabic) }

    val forceGlass = clock.style == ClockStyle.NOVA_GLASS_PILL || clock.style == ClockStyle.GLASS_DIGITAL_WIDE
    val containerBg = if (clock.transparentBackground && !forceGlass) Color.Transparent else tokens.surface
    val containerBorder = if (clock.transparentBackground && !forceGlass) Color.Transparent else tokens.border

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(containerBg)
            .border(1.dp, containerBorder, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        when (clock.style) {
            ClockStyle.WIN11_HERO -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = timeText,
                        fontFamily = chosenFont,
                        fontSize = (46f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        color = baseColor,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryColor.copy(alpha = 0.90f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            ClockStyle.NOVA_GLASS_PILL -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(secondaryColor)
                        )
                        Text(
                            text = timeText,
                            fontFamily = chosenFont,
                            fontSize = (36f * scale).sp,
                            fontWeight = FontWeight.Bold,
                            color = baseColor,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    val progress = (nowTime.second / 59f).coerceIn(0.05f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(tokens.border)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(secondaryColor)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$dateText  •  $hijri",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            ClockStyle.ANALOG_CLASSIC -> {
                AnalogClockFace(
                    nowTime = nowTime,
                    dialColor = baseColor,
                    accentColor = secondaryColor,
                    showSeconds = true,
                    modifier = Modifier
                        .fillMaxSize(0.92f)
                        .aspectRatio(1f)
                )
            }

            ClockStyle.FLIP_CLOCK -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FlipDigitCard(hh, baseColor, tokens.surfaceElevated, tokens.border, scale)
                            Text(
                                text = ":",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = (28f * scale).sp,
                                fontWeight = FontWeight.Bold,
                                color = secondaryColor
                            )
                            FlipDigitCard(mm, baseColor, tokens.surfaceElevated, tokens.border, scale)
                            if (clock.showSeconds) {
                                Text(
                                    text = ":",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = (22f * scale).sp,
                                    color = secondaryColor.copy(alpha = 0.7f)
                                )
                                FlipDigitCard(ss, secondaryColor, tokens.surfaceElevated, tokens.border, scale * 0.8f)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelSmall,
                        color = baseColor.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                }
            }

            ClockStyle.VERTICAL_EDITORIAL -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = hh,
                            fontFamily = chosenFont,
                            fontSize = (38f * scale).sp,
                            lineHeight = (38f * scale).sp,
                            fontWeight = FontWeight.Bold,
                            color = baseColor
                        )
                        Text(
                            text = mm,
                            fontFamily = chosenFont,
                            fontSize = (38f * scale).sp,
                            lineHeight = (38f * scale).sp,
                            fontWeight = FontWeight.Bold,
                            color = secondaryColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(62.dp)
                            .background(secondaryColor.copy(alpha = 0.65f))
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = today.format(weekdayFmt),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = baseColor,
                            maxLines = 1
                        )
                        Text(
                            text = today.format(shortDateFmt),
                            style = MaterialTheme.typography.labelSmall,
                            color = baseColor.copy(alpha = 0.75f),
                            maxLines = 1
                        )
                        if (clock.showSeconds) {
                            Text(
                                text = ":$ss",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = secondaryColor
                            )
                        }
                    }
                }
            }

            ClockStyle.NEON_CYBER -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(tokens.cornerRadius))
                        .border(1.5.dp, secondaryColor.copy(alpha = 0.8f), RoundedCornerShape(tokens.cornerRadius))
                        .background(Color(0x66060D1A))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (clock.showSeconds) "$hh:$mm:$ss" else "$hh:$mm",
                        fontFamily = OrbitronFamily,
                        fontSize = (34f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        color = secondaryColor,
                        maxLines = 1
                    )
                    Text(
                        text = dateText.uppercase(Locale.getDefault()),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = baseColor.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            ClockStyle.CALLIGRAPHY_SAKINA -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = timeText,
                        fontFamily = ArefRuqaaFamily,
                        fontSize = (42f * scale).sp,
                        color = baseColor,
                        maxLines = 1
                    )
                    Text(
                        text = hijri.ifBlank { dateText },
                        fontFamily = ArefRuqaaFamily,
                        fontSize = (16f * scale).sp,
                        color = secondaryColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            ClockStyle.MINIMAL_RING -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.92f)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    val sweep = (nowTime.second / 60f) * 360f
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 4.dp.toPx()
                        val pad = stroke / 2f
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        drawArc(
                            color = baseColor.copy(alpha = 0.18f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = stroke)
                        )
                        drawArc(
                            color = secondaryColor,
                            startAngle = -90f,
                            sweepAngle = sweep.coerceAtLeast(6f),
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$hh:$mm",
                            fontFamily = chosenFont,
                            fontSize = (26f * scale).sp,
                            fontWeight = FontWeight.Bold,
                            color = baseColor
                        )
                        Text(
                            text = ":$ss",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = secondaryColor
                        )
                    }
                }
            }

            ClockStyle.SPLIT_DUOTONE -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = hh,
                                fontFamily = chosenFont,
                                fontSize = (50f * scale).sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = baseColor
                            )
                            Text(
                                text = mm,
                                fontFamily = chosenFont,
                                fontSize = (50f * scale).sp,
                                fontWeight = FontWeight.Light,
                                color = secondaryColor
                            )
                            if (clock.showSeconds) {
                                Text(
                                    text = ss,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = (16f * scale).sp,
                                    color = secondaryColor.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(secondaryColor.copy(alpha = 0.18f))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelSmall,
                            color = baseColor,
                            maxLines = 1
                        )
                    }
                }
            }

            ClockStyle.KUFI_GEOMETRIC -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = hh,
                                fontFamily = ReemKufiFamily,
                                fontSize = (42f * scale).sp,
                                fontWeight = FontWeight.Bold,
                                color = baseColor
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(secondaryColor)
                            )
                            Text(
                                text = mm,
                                fontFamily = ReemKufiFamily,
                                fontSize = (42f * scale).sp,
                                fontWeight = FontWeight.Bold,
                                color = secondaryColor
                            )
                        }
                    }
                    Text(
                        text = "$dateText • $hijri",
                        fontFamily = ReemKufiFamily,
                        fontSize = (12.5f * scale).sp,
                        color = baseColor.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            ClockStyle.BINARY_MATRIX -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x55060C14))
                        .border(1.dp, secondaryColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "$hh:$mm:$ss",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = (30f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        color = baseColor
                    )
                    // 6-bit binary dot row showing live seconds (0..59)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (bit in 5 downTo 0) {
                                val on = ((nowTime.second shr bit) and 1) == 1
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(if (on) secondaryColor else baseColor.copy(alpha = 0.2f))
                                )
                            }
                        }
                    }
                }
            }

            ClockStyle.GLASS_DIGITAL_WIDE -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = timeText,
                        fontFamily = chosenFont,
                        fontSize = (40f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        color = baseColor,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .width(1.5.dp)
                            .height(44.dp)
                            .background(secondaryColor.copy(alpha = 0.55f))
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = today.format(weekdayFmt),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = secondaryColor,
                            maxLines = 1
                        )
                        Text(
                            text = today.format(shortDateFmt),
                            style = MaterialTheme.typography.labelSmall,
                            color = baseColor.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                        Text(
                            text = hijri,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.textMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlipDigitCard(
    digits: String,
    textColor: Color,
    cardBg: Color,
    borderColor: Color,
    scale: Float
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(cardBg.copy(alpha = 0.92f))
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digits,
            fontFamily = JetBrainsMonoFamily,
            fontSize = (32f * scale).sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.Black.copy(alpha = 0.40f))
        )
    }
}

@Composable
private fun AnalogClockFace(
    nowTime: LocalTime,
    dialColor: Color,
    accentColor: Color,
    showSeconds: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val r = min(size.width, size.height) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(color = Color.Black.copy(alpha = 0.24f), radius = r, center = center)
        drawCircle(color = dialColor.copy(alpha = 0.35f), radius = r, center = center, style = Stroke(width = 2.dp.toPx()))

        for (i in 0 until 12) {
            val angle = (i * 30.0 - 90.0) * PI / 180.0
            val major = i % 3 == 0
            val inner = r * (if (major) 0.78f else 0.86f)
            val outer = r * 0.93f
            drawLine(
                color = if (major) accentColor else dialColor.copy(alpha = 0.6f),
                start = Offset(center.x + (cos(angle) * inner).toFloat(), center.y + (sin(angle) * inner).toFloat()),
                end = Offset(center.x + (cos(angle) * outer).toFloat(), center.y + (sin(angle) * outer).toFloat()),
                strokeWidth = if (major) 3.dp.toPx() else 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        val hourAngle = (((nowTime.hour % 12) + nowTime.minute / 60f) * 30f - 90f) * PI / 180.0
        val minAngle = ((nowTime.minute + nowTime.second / 60f) * 6f - 90f) * PI / 180.0
        val secAngle = (nowTime.second * 6f - 90f) * PI / 180.0

        drawLine(
            color = dialColor,
            start = center,
            end = Offset(center.x + (cos(hourAngle) * r * 0.50f).toFloat(), center.y + (sin(hourAngle) * r * 0.50f).toFloat()),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawLine(
            color = dialColor.copy(alpha = 0.92f),
            start = center,
            end = Offset(center.x + (cos(minAngle) * r * 0.72f).toFloat(), center.y + (sin(minAngle) * r * 0.72f).toFloat()),
            strokeWidth = 2.8.dp.toPx(),
            cap = StrokeCap.Round
        )

        if (showSeconds) {
            drawLine(
                color = accentColor,
                start = center,
                end = Offset(center.x + (cos(secAngle) * r * 0.78f).toFloat(), center.y + (sin(secAngle) * r * 0.78f).toFloat()),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        drawCircle(color = accentColor, radius = 4.dp.toPx(), center = center)
    }
}
