package com.sakeena.launcher.system

import android.Manifest
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.ContactsContract
import androidx.core.content.ContextCompat

data class RecentTaskEntry(
    val packageName: String,
    val label: String,
    val lastTimeUsed: Long
)

data class RecentsSnapshot(
    val hasUsagePermission: Boolean,
    val recentTasks: List<RecentTaskEntry>
)

data class ContactSearchResult(
    val id: String,
    val displayName: String,
    val phoneNumber: String,
    val lookupUri: Uri?
)

object UsageRecentsProvider {

    fun hasUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /**
     * ActivityManager.getRunningTasks() is restricted on modern Android.
     * Uses UsageStatsManager when permitted, and cleanly signals unavailability otherwise.
     */
    fun queryRecents(context: Context, installedApps: List<InstalledAppInfo>): RecentsSnapshot {
        val granted = hasUsageAccess(context)
        if (!granted) return RecentsSnapshot(hasUsagePermission = false, recentTasks = emptyList())

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return RecentsSnapshot(hasUsagePermission = true, recentTasks = emptyList())

        val now = System.currentTimeMillis()
        val stats = runCatching {
            usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, now - 24L * 60 * 60 * 1000, now)
        }.getOrDefault(emptyList())

        val appMap = installedApps.associateBy { it.packageName }
        val recents = stats
            .filter { it.lastTimeUsed > 0L && it.packageName != context.packageName && appMap.containsKey(it.packageName) }
            .groupBy { it.packageName }
            .mapValues { (_, list) -> list.maxOf { it.lastTimeUsed } }
            .entries
            .sortedByDescending { it.value }
            .take(16)
            .map { (pkg, lastUsed) ->
                RecentTaskEntry(
                    packageName = pkg,
                    label = appMap[pkg]?.label ?: pkg,
                    lastTimeUsed = lastUsed
                )
            }
        return RecentsSnapshot(hasUsagePermission = true, recentTasks = recents)
    }

    fun formatRelativeTime(lastUsedMs: Long): String {
        val diffMin = ((System.currentTimeMillis() - lastUsedMs) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 1 -> "<1m"
            diffMin < 60 -> "${diffMin}m"
            diffMin < 24 * 60 -> "${diffMin / 60}h"
            else -> "${diffMin / (24 * 60)}d"
        }
    }
}

object ContactsSearchHelper {

    fun hasContactsPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

    fun searchContacts(context: Context, query: String): List<ContactSearchResult> {
        if (!hasContactsPermission(context) || query.trim().length < 2) return emptyList()
        val results = mutableListOf<ContactSearchResult>()
        val like = "%${query.trim()}%"
        runCatching {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ? OR ${ContactsContract.CommonDataKinds.Phone.NUMBER} LIKE ?",
                arrayOf(like, like),
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )?.use { cursor ->
                while (cursor.moveToNext() && results.size < 20) {
                    val id = cursor.getLong(0)
                    val lookupKey = cursor.getString(1).orEmpty()
                    val name = cursor.getString(2).orEmpty()
                    val number = cursor.getString(3).orEmpty()
                    val uri = ContactsContract.Contacts.getLookupUri(id, lookupKey)
                    results.add(ContactSearchResult("$id-$number", name, number, uri))
                }
            }
        }
        return results.distinctBy { it.displayName + it.phoneNumber }
    }

    fun openContact(context: Context, contact: ContactSearchResult) {
        runCatching {
            val intent = if (contact.lookupUri != null) {
                Intent(Intent.ACTION_VIEW, contact.lookupUri)
            } else {
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phoneNumber}"))
            }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
}
