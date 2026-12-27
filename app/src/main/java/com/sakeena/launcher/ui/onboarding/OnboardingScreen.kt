package com.sakeena.launcher.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sakeena.launcher.data.AppLanguage
import com.sakeena.launcher.data.AppMode
import com.sakeena.launcher.i18n.LocalStrings
import com.sakeena.launcher.ui.components.PillChip
import com.sakeena.launcher.ui.island.CompanionMood
import com.sakeena.launcher.ui.island.SakeenaCompanionOrb
import com.sakeena.launcher.ui.theme.LocalSakeenaPalette

@Composable
fun OnboardingScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onConfirmMode: (AppMode) -> Unit
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    val config = LocalConfiguration.current
    val isLikelyTablet = config.smallestScreenWidthDp >= 560
    var selected by remember {
        mutableStateOf(if (isLikelyTablet) AppMode.TABLET_LAUNCHER else AppMode.PHONE_BRIDGE)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillChip(label = "العربية", selected = currentLanguage == AppLanguage.AR, onClick = { onSelectLanguage(AppLanguage.AR) })
                PillChip(label = "English", selected = currentLanguage == AppLanguage.EN, onClick = { onSelectLanguage(AppLanguage.EN) })
            }

            SakeenaCompanionOrb(mood = CompanionMood.CALM, size = 68.dp)

            Text(strings.appTitle, style = MaterialTheme.typography.displaySmall, color = palette.textPrimary)
            Text(
                text = strings.chooseDeviceDesc,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            RoleCard(
                title = strings.tabletModeTitle,
                desc = strings.tabletModeDesc,
                icon = Icons.Rounded.TabletMac,
                selected = selected == AppMode.TABLET_LAUNCHER,
                onClick = { selected = AppMode.TABLET_LAUNCHER }
            )

            RoleCard(
                title = strings.phoneModeTitle,
                desc = strings.phoneModeDesc,
                icon = Icons.Rounded.Smartphone,
                selected = selected == AppMode.PHONE_BRIDGE,
                onClick = { selected = AppMode.PHONE_BRIDGE }
            )

            Button(
                onClick = { onConfirmMode(selected) },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color(0xFF04201C)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(strings.continueBtn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RoleCard(
    title: String,
    desc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(if (selected) palette.accentSoft else palette.cardBg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) palette.accent else palette.cardBorder,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable { onClick() }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(if (selected) palette.accent else palette.cardBgElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color(0xFF04201C) else palette.textSecondary,
                modifier = Modifier.size(26.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
    }
}
