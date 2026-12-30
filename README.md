# Sakina (سكينة) — v3.0.0 Desktop-Class Android Tablet Launcher

**Sakina (سكينة)** is a desktop-class Android tablet launcher built from scratch with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Gradle Kotlin DSL** (`minSdk 28`, `targetSdk 35`, `applicationId = com.sakeena.launcher`, `versionName = 3.0.0`, `versionCode = 3`).

## Direct Downloads (`v3.0.0`)

- **Tablet Launcher (`com.sakeena.launcher`):** [Download SakinaLauncher-v3.0.0.apk](https://github.com/mostafaelgarawany22/sakeena-launcher/raw/main/releases/SakinaLauncher-v3.0.0.apk)
- **Optional Phone Companion (`com.sakeena.companion`):** [Download SakinaCompanion-v3.0.0.apk](https://github.com/mostafaelgarawany22/sakeena-launcher/raw/main/releases/SakinaCompanion-v3.0.0.apk)

## Modules

- `:core-ui` — Standalone theme engine (`ThemeConfig`, `SakinaTheme`, live preview card, hex + preset color picker, JSON theme import/export codec, bundled Arabic & serif fonts).
- `:app` — Main tablet launcher (`com.sakeena.launcher`), registered as a system `HOME` app (`MAIN` + `HOME` + `DEFAULT`, `launchMode="singleTask"`, `stateNotNeeded="true"`).
- `:companion` — Separate optional Android companion phone app (`com.sakeena.companion`) with a `NotificationListenerService` and foreground RFC 6455 WebSocket server for mirroring phone notifications to the tablet over local Wi-Fi.

## Highlights

1. **Desktop Workspace**
   - Multi-page desktop grid (independent rows & columns from `4×4` to `8×8`), free cell placement, drag-to-rearrange, resizable built-in widgets (Clock, Adhkar & Verses, Prayer Times & Hijri, Focus shortcut, Weather) plus real Android `AppWidgetHost` system widgets, long-press menus (Move, Resize, Pin to Dock, Icon Override, App Info, Send to Phone, Remove), and page indicators.
   - Calm top desktop Adhkar & Next Prayer bar (toggleable in Settings) displaying rotating Quranic verses in `Amiri Quran` script, authentic Adhkar/duas, interactive Tasbih counter, and offline prayer times (Egyptian General Authority of Survey default + 15 Egyptian & Arab cities).
   - Custom wallpaper picker, system wallpaper toggle, Fill/Fit crop mode, per-page scroll or static wallpaper, plus live blur and dim sliders.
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
- `releases/SakinaLauncher-v3.0.0.apk` (`com.sakeena.launcher`, `versionCode 3`, `versionName 3.0.0`)
- `releases/SakinaCompanion-v3.0.0.apk` (`com.sakeena.companion`, `versionCode 3`, `versionName 3.0.0`)
