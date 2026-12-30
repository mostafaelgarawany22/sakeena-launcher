package com.sakeena.core.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Isolated live theme preview card wrapped inside its own SakinaTheme(draft)
 * so every theme adjustment is visible in real time before applying.
 */
@Composable
fun ThemeLivePreviewCard(
    draft: ThemeConfig,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    SakinaTheme(config = draft) {
        val t = LocalSakinaTokens.current
        val bgTop = if (t.isDark) Color(0xFF070C16) else Color(0xFFE7EEF4)
        val bgBot = if (t.isDark) Color(0xFF132036) else Color(0xFFDDE7E6)

        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(t.cornerRadius))
                .background(Brush.linearGradient(listOf(bgTop, bgBot)))
                .border(1.dp, t.border, RoundedCornerShape(t.cornerRadius))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Status bar tint simulation strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (draft.hideStatusBarOnDesktop) Color.Transparent else t.statusBarTint)
            )

            // Sample Desktop Widget + App Icons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(t.cornerRadius))
                        .background(t.surface)
                        .border(1.dp, t.border, RoundedCornerShape(t.cornerRadius))
                        .padding(12.dp)
                ) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = t.accent)
                }

                // Drawer preview swatch
                Column(
                    modifier = Modifier
                        .width(120.dp)
                        .clip(RoundedCornerShape(t.cornerRadius))
                        .background(t.drawerBackground)
                        .border(1.dp, t.border, RoundedCornerShape(t.cornerRadius))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape((t.cornerRadius.value * 0.45f).dp))
                                    .background(t.accentSoft)
                            )
                        }
                    }
                    Text("${draft.cornerRadiusDp.toInt()}dp", style = MaterialTheme.typography.labelSmall, color = t.textSecondary)
                }
            }

            // Sample Taskbar preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(t.cornerRadius))
                    .background(t.dockBackground)
                    .border(1.dp, t.border, RoundedCornerShape(t.cornerRadius))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape((t.cornerRadius.value * 0.6f).dp))
                            .background(t.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Apps, null, tint = t.accent, modifier = Modifier.size(15.dp))
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.surfaceElevated)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Search, null, tint = t.accent, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sakina", style = MaterialTheme.typography.labelSmall, color = t.textSecondary)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(t.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Mic, null, tint = t.onAccent, modifier = Modifier.size(13.dp))
                    }
                    Text("12:30", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = t.textPrimary)
                }
            }
        }
    }
}

@Composable
fun HexColorPickerRow(
    label: String,
    currentHex: String,
    presets: List<String>,
    hexHint: String,
    invalidMessage: String,
    onHexSelected: (String) -> Unit
) {
    val tokens = LocalSakinaTokens.current
    var hexInput by remember(currentHex) { mutableStateOf(currentHex) }
    val valid = ColorHexCodec.isValidHex(hexInput)
    val previewColor = ColorHexCodec.parseOrDefault(hexInput, tokens.accent)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { presetHex ->
                val c = ColorHexCodec.parseOrDefault(presetHex, tokens.accent)
                val selected = currentHex.equals(presetHex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) tokens.textPrimary else tokens.border,
                            shape = CircleShape
                        )
                        .clickable {
                            hexInput = presetHex
                            onHexSelected(presetHex)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            Icons.Rounded.Check,
                            null,
                            tint = if (c.red * 0.299f + c.green * 0.587f + c.blue * 0.114f > 0.5f) Color.Black else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(previewColor)
                    .border(1.dp, tokens.border, RoundedCornerShape(10.dp))
            )
            OutlinedTextField(
                value = hexInput,
                onValueChange = { raw ->
                    hexInput = raw.take(9)
                    if (ColorHexCodec.isValidHex(hexInput)) {
                        onHexSelected(ColorHexCodec.normalizeHex(hexInput, currentHex))
                    }
                },
                placeholder = { Text(hexHint) },
                isError = !valid,
                supportingText = if (!valid) {
                    { Text(invalidMessage) }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(tokens.cornerRadius),
                modifier = Modifier.weight(1f)
            )
        }
    }
}
