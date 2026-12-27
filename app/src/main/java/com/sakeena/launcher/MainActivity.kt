package com.sakeena.launcher

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.sakeena.launcher.data.AppMode
import com.sakeena.launcher.ui.SakeenaViewModel
import com.sakeena.launcher.ui.onboarding.OnboardingScreen
import com.sakeena.launcher.ui.phone.PhoneBridgeScreen
import com.sakeena.launcher.ui.tablet.ActiveOverlay
import com.sakeena.launcher.ui.tablet.TabletLauncherScreen
import com.sakeena.launcher.ui.theme.SakeenaTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SakeenaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val prefs by viewModel.preferences.collectAsState()
            var activeOverlay by remember { mutableStateOf(ActiveOverlay.NONE) }
            var islandExpanded by remember { mutableStateOf(false) }

            val calendarPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) {
                viewModel.refreshSystemData()
            }

            val notificationPermLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) {}

            LaunchedEffect(prefs.modeConfigured) {
                if (prefs.modeConfigured && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            // In Tablet Launcher mode, Back button closes overlays/island instead of leaving Home
            BackHandler(enabled = prefs.modeConfigured && prefs.appMode == AppMode.TABLET_LAUNCHER) {
                when {
                    activeOverlay != ActiveOverlay.NONE -> activeOverlay = ActiveOverlay.NONE
                    islandExpanded -> islandExpanded = false
                }
            }

            SakeenaTheme(preset = prefs.theme, language = prefs.language) {
                when {
                    !prefs.modeConfigured -> {
                        OnboardingScreen(
                            currentLanguage = prefs.language,
                            onSelectLanguage = viewModel::setLanguage,
                            onConfirmMode = viewModel::selectDeviceMode
                        )
                    }

                    prefs.appMode == AppMode.PHONE_BRIDGE -> {
                        PhoneBridgeScreen(vm = viewModel)
                    }

                    else -> {
                        TabletLauncherScreen(
                            vm = viewModel,
                            activeOverlay = activeOverlay,
                            islandExpanded = islandExpanded,
                            onChangeOverlay = { activeOverlay = it },
                            onToggleIsland = { islandExpanded = !islandExpanded },
                            onRequestCalendarPermission = {
                                calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemData()
    }
}
