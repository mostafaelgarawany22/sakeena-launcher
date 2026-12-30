package com.sakeena.launcher.ui.recents

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.system.InstalledAppInfo
import com.sakeena.launcher.system.RecentsSnapshot
import com.sakeena.launcher.system.UsageRecentsProvider
import com.sakeena.launcher.ui.components.LauncherAppTile

@Composable
fun RecentsCarouselOverlay(
    snapshot: RecentsSnapshot,
    fallbackApps: List<InstalledAppInfo>,
    badgeCounts: Map<String, Int>,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap?,
    onLaunchApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onGrantUsageAccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalSakinaTokens.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable { onDismiss() }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.recents_title), style = MaterialTheme.typography.headlineMedium, color = tokens.textPrimary)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.clip(CircleShape).background(tokens.surfaceElevated)
                ) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.action_close), tint = tokens.textPrimary)
                }
            }

            if (!snapshot.hasUsagePermission) {
                // Explicit, honest degradation card when PACKAGE_USAGE_STATS is not granted
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(tokens.cornerRadius))
                        .background(tokens.surface)
                        .border(1.dp, tokens.warning.copy(alpha = 0.55f), RoundedCornerShape(tokens.cornerRadius))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WarningAmber, null, tint = tokens.warning)
                        Text(
                            text = stringResource(R.string.recents_usage_required_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary
                        )
                    }
                    Text(
                        text = stringResource(R.string.recents_usage_required_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary
                    )
                    Button(onClick = onGrantUsageAccess) {
                        Text(stringResource(R.string.recents_grant_usage))
                    }
                }

                Text(
                    text = stringResource(R.string.recents_fallback_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textSecondary
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(fallbackApps.take(10), key = { it.packageName }) { app ->
                        RecentWindowCard(
                            packageName = app.packageName,
                            label = app.label,
                            subtitle = app.packageName.substringAfterLast('.'),
                            badgeCount = badgeCounts[app.packageName] ?: 0,
                            iconCacheVersion = iconCacheVersion,
                            iconLoader = iconLoader,
                            onOpen = {
                                onLaunchApp(app.packageName)
                                onDismiss()
                            },
                            onInfo = { onOpenAppInfo(app.packageName) }
                        )
                    }
                }
            } else if (snapshot.recentTasks.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.recents_empty), color = tokens.textSecondary)
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(snapshot.recentTasks, key = { it.packageName }) { entry ->
                        RecentWindowCard(
                            packageName = entry.packageName,
                            label = entry.label,
                            subtitle = stringResource(
                                R.string.recents_last_used,
                                UsageRecentsProvider.formatRelativeTime(entry.lastTimeUsed)
                            ),
                            badgeCount = badgeCounts[entry.packageName] ?: 0,
                            iconCacheVersion = iconCacheVersion,
                            iconLoader = iconLoader,
                            onOpen = {
                                onLaunchApp(entry.packageName)
                                onDismiss()
                            },
                            onInfo = { onOpenAppInfo(entry.packageName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentWindowCard(
    packageName: String,
    label: String,
    subtitle: String,
    badgeCount: Int,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap?,
    onOpen: () -> Unit,
    onInfo: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    Column(
        modifier = Modifier
            .width(260.dp)
            .height(310.dp)
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .clickable { onOpen() }
    ) {
        // Desktop-style window title bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(tokens.surfaceElevated)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = tokens.textMuted, maxLines = 1)
            }
            Row {
                IconButton(onClick = onInfo, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.Info, stringResource(R.string.home_menu_app_info), tint = tokens.textSecondary, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onOpen, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, stringResource(R.string.action_open), tint = tokens.accent, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Window body preview
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LauncherAppTile(
                    packageName = packageName,
                    label = label,
                    iconSize = 72.dp,
                    labelSizeSp = 13,
                    showLabel = false,
                    badgeCount = badgeCount,
                    iconCacheVersion = iconCacheVersion,
                    iconLoader = iconLoader,
                    onClick = onOpen
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(tokens.accentSoft)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(stringResource(R.string.action_open), style = MaterialTheme.typography.labelMedium, color = tokens.accent, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
