# Sakina (سكينة) — v4.1.0 Windows 11 + Nova Tablet Launcher

**Sakina (سكينة)** is a Windows 11 + Nova desktop-class Android tablet launcher built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Gradle Kotlin DSL** (`minSdk 28`, `targetSdk 35`, `applicationId = com.sakeena.launcher`, `versionName = 4.1.0`, `versionCode = 5`).

## Direct Downloads (`v4.1.0`)

- **Tablet Launcher (`com.sakeena.launcher`, v4.1.0):** [Download SakinaLauncher-v4.1.0.apk](https://github.com/mostafaelgarawany22/sakeena-launcher/raw/main/releases/SakinaLauncher-v4.1.0.apk)
- **Optional Phone Companion (`com.sakeena.companion`):** [Download SakinaCompanion-v3.0.0.apk](https://github.com/mostafaelgarawany22/sakeena-launcher/raw/main/releases/SakinaCompanion-v3.0.0.apk)

## What's New in `v4.1.0`

- **English Digits Everywhere (`0-9`)**: All 12 desktop clock styles, Taskbar time & date, Focus screen, Prayer Times, Pomodoro timer, Calculator, and System Monitor always display Western English numerals even on Arabic RTL tablets, with LTR digit ordering (`HH:MM`).
- **Fixed RTL Desktop Dragging**: Dragging icons or widgets left/right on the desktop now follows physical finger movement in both Arabic RTL and English LTR locales, and repeated drags always update from live coordinates.
- **Dedicated App Drawer Icon (Swipe-Up Disabled)**: Removed the swipe-up App Drawer gesture by default and added a dedicated App Drawer icon button directly on the Windows 11 Taskbar.
- **Side Edge Pull Strip (`Nova & Sakina Board`)**: Replaced the second desktop page with a sleek edge strip (configurable **Right / Left / Hidden** + opacity slider + 1-tap side flip) that slides out Live Weather, Adhkar, Prayer Times, Pomodoro, System Monitor, Calculator, and Quick Tasks while keeping the desktop a single clean Windows 11 page.
- **Live Open-Meteo Weather (Zero API Key, Offline Cached)**: Real temperature, feels-like, wind speed, and weather icons for your selected city shown live on the Windows 11 Taskbar, Desktop Weather widget, Side Board, Start Menu, and Focus Screen.
- **Desktop Folders (Windows 11 Frosted Popup)**: Place 2×2 mini-icon preview folders directly on the desktop grid with inline rename and 1-tap Add/Remove Apps picker.
- **Lock Desktop Layout & Floating Rounded Taskbar**: 1-tap Desktop Lock toggle (in Desktop menu, Quick Settings, and Settings) plus toggle between Full-Width Windows 11 Taskbar and Floating Rounded Taskbar.
- **Interactive Adhkar Repeat Counter & Live Breathing Bloom Wallpaper**: Tap Adhkar cards to count repetitions (`3×`/`33×`) with haptic feedback and progress bars, plus subtle live breathing animation for built-in Windows 11 Bloom wallpapers.
- **Spotlight Instant Calculator, Quick Commands & Hardware Keyboard Shortcuts**: Type math expressions (`25*4+10`) or commands (`clock`/`ساعة`, `wallpaper`/`خلفية`, `lock`/`قفل`) in Global Search, plus Bluetooth keyboard shortcuts (`Meta` = Start Menu, `Ctrl+Space` = Spotlight, `Alt+Tab` = Recents, `Ctrl+B` = Side Board, `Ctrl+F` = Focus, `Esc` = Close).

## Modules

- `:core-ui` — Standalone Windows 11 Mica/Fluent theme engine (`ThemeConfig`, `SakinaTheme`, live preview card, hex + preset color picker, JSON theme import/export codec, and **11 bundled Arabic & Display font families**).
- `:app` — Main tablet launcher (`com.sakeena.launcher`), registered as a system `HOME` app (`MAIN` + `HOME` + `DEFAULT`, `launchMode="singleTask"`, `stateNotNeeded="true"`).
- `:companion` — Separate optional Android companion phone app (`com.sakeena.companion`) as a Wi-Fi fallback alongside **HONOR Smart Control / HONOR Connect / MagicRing**.

## Highlights (`v4.x`)

1. **Authentic Windows 11 Shell + Subtle Sakina Touch**
   - Full-width translucent **Windows 11 Fluent Taskbar** with Widgets Board button, 4-pane luminous **Start Button**, dedicated **App Drawer icon**, Search pill, Task View, centered/aligned Pinned + Running apps (with glowing Windows 11 active underline indicators), Voice Mic, Honor Connect button, Quick Settings cluster (Wi-Fi/Volume/Battery), and stacked Time/Date.
   - Floating **Windows 11 Start Menu** (search bar, pinned grid, All Apps, recommended/recent apps, quick footer), **Windows 11 Quick Settings Flyout**, and **Side Nova & Sakina Board** edge strip.
   - **10 Built-in Windows 11 Bloom & Sakina Aura wallpapers** (with visual thumbnails + user-customizable 2-color gradient wallpaper) + gallery picker, system wallpaper, blur & dim sliders.
2. **Nova Floating Top Bar & 12 Customizable Desktop Clock Styles**
   - Slim centered **Nova Floating Bar** at top of desktop showing live Now-Playing Music controls or calmly rotating Quranic verses (`Amiri Quran`) + Next Prayer countdown, expanding on tap into the full Adhkar, Tasbih & Prayer Times Hub.
   - **Clock Studio (12 styles + 11 fonts):** `Win 11 Hero`, `Nova Glass Pill`, `Analog Dial`, `Flip Clock`, `Vertical Editorial`, `Neon Cyber`, `Arabic Calligraphy`, `Minimal Ring`, `Split Duotone`, `Kufi Geometric`, `Binary Matrix`, and `Wide Glass Bar` — with live preview, primary + secondary custom color pickers, size scale, transparency toggle, seconds, and 12h/24h format.
3. **Real Music Controller & 6 Desktop Mini-Apps**
   - **Music Controller** (`MediaSessionManager` + universal `AudioManager` media key fallback), **Sticky Notes**, **Pomodoro Focus Timer**, **Mini Calculator**, **Quick Tasks Checklist**, and **System Monitor** (live Battery %, RAM %, Free Storage GB) — plus the **Windows 11 Widgets Board** to add any mini-app or real Android system widget (`AppWidgetHost`).
4. **HONOR Smart Control / HONOR Connect Phone Hub**
   - Built directly around Honor's native **HONOR Smart Control / HONOR Connect / MagicRing / Multi-Screen Collaboration** (auto-discovers installed Honor Connect services on Honor Pad X9 + 1-tap Wireless Projection & Bluetooth shortcuts), with the optional Wi-Fi Companion Bridge in a secondary tab.
2. **Taskbar (Bottom Dock), App Drawer, Recents & Search**
   - Bottom taskbar with search pill on the left, pinned + running apps in the center, floating mic button, live clock on the right, and auto-hide option.
   - Paged alphabetical App Drawer opened by swiping up from the dock (or desktop swipe-up gesture), with search, custom folders, and hidden apps.
   - **Recents as Windows**: horizontal window carousel backed by `UsageStatsManager` + launch intents, degrading clearly with a permission prompt and fallback quick-launch strip when Usage Access is not granted.
   - **Global Search**: searches installed apps and contacts (`READ_CONTACTS` requested only when tapped).
3. **Personalization Engine (`:core-ui`)**
   - Light / Dark / System mode, full accent color picker (Hex + presets), independent dock & drawer background colors and alphas, unified corner-radius slider applied everywhere, font family selector, and glass/blur panel toggle.
   - Live preview of every change before applying; persisted in DataStore and applied without restarting the app; export/import themes as JSON.
   - Status bar contrast (`Auto` / `Light` / `Dark`), tint color behind status bar, and optional hide-on-desktop-only mode.
4. **Nova-Class Features**
   - ADW / Nova icon pack APK loader (`org.adw.launcher.THEMES` & `com.novalauncher.THEME`) with per-app icon overrides and safe fallback if a pack is uninstalled.
   - Configurable desktop gestures (Swipe Up, Swipe Down, Two-Finger Swipe, Double Tap, Long Press) assignable to launcher actions or any installed app (graceful message if uninstalled).
   - Unread notification badges via `NotificationListenerService`.
   - Full configuration backup & restore to local JSON and via Storage Access Framework (SAF).
5. **Voice Assistant**
   - Floating mic button on taskbar + optional desktop long-press toggle.
   - `SpeechRecognizer` (STT) + `TextToSpeech` (TTS) defaulting to Arabic (`ar-EG`) with language switcher (`ar-EG`, `ar-SA`, `en-US`) and text fallback.
   - Pluggable `AssistantBackend` interface with offline `LocalStubAssistantBackend` and configurable `HttpAssistantBackend`.
   - **Wake-word scope**: continuous always-on hotword detection is intentionally out of scope for v3.0.0 to protect tablet battery life and avoid background microphone focus conflicts without privileged DSP hotword enrollment.
6. **Optional Paired Phone Connection (`:companion`)**
   - Gated behind a Settings toggle (off by default).
   - Mirrors phone notifications into the tablet's Phone Connection pane and Focus screen over local Wi-Fi WebSocket (`ws://<phone-ip>:8766`) authenticated with a pairing token.
   - Includes a **"Send to Phone"** action (from desktop app menus, Phone Connection settings, and Android's system Share sheet) and a **Clipboard Sync stub**.
7. **Hard Platform Limits Respected**
   - Does **not** attempt to replace the system notification shade, system lock screen, or system status bar.
   - Provides an in-launcher calm **Focus screen** (`شاشة التركيز`) with a large clock, date, weather summary, and live tablet + mirrored phone notifications.

## Build & Verify

```bash
gradle :core-ui:testDebugUnitTest :app:testDebugUnitTest :companion:testDebugUnitTest
gradle :app:assembleRelease :companion:assembleRelease
```

Release APKs are output to:
- `releases/SakinaLauncher-v4.1.0.apk` (`com.sakeena.launcher`, `versionCode 5`, `versionName 4.1.0`)
- `releases/SakinaCompanion-v3.0.0.apk` (`com.sakeena.companion`, `versionCode 3`, `versionName 3.0.0`)
