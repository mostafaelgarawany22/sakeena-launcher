package com.sakeena.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

private val Context.sakinaConfigStore: DataStore<Preferences> by preferencesDataStore(name = "sakina_v3_config")

class ConfigStore(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private object Keys {
        val FULL_CONFIG = stringPreferencesKey("launcher_config_v3")
    }

    val configFlow: Flow<LauncherConfig> = context.sakinaConfigStore.data.map { prefs ->
        val raw = prefs[Keys.FULL_CONFIG]
        if (raw.isNullOrBlank()) {
            LauncherConfig()
        } else {
            runCatching { sanitize(json.decodeFromString<LauncherConfig>(raw)) }
                .getOrDefault(LauncherConfig())
        }
    }

    suspend fun update(transform: (LauncherConfig) -> LauncherConfig) {
        context.sakinaConfigStore.edit { prefs ->
            val current = prefs[Keys.FULL_CONFIG]?.let {
                runCatching { json.decodeFromString<LauncherConfig>(it) }.getOrNull()
            } ?: LauncherConfig()
            val updated = sanitize(transform(current))
            prefs[Keys.FULL_CONFIG] = json.encodeToString(updated)
        }
    }

    suspend fun replaceAll(config: LauncherConfig) {
        context.sakinaConfigStore.edit { prefs ->
            prefs[Keys.FULL_CONFIG] = json.encodeToString(sanitize(config))
        }
    }

    suspend fun exportJson(): String = json.encodeToString(configFlow.first())

    suspend fun importJson(raw: String): Result<LauncherConfig> = runCatching {
        val parsed = sanitize(json.decodeFromString<LauncherConfig>(raw))
        replaceAll(parsed)
        parsed
    }

    suspend fun saveLocalBackup(): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val content = exportJson()
            val dir = File(context.filesDir, "backups").apply { mkdirs() }
            val latest = File(dir, "sakina_backup_latest.json")
            latest.writeText(content)
            latest
        }
    }

    suspend fun restoreLocalBackup(): Result<LauncherConfig> = withContext(Dispatchers.IO) {
        runCatching {
            val latest = File(File(context.filesDir, "backups"), "sakina_backup_latest.json")
            if (!latest.exists()) error("No local backup found")
            importJson(latest.readText()).getOrThrow()
        }
    }

    private fun sanitize(cfg: LauncherConfig): LauncherConfig {
        val g = cfg.grid
        return cfg.copy(
            grid = g.copy(
                desktopCols = g.desktopCols.coerceIn(4, 8),
                desktopRows = g.desktopRows.coerceIn(4, 8),
                drawerCols = g.drawerCols.coerceIn(4, 8),
                drawerRows = g.drawerRows.coerceIn(4, 8),
                iconSizeDp = g.iconSizeDp.coerceIn(36, 76),
                labelSizeSp = g.labelSizeSp.coerceIn(9, 18),
                dockMaxIcons = g.dockMaxIcons.coerceIn(4, 10),
                sideBoardHandleAlpha = g.sideBoardHandleAlpha.coerceIn(0.25f, 1.0f)
            ),
            wallpaper = cfg.wallpaper.copy(
                blurDp = cfg.wallpaper.blurDp.coerceIn(0f, 25f),
                dimAlpha = cfg.wallpaper.dimAlpha.coerceIn(0f, 0.75f)
            ),
            desktopPages = cfg.desktopPages.coerceIn(1, 7)
        )
    }
}
