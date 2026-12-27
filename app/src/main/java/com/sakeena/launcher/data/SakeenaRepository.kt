package com.sakeena.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

private val Context.sakeenaDataStore: DataStore<Preferences> by preferencesDataStore(name = "sakeena_prefs")

class SakeenaRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val PREFS = stringPreferencesKey("launcher_prefs_v2")
        val TASKS = stringPreferencesKey("tasks_v1")
        val NOTES = stringPreferencesKey("notes_v1")
        val SCHEDULE = stringPreferencesKey("schedule_v1")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.sakeenaDataStore.data.map { prefs ->
        val raw = prefs[Keys.PREFS]
        val parsed = if (raw != null) {
            runCatching { json.decodeFromString<LauncherPreferences>(raw) }.getOrDefault(LauncherPreferences())
        } else {
            LauncherPreferences()
        }
        val today = LocalDate.now().toString()
        val normalizedWellness = if (parsed.wellness.dateKey != today) {
            parsed.wellness.copy(dateKey = today, waterCups = 0, focusSessionsToday = 0)
        } else {
            parsed.wellness
        }
        parsed.copy(wellness = normalizedWellness)
    }

    val tasksFlow: Flow<List<TaskItem>> = context.sakeenaDataStore.data.map { prefs ->
        val raw = prefs[Keys.TASKS] ?: return@map defaultTasks()
        runCatching { json.decodeFromString<List<TaskItem>>(raw) }.getOrDefault(defaultTasks())
    }

    val notesFlow: Flow<List<QuickNote>> = context.sakeenaDataStore.data.map { prefs ->
        val raw = prefs[Keys.NOTES] ?: return@map defaultNotes()
        runCatching { json.decodeFromString<List<QuickNote>>(raw) }.getOrDefault(defaultNotes())
    }

    val scheduleFlow: Flow<List<ScheduleBlock>> = context.sakeenaDataStore.data.map { prefs ->
        val raw = prefs[Keys.SCHEDULE] ?: return@map defaultSchedule()
        runCatching { json.decodeFromString<List<ScheduleBlock>>(raw) }.getOrDefault(defaultSchedule())
    }

    suspend fun updatePreferences(transform: (LauncherPreferences) -> LauncherPreferences) {
        context.sakeenaDataStore.edit { prefs ->
            val current = prefs[Keys.PREFS]?.let {
                runCatching { json.decodeFromString<LauncherPreferences>(it) }.getOrNull()
            } ?: LauncherPreferences()
            val updated = transform(current)
            prefs[Keys.PREFS] = json.encodeToString(updated)
        }
    }

    suspend fun saveTasks(tasks: List<TaskItem>) {
        context.sakeenaDataStore.edit { prefs ->
            prefs[Keys.TASKS] = json.encodeToString(tasks)
        }
    }

    suspend fun saveNotes(notes: List<QuickNote>) {
        context.sakeenaDataStore.edit { prefs ->
            prefs[Keys.NOTES] = json.encodeToString(notes)
        }
    }

    suspend fun saveSchedule(blocks: List<ScheduleBlock>) {
        context.sakeenaDataStore.edit { prefs ->
            prefs[Keys.SCHEDULE] = json.encodeToString(blocks)
        }
    }

    companion object {
        private fun defaultTasks(): List<TaskItem> = listOf(
            TaskItem(
                id = "t1",
                title = "جلسة تركيز ٢٥ دقيقة بدون تشتيت",
                priority = TaskPriority.FOCUS
            ),
            TaskItem(
                id = "t2",
                title = "اختيار الثيم والخلفية المفضلة من الإعدادات",
                priority = TaskPriority.HIGH
            ),
            TaskItem(
                id = "t3",
                title = "مراجعة وتنظيم ملفات الدراسة والعمل",
                priority = TaskPriority.NORMAL
            )
        )

        private fun defaultNotes(): List<QuickNote> = listOf(
            QuickNote(
                id = "n1",
                title = "مرحباً في سَكينة 2.0",
                body = "مساحة هادئة لتابلت Honor Pad X9 — جرّب الـ 10 ثيمات والخلفيات الفنية أو اختر صورتك الخاصة من المعرض!",
                pinned = true
            )
        )

        private fun defaultSchedule(): List<ScheduleBlock> = listOf(
            ScheduleBlock(
                id = "s1",
                title = "جلسة تركيز صباحية",
                startTime = "09:00",
                endTime = "10:30",
                tag = "إنتاجية"
            ),
            ScheduleBlock(
                id = "s2",
                title = "قراءة ومراجعة الملاحظات",
                startTime = "14:00",
                endTime = "15:00",
                tag = "تنظيم"
            )
        )
    }
}
