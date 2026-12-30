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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.system.ContactSearchResult
import com.sakeena.launcher.system.ContactsSearchHelper
import com.sakeena.launcher.system.InstalledAppInfo
import com.sakeena.launcher.ui.components.LauncherAppTile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun GlobalSearchOverlay(
    installedApps: List<InstalledAppInfo>,
    contactsPermissionGranted: Boolean,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap?,
    onRequestContactsPermission: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalSakinaTokens.current
    var query by remember { mutableStateOf("") }
    var contacts by remember { mutableStateOf<List<ContactSearchResult>>(emptyList()) }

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
                placeholder = { Text(stringResource(R.string.search_empty)) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = tokens.accent) },
                singleLine = true,
                shape = RoundedCornerShape(tokens.cornerRadius),
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
