package com.sakeena.launcher.ui.win11

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.LauncherConfig
import com.sakeena.launcher.islamic.DhikrItem
import com.sakeena.launcher.system.SystemTelemetry
import com.sakeena.launcher.ui.miniapps.MiniCalculatorWidget
import com.sakeena.launcher.ui.miniapps.PomodoroWidget
import com.sakeena.launcher.ui.miniapps.QuickTasksWidget
import com.sakeena.launcher.ui.miniapps.SystemMonitorWidget
import com.sakeena.launcher.ui.spiritual.BuiltInAdhkarWidget
import com.sakeena.launcher.ui.spiritual.BuiltInPrayerWidget
import java.time.LocalTime

/**
 * Sleek translucent vertical edge strip anchored on the physical right side of the tablet.
 * Tap or swipe inward to slide out the Nova & Sakina Side Board (replacing Desktop Page 2).
 */
@Composable
fun SideBoardEdgeHandle(
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSakinaTokens.current
    val cd = stringResource(R.string.side_board_handle_cd)
    val tabShape = AbsoluteRoundedCornerShape(topLeft = 14.dp, bottomLeft = 14.dp)

    Box(
        modifier = modifier
            .semantics { contentDescription = cd }
            .width(24.dp)
            .height(124.dp)
            .clip(tabShape)
            .background(tokens.surface.copy(alpha = 0.86f))
            .border(1.dp, tokens.accent.copy(alpha = 0.55f), tabShape)
            .clickable { onOpen() }
            .pointerInput(Unit) {
                var accum = 0f
                var triggered = false
                detectHorizontalDragGestures(
                    onDragStart = {
                        accum = 0f
                        triggered = false
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        accum += dragAmount
                        if (!triggered && accum < -24f) {
                            triggered = true
                            onOpen()
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = null,
                tint = tokens.accent,
                modifier = Modifier.size(16.dp)
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(46.dp)
                    .clip(CircleShape)
                    .background(tokens.accent)
            )
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = tokens.accent.copy(alpha = 0.85f),
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

/**
 * Animated slide-out Side Nova & Sakina Board housing the productivity & Sakina widgets
 * (Adhkar, Prayer Times, Pomodoro Focus Timer, System Monitor, Mini Calculator, Quick Tasks)
 * so the desktop remains a clean single-page Windows 11 canvas.
 */
@Composable
fun SideNovaBoardOverlay(
    visible: Boolean,
    config: LauncherConfig,
    nowTime: LocalTime,
    telemetry: SystemTelemetry,
    currentDhikr: DhikrItem,
    onCycleDhikr: () -> Unit,
    onOpenSpiritualSheet: () -> Unit,
    onAddQuickTask: (String) -> Unit,
    onToggleQuickTask: (String) -> Unit,
    onDeleteQuickTask: (String) -> Unit,
    onOpenWidgetsBoard: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    val panelShape = AbsoluteRoundedCornerShape(
        topLeft = tokens.cornerRadius,
        bottomLeft = tokens.cornerRadius
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = AbsoluteAlignment.CenterRight
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(min = 340.dp, max = 440.dp)
                    .fillMaxWidth(0.46f)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(top = 8.dp, bottom = 68.dp)
                    .clip(panelShape)
                    .background(tokens.surface.copy(alpha = 0.96f))
                    .border(1.dp, tokens.border, panelShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .pointerInput(Unit) {
                        var accum = 0f
                        var closed = false
                        detectHorizontalDragGestures(
                            onDragStart = {
                                accum = 0f
                                closed = false
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                accum += dragAmount
                                if (!closed && accum > 70f) {
                                    closed = true
                                    onDismiss()
                                }
                            }
                        )
                    }
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.side_board_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.side_board_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = {
                                onDismiss()
                                onOpenWidgetsBoard()
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(tokens.accentSoft)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = stringResource(R.string.widgets_board_title),
                                tint = tokens.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(tokens.surfaceElevated)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_close),
                                tint = tokens.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = tokens.border)

                // Scrollable Nova Productivity & Sakina Cards
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Adhkar & Quran Verses
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                    ) {
                        BuiltInAdhkarWidget(
                            currentDhikr = currentDhikr,
                            onCycleDhikr = onCycleDhikr,
                            onOpenSheet = {
                                onDismiss()
                                onOpenSpiritualSheet()
                            },
                            onLongClick = {
                                onDismiss()
                                onOpenSpiritualSheet()
                            }
                        )
                    }

                    // 2. Offline Prayer Times & Hijri Date
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(102.dp)
                    ) {
                        BuiltInPrayerWidget(
                            cityId = config.spiritual.cityId,
                            nowTime = nowTime,
                            onOpenSheet = {
                                onDismiss()
                                onOpenSpiritualSheet()
                            },
                            onLongClick = {
                                onDismiss()
                                onOpenSpiritualSheet()
                            }
                        )
                    }

                    // 3. Pomodoro Focus Timer + System Monitor side by side
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(106.dp)
                        ) {
                            PomodoroWidget(onLongClick = {})
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(106.dp)
                        ) {
                            SystemMonitorWidget(
                                telemetry = telemetry,
                                onLongClick = {}
                            )
                        }
                    }

                    // 4. Mini Calculator
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(86.dp)
                    ) {
                        MiniCalculatorWidget(onLongClick = {})
                    }

                    // 5. Quick Tasks Checklist
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    ) {
                        QuickTasksWidget(
                            tasks = config.miniApps.tasks,
                            onAddTask = onAddQuickTask,
                            onToggleTask = onToggleQuickTask,
                            onDeleteTask = onDeleteQuickTask,
                            onLongClick = {}
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenWidgetsBoard()
                        },
                        shape = RoundedCornerShape(tokens.cornerRadius),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Widgets, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.widgets_board_title))
                    }
                }
            }
        }
    }
}
