package com.sakeena.launcher.ui.spiritual

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.core.ui.AmiriQuranFamily
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.SpiritualConfig
import com.sakeena.launcher.islamic.AdhkarCatalog
import com.sakeena.launcher.islamic.DhikrCategory
import com.sakeena.launcher.islamic.DhikrItem
import com.sakeena.launcher.islamic.PrayerTimesCalculator
import com.sakeena.launcher.ui.settings.SettingsChip
import com.sakeena.launcher.ui.settings.SettingsSwitchRow
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun isArabicLocale(): Boolean = Locale.getDefault().language.startsWith("ar", ignoreCase = true)

/**
 * Calm top desktop pill displaying a rotating Quranic verse / Dhikr + Next Prayer countdown.
 */
@Composable
fun DesktopAdhkarTopBanner(
    currentDhikr: DhikrItem,
    spiritual: SpiritualConfig,
    nowTime: LocalTime,
    onCycleDhikr: () -> Unit,
    onOpenSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSakinaTokens.current
    val arabic = isArabicLocale()
    val city = remember(spiritual.cityId) { PrayerTimesCalculator.cityById(spiritual.cityId) }
    val today = LocalDate.now()
    val schedule = remember(city.id, today) { PrayerTimesCalculator.calculate(city, today) }
    val (nextPrayer, remaining) = remember(schedule, nowTime.minute, nowTime.hour) { schedule.nextPrayer(nowTime) }
    val nextName = if (arabic) nextPrayer.nameAr else nextPrayer.nameEn
    val remainingText = PrayerTimesCalculator.formatDuration(remaining, arabic)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .clickable { onOpenSheet() }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Rounded.AutoAwesome, null, tint = tokens.accent, modifier = Modifier.size(18.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = currentDhikr.arabicText,
                fontFamily = if (currentDhikr.isQuran) AmiriQuranFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                fontSize = if (currentDhikr.isQuran) 16.sp else 13.5.sp,
                lineHeight = if (currentDhikr.isQuran) 26.sp else 20.sp,
                color = tokens.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = currentDhikr.source,
                style = MaterialTheme.typography.labelSmall,
                color = tokens.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Next prayer pill
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(tokens.accentSoft)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(Icons.Rounded.Schedule, null, tint = tokens.accent, modifier = Modifier.size(14.dp))
            Text(
                text = stringResource(R.string.spiritual_next_prayer, nextName, remainingText),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = tokens.textPrimary,
                maxLines = 1
            )
        }

        IconButton(
            onClick = onCycleDhikr,
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(tokens.surfaceElevated)
        ) {
            Icon(
                Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.spiritual_next_dhikr),
                tint = tokens.accent,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Resizable desktop widget showing rotating Quranic verses & Adhkar with Uthmani script.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BuiltInAdhkarWidget(
    currentDhikr: DhikrItem,
    onCycleDhikr: () -> Unit,
    onOpenSheet: () -> Unit,
    onLongClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(onClick = onOpenSheet, onLongClick = onLongClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                Text(
                    text = stringResource(R.string.widget_adhkar_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.accent,
                    maxLines = 1
                )
            }
            IconButton(
                onClick = onCycleDhikr,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(tokens.surfaceElevated)
            ) {
                Icon(Icons.Rounded.Refresh, stringResource(R.string.spiritual_next_dhikr), tint = tokens.textSecondary, modifier = Modifier.size(14.dp))
            }
        }

        Text(
            text = currentDhikr.arabicText,
            fontFamily = if (currentDhikr.isQuran) AmiriQuranFamily else MaterialTheme.typography.bodyMedium.fontFamily,
            fontSize = if (currentDhikr.isQuran) 17.sp else 14.sp,
            lineHeight = if (currentDhikr.isQuran) 27.sp else 20.sp,
            color = tokens.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = currentDhikr.source,
            style = MaterialTheme.typography.labelSmall,
            color = tokens.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Resizable desktop widget showing offline Prayer Times & Hijri date.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BuiltInPrayerWidget(
    cityId: String,
    nowTime: LocalTime,
    onOpenSheet: () -> Unit,
    onLongClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    val arabic = isArabicLocale()
    val today = LocalDate.now()
    val city = remember(cityId) { PrayerTimesCalculator.cityById(cityId) }
    val schedule = remember(city.id, today) { PrayerTimesCalculator.calculate(city, today) }
    val (nextPrayer, remaining) = remember(schedule, nowTime.minute, nowTime.hour) { schedule.nextPrayer(nowTime) }
    val hijri = remember(today, arabic) { PrayerTimesCalculator.formatHijriDate(today, arabic) }
    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.US) }
    val nextName = if (arabic) nextPrayer.nameAr else nextPrayer.nameEn
    val cityName = if (arabic) city.nameAr else city.nameEn

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(onClick = onOpenSheet, onLongClick = onLongClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Schedule, null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                Text(cityName, style = MaterialTheme.typography.labelMedium, color = tokens.accent, maxLines = 1)
            }
            Text(hijri, style = MaterialTheme.typography.labelSmall, color = tokens.textMuted, maxLines = 1)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(
                    R.string.spiritual_next_prayer,
                    nextName,
                    PrayerTimesCalculator.formatDuration(remaining, arabic)
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = tokens.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = nextPrayer.time.format(timeFmt),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = tokens.accent
            )
        }
    }
}

private enum class SpiritualTab(val labelRes: Int) {
    ADHKAR(R.string.spiritual_tab_adhkar),
    PRAYERS(R.string.spiritual_tab_prayers),
    TASBIH(R.string.spiritual_tab_tasbih)
}

/**
 * Full interactive tablet overlay for Adhkar & Quran Verses, Offline Prayer Times, and Tasbih Counter.
 */
@Composable
fun AdhkarAndPrayerOverlay(
    spiritual: SpiritualConfig,
    nowTime: LocalTime,
    onUpdateSpiritual: ((SpiritualConfig) -> SpiritualConfig) -> Unit,
    onCopyText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    val haptic = LocalHapticFeedback.current
    val arabic = isArabicLocale()
    val today = LocalDate.now()
    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.US) }

    var activeTab by remember { mutableStateOf(SpiritualTab.ADHKAR) }
    var selectedCategory by remember { mutableStateOf<DhikrCategory?>(null) }
    var adhkarProgress by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    val city = remember(spiritual.cityId) { PrayerTimesCalculator.cityById(spiritual.cityId) }
    val schedule = remember(city.id, today) { PrayerTimesCalculator.calculate(city, today) }
    val (nextPrayer, remaining) = remember(schedule, nowTime.minute, nowTime.hour) { schedule.nextPrayer(nowTime) }
    val hijri = remember(today, arabic) { PrayerTimesCalculator.formatHijriDate(today, arabic) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable { onDismiss() }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize()
                .clip(RoundedCornerShape(tokens.cornerRadius))
                .background(tokens.surface)
                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.spiritual_sheet_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = tokens.textPrimary
                    )
                    Text(
                        text = "$hijri • ${if (arabic) city.nameAr else city.nameEn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.accent
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.clip(CircleShape).background(tokens.surfaceElevated)) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.action_close), tint = tokens.textPrimary)
                }
            }

            // Tab Strip
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpiritualTab.entries.forEach { tab ->
                    SettingsChip(
                        label = stringResource(tab.labelRes),
                        selected = activeTab == tab,
                        onClick = { activeTab = tab }
                    )
                }
            }

            when (activeTab) {
                SpiritualTab.ADHKAR -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SettingsChip(stringResource(R.string.spiritual_cat_all), selectedCategory == null) {
                                selectedCategory = null
                            }
                            SettingsChip(stringResource(R.string.spiritual_cat_verses), selectedCategory == DhikrCategory.SAKINAH_VERSES) {
                                selectedCategory = DhikrCategory.SAKINAH_VERSES
                            }
                            SettingsChip(stringResource(R.string.spiritual_cat_productivity), selectedCategory == DhikrCategory.PRODUCTIVITY) {
                                selectedCategory = DhikrCategory.PRODUCTIVITY
                            }
                            SettingsChip(stringResource(R.string.spiritual_cat_morning), selectedCategory == DhikrCategory.MORNING) {
                                selectedCategory = DhikrCategory.MORNING
                            }
                            SettingsChip(stringResource(R.string.spiritual_cat_evening), selectedCategory == DhikrCategory.EVENING) {
                                selectedCategory = DhikrCategory.EVENING
                            }
                        }
                        if (adhkarProgress.isNotEmpty()) {
                            IconButton(
                                onClick = { adhkarProgress = emptyMap() },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(tokens.surfaceElevated)
                            ) {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.adhkar_reset_counts),
                                    tint = tokens.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    val list = remember(selectedCategory) {
                        if (selectedCategory == null) AdhkarCatalog.items
                        else AdhkarCatalog.byCategory(selectedCategory!!)
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(list, key = { it.id }) { item ->
                            val target = item.repeatCount.coerceAtLeast(1)
                            val count = adhkarProgress[item.id] ?: 0
                            val completed = count >= target
                            val fraction = (count.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                            val cardShape = RoundedCornerShape((tokens.cornerRadius.value * 0.75f).dp)

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(cardShape)
                                    .background(if (completed) tokens.accentSoft else tokens.surfaceElevated)
                                    .border(
                                        1.dp,
                                        if (completed) tokens.accent else tokens.border,
                                        cardShape
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val next = if (count >= target) 0 else count + 1
                                        adhkarProgress = if (next == 0) {
                                            adhkarProgress - item.id
                                        } else {
                                            adhkarProgress + (item.id to next)
                                        }
                                    }
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = item.arabicText,
                                    fontFamily = if (item.isQuran) AmiriQuranFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                                    fontSize = if (item.isQuran) 20.sp else 16.sp,
                                    lineHeight = if (item.isQuran) 34.sp else 25.sp,
                                    color = tokens.textPrimary
                                )
                                if (count > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(tokens.border)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fraction)
                                                .height(4.dp)
                                                .clip(CircleShape)
                                                .background(tokens.accent)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(item.source, style = MaterialTheme.typography.labelSmall, color = tokens.accent)
                                        Text(
                                            text = if (completed) {
                                                stringResource(R.string.adhkar_done_badge)
                                            } else {
                                                stringResource(R.string.adhkar_tap_count, count, target)
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (completed) tokens.onAccent else tokens.textSecondary,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(if (completed) tokens.accent else tokens.accentSoft)
                                                .padding(horizontal = 9.dp, vertical = 2.dp)
                                        )
                                    }
                                    IconButton(onClick = { onCopyText(item.arabicText) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Rounded.ContentCopy, null, tint = tokens.textSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                SpiritualTab.PRAYERS -> {
                    val nextName = if (arabic) nextPrayer.nameAr else nextPrayer.nameEn
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(tokens.cornerRadius))
                            .background(tokens.accentSoft)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.spiritual_next_prayer,
                                nextName,
                                PrayerTimesCalculator.formatDuration(remaining, arabic)
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.textPrimary
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(schedule.entries, key = { it.id }) { entry ->
                            val isNext = entry.id == nextPrayer.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                                    .background(if (isNext) tokens.accentSoft else tokens.surfaceElevated)
                                    .border(
                                        1.dp,
                                        if (isNext) tokens.accent else tokens.border,
                                        RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (arabic) entry.nameAr else entry.nameEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isNext) tokens.accent else tokens.textPrimary
                                )
                                Text(
                                    text = entry.time.format(timeFmt),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tokens.textPrimary
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.spiritual_city_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.textPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PrayerTimesCalculator.cities.forEach { preset ->
                                    SettingsChip(
                                        label = if (arabic) preset.nameAr else preset.nameEn,
                                        selected = preset.id == spiritual.cityId,
                                        onClick = { onUpdateSpiritual { it.copy(cityId = preset.id) } }
                                    )
                                }
                            }
                        }
                    }
                }

                SpiritualTab.TASBIH -> {
                    val phrases = AdhkarCatalog.quickTasbihPhrases
                    val idx = spiritual.tasbihPhraseIndex.coerceIn(0, phrases.lastIndex)
                    val currentPhrase = phrases[idx]

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        phrases.forEachIndexed { i, phrase ->
                            SettingsChip(phrase, selected = i == idx) {
                                onUpdateSpiritual { it.copy(tasbihPhraseIndex = i) }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = currentPhrase,
                            fontFamily = AmiriQuranFamily,
                            fontSize = 28.sp,
                            color = tokens.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Box(
                            modifier = Modifier
                                .size(164.dp)
                                .clip(CircleShape)
                                .background(tokens.accent)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateSpiritual { it.copy(tasbihCount = it.tasbihCount + 1) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = spiritual.tasbihCount.toString(),
                                    style = MaterialTheme.typography.displayLarge,
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.onAccent
                                )
                                Text(
                                    text = stringResource(R.string.spiritual_tasbih_tap),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.onAccent.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        OutlinedButton(
                            onClick = { onUpdateSpiritual { it.copy(tasbihCount = 0) } },
                            shape = RoundedCornerShape(tokens.cornerRadius)
                        ) {
                            Text(stringResource(R.string.spiritual_tasbih_reset))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Settings section for Adhkar, Quran Verses & Offline Prayer Times.
 */
@Composable
fun SpiritualSettingsPane(
    spiritual: SpiritualConfig,
    onUpdateSpiritual: ((SpiritualConfig) -> SpiritualConfig) -> Unit,
    onOpenSpiritualSheet: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    val arabic = isArabicLocale()

    SettingsSwitchRow(
        label = stringResource(R.string.spiritual_show_banner),
        checked = spiritual.showTopAdhkarBanner,
        onCheckedChange = { onUpdateSpiritual { cur -> cur.copy(showTopAdhkarBanner = it) } }
    )

    SettingsSwitchRow(
        label = stringResource(R.string.spiritual_show_focus),
        checked = spiritual.showInFocusScreen,
        onCheckedChange = { onUpdateSpiritual { cur -> cur.copy(showInFocusScreen = it) } }
    )

    HorizontalDivider(color = tokens.border)

    Text(
        text = stringResource(R.string.spiritual_city_label),
        style = MaterialTheme.typography.titleSmall,
        color = tokens.textPrimary
    )

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PrayerTimesCalculator.cities.forEach { preset ->
            SettingsChip(
                label = if (arabic) preset.nameAr else preset.nameEn,
                selected = preset.id == spiritual.cityId,
                onClick = { onUpdateSpiritual { it.copy(cityId = preset.id) } }
            )
        }
    }

    HorizontalDivider(color = tokens.border)

    Button(
        onClick = onOpenSpiritualSheet,
        shape = RoundedCornerShape(tokens.cornerRadius)
    ) {
        Text(stringResource(R.string.spiritual_open_sheet))
    }
}
