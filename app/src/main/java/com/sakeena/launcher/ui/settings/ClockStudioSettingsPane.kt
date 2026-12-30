package com.sakeena.launcher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.AccentPresets
import com.sakeena.core.ui.FontChoice
import com.sakeena.core.ui.HexColorPickerRow
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.ClockConfig
import com.sakeena.launcher.data.ClockStyle
import com.sakeena.launcher.ui.desktop.CustomizableDesktopClock
import java.time.LocalTime
import kotlin.math.roundToInt

/**
 * Nova Clock Studio settings pane with LIVE preview of all 12 desktop clock styles,
 * 11 fonts, scale, transparency, seconds, 12h/24h format, and primary + secondary color pickers.
 */
@Composable
fun ClockStudioSettingsPane(
    clock: ClockConfig,
    nowTime: LocalTime,
    onUpdateClock: ((ClockConfig) -> ClockConfig) -> Unit
) {
    val tokens = LocalSakinaTokens.current

    // Live interactive preview over a subtle Windows 11 Bloom studio card
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(185.dp)
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF061229), Color(0xFF0E2954), Color(0xFF0D4C6B))
                )
            )
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
    ) {
        CustomizableDesktopClock(
            clock = clock,
            nowTime = nowTime,
            onClick = {},
            onLongClick = {}
        )
    }

    Text(stringResource(R.string.clock_style_label), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ClockStyle.entries.forEach { style ->
            SettingsChip(
                label = stringResource(clockStyleTitleRes(style)),
                selected = clock.style == style,
                onClick = { onUpdateClock { it.copy(style = style) } }
            )
        }
    }

    Text(stringResource(R.string.clock_font_label), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FontChoice.entries.forEach { font ->
            SettingsChip(
                label = stringResource(fontChoiceTitleRes(font)),
                selected = clock.fontChoice == font,
                onClick = { onUpdateClock { it.copy(fontChoice = font) } }
            )
        }
    }

    Text(
        text = stringResource(R.string.clock_scale_label, (clock.scale * 100).roundToInt()),
        style = MaterialTheme.typography.titleSmall,
        color = tokens.textPrimary
    )
    Slider(
        value = clock.scale,
        onValueChange = { s -> onUpdateClock { it.copy(scale = s) } },
        valueRange = 0.75f..1.45f
    )

    SettingsSwitchRow(
        label = stringResource(R.string.clock_transparent_bg),
        checked = clock.transparentBackground,
        onCheckedChange = { v -> onUpdateClock { it.copy(transparentBackground = v) } }
    )
    SettingsSwitchRow(
        label = stringResource(R.string.clock_show_seconds),
        checked = clock.showSeconds,
        onCheckedChange = { v -> onUpdateClock { it.copy(showSeconds = v) } }
    )
    SettingsSwitchRow(
        label = stringResource(R.string.clock_use_24h),
        checked = clock.use24Hour,
        onCheckedChange = { v -> onUpdateClock { it.copy(use24Hour = v) } }
    )
    SettingsSwitchRow(
        label = stringResource(R.string.clock_use_accent),
        checked = clock.useAccentColor,
        onCheckedChange = { v -> onUpdateClock { it.copy(useAccentColor = v) } }
    )

    if (!clock.useAccentColor) {
        HorizontalDivider(color = tokens.border)
        HexColorPickerRow(
            label = stringResource(R.string.clock_color_label),
            currentHex = clock.customColorHex,
            presets = listOf("#F8FAFC", "#E2E8F0", "#0F172A") + AccentPresets.swatches,
            hexHint = stringResource(R.string.theme_hex_hint),
            invalidMessage = stringResource(R.string.theme_hex_invalid),
            onHexSelected = { hex -> onUpdateClock { it.copy(customColorHex = hex) } }
        )
        HexColorPickerRow(
            label = stringResource(R.string.clock_secondary_color_label),
            currentHex = clock.secondaryColorHex,
            presets = AccentPresets.swatches + listOf("#F8FAFC", "#FDE68A"),
            hexHint = stringResource(R.string.theme_hex_hint),
            invalidMessage = stringResource(R.string.theme_hex_invalid),
            onHexSelected = { hex -> onUpdateClock { it.copy(secondaryColorHex = hex) } }
        )
    }
}

fun clockStyleTitleRes(style: ClockStyle): Int = when (style) {
    ClockStyle.WIN11_HERO -> R.string.clock_style_hero
    ClockStyle.NOVA_GLASS_PILL -> R.string.clock_style_nova_glass
    ClockStyle.ANALOG_CLASSIC -> R.string.clock_style_analog
    ClockStyle.FLIP_CLOCK -> R.string.clock_style_flip
    ClockStyle.VERTICAL_EDITORIAL -> R.string.clock_style_vertical
    ClockStyle.NEON_CYBER -> R.string.clock_style_neon
    ClockStyle.CALLIGRAPHY_SAKINA -> R.string.clock_style_calligraphy
    ClockStyle.MINIMAL_RING -> R.string.clock_style_ring
    ClockStyle.SPLIT_DUOTONE -> R.string.clock_style_duotone
    ClockStyle.KUFI_GEOMETRIC -> R.string.clock_style_kufi
    ClockStyle.BINARY_MATRIX -> R.string.clock_style_matrix
    ClockStyle.GLASS_DIGITAL_WIDE -> R.string.clock_style_wide
}

fun fontChoiceTitleRes(choice: FontChoice): Int = when (choice) {
    FontChoice.CAIRO -> R.string.theme_font_cairo
    FontChoice.TAJAWAL -> R.string.theme_font_tajawal
    FontChoice.IBM_PLEX_ARABIC -> R.string.theme_font_ibm
    FontChoice.AMIRI_SERIF -> R.string.theme_font_amiri
    FontChoice.AREF_RUQAA -> R.string.theme_font_ruqaa
    FontChoice.REEM_KUFI -> R.string.theme_font_kufi
    FontChoice.ORBITRON -> R.string.theme_font_orbitron
    FontChoice.PLAYFAIR_DISPLAY -> R.string.theme_font_playfair
    FontChoice.JETBRAINS_MONO -> R.string.theme_font_jetbrains
    FontChoice.SYSTEM_SANS -> R.string.theme_font_system
    FontChoice.MONOSPACE -> R.string.theme_font_mono
}
