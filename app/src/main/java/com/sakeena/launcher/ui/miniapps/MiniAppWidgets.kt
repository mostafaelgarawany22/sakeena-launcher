package com.sakeena.launcher.ui.miniapps

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.core.ui.JetBrainsMonoFamily
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.DesktopItemType
import com.sakeena.launcher.data.QuickTaskItem
import com.sakeena.launcher.system.NowPlayingState
import com.sakeena.launcher.system.SystemTelemetry
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * 1. Live Music Controller Desktop Widget
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MusicControllerWidget(
    nowPlaying: NowPlayingState,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenPlayerOrSettings: () -> Unit,
    onLongClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    val art = remember(nowPlaying.albumArt) { nowPlaying.albumArt?.asImageBitmap() }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(onClick = onOpenPlayerOrSettings, onLongClick = onLongClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                .background(tokens.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            if (art != null) {
                Image(art, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Icon(Icons.Rounded.MusicNote, null, tint = tokens.accent, modifier = Modifier.size(24.dp))
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nowPlaying.title.ifBlank { stringResource(R.string.mini_music_ready) },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = tokens.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = nowPlaying.artist.ifBlank { stringResource(R.string.mini_music_subtitle) },
                style = MaterialTheme.typography.labelSmall,
                color = tokens.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            IconButton(onClick = onPrev, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Rounded.SkipPrevious, null, tint = tokens.textPrimary, modifier = Modifier.size(19.dp))
            }
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(tokens.accent)
            ) {
                Icon(
                    imageVector = if (nowPlaying.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = tokens.onAccent,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onNext, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Rounded.SkipNext, null, tint = tokens.textPrimary, modifier = Modifier.size(19.dp))
            }
        }
    }
}

/**
 * 2. Desktop Sticky Notes Mini-App Widget
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StickyNoteWidget(
    noteText: String,
    onSaveNote: (String) -> Unit,
    onLongClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    var editing by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(onClick = { editing = true }, onLongClick = onLongClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.EditNote, null, tint = tokens.accent, modifier = Modifier.size(17.dp))
            Text(stringResource(R.string.mini_notes_title), style = MaterialTheme.typography.labelMedium, color = tokens.accent)
        }
        Text(
            text = noteText.ifBlank { stringResource(R.string.mini_notes_placeholder) },
            style = MaterialTheme.typography.bodySmall,
            color = if (noteText.isBlank()) tokens.textMuted else tokens.textPrimary,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
    }

    if (editing) {
        var draft by remember(noteText) { mutableStateOf(noteText) }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(stringResource(R.string.mini_notes_title)) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(stringResource(R.string.mini_notes_placeholder)) },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveNote(draft)
                    editing = false
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { editing = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

/**
 * 3. Desktop Pomodoro Focus Timer Mini-App Widget
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PomodoroWidget(
    onLongClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    var isBreak by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    var remainingSec by remember { mutableIntStateOf(25 * 60) }

    LaunchedEffect(running) {
        while (running && remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
        }
        if (remainingSec == 0) running = false
    }

    val mins = remainingSec / 60
    val secs = remainingSec % 60

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(
                onClick = { running = !running },
                onLongClick = onLongClick
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.Timer, null, tint = tokens.accent, modifier = Modifier.size(15.dp))
                Text(
                    text = stringResource(if (isBreak) R.string.mini_pomodoro_break else R.string.mini_pomodoro_focus),
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.accent
                )
            }
            Text(
                text = String.format(Locale.US, "%02d:%02d", mins, secs),
                fontFamily = JetBrainsMonoFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.textPrimary
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
                onClick = { running = !running },
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(tokens.accent)
            ) {
                Icon(
                    if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    null,
                    tint = tokens.onAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = {
                    running = false
                    isBreak = !isBreak
                    remainingSec = if (isBreak) 5 * 60 else 25 * 60
                },
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(tokens.surfaceElevated)
            ) {
                Icon(Icons.Rounded.Refresh, null, tint = tokens.textSecondary, modifier = Modifier.size(17.dp))
            }
        }
    }
}

/**
 * 4. Desktop Quick Calculator Mini-App Widget (tap opens full keypad dialog)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MiniCalculatorWidget(
    onLongClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    var showCalc by remember { mutableStateOf(false) }
    var lastResult by remember { mutableStateOf("0") }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(onClick = { showCalc = true }, onLongClick = onLongClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Calculate, null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                Text(stringResource(R.string.mini_calc_title), style = MaterialTheme.typography.labelMedium, color = tokens.accent)
            }
            Text(
                text = lastResult,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(stringResource(R.string.mini_calc_open), style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
    }

    if (showCalc) {
        CalculatorDialog(
            initial = lastResult,
            onResultChanged = { lastResult = it },
            onDismiss = { showCalc = false }
        )
    }
}

@Composable
private fun CalculatorDialog(
    initial: String,
    onResultChanged: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    var display by remember { mutableStateOf(initial) }
    var accumulator by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<Char?>(null) }
    var clearOnNext by remember { mutableStateOf(false) }

    fun formatNum(v: Double): String {
        return if (v == v.toLong().toDouble()) v.toLong().toString() else String.format(Locale.US, "%.4f", v).trimEnd('0').trimEnd('.')
    }

    fun applyOp(op: Char) {
        val current = display.toDoubleOrNull() ?: 0.0
        val prev = accumulator
        val computed = if (prev != null && pendingOp != null && !clearOnNext) {
            when (pendingOp) {
                '+' -> prev + current
                '-' -> prev - current
                '×' -> prev * current
                '÷' -> if (current != 0.0) prev / current else 0.0
                else -> current
            }
        } else current
        accumulator = computed
        display = formatNum(computed)
        onResultChanged(display)
        pendingOp = if (op == '=') null else op
        clearOnNext = true
    }

    val keys = listOf(
        listOf("C", "⌫", "÷", "×"),
        listOf("7", "8", "9", "-"),
        listOf("4", "5", "6", "+"),
        listOf("1", "2", "3", "="),
        listOf("0", ".", "%", "=")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.mini_calc_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(tokens.surfaceElevated)
                        .padding(14.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = display,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.textPrimary,
                        maxLines = 1
                    )
                }
                keys.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { key ->
                            val isOp = key in listOf("+", "-", "×", "÷", "=")
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isOp) tokens.accentSoft else tokens.surfaceElevated)
                                    .clickable {
                                        when (key) {
                                            "C" -> {
                                                display = "0"
                                                accumulator = null
                                                pendingOp = null
                                                clearOnNext = false
                                                onResultChanged("0")
                                            }
                                            "⌫" -> {
                                                display = if (display.length > 1) display.dropLast(1) else "0"
                                                onResultChanged(display)
                                            }
                                            "%" -> {
                                                val v = (display.toDoubleOrNull() ?: 0.0) / 100.0
                                                display = formatNum(v)
                                                onResultChanged(display)
                                            }
                                            "+", "-", "×", "÷", "=" -> applyOp(key.first())
                                            "." -> {
                                                if (clearOnNext) {
                                                    display = "0."
                                                    clearOnNext = false
                                                } else if (!display.contains(".")) {
                                                    display += "."
                                                }
                                            }
                                            else -> {
                                                display = if (display == "0" || clearOnNext) key else (display + key).take(14)
                                                clearOnNext = false
                                                onResultChanged(display)
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = key,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isOp) tokens.accent else tokens.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
        }
    )
}

/**
 * 5. Desktop Quick Tasks Mini-App Widget
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuickTasksWidget(
    tasks: List<QuickTaskItem>,
    onAddTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onLongClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    var showManage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(onClick = { showManage = true }, onLongClick = onLongClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.mini_tasks_title), style = MaterialTheme.typography.labelMedium, color = tokens.accent)
            Icon(Icons.Rounded.Add, null, tint = tokens.accent, modifier = Modifier.size(16.dp))
        }
        if (tasks.isEmpty()) {
            Text(stringResource(R.string.mini_tasks_empty), style = MaterialTheme.typography.bodySmall, color = tokens.textMuted)
        } else {
            tasks.take(3).forEach { task ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleTask(task.id) }
                ) {
                    Icon(
                        imageVector = if (task.done) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                        contentDescription = null,
                        tint = if (task.done) tokens.accent else tokens.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodySmall,
                        textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (task.done) tokens.textMuted else tokens.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (showManage) {
        var newTitle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showManage = false },
            title = { Text(stringResource(R.string.mini_tasks_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            placeholder = { Text(stringResource(R.string.mini_tasks_hint)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            if (newTitle.isNotBlank()) {
                                onAddTask(newTitle)
                                newTitle = ""
                            }
                        }) { Text(stringResource(R.string.action_add)) }
                    }
                    LazyColumn(modifier = Modifier.height(220.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(tasks, key = { it.id }) { t ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f).clickable { onToggleTask(t.id) }
                                ) {
                                    Icon(
                                        if (t.done) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                        null,
                                        tint = if (t.done) tokens.accent else tokens.textMuted
                                    )
                                    Text(
                                        t.title,
                                        textDecoration = if (t.done) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                }
                                IconButton(onClick = { onDeleteTask(t.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, null, tint = tokens.danger)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showManage = false }) { Text(stringResource(R.string.action_close)) }
            }
        )
    }
}

/**
 * 6. Live System Monitor Mini-App Widget (Battery, RAM, Storage)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SystemMonitorWidget(
    telemetry: SystemTelemetry,
    onLongClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(onClick = {}, onLongClick = onLongClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.Memory, null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                Text(stringResource(R.string.mini_system_title), style = MaterialTheme.typography.labelMedium, color = tokens.accent)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Icon(
                    if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    null,
                    tint = tokens.accent,
                    modifier = Modifier.size(15.dp)
                )
                Text("${telemetry.batteryPercent}%", style = MaterialTheme.typography.labelSmall, color = tokens.textPrimary)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.mini_system_ram, telemetry.ramUsedPercent), style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
                Text(stringResource(R.string.mini_system_storage, String.format(Locale.US, "%.1f", telemetry.storageFreeGb)), style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(tokens.surfaceElevated)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((telemetry.ramUsedPercent / 100f).coerceIn(0.05f, 1f))
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(tokens.accent)
                )
            }
        }
    }
}

private data class WidgetCatalogEntry(
    val type: DesktopItemType?,
    val titleRes: Int,
    val descRes: Int,
    val icon: ImageVector
)

/**
 * Windows 11-style Widgets & Mini-Apps Gallery Board
 */
@Composable
fun WidgetsBoardOverlay(
    onAddBuiltinWidget: (DesktopItemType) -> Unit,
    onPickSystemWidget: () -> Unit,
    onOpenClockStudio: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    val catalog = remember {
        listOf(
            WidgetCatalogEntry(DesktopItemType.BUILTIN_CLOCK, R.string.widget_clock_title, R.string.widget_desc_clock, Icons.Rounded.Schedule),
            WidgetCatalogEntry(DesktopItemType.BUILTIN_MUSIC, R.string.mini_music_title, R.string.widget_desc_music, Icons.Rounded.MusicNote),
            WidgetCatalogEntry(DesktopItemType.BUILTIN_ADHKAR, R.string.widget_adhkar_title, R.string.widget_desc_adhkar, Icons.Rounded.AutoAwesome),
            WidgetCatalogEntry(DesktopItemType.BUILTIN_PRAYER, R.string.widget_prayer_title, R.string.widget_desc_prayer, Icons.Rounded.Schedule),
            WidgetCatalogEntry(DesktopItemType.BUILTIN_NOTES, R.string.mini_notes_title, R.string.widget_desc_notes, Icons.Rounded.EditNote),
            WidgetCatalogEntry(DesktopItemType.BUILTIN_POMODORO, R.string.mini_pomodoro_title, R.string.widget_desc_pomodoro, Icons.Rounded.Timer),
            WidgetCatalogEntry(DesktopItemType.BUILTIN_CALCULATOR, R.string.mini_calc_title, R.string.widget_desc_calc, Icons.Rounded.Calculate),
            WidgetCatalogEntry(DesktopItemType.BUILTIN_TASKS, R.string.mini_tasks_title, R.string.widget_desc_tasks, Icons.Rounded.CheckBox),
            WidgetCatalogEntry(DesktopItemType.BUILTIN_SYSTEM, R.string.mini_system_title, R.string.widget_desc_system, Icons.Rounded.Memory),
            WidgetCatalogEntry(DesktopItemType.BUILTIN_WEATHER, R.string.widget_weather_title, R.string.widget_desc_weather, Icons.Rounded.WbSunny),
            WidgetCatalogEntry(DesktopItemType.BUILTIN_FOCUS, R.string.widget_focus_title, R.string.widget_desc_focus, Icons.Rounded.CenterFocusStrong),
            WidgetCatalogEntry(null, R.string.widget_system_pick, R.string.widget_desc_android, Icons.Rounded.Widgets)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f))
            .clickable { onDismiss() }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(tokens.cornerRadius))
                .background(tokens.drawerBackground)
                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                .clickable(enabled = false) {}
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(stringResource(R.string.widgets_board_title), style = MaterialTheme.typography.headlineSmall, color = tokens.textPrimary)
                    Text(stringResource(R.string.widgets_board_subtitle), style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.clip(CircleShape).background(tokens.surfaceElevated)) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.action_close), tint = tokens.textPrimary)
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onOpenClockStudio()
                },
                shape = RoundedCornerShape(tokens.cornerRadius),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.clock_studio_open))
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(catalog) { entry ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(tokens.cornerRadius))
                            .background(tokens.surface)
                            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                            .clickable {
                                if (entry.type != null) onAddBuiltinWidget(entry.type) else onPickSystemWidget()
                                onDismiss()
                            }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(tokens.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(entry.icon, null, tint = tokens.accent, modifier = Modifier.size(19.dp))
                            }
                            Text(
                                text = stringResource(entry.titleRes),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = stringResource(entry.descRes),
                            style = MaterialTheme.typography.labelSmall,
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
