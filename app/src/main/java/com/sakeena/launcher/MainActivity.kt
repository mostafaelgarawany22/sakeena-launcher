package com.sakeena.launcher

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.sakeena.launcher.ui.SakeenaViewModel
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

            val galleryWallpaperLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri ->
                if (uri != null) {
                    viewModel.importCustomWallpaper(uri)
                }
            }

            BackHandler(enabled = true) {
                when {
                    activeOverlay != ActiveOverlay.NONE -> activeOverlay = ActiveOverlay.NONE
                    islandExpanded -> islandExpanded = false
                }
            }

            SakeenaTheme(
                preset = prefs.theme,
                accentOverride = prefs.accentOverride,
                cardOpacity = prefs.cardOpacity,
                language = prefs.language
            ) {
                TabletLauncherScreen(
                    vm = viewModel,
                    activeOverlay = activeOverlay,
                    islandExpanded = islandExpanded,
                    onChangeOverlay = { activeOverlay = it },
                    onToggleIsland = { islandExpanded = !islandExpanded },
                    onPickGalleryWallpaper = { galleryWallpaperLauncher.launch("image/*") },
                    onRequestCalendarPermission = {
                        calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemData()
    }
}
