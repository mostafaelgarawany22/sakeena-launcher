package com.sakeena.launcher.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.sakeena.launcher.islamic.DhikrItem
import com.sakeena.launcher.islamic.PrayerTimesCalculator
import com.sakeena.launcher.notifications.ActiveNotificationItem
import com.sakeena.launcher.system.LiveWeatherState
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.util.Locale

/**
 * In-launcher calm Focus Screen (never a system lock screen).
 * Shows large clock, Gregorian + Hijri date, live weather, next prayer, calm Quran verse / dhikr,
 * and live tablet + mirrored phone notifications.
 */
@Composable
fun FocusScreenOverlay(
    nowTime: LocalTime,
    spiritual: SpiritualConfig,
    weather: LiveWeatherState,
    currentDhikr: DhikrItem,
    notifications: List<ActiveNotificationItem>,
    notificationAccessGranted: Boolean,
    onRefreshWeather: () -> Unit,
    onCycleDhikr: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onReturnToDesktop: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.US) }
    val dateFmt = remember {
        DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())
            .withDecimalStyle(DecimalStyle.STANDARD)
    }
    val arabic = Locale.getDefault().language.startsWith("ar", ignoreCase = true)
    val today = LocalDate.now()
    val hijri = remember(today, arabic) { PrayerTimesCalculator.formatHijriDate(today, arabic) }
    val city = remember(spiritual.cityId) { PrayerTimesCalculator.cityById(spiritual.cityId) }
    val schedule = remember(city.id, today) { PrayerTimesCalculator.calculate(city, today) }
    val (nextPrayer, remaining) = remember(schedule, nowTime.minute, nowTime.hour) { schedule.nextPrayer(nowTime) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (tokens.isDark) 0.72f else 0.45f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(tokens.cornerRadius))
                .background(tokens.surface)
                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.focus_screen_title),
                style = MaterialTheme.typography.labelMedium,
                color = tokens.accent
            )

            Text(
                text = nowTime.format(timeFmt),
                style = MaterialTheme.typography.displayLarge,
                fontSize = 68.sp,
                color = tokens.textPrimary
            )

            Text(
                text = if (hijri.isNotBlank()) "${today.format(dateFmt)} • $hijri" else today.format(dateFmt),
                style = MaterialTheme.typography.titleMedium,
                color = tokens.textSecondary,
                textAlign = TextAlign.Center
            )

            // Live Weather + Next Prayer Pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(tokens.accentSoft)
                        .clickable { onRefreshWeather() }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(weather.icon(), null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (weather.tempC != null) {
                            "${if (arabic) city.nameAr else city.nameEn} • ${weather.tempLabel()} • ${weather.conditionLabel(arabic)}"
                        } else {
                            stringResource(R.string.widget_weather_sample)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textPrimary
                    )
                }

                if (spiritual.showInFocusScreen) {
                    val nextName = if (arabic) nextPrayer.nameAr else nextPrayer.nameEn
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(tokens.surfaceElevated)
                            .border(1.dp, tokens.border, RoundedCornerShape(999.dp))
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Schedule, null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                        Text(
                            text = stringResource(
                                R.string.spiritual_next_prayer,
                                nextName,
                                PrayerTimesCalculator.formatDuration(remaining, arabic)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textPrimary
                        )
                    }
                }
            }

            // Rotating Quran Verse / Dhikr Card (tap to cycle)
            if (spiritual.showInFocusScreen) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(tokens.cornerRadius))
                        .background(tokens.accentSoft.copy(alpha = 0.6f))
                        .border(1.dp, tokens.accent.copy(alpha = 0.35f), RoundedCornerShape(tokens.cornerRadius))
                        .clickable { onCycleDhikr() }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = tokens.accent, modifier = Modifier.size(15.dp))
                        Text(currentDhikr.source, style = MaterialTheme.typography.labelSmall, color = tokens.accent)
                    }
                    Text(
                        text = currentDhikr.arabicText,
                        fontFamily = if (currentDhikr.isQuran) AmiriQuranFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                        fontSize = if (currentDhikr.isQuran) 20.sp else 16.sp,
                        lineHeight = if (currentDhikr.isQuran) 34.sp else 24.sp,
                        color = tokens.textPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Notifications Feed
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(tokens.cornerRadius))
                    .background(tokens.surfaceElevated)
                    .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(R.string.focus_notifications_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = tokens.textPrimary
                    )
                }

                if (!notificationAccessGranted && notifications.isEmpty()) {
                    Text(
                        text = stringResource(R.string.focus_enable_notifs),
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary
                    )
                    OutlinedButton(onClick = onOpenNotificationSettings) {
                        Text(stringResource(R.string.badges_open_settings))
                    }
                } else if (notifications.isEmpty()) {
                    Text(
                        text = stringResource(R.string.focus_no_notifications),
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textMuted
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(210.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(notifications, key = { it.key }) { item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.65f).dp))
                                    .background(tokens.surface)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = if (item.fromPhone) "📱 ${item.appName} • ${item.title}" else "${item.appName} • ${item.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tokens.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.text.isNotBlank()) {
                                    Text(
                                        text = item.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.focus_screen_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textMuted
                )
                Button(
                    onClick = onReturnToDesktop,
                    shape = RoundedCornerShape(tokens.cornerRadius)
                ) {
                    Text(stringResource(R.string.focus_return_desktop))
                }
            }
        }
    }
}
