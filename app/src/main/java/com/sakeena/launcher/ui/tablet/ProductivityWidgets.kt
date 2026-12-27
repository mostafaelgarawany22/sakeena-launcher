package com.sakeena.launcher.ui.tablet

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.launcher.data.AppLanguage
import com.sakeena.launcher.data.LocalFileItem
import com.sakeena.launcher.data.QuickNote
import com.sakeena.launcher.data.ScheduleBlock
import com.sakeena.launcher.data.TaskItem
import com.sakeena.launcher.i18n.LocalStrings
import com.sakeena.launcher.islamic.DailyPrayerSchedule
import com.sakeena.launcher.system.InstalledApp
import com.sakeena.launcher.system.SystemIntegration
import com.sakeena.launcher.ui.PomodoroPhase
import com.sakeena.launcher.ui.PomodoroUiState
import com.sakeena.launcher.ui.components.AppIconTile
import com.sakeena.launcher.ui.components.GlassCard
import com.sakeena.launcher.ui.components.PillChip
import com.sakeena.launcher.ui.components.SectionHeader
import com.sakeena.launcher.ui.theme.LocalSakeenaPalette
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun SerenityHubCard(
    prayerSchedule: DailyPrayerSchedule,
    nowTime: LocalTime,
    language: AppLanguage,
    pinnedApps: List<InstalledApp>,
    onLaunchApp: (String) -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenWallpaperSettings: () -> Unit,
    onCycleTheme: () -> Unit,
    onMediaAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    val isArabic = language == AppLanguage.AR
    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }
    val (nextPrayer, _) = remember(prayerSchedule, nowTime) { prayerSchedule.nextPrayer(nowTime) }

    GlassCard(
        modifier = modifier,
        borderColor = palette.accent.copy(alpha = 0.28f)
    ) {
        SectionHeader(
            title = strings.serenityHubTitle,
            icon = Icons.Rounded.AutoAwesome,
            iconTint = palette.gold,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PillChip(label = strings.quickWallpapers, icon = Icons.Rounded.Image, tint = palette.gold, onClick = onOpenWallpaperSettings)
                    PillChip(label = strings.openAllApps, icon = Icons.Rounded.Apps, selected = true, onClick = onOpenAllApps)
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Compact 5-prayer daily strip right on home screen
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            prayerSchedule.entries.filter { it.isMandatoryPrayer }.forEach { entry ->
                val isNext = entry.id == nextPrayer.id
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isNext) palette.goldSoft else palette.cardBgElevated)
                        .border(
                            1.dp,
                            if (isNext) palette.gold.copy(alpha = 0.55f) else palette.cardBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .padding(vertical = 7.dp, horizontal = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isArabic) entry.nameAr else entry.nameEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isNext) palette.gold else palette.textSecondary,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                    )
                    Text(
                        text = entry.time.format(timeFormatter)
                            .replace("AM", if (isArabic) "ص" else "AM")
                            .replace("PM", if (isArabic) "م" else "PM"),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textPrimary,
                        fontSize = 10.5.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Favorite Quick Apps Row
        if (pinnedApps.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                pinnedApps.take(6).forEach { app ->
                    AppIconTile(
                        label = app.label,
                        packageName = app.packageName,
                        iconSize = 46.dp,
                        showLabel = true,
                        onClick = { onLaunchApp(app.packageName) },
                        modifier = Modifier.width(68.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Bottom serene quick bar: Audio Mini-Controls + Quick Theme switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.cardBgElevated)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { onMediaAction("prev") }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = { onMediaAction("play_pause") },
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.accentSoft)
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = palette.accent, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = { onMediaAction("next") }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.SkipNext, null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                }
            }

            PillChip(
                label = strings.quickThemes,
                icon = Icons.Rounded.Palette,
                selected = false,
                onClick = onCycleTheme
            )
        }
    }
}

@Composable
fun FocusAndTasksCard(
    pomodoro: PomodoroUiState,
    tasks: List<TaskItem>,
    onSelectPhase: (PomodoroPhase) -> Unit,
    onTogglePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
    onAddTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onClearCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    var draftTask by remember { mutableStateOf("") }

    val mins = pomodoro.remainingSeconds / 60
    val secs = pomodoro.remainingSeconds % 60
    val timeText = String.format("%02d:%02d", mins, secs)
    val progress = if (pomodoro.totalSeconds > 0) {
        pomodoro.remainingSeconds.toFloat() / pomodoro.totalSeconds.toFloat()
    } else 1f

    GlassCard(modifier = modifier) {
        SectionHeader(
            title = strings.focusAndTasksTitle,
            icon = Icons.Rounded.Timer,
            trailing = {
                if (tasks.any { it.done }) {
                    Text(
                        text = strings.clearDone,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onClearCompleted() }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.cardBgElevated)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(66.dp)) {
                    drawArc(
                        color = palette.cardBorder,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if (pomodoro.isRunning) palette.accent else palette.gold,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(timeText, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, fontWeight = FontWeight.Bold)
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PillChip(label = strings.focusMode, selected = pomodoro.phase == PomodoroPhase.FOCUS, onClick = { onSelectPhase(PomodoroPhase.FOCUS) })
                    PillChip(label = strings.shortBreak, selected = pomodoro.phase == PomodoroPhase.SHORT_BREAK, onClick = { onSelectPhase(PomodoroPhase.SHORT_BREAK) })
                    PillChip(label = strings.longBreak, selected = pomodoro.phase == PomodoroPhase.LONG_BREAK, onClick = { onSelectPhase(PomodoroPhase.LONG_BREAK) })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accent)
                            .clickable { onTogglePomodoro() }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (pomodoro.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = if (palette.isDark) Color(0xFF04201C) else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (pomodoro.isRunning) strings.pauseFocus else strings.startFocus,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (palette.isDark) Color(0xFF04201C) else Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onResetPomodoro, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.Refresh, strings.reset, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draftTask,
                onValueChange = { draftTask = it },
                placeholder = { Text(strings.addTaskHint, style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (draftTask.isNotBlank()) {
                        onAddTask(draftTask)
                        draftTask = ""
                    }
                }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.cardBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            )
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.accentSoft)
                    .clickable {
                        if (draftTask.isNotBlank()) {
                            onAddTask(draftTask)
                            draftTask = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, null, tint = palette.accent)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (tasks.isEmpty()) {
            Text(strings.noTasksYet, style = MaterialTheme.typography.bodySmall, color = palette.textMuted, modifier = Modifier.padding(vertical = 8.dp))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tasks.take(5).forEach { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.cardBgElevated.copy(alpha = if (task.done) 0.55f else 1f))
                            .clickable { onToggleTask(task.id) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (task.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (task.done) palette.success else palette.accent,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (task.done) palette.textMuted else palette.textPrimary,
                            textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onDeleteTask(task.id) }, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, null, tint = palette.textMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TabletFilesCard(
    localFiles: List<LocalFileItem>,
    hasLocalFilesAccess: Boolean,
    onSelectShortcut: (String) -> Unit,
    onOpenItem: (LocalFileItem) -> Unit,
    onGrantFilesAccess: () -> Unit,
    onOpenFullExplorer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    var activeCategory by remember { mutableStateOf("@downloads") }

    GlassCard(modifier = modifier) {
        SectionHeader(
            title = strings.tabletFilesTitle,
            icon = Icons.Rounded.Folder,
            trailing = {
                IconButton(onClick = onOpenFullExplorer, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.OpenInFull, strings.fullExplorer, tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "@downloads" to strings.downloads,
                "@documents" to strings.documents,
                "@pictures" to strings.pictures,
                "@movies" to strings.movies,
                "@root" to strings.allFiles
            ).forEach { (key, label) ->
                PillChip(
                    label = label,
                    selected = activeCategory == key,
                    onClick = {
                        activeCategory = key
                        onSelectShortcut(key)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (!hasLocalFilesAccess) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.cardBgElevated)
                    .clickable { onGrantFilesAccess() }
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(strings.grantFilesAccess, style = MaterialTheme.typography.titleSmall, color = palette.accent)
                Text(strings.grantFilesDesc, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
        } else if (localFiles.isEmpty()) {
            Text(strings.folderEmpty, style = MaterialTheme.typography.bodySmall, color = palette.textMuted, modifier = Modifier.padding(vertical = 10.dp))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                localFiles.take(5).forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.cardBgElevated)
                            .clickable { onOpenItem(item) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = fileIconFor(item),
                            contentDescription = null,
                            tint = if (item.isDirectory) palette.gold else palette.accent,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (!item.isDirectory) {
                                Text(SystemIntegration.formatFileSize(item.sizeBytes), style = MaterialTheme.typography.labelSmall, color = palette.textMuted, fontSize = 10.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotesAndScheduleCard(
    notes: List<QuickNote>,
    schedule: List<ScheduleBlock>,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onTogglePinNote: (String) -> Unit,
    onCopyNote: (String) -> Unit,
    onAddSchedule: (String, String) -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onRequestCalendarPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    var tab by remember { mutableIntStateOf(0) }
    var noteBody by remember { mutableStateOf("") }
    var schedTitle by remember { mutableStateOf("") }
    var schedTime by remember { mutableStateOf("16:30") }

    GlassCard(modifier = modifier) {
        SectionHeader(
            title = strings.notesAndScheduleTitle,
            icon = if (tab == 0) Icons.Rounded.EditNote else Icons.Rounded.CalendarToday,
            iconTint = palette.gold,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PillChip(label = strings.quickNotes, selected = tab == 0, tint = palette.gold, onClick = { tab = 0 })
                    PillChip(label = strings.todaySchedule, selected = tab == 1, tint = palette.gold, onClick = { tab = 1 })
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (tab == 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = noteBody,
                    onValueChange = { noteBody = it },
                    placeholder = { Text(strings.addNoteBody, style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.gold,
                        unfocusedBorderColor = palette.cardBorder,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                )
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.goldSoft)
                        .clickable {
                            if (noteBody.isNotBlank()) {
                                onAddNote("", noteBody)
                                noteBody = ""
                            }
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(strings.saveNote, style = MaterialTheme.typography.labelMedium, color = palette.gold, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                notes.take(3).forEach { note ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardBgElevated)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(note.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Row {
                                IconButton(onClick = { onTogglePinNote(note.id) }, modifier = Modifier.size(26.dp)) {
                                    Icon(Icons.Rounded.PushPin, null, tint = if (note.pinned) palette.gold else palette.textMuted, modifier = Modifier.size(15.dp))
                                }
                                IconButton(onClick = { onCopyNote("${note.title}\n${note.body}") }, modifier = Modifier.size(26.dp)) {
                                    Icon(Icons.Rounded.ContentCopy, strings.copyNote, tint = palette.accent, modifier = Modifier.size(15.dp))
                                }
                                IconButton(onClick = { onDeleteNote(note.id) }, modifier = Modifier.size(26.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, null, tint = palette.textMuted, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                        if (note.body.isNotBlank() && note.body != note.title) {
                            Text(note.body, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = schedTime,
                    onValueChange = { schedTime = it.take(5) },
                    placeholder = { Text(strings.timeHint, style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.gold,
                        unfocusedBorderColor = palette.cardBorder,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    modifier = Modifier
                        .width(84.dp)
                        .height(50.dp)
                )
                OutlinedTextField(
                    value = schedTitle,
                    onValueChange = { schedTitle = it },
                    placeholder = { Text(strings.addScheduleHint, style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.gold,
                        unfocusedBorderColor = palette.cardBorder,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.goldSoft)
                        .clickable {
                            if (schedTitle.isNotBlank()) {
                                onAddSchedule(schedTitle, schedTime)
                                schedTitle = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, null, tint = palette.gold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (schedule.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.noScheduleYet, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                    PillChip(label = strings.grantCalendarAccess, onClick = onRequestCalendarPermission)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    schedule.take(4).forEach { block ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.cardBgElevated)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.goldSoft)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(block.startTime, style = MaterialTheme.typography.labelSmall, color = palette.gold, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(block.title, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            if (!block.isFromCalendar) {
                                IconButton(onClick = { onDeleteSchedule(block.id) }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, null, tint = palette.textMuted, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun fileIconFor(item: LocalFileItem): ImageVector = when {
    item.isDirectory -> Icons.Rounded.Folder
    item.mimeType.startsWith("image/") -> Icons.Rounded.Image
    item.mimeType.startsWith("video/") -> Icons.Rounded.VideoFile
    item.mimeType.startsWith("audio/") -> Icons.Rounded.AudioFile
    item.mimeType.contains("pdf") || item.mimeType.contains("text") || item.mimeType.contains("document") -> Icons.Rounded.Description
    else -> Icons.AutoMirrored.Rounded.InsertDriveFile
}
