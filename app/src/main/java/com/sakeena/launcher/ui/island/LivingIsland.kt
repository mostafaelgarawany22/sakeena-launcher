package com.sakeena.launcher.ui.island

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.launcher.data.AppLanguage
import com.sakeena.launcher.data.WellnessState
import com.sakeena.launcher.i18n.LocalStrings
import com.sakeena.launcher.islamic.AdhkarCatalog
import com.sakeena.launcher.islamic.DailyPrayerSchedule
import com.sakeena.launcher.islamic.DhikrCategory
import com.sakeena.launcher.islamic.DhikrItem
import com.sakeena.launcher.islamic.PrayerTimesCalculator
import com.sakeena.launcher.ui.theme.AmiriFont
import com.sakeena.launcher.ui.theme.LocalSakeenaPalette
import com.sakeena.launcher.ui.theme.QuranFont
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter

enum class CompanionMood {
    CALM,
    FOCUSING,
    CELEBRATING,
    HYDRATE,
    EYE_REST,
    PRAYER_SOON
}

data class IslandStatusModel(
    val currentDhikr: DhikrItem,
    val prayerSchedule: DailyPrayerSchedule,
    val nowTime: LocalTime,
    val hijriDate: String,
    val companionMood: CompanionMood,
    val companionMessage: String,
    val pomodoroActive: Boolean,
    val pomodoroLabel: String,
    val phoneConnected: Boolean,
    val phoneName: String,
    val phoneBattery: Int,
    val phoneCharging: Boolean,
    val phoneNotificationCount: Int,
    val mediaPlayingTitle: String,
    val wellness: WellnessState
)

@Composable
fun SakeenaCompanionOrb(
    mood: CompanionMood,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalSakeenaPalette.current
    val infinite = rememberInfiniteTransition(label = "companion_breath")
    val breath by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_scale"
    )
    val blink by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    val coreColor = when (mood) {
        CompanionMood.PRAYER_SOON -> palette.gold
        CompanionMood.CELEBRATING -> palette.success
        CompanionMood.HYDRATE -> Color(0xFF38BDF8)
        CompanionMood.EYE_REST -> Color(0xFFA78BFA)
        else -> palette.accent
    }

    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        // Outer soft breathing aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(coreColor.copy(alpha = 0.36f), Color.Transparent),
                center = center,
                radius = radius * breath * 1.15f
            ),
            radius = radius * breath * 1.15f,
            center = center
        )

        // Inner serene glass orb
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    coreColor.copy(alpha = 0.92f),
                    coreColor.copy(alpha = 0.60f)
                )
            ),
            radius = radius * 0.72f,
            center = center
        )

        // Expressive calm eyes
        val eyeY = center.y - radius * 0.06f
        val eyeOffsetX = radius * 0.24f
        val eyeColor = Color(0xFF07151A)
        val eyeR = radius * 0.085f

        if (mood == CompanionMood.CELEBRATING) {
            // Happy curved eyes
            drawArc(
                color = eyeColor,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(center.x - eyeOffsetX - eyeR, eyeY - eyeR),
                size = androidx.compose.ui.geometry.Size(eyeR * 2.2f, eyeR * 2f),
                style = Stroke(width = radius * 0.09f, cap = StrokeCap.Round)
            )
            drawArc(
                color = eyeColor,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(center.x + eyeOffsetX - eyeR, eyeY - eyeR),
                size = androidx.compose.ui.geometry.Size(eyeR * 2.2f, eyeR * 2f),
                style = Stroke(width = radius * 0.09f, cap = StrokeCap.Round)
            )
        } else if (mood == CompanionMood.EYE_REST) {
            // Peaceful closed eyes
            drawLine(
                color = eyeColor,
                start = Offset(center.x - eyeOffsetX - eyeR, eyeY),
                end = Offset(center.x - eyeOffsetX + eyeR, eyeY),
                strokeWidth = radius * 0.09f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = eyeColor,
                start = Offset(center.x + eyeOffsetX - eyeR, eyeY),
                end = Offset(center.x + eyeOffsetX + eyeR, eyeY),
                strokeWidth = radius * 0.09f,
                cap = StrokeCap.Round
            )
        } else {
            val scaleY = if (blink > 0.97f) 0.25f else 1f
            drawCircle(color = eyeColor, radius = eyeR * scaleY, center = Offset(center.x - eyeOffsetX, eyeY))
            drawCircle(color = eyeColor, radius = eyeR * scaleY, center = Offset(center.x + eyeOffsetX, eyeY))
        }

        // Gentle calm smile
        drawArc(
            color = eyeColor,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.16f, center.y + radius * 0.05f),
            size = androidx.compose.ui.geometry.Size(radius * 0.32f, radius * 0.18f),
            style = Stroke(width = radius * 0.075f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun LivingIslandBar(
    status: IslandStatusModel,
    language: AppLanguage,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onNextDhikr: () -> Unit,
    onIncrementTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onDrinkWater: () -> Unit,
    onToggleEyeRest: (Boolean) -> Unit,
    onTabletMediaAction: (String) -> Unit,
    onPhoneMediaAction: (String) -> Unit,
    onOpenPhoneHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    val haptic = LocalHapticFeedback.current
    val isArabic = language == AppLanguage.AR

    val (nextPrayer, remaining) = remember(status.prayerSchedule, status.nowTime) {
        status.prayerSchedule.nextPrayer(status.nowTime)
    }
    val prayerSoon = remaining <= Duration.ofMinutes(15)
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedDhikrCategory by remember { mutableStateOf(DhikrCategory.PRODUCTIVITY) }
    var categoryDhikrIdx by remember { mutableIntStateOf(0) }
    var tasbihPhraseIdx by remember { mutableIntStateOf(0) }

    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }

    Box(
        modifier = modifier
            .widthIn(min = 320.dp, max = if (expanded) 700.dp else 640.dp)
            .clip(RoundedCornerShape(if (expanded) 28.dp else 999.dp))
            .background(palette.islandBg)
            .border(
                width = 1.dp,
                color = if (prayerSoon) palette.gold.copy(alpha = 0.6f) else palette.islandBorder,
                shape = RoundedCornerShape(if (expanded) 28.dp else 999.dp)
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .padding(horizontal = if (expanded) 20.dp else 14.dp, vertical = if (expanded) 16.dp else 9.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // === COLLAPSED CAPSULE HEADER (Always visible) ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpanded() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SakeenaCompanionOrb(
                    mood = if (prayerSoon) CompanionMood.PRAYER_SOON else status.companionMood,
                    size = 30.dp
                )

                // Center rotating serene ticker: Pomodoro > Dhikr > Companion
                AnimatedContent(
                    targetState = Triple(status.pomodoroActive, status.pomodoroLabel, status.currentDhikr.id),
                    transitionSpec = { fadeIn(tween(350)) togetherWith fadeOut(tween(250)) },
                    modifier = Modifier.weight(1f),
                    label = "island_ticker"
                ) { (pomoActive, pomoLabel, _) ->
                    if (pomoActive) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                            )
                            Text(
                                text = pomoLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = status.currentDhikr.arabicText,
                            fontFamily = if (status.currentDhikr.isQuran) QuranFont else AmiriFont,
                            fontSize = 15.5.sp,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Next Prayer pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (prayerSoon) palette.goldSoft else palette.accentSoft)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isArabic) nextPrayer.nameAr else nextPrayer.nameEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (prayerSoon) palette.gold else palette.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = PrayerTimesCalculator.formatDuration(remaining, isArabic),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }

                // Honor 60 Connected Mini Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (status.phoneConnected) palette.cardBgElevated else palette.cardBg
                        )
                        .border(1.dp, palette.cardBorder, RoundedCornerShape(999.dp))
                        .clickable { onOpenPhoneHub() }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (status.phoneConnected) palette.success else palette.textMuted)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Smartphone,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    if (status.phoneConnected) {
                        Text(
                            text = "${status.phoneBattery}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary
                        )
                        if (status.phoneNotificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.gold)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "${status.phoneNotificationCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF141414),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // === EXPANDED LIVING ISLAND CONTENT ===
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Segmented Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.cardBg)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            strings.prayersAndAdhkar,
                            strings.companionAndWellness,
                            strings.mediaAndPhone
                        ).forEachIndexed { idx, label ->
                            val active = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) palette.accentSoft else Color.Transparent)
                                    .clickable { selectedTab = idx }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) palette.accent else palette.textSecondary,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    when (selectedTab) {
                        0 -> {
                            // === TAB 1: PRAYERS + ADHKAR + TASBIH ===
                            // Prayer Times Strip
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${if (isArabic) status.prayerSchedule.city.nameAr else status.prayerSchedule.city.nameEn} • ${status.hijriDate}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.gold
                                    )
                                    Text(
                                        text = "${strings.nextPrayer}: ${if (isArabic) nextPrayer.nameAr else nextPrayer.nameEn} (${strings.inTime} ${PrayerTimesCalculator.formatDuration(remaining, isArabic)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    status.prayerSchedule.entries.forEach { entry ->
                                        val isNext = entry.id == nextPrayer.id
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(if (isNext) palette.goldSoft else palette.cardBg)
                                                .border(
                                                    1.dp,
                                                    if (isNext) palette.gold.copy(alpha = 0.55f) else palette.cardBorder,
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = if (isArabic) entry.nameAr else entry.nameEn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isNext) palette.gold else palette.textSecondary,
                                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = entry.time.format(timeFormatter)
                                                    .replace("AM", if (isArabic) "ص" else "AM")
                                                    .replace("PM", if (isArabic) "م" else "PM"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textPrimary,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // Category chips for Adhkar & Quran
                            val catList = listOf(
                                DhikrCategory.PRODUCTIVITY to strings.productivityDuas,
                                DhikrCategory.MORNING to strings.morningAdhkar,
                                DhikrCategory.EVENING to strings.eveningAdhkar,
                                DhikrCategory.SAKINAH_VERSES to strings.sakinahVerses
                            )
                            val activeItems = remember(selectedDhikrCategory) {
                                AdhkarCatalog.byCategory(selectedDhikrCategory)
                            }
                            val displayedDhikr = activeItems[categoryDhikrIdx % activeItems.size]

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                catList.forEach { (cat, label) ->
                                    val selected = cat == selectedDhikrCategory
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (selected) palette.accentSoft else palette.cardBg)
                                            .border(
                                                1.dp,
                                                if (selected) palette.accent.copy(alpha = 0.5f) else palette.cardBorder,
                                                RoundedCornerShape(999.dp)
                                            )
                                            .clickable {
                                                selectedDhikrCategory = cat
                                                categoryDhikrIdx = 0
                                            }
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) palette.accent else palette.textSecondary
                                        )
                                    }
                                }
                            }

                            // Quran / Dhikr Showcase Card
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(palette.cardBg)
                                    .border(1.dp, palette.gold.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                                    .clickable {
                                        categoryDhikrIdx = (categoryDhikrIdx + 1) % activeItems.size
                                        onNextDhikr()
                                    }
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = displayedDhikr.arabicText,
                                    fontFamily = if (displayedDhikr.isQuran) QuranFont else AmiriFont,
                                    fontSize = if (displayedDhikr.isQuran) 20.sp else 18.sp,
                                    lineHeight = 32.sp,
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = displayedDhikr.source,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.gold
                                    )
                                    Text(
                                        text = "${strings.nextDhikr} ↻",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accent
                                    )
                                }
                            }

                            // Interactive Tasbih Bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(palette.cardBg)
                                    .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onIncrementTasbih()
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(palette.accentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${status.wellness.tasbihCount}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = AdhkarCatalog.quickTasbihPhrases[tasbihPhraseIdx],
                                            fontFamily = AmiriFont,
                                            fontSize = 16.sp,
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = strings.tasbihCounter,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textMuted
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            tasbihPhraseIdx = (tasbihPhraseIdx + 1) % AdhkarCatalog.quickTasbihPhrases.size
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = palette.gold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = onResetTasbih,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = strings.reset,
                                            tint = palette.textMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            // === TAB 2: COMPANION & WELLNESS (Nova-inspired) ===
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(palette.cardBg)
                                    .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp))
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SakeenaCompanionOrb(mood = status.companionMood, size = 48.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = status.companionMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${strings.focusSessionsToday}: ${status.wellness.focusSessionsToday}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accent
                                    )
                                }
                            }

                            // Water intake + Eye rest row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.cardBg)
                                        .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalDrink,
                                                contentDescription = null,
                                                tint = Color(0xFF38BDF8),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = strings.waterTracker,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = palette.textPrimary
                                            )
                                        }
                                        Text(
                                            text = "${status.wellness.waterCups}/${status.wellness.waterGoal}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFF38BDF8),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        repeat(status.wellness.waterGoal) { i ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(
                                                        if (i < status.wellness.waterCups) Color(0xFF38BDF8)
                                                        else palette.cardBorder
                                                    )
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0x2638BDF8))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onDrinkWater()
                                            }
                                            .padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = strings.drinkWaterBtn,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFF38BDF8),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.cardBg)
                                        .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.RemoveRedEye,
                                                contentDescription = null,
                                                tint = Color(0xFFA78BFA),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = strings.eyeRestTitle,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Switch(
                                            checked = status.wellness.eyeRestEnabled,
                                            onCheckedChange = onToggleEyeRest
                                        )
                                    }
                                    Text(
                                        text = strings.eyeRestDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }

                        else -> {
                            // === TAB 3: MEDIA & HONOR 60 QUICK CONTROL ===
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Tablet Media Mini Player
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.cardBg)
                                        .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.MusicNote,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.tabletAudio,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.textPrimary
                                        )
                                    }
                                    Text(
                                        text = status.mediaPlayingTitle.ifBlank { strings.mediaControls },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        IconButton(onClick = { onTabletMediaAction("prev") }) {
                                            Icon(Icons.Rounded.SkipPrevious, null, tint = palette.textPrimary)
                                        }
                                        IconButton(
                                            onClick = { onTabletMediaAction("play_pause") },
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(palette.accentSoft)
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, null, tint = palette.accent)
                                        }
                                        IconButton(onClick = { onTabletMediaAction("next") }) {
                                            Icon(Icons.Rounded.SkipNext, null, tint = palette.textPrimary)
                                        }
                                    }
                                }

                                // Honor 60 Quick Summary & Remote Media
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.cardBg)
                                        .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (status.phoneCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                                contentDescription = null,
                                                tint = if (status.phoneConnected) palette.success else palette.textMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = status.phoneName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = palette.textPrimary
                                            )
                                        }
                                        Text(
                                            text = if (status.phoneConnected) "${status.phoneBattery}%" else strings.disconnected,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (status.phoneConnected) palette.success else palette.textMuted
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        IconButton(
                                            onClick = { onPhoneMediaAction("prev") },
                                            enabled = status.phoneConnected
                                        ) {
                                            Icon(Icons.Rounded.SkipPrevious, null, tint = palette.textSecondary)
                                        }
                                        IconButton(
                                            onClick = { onPhoneMediaAction("play_pause") },
                                            enabled = status.phoneConnected,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (status.phoneConnected) palette.goldSoft else palette.cardBgElevated)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Pause,
                                                null,
                                                tint = if (status.phoneConnected) palette.gold else palette.textMuted
                                            )
                                        }
                                        IconButton(
                                            onClick = { onPhoneMediaAction("next") },
                                            enabled = status.phoneConnected
                                        ) {
                                            Icon(Icons.Rounded.SkipNext, null, tint = palette.textSecondary)
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(palette.accentSoft)
                                            .clickable { onOpenPhoneHub() }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.NotificationsActive,
                                                contentDescription = null,
                                                tint = palette.accent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = strings.phoneHubTitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.accent,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
