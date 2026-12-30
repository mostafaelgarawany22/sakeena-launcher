package com.sakeena.launcher.ui.search

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phonelink
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.core.ui.JetBrainsMonoFamily
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.system.ContactSearchResult
import com.sakeena.launcher.system.ContactsSearchHelper
import com.sakeena.launcher.system.InstalledAppInfo
import com.sakeena.launcher.ui.components.LauncherAppTile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

enum class SpotlightAction {
    OPEN_CLOCK_STUDIO,
    OPEN_WALLPAPER,
    OPEN_THEME,
    OPEN_SPIRITUAL,
    OPEN_SIDE_BOARD,
    OPEN_WIDGETS_BOARD,
    OPEN_HONOR_PHONE,
    OPEN_FOCUS,
    TOGGLE_LOCK_DESKTOP,
    OPEN_SETTINGS
}

private data class SpotlightCommandItem(
    val action: SpotlightAction,
    val titleRes: Int,
    val icon: ImageVector,
    val keywords: List<String>
)

/**
 * Safe recursive-descent arithmetic evaluator for Spotlight instant math (e.g., "25*4+10", "(120-20)/4").
 * Always formats results in Western English digits (Locale.US).
 */
object QuickMathEvaluator {
    fun evaluateOrNull(raw: String): String? {
        val cleaned = raw.trim()
            .replace('×', '*')
            .replace('÷', '/')
            .replace(" ", "")
        if (cleaned.length < 3) return null
        if (!cleaned.any { it.isDigit() }) return null
        if (!cleaned.any { it in "+-*/()" }) return null
        if (cleaned.any { it !in "0123456789.+-*/()" }) return null

        return runCatching {
            val parser = Parser(cleaned)
            val result = parser.parseExpression()
            if (!parser.isAtEnd() || result.isNaN() || result.isInfinite()) return null
            if (result == result.toLong().toDouble()) {
                result.toLong().toString()
            } else {
                String.format(Locale.US, "%.4f", result).trimEnd('0').trimEnd('.')
            }
        }.getOrNull()
    }

    private class Parser(private val s: String) {
        private var pos = 0
        fun isAtEnd(): Boolean = pos >= s.length

        fun parseExpression(): Double {
            var v = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; v += parseTerm() }
                    '-' -> { pos++; v -= parseTerm() }
                    else -> break
                }
            }
            return v
        }

        private fun parseTerm(): Double {
            var v = parseFactor()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; v *= parseFactor() }
                    '/' -> {
                        pos++
                        val d = parseFactor()
                        if (d == 0.0) return Double.NaN
                        v /= d
                    }
                    else -> break
                }
            }
            return v
        }

        private fun parseFactor(): Double {
            if (pos >= s.length) error("EOF")
            return when (s[pos]) {
                '+' -> { pos++; parseFactor() }
                '-' -> { pos++; -parseFactor() }
                '(' -> {
                    pos++
                    val v = parseExpression()
                    if (pos >= s.length || s[pos] != ')') error("Unclosed paren")
                    pos++
                    v
                }
                else -> parseNumber()
            }
        }

        private fun parseNumber(): Double {
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (start == pos) error("Expected number")
            return s.substring(start, pos).toDouble()
        }
    }
}

@Composable
fun GlobalSearchOverlay(
    installedApps: List<InstalledAppInfo>,
    contactsPermissionGranted: Boolean,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap?,
    onRequestContactsPermission: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onExecuteCommand: (SpotlightAction) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalSakinaTokens.current
    var query by remember { mutableStateOf("") }
    var contacts by remember { mutableStateOf<List<ContactSearchResult>>(emptyList()) }

    val mathResult = remember(query) { QuickMathEvaluator.evaluateOrNull(query) }

    val allCommands = remember {
        listOf(
            SpotlightCommandItem(SpotlightAction.OPEN_CLOCK_STUDIO, R.string.settings_cat_clocks, Icons.Rounded.Schedule, listOf("clock", "ساعة", "ساعات", "time", "الوقت")),
            SpotlightCommandItem(SpotlightAction.OPEN_WALLPAPER, R.string.home_change_wallpaper, Icons.Rounded.Image, listOf("wallpaper", "خلفية", "خلفيات", "background")),
            SpotlightCommandItem(SpotlightAction.OPEN_THEME, R.string.home_customize_colors, Icons.Rounded.Palette, listOf("theme", "color", "ثيم", "لون", "ألوان", "الوان")),
            SpotlightCommandItem(SpotlightAction.OPEN_SPIRITUAL, R.string.spiritual_sheet_title, Icons.Rounded.AutoAwesome, listOf("adhkar", "prayer", "quran", "أذكار", "اذكار", "صلاة", "قرآن", "تسبيح")),
            SpotlightCommandItem(SpotlightAction.OPEN_SIDE_BOARD, R.string.side_board_title, Icons.AutoMirrored.Rounded.ViewSidebar, listOf("side", "board", "nova", "جانبي", "لوحة", "نوفا")),
            SpotlightCommandItem(SpotlightAction.OPEN_WIDGETS_BOARD, R.string.widgets_board_title, Icons.Rounded.Widgets, listOf("widget", "mini", "ويدجت", "مصغر")),
            SpotlightCommandItem(SpotlightAction.OPEN_HONOR_PHONE, R.string.honor_hub_title, Icons.Rounded.Phonelink, listOf("honor", "phone", "هونور", "هاتف", "تليفون", "ربط")),
            SpotlightCommandItem(SpotlightAction.OPEN_FOCUS, R.string.focus_screen_title, Icons.Rounded.CenterFocusStrong, listOf("focus", "تركيز")),
            SpotlightCommandItem(SpotlightAction.TOGGLE_LOCK_DESKTOP, R.string.grid_lock_desktop, Icons.Rounded.Lock, listOf("lock", "unlock", "قفل")),
            SpotlightCommandItem(SpotlightAction.OPEN_SETTINGS, R.string.settings_title, Icons.Rounded.Settings, listOf("settings", "إعدادات", "اعدادات"))
        )
    }

    val matchingCommands = remember(query) {
        val q = query.trim().lowercase()
        if (q.length < 2) emptyList()
        else allCommands.filter { cmd -> cmd.keywords.any { it.contains(q) || q.contains(it) } }.take(4)
    }

    val matchingApps = remember(installedApps, query) {
        if (query.isBlank()) installedApps.take(8)
        else installedApps.filter {
            it.label.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true)
        }.take(16)
    }

    LaunchedEffect(query, contactsPermissionGranted) {
        contacts = if (contactsPermissionGranted && query.trim().length >= 2) {
            withContext(Dispatchers.IO) { ContactsSearchHelper.searchContacts(context, query) }
        } else {
            emptyList()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable { onDismiss() }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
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
                Text(stringResource(R.string.search_title), style = MaterialTheme.typography.headlineSmall, color = tokens.textPrimary)
                IconButton(onClick = onDismiss, modifier = Modifier.clip(CircleShape).background(tokens.surfaceElevated)) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.action_close), tint = tokens.textPrimary)
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.search_spotlight_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = tokens.accent) },
                singleLine = true,
                shape = RoundedCornerShape(tokens.cornerRadius),
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Instant Spotlight Math Calculator Card
                if (mathResult != null) {
                    item {
                        Text(stringResource(R.string.search_calc_section), style = MaterialTheme.typography.labelMedium, color = tokens.accent)
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.75f).dp))
                                .background(tokens.accentSoft)
                                .border(1.dp, tokens.accent.copy(alpha = 0.45f), RoundedCornerShape((tokens.cornerRadius.value * 0.75f).dp))
                                .clickable { onCopyText(mathResult) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Calculate, null, tint = tokens.accent, modifier = Modifier.size(24.dp))
                                Column {
                                    Text(
                                        text = "= $mathResult",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.textPrimary
                                    )
                                    Text(
                                        text = stringResource(R.string.search_copy_result),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.textSecondary
                                    )
                                }
                            }
                            Icon(Icons.Rounded.ContentCopy, null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Spotlight Quick Commands
                if (matchingCommands.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.search_commands_section),
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.accent,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(matchingCommands, key = { "cmd_${it.action.name}" }) { cmd ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                                .background(tokens.surfaceElevated)
                                .border(1.dp, tokens.border, RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                                .clickable {
                                    onDismiss()
                                    onExecuteCommand(cmd.action)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(tokens.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(cmd.icon, null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = stringResource(cmd.titleRes),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.textPrimary
                            )
                        }
                    }
                }

                item {
                    Text(stringResource(R.string.search_apps_section), style = MaterialTheme.typography.labelMedium, color = tokens.accent)
                }
                items(matchingApps, key = { "app_${it.packageName}" }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                            .background(tokens.surfaceElevated)
                            .clickable {
                                onLaunchApp(app.packageName)
                                onDismiss()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LauncherAppTile(
                            packageName = app.packageName,
                            label = app.label,
                            iconSize = 36.dp,
                            labelSizeSp = 10,
                            showLabel = false,
                            badgeCount = 0,
                            iconCacheVersion = iconCacheVersion,
                            iconLoader = iconLoader,
                            onClick = {
                                onLaunchApp(app.packageName)
                                onDismiss()
                            }
                        )
                        Column {
                            Text(app.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = tokens.textPrimary)
                            Text(app.packageName, style = MaterialTheme.typography.labelSmall, color = tokens.textMuted)
                        }
                    }
                }

                item {
                    Text(
                        text = stringResource(R.string.search_contacts_section),
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.accent,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                if (!contactsPermissionGranted) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                                .background(tokens.surfaceElevated)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Contacts, null, tint = tokens.accent)
                                Text(stringResource(R.string.search_contacts_prompt), style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                            }
                            Button(onClick = onRequestContactsPermission) {
                                Text(stringResource(R.string.search_contacts_grant))
                            }
                        }
                    }
                } else {
                    items(contacts, key = { "c_${it.id}" }) { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                                .background(tokens.surfaceElevated)
                                .clickable {
                                    ContactsSearchHelper.openContact(context, c)
                                    onDismiss()
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(tokens.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Person, null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text(c.displayName, style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary)
                                Text(c.phoneNumber, style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
