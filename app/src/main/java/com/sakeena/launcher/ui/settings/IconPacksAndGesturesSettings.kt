package com.sakeena.launcher.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.GestureActionType
import com.sakeena.launcher.data.GestureBinding
import com.sakeena.launcher.data.GestureConfig
import com.sakeena.launcher.data.IconOverrideEntry
import com.sakeena.launcher.data.LauncherConfig
import com.sakeena.launcher.iconpacks.IconPackManager
import com.sakeena.launcher.system.InstalledAppInfo

@Composable
fun IconPacksSettingsPane(
    config: LauncherConfig,
    installedApps: List<InstalledAppInfo>,
    onSelectIconPack: (String) -> Unit,
    onSetPerAppOverride: (appPackage: String, entry: IconOverrideEntry?) -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalSakinaTokens.current
    var packs by remember { mutableStateOf(IconPackManager.discoverIconPacks(context)) }
    val missingSelected = remember(config.iconPackPackage, packs) {
        IconPackManager.isPackMissing(context, config.iconPackPackage)
    }

    var pickingAppForOverride by remember { mutableStateOf(false) }
    var editingAppPkg by remember { mutableStateOf<String?>(null) }

    if (missingSelected) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(tokens.cornerRadius))
                .background(tokens.surfaceElevated)
                .border(1.dp, tokens.warning.copy(alpha = 0.6f), RoundedCornerShape(tokens.cornerRadius))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.WarningAmber, null, tint = tokens.warning)
            Text(stringResource(R.string.iconpack_missing_fallback), style = MaterialTheme.typography.bodySmall, color = tokens.textPrimary)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(R.string.iconpack_installed_title), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
        OutlinedButton(onClick = { packs = IconPackManager.discoverIconPacks(context) }) {
            Text(stringResource(R.string.action_refresh))
        }
    }

    // System Default choice
    IconPackRow(
        title = stringResource(R.string.iconpack_default),
        subtitle = "Android",
        selected = config.iconPackPackage.isBlank(),
        onClick = { onSelectIconPack("") }
    )

    if (packs.isEmpty()) {
        Text(stringResource(R.string.iconpack_none_found), style = MaterialTheme.typography.bodySmall, color = tokens.textMuted)
    } else {
        packs.forEach { pack ->
            IconPackRow(
                title = pack.label,
                subtitle = pack.packageName,
                selected = config.iconPackPackage == pack.packageName,
                onClick = { onSelectIconPack(pack.packageName) }
            )
        }
    }

    HorizontalDivider(color = tokens.border)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            stringResource(R.string.iconpack_per_app_title, config.perAppIconOverrides.size),
            style = MaterialTheme.typography.titleSmall,
            color = tokens.textPrimary
        )
        if (packs.isNotEmpty()) {
            OutlinedButton(onClick = { pickingAppForOverride = true }) {
                Text(stringResource(R.string.action_add))
            }
        }
    }

    config.perAppIconOverrides.forEach { (appPkg, entry) ->
        val label = installedApps.firstOrNull { it.packageName == appPkg }?.label ?: appPkg
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                .background(tokens.surfaceElevated)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary)
                Text("${entry.iconPackPackage} • ${entry.drawableName}", style = MaterialTheme.typography.labelSmall, color = tokens.textMuted)
            }
            OutlinedButton(onClick = { onSetPerAppOverride(appPkg, null) }) {
                Text(stringResource(R.string.iconpack_override_clear))
            }
        }
    }

    if (pickingAppForOverride) {
        AlertDialog(
            onDismissRequest = { pickingAppForOverride = false },
            title = { Text(stringResource(R.string.home_menu_icon_override)) },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(installedApps, key = { it.packageName }) { app ->
                        Text(
                            text = app.label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    editingAppPkg = app.packageName
                                    pickingAppForOverride = false
                                }
                                .padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingAppForOverride = false }) { Text(stringResource(R.string.action_close)) }
            }
        )
    }

    editingAppPkg?.let { appPkg ->
        val targetPack = config.iconPackPackage.ifBlank { packs.firstOrNull()?.packageName.orEmpty() }
        val drawables = remember(targetPack) { IconPackManager.listSampleDrawables(context, targetPack) }
        AlertDialog(
            onDismissRequest = { editingAppPkg = null },
            title = { Text(stringResource(R.string.home_menu_icon_override)) },
            text = {
                if (drawables.isEmpty()) {
                    Text(stringResource(R.string.iconpack_none_found))
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(drawables) { name ->
                            val bmp = remember(targetPack, name) {
                                IconPackManager.loadDrawableFromPack(context, targetPack, name)
                            }
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tokens.surfaceElevated)
                                    .clickable {
                                        onSetPerAppOverride(appPkg, IconOverrideEntry(targetPack, name))
                                        editingAppPkg = null
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (bmp != null) {
                                    Image(bitmap = bmp.asImageBitmap(), contentDescription = name, modifier = Modifier.size(44.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { editingAppPkg = null }) { Text(stringResource(R.string.action_close)) }
            }
        )
    }
}

@Composable
private fun IconPackRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
            .background(if (selected) tokens.accentSoft else tokens.surfaceElevated)
            .border(1.dp, if (selected) tokens.accent else tokens.border, RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = tokens.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = tokens.textMuted)
        }
        if (selected) Icon(Icons.Rounded.Check, null, tint = tokens.accent)
    }
}

@Composable
fun GesturesSettingsPane(
    gestures: GestureConfig,
    installedApps: List<InstalledAppInfo>,
    onUpdateGestures: ((GestureConfig) -> GestureConfig) -> Unit
) {
    val slots = listOf(
        Triple("swipeUp", R.string.gesture_swipe_up, gestures.swipeUp),
        Triple("swipeDown", R.string.gesture_swipe_down, gestures.swipeDown),
        Triple("twoFinger", R.string.gesture_two_finger, gestures.twoFingerSwipe),
        Triple("doubleTap", R.string.gesture_double_tap, gestures.doubleTap),
        Triple("longPress", R.string.gesture_long_press, gestures.longPress)
    )

    var pickingAppForSlot by remember { mutableStateOf<String?>(null) }

    fun assign(slotKey: String, binding: GestureBinding) {
        onUpdateGestures { g ->
            when (slotKey) {
                "swipeUp" -> g.copy(swipeUp = binding)
                "swipeDown" -> g.copy(swipeDown = binding)
                "twoFinger" -> g.copy(twoFingerSwipe = binding)
                "doubleTap" -> g.copy(doubleTap = binding)
                "longPress" -> g.copy(longPress = binding)
                else -> g
            }
        }
    }

    slots.forEach { (key, titleRes, current) ->
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val currentDesc = if (current.action == GestureActionType.LAUNCH_APP) {
                val appLabel = installedApps.firstOrNull { it.packageName == current.targetPackage }?.label ?: current.targetPackage
                stringResource(R.string.gesture_action_launch_app, appLabel)
            } else {
                stringResource(actionTitleRes(current.action))
            }
            Text(
                text = "${stringResource(titleRes)} — $currentDesc",
                style = MaterialTheme.typography.titleSmall,
                color = LocalSakinaTokens.current.textPrimary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    GestureActionType.NONE,
                    GestureActionType.OPEN_DRAWER,
                    GestureActionType.OPEN_RECENTS,
                    GestureActionType.OPEN_FOCUS_SCREEN,
                    GestureActionType.OPEN_SEARCH,
                    GestureActionType.OPEN_VOICE_ASSISTANT,
                    GestureActionType.EXPAND_NOTIFICATIONS,
                    GestureActionType.OPEN_SETTINGS
                ).forEach { act ->
                    SettingsChip(
                        label = stringResource(actionTitleRes(act)),
                        selected = current.action == act,
                        onClick = { assign(key, GestureBinding(act)) }
                    )
                }
                SettingsChip(
                    label = stringResource(R.string.gesture_pick_app),
                    selected = current.action == GestureActionType.LAUNCH_APP,
                    onClick = { pickingAppForSlot = key }
                )
            }
            HorizontalDivider(color = LocalSakinaTokens.current.border)
        }
    }

    pickingAppForSlot?.let { slotKey ->
        AlertDialog(
            onDismissRequest = { pickingAppForSlot = null },
            title = { Text(stringResource(R.string.gesture_pick_app)) },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(installedApps, key = { it.packageName }) { app ->
                        Text(
                            text = app.label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    assign(slotKey, GestureBinding(GestureActionType.LAUNCH_APP, app.packageName))
                                    pickingAppForSlot = null
                                }
                                .padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingAppForSlot = null }) { Text(stringResource(R.string.action_close)) }
            }
        )
    }
}

private fun actionTitleRes(action: GestureActionType): Int = when (action) {
    GestureActionType.NONE -> R.string.gesture_action_none
    GestureActionType.OPEN_DRAWER -> R.string.gesture_action_drawer
    GestureActionType.OPEN_RECENTS -> R.string.gesture_action_recents
    GestureActionType.OPEN_FOCUS_SCREEN -> R.string.gesture_action_focus
    GestureActionType.OPEN_SEARCH -> R.string.gesture_action_search
    GestureActionType.OPEN_VOICE_ASSISTANT -> R.string.gesture_action_voice
    GestureActionType.EXPAND_NOTIFICATIONS -> R.string.gesture_action_notifs
    GestureActionType.OPEN_SETTINGS -> R.string.gesture_action_settings
    GestureActionType.LAUNCH_APP -> R.string.gesture_pick_app
}
