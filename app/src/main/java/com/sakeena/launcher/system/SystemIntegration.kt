package com.sakeena.launcher.system

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.CalendarContract
import android.provider.Settings
import android.view.KeyEvent
import android.webkit.MimeTypeMap
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.sakeena.launcher.bridge.RemoteFileItem
import com.sakeena.launcher.data.ScheduleBlock
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class InstalledApp(
    val label: String,
    val packageName: String,
    val categoryHint: String
)

object SystemIntegration {

    fun queryInstalledApps(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .mapNotNull { ri ->
                val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = ri.loadLabel(pm).toString()
                val category = classifyApp(pkg, label)
                InstalledApp(label = label, packageName = pkg, categoryHint = category)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    private fun classifyApp(pkg: String, label: String): String {
        val s = "$pkg $label".lowercase()
        return when {
            s.contains("note") || s.contains("doc") || s.contains("office") || s.contains("pdf") ||
                s.contains("notion") || s.contains("calendar") || s.contains("mail") || s.contains("drive") ||
                s.contains("keep") || s.contains("wps") || s.contains("obsidian") -> "productivity"
            s.contains("file") || s.contains("calc") || s.contains("clock") || s.contains("settings") ||
                s.contains("browser") || s.contains("chrome") || s.contains("edge") -> "tools"
            else -> "other"
        }
    }

    fun launchApp(context: Context, packageName: String): Boolean {
        return runCatching {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(context: Context, packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openDefaultLauncherSettings(context: Context) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    /**
     * Enables the HOME launcher alias on Honor Pad X9 and disables it on Honor 60
     * so the phone never prompts to replace its native phone launcher.
     */
    fun setTabletHomeAliasEnabled(context: Context, enabled: Boolean) {
        runCatching {
            val cn = ComponentName(context, "com.sakeena.launcher.TabletHomeActivity")
            val state = if (enabled) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            context.packageManager.setComponentEnabledSetting(cn, state, PackageManager.DONT_KILL_APP)
        }
    }

    /**
     * Tries launching Honor's native Multi-Screen Collaboration / MagicRing / Cast settings.
     */
    fun openHonorConnectShortcut(context: Context): Boolean {
        val candidates = listOf(
            "com.hihonor.magiclink",
            "com.hihonor.nearby",
            "com.hihonor.synergy",
            "com.huawei.nearby"
        )
        for (pkg in candidates) {
            if (launchApp(context, pkg)) return true
        }
        return runCatching {
            context.startActivity(
                Intent(Settings.ACTION_CAST_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            true
        }.getOrDefault(false)
    }

    fun dispatchTabletMedia(context: Context, cmd: String) {
        val code = when (cmd) {
            "play_pause" -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
            "next" -> KeyEvent.KEYCODE_MEDIA_NEXT
            "prev" -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            else -> return
        }
        runCatching {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
            audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
        }
    }

    fun hasAllFilesAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            true
        }
    }

    fun openAllFilesAccessSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }.onFailure {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        }
    }

    fun listLocalFiles(shortcutOrPath: String): Pair<String, List<RemoteFileItem>> {
        val root = Environment.getExternalStorageDirectory()
        val dir = when (shortcutOrPath) {
            "", "@root" -> root
            "@downloads" -> Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            "@documents" -> Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            "@pictures" -> Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            else -> File(shortcutOrPath)
        }
        if (!dir.exists() || !dir.isDirectory) return dir.absolutePath to emptyList()
        val items = (dir.listFiles() ?: emptyArray())
            .filter { !it.name.startsWith(".") }
            .sortedWith(compareByDescending<File> { it.isDirectory }.thenByDescending { it.lastModified() })
            .take(150)
            .map { f ->
                val ext = f.extension.lowercase()
                val mime = if (f.isDirectory) "inode/directory"
                else MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
                RemoteFileItem(
                    name = f.name,
                    path = f.absolutePath,
                    isDirectory = f.isDirectory,
                    sizeBytes = if (f.isDirectory) 0L else f.length(),
                    lastModified = f.lastModified(),
                    mimeType = mime
                )
            }
        return dir.absolutePath to items
    }

    fun openLocalFile(context: Context, file: File): Boolean {
        return runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val ext = file.extension.lowercase()
            val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, file.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }

    fun readTodayCalendarEvents(context: Context): List<ScheduleBlock> {
        val granted = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return emptyList()

        val zone = ZoneId.systemDefault()
        val startMillis = LocalDate.now().atStartOfDay(zone).toInstant().toEpochMilli()
        val endMillis = LocalDate.now().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val fmt = DateTimeFormatter.ofPattern("HH:mm")

        val list = mutableListOf<ScheduleBlock>()
        runCatching {
            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            android.content.ContentUris.appendId(builder, startMillis)
            android.content.ContentUris.appendId(builder, endMillis)
            val projection = arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END
            )
            context.contentResolver.query(
                builder.build(),
                projection,
                null,
                null,
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(0)
                    val title = cursor.getString(1)?.takeIf { it.isNotBlank() } ?: continue
                    val begin = Instant.ofEpochMilli(cursor.getLong(2)).atZone(zone).toLocalTime()
                    val end = Instant.ofEpochMilli(cursor.getLong(3)).atZone(zone).toLocalTime()
                    list.add(
                        ScheduleBlock(
                            id = "cal_$id",
                            title = title,
                            startTime = begin.format(fmt),
                            endTime = end.format(fmt),
                            tag = "Calendar",
                            isFromCalendar = true
                        )
                    )
                }
            }
        }
        return list
    }

    fun generateQrBitmap(content: String, sizePx: Int = 420): Bitmap? {
        return runCatching {
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            bmp
        }.getOrNull()
    }

    fun formatFileSize(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        bytes < 1024L * 1024 * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
        else -> String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    }
}
