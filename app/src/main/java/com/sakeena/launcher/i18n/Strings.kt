package com.sakeena.launcher.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.sakeena.launcher.data.AccentOverride
import com.sakeena.launcher.data.ThemePreset
import com.sakeena.launcher.data.WallpaperPreset

data class SakeenaStrings(
    val appTitle: String,
    val versionTag: String,
    // Living Island
    val islandName: String,
    val nextPrayer: String,
    val inTime: String,
    val prayersAndAdhkar: String,
    val companionAndWellness: String,
    val mediaAndAppearance: String,
    val tasbihCounter: String,
    val reset: String,
    val morningAdhkar: String,
    val eveningAdhkar: String,
    val productivityDuas: String,
    val sakinahVerses: String,
    val nextDhikr: String,
    val waterTracker: String,
    val drinkWaterBtn: String,
    val eyeRestTitle: String,
    val eyeRestDesc: String,
    val focusSessionsToday: String,
    val mediaControls: String,
    val tabletAudio: String,
    val quickThemes: String,
    val quickWallpapers: String,
    // Serenity Hub Card (replaces Phone Hub cleanly on Tablet!)
    val serenityHubTitle: String,
    val quickAppsLabel: String,
    val openAllApps: String,
    val prayerTimesToday: String,
    // Tablet File Explorer
    val tabletFilesTitle: String,
    val downloads: String,
    val documents: String,
    val pictures: String,
    val movies: String,
    val allFiles: String,
    val grantFilesAccess: String,
    val grantFilesDesc: String,
    val folderEmpty: String,
    val backFolder: String,
    val fullExplorer: String,
    // Productivity: Focus + Tasks
    val focusAndTasksTitle: String,
    val focusMode: String,
    val shortBreak: String,
    val longBreak: String,
    val startFocus: String,
    val pauseFocus: String,
    val addTaskHint: String,
    val noTasksYet: String,
    val clearDone: String,
    // Notes & Schedule
    val notesAndScheduleTitle: String,
    val quickNotes: String,
    val todaySchedule: String,
    val addNoteBody: String,
    val saveNote: String,
    val copyNote: String,
    val addScheduleHint: String,
    val timeHint: String,
    val grantCalendarAccess: String,
    val noScheduleYet: String,
    // App Drawer & Dock & Search
    val allApps: String,
    val searchEverything: String,
    val pinToDock: String,
    val unpinFromDock: String,
    val appInfo: String,
    val noAppsFound: String,
    // Settings, Themes & Wallpapers
    val settingsTitle: String,
    val themeSection: String,
    val accentSection: String,
    val wallpaperSection: String,
    val pickFromGallery: String,
    val wallpaperDimLabel: String,
    val cardOpacityLabel: String,
    val languageSection: String,
    val citySection: String,
    val launcherSetupSection: String,
    val setAsDefaultLauncher: String,
    val dhikrInterval: String,
    val everyMinutes: String,
    val close: String,
    val copiedToast: String,
    val wallpaperUpdatedToast: String
) {
    fun themeName(preset: ThemePreset): String = if (this === ArabicStrings) {
        when (preset) {
            ThemePreset.DARK_GLASS -> "زجاجي داكن"
            ThemePreset.CALM_LIGHT -> "فاتح هادئ"
            ThemePreset.PURE_BLACK -> "أسود نقي"
            ThemePreset.EMERALD_MIST -> "زمردي هادئ"
            ThemePreset.WARM_SAND -> "رملي دافئ"
            ThemePreset.MIDNIGHT_LAVENDER -> "لافندر ليلي"
            ThemePreset.OCEAN_DUSK -> "أزرق محيطي"
            ThemePreset.SOFT_SAKURA -> "ساكورا ناعمة"
            ThemePreset.AMBER_COFFEE -> "قهوة كهرمانية"
            ThemePreset.SAGE_PAPER -> "أخضر زيتوني"
        }
    } else {
        when (preset) {
            ThemePreset.DARK_GLASS -> "Dark Glass"
            ThemePreset.CALM_LIGHT -> "Calm Light"
            ThemePreset.PURE_BLACK -> "Pure Black"
            ThemePreset.EMERALD_MIST -> "Emerald Mist"
            ThemePreset.WARM_SAND -> "Warm Sand"
            ThemePreset.MIDNIGHT_LAVENDER -> "Midnight Lavender"
            ThemePreset.OCEAN_DUSK -> "Ocean Dusk"
            ThemePreset.SOFT_SAKURA -> "Soft Sakura"
            ThemePreset.AMBER_COFFEE -> "Amber Coffee"
            ThemePreset.SAGE_PAPER -> "Sage Paper"
        }
    }

    fun accentName(override: AccentOverride): String = if (this === ArabicStrings) {
        when (override) {
            AccentOverride.THEME_DEFAULT -> "تلقائي"
            AccentOverride.TEAL -> "فيروزي"
            AccentOverride.GOLD -> "ذهبي"
            AccentOverride.SKY -> "سماوي"
            AccentOverride.LAVENDER -> "بنفسجي"
            AccentOverride.ROSE -> "وردي"
            AccentOverride.EMERALD -> "زمردي"
            AccentOverride.CORAL -> "مرجاني"
            AccentOverride.INDIGO -> "نيلي"
        }
    } else {
        when (override) {
            AccentOverride.THEME_DEFAULT -> "Auto"
            AccentOverride.TEAL -> "Teal"
            AccentOverride.GOLD -> "Gold"
            AccentOverride.SKY -> "Sky"
            AccentOverride.LAVENDER -> "Lavender"
            AccentOverride.ROSE -> "Rose"
            AccentOverride.EMERALD -> "Emerald"
            AccentOverride.CORAL -> "Coral"
            AccentOverride.INDIGO -> "Indigo"
        }
    }

    fun wallpaperName(preset: WallpaperPreset): String = if (this === ArabicStrings) {
        when (preset) {
            WallpaperPreset.THEME_GRADIENT -> "تدرج الثيم"
            WallpaperPreset.AURORA_DAWN -> "شفق الفجر"
            WallpaperPreset.CALM_DUNES -> "كثبان السكينة"
            WallpaperPreset.MISTY_PEAKS -> "قمم الضباب"
            WallpaperPreset.ISLAMIC_GEOMETRIC -> "زخرفة هادئة"
            WallpaperPreset.STARRY_NIGHT -> "ليلة النجوم"
            WallpaperPreset.OCEAN_SILK -> "تموجات المحيط"
            WallpaperPreset.BOTANICAL_LIGHT -> "أضواء ناعمة"
            WallpaperPreset.CUSTOM_PHOTO -> "صورة من المعرض"
            WallpaperPreset.SYSTEM_WALLPAPER -> "خلفية النظام"
        }
    } else {
        when (preset) {
            WallpaperPreset.THEME_GRADIENT -> "Theme Gradient"
            WallpaperPreset.AURORA_DAWN -> "Aurora Dawn"
            WallpaperPreset.CALM_DUNES -> "Calm Dunes"
            WallpaperPreset.MISTY_PEAKS -> "Misty Peaks"
            WallpaperPreset.ISLAMIC_GEOMETRIC -> "Geometric Star"
            WallpaperPreset.STARRY_NIGHT -> "Starry Night"
            WallpaperPreset.OCEAN_SILK -> "Ocean Silk"
            WallpaperPreset.BOTANICAL_LIGHT -> "Soft Bokeh"
            WallpaperPreset.CUSTOM_PHOTO -> "Gallery Photo"
            WallpaperPreset.SYSTEM_WALLPAPER -> "System Wallpaper"
        }
    }
}

val ArabicStrings = SakeenaStrings(
    appTitle = "سكينة",
    versionTag = "إصدار التابلت 2.0",
    islandName = "جزيرة سكينة",
    nextPrayer = "الصلاة القادمة",
    inTime = "بعد",
    prayersAndAdhkar = "الصلاة والأذكار",
    companionAndWellness = "الرفيق والتركيز",
    mediaAndAppearance = "المظهر والميديا",
    tasbihCounter = "عداد التسبيح",
    reset = "تصفير",
    morningAdhkar = "الصباح",
    eveningAdhkar = "المساء",
    productivityDuas = "العلم والعمل",
    sakinahVerses = "آيات السكينة",
    nextDhikr = "الذكر التالي",
    waterTracker = "شرب الماء اليوم",
    drinkWaterBtn = "+ كوب ماء",
    eyeRestTitle = "تذكير راحة العين (20-20-20)",
    eyeRestDesc = "تنبيه هادئ كل 20 دقيقة لإراحة نظرك أثناء القراءة",
    focusSessionsToday = "جلسات التركيز اليوم",
    mediaControls = "التحكم في الصوت والميديا",
    tabletAudio = "مشغّل صوت التابلت",
    quickThemes = "تبديل سريع للثيم",
    quickWallpapers = "تبديل الخلفية",
    serenityHubTitle = "لوحة السكينة والوصول السريع",
    quickAppsLabel = "تطبيقاتك المفضلة",
    openAllApps = "كل التطبيقات",
    prayerTimesToday = "مواقيت اليوم",
    tabletFilesTitle = "ملفات التابلت السريعة",
    downloads = "التحميلات",
    documents = "المستندات",
    pictures = "الصور",
    movies = "الفيديو",
    allFiles = "الرئيسية",
    grantFilesAccess = "السماح بالوصول للملفات",
    grantFilesDesc = "لفتح وتصفح ملفات PDF والمستندات والتحميلات بسلاسة",
    folderEmpty = "المجلد فارغ",
    backFolder = "للخلف",
    fullExplorer = "توسيع",
    focusAndTasksTitle = "التركيز والمهام اليومية",
    focusMode = "تركيز 25د",
    shortBreak = "راحة 5د",
    longBreak = "راحة 15د",
    startFocus = "ابدأ التركيز",
    pauseFocus = "إيقاف مؤقت",
    addTaskHint = "أضف مهمة جديدة اليوم…",
    noTasksYet = "يومك هادئ ومنظّم — أضف أول مهمة للبدء",
    clearDone = "مسح المكتمل",
    notesAndScheduleTitle = "الملاحظات وجدول اليوم",
    quickNotes = "ملاحظات سريعة",
    todaySchedule = "جدول اليوم",
    addNoteBody = "اكتب فكرتك أو ملخصك السريع هنا…",
    saveNote = "حفظ",
    copyNote = "نسخ الملاحظة",
    addScheduleHint = "موعد أو جلسة مذاكرة…",
    timeHint = "16:30",
    grantCalendarAccess = "ربط تقويم الجهاز",
    noScheduleYet = "لا توجد مواعيد مسجلة لليوم",
    allApps = "كل التطبيقات",
    searchEverything = "ابحث في التطبيقات، المهام، الملاحظات…",
    pinToDock = "تثبيت في الشريط",
    unpinFromDock = "إزالة من الشريط",
    appInfo = "معلومات التطبيق",
    noAppsFound = "لا توجد نتائج مطابقة",
    settingsTitle = "تخصيص وإعدادات سكينة",
    themeSection = "الثيمات والألوان الهادئة (10 مظاهر)",
    accentSection = "لون التمييز المخصص",
    wallpaperSection = "الخلفية وشفافية الزجاج",
    pickFromGallery = "اختيار صورة من معرض التابلت",
    wallpaperDimLabel = "تعتيم الخلفية لوضوح النص",
    cardOpacityLabel = "شفافية البطاقات الزجاجية",
    languageSection = "اللغة واتجاه الواجهة",
    citySection = "المدينة لمواقيت الصلاة (بدون إنترنت)",
    launcherSetupSection = "إعدادات اللانشر",
    setAsDefaultLauncher = "تعيين سكينة كلانشر افتراضي للتابلت",
    dhikrInterval = "تكرار تحديث الأذكار الهادئة",
    everyMinutes = "دقائق",
    close = "إغلاق",
    copiedToast = "تم النسخ للحافظة",
    wallpaperUpdatedToast = "تم تغيير الخلفية بنجاح"
)

val EnglishStrings = SakeenaStrings(
    appTitle = "Sakeena",
    versionTag = "Tablet Edition 2.0",
    islandName = "Sakeena Island",
    nextPrayer = "Next Prayer",
    inTime = "in",
    prayersAndAdhkar = "Prayers & Adhkar",
    companionAndWellness = "Companion & Focus",
    mediaAndAppearance = "Look & Media",
    tasbihCounter = "Tasbih Counter",
    reset = "Reset",
    morningAdhkar = "Morning",
    eveningAdhkar = "Evening",
    productivityDuas = "Focus & Study",
    sakinahVerses = "Calm Verses",
    nextDhikr = "Next Dhikr",
    waterTracker = "Water Intake Today",
    drinkWaterBtn = "+1 Cup",
    eyeRestTitle = "Eye Rest Reminder (20-20-20)",
    eyeRestDesc = "Gentle reminder every 20 minutes to rest your eyes",
    focusSessionsToday = "Focus Sessions Today",
    mediaControls = "Media Controls",
    tabletAudio = "Tablet Audio",
    quickThemes = "Quick Theme",
    quickWallpapers = "Wallpaper",
    serenityHubTitle = "Daily Serenity & Quick Apps",
    quickAppsLabel = "Favorite Apps",
    openAllApps = "All Apps",
    prayerTimesToday = "Today's Prayers",
    tabletFilesTitle = "Tablet Quick Files",
    downloads = "Downloads",
    documents = "Documents",
    pictures = "Pictures",
    movies = "Videos",
    allFiles = "Home",
    grantFilesAccess = "Grant File Access",
    grantFilesDesc = "Browse PDFs, documents, and downloads smoothly",
    folderEmpty = "Folder is empty",
    backFolder = "Up",
    fullExplorer = "Expand",
    focusAndTasksTitle = "Focus & Daily Tasks",
    focusMode = "Focus 25m",
    shortBreak = "Break 5m",
    longBreak = "Rest 15m",
    startFocus = "Start Focus",
    pauseFocus = "Pause",
    addTaskHint = "Add a task for today…",
    noTasksYet = "Clear mind, calm day — add your first task",
    clearDone = "Clear Done",
    notesAndScheduleTitle = "Quick Notes & Schedule",
    quickNotes = "Quick Notes",
    todaySchedule = "Today",
    addNoteBody = "Write a quick thought or study note…",
    saveNote = "Save",
    copyNote = "Copy Note",
    addScheduleHint = "Study block or meeting…",
    timeHint = "16:30",
    grantCalendarAccess = "Sync Device Calendar",
    noScheduleYet = "No events scheduled for today",
    allApps = "All Apps",
    searchEverything = "Search apps, tasks, notes…",
    pinToDock = "Pin to Dock",
    unpinFromDock = "Unpin from Dock",
    appInfo = "App Info",
    noAppsFound = "No matching apps",
    settingsTitle = "Sakeena Appearance & Settings",
    themeSection = "Calm Color Themes (10 Palettes)",
    accentSection = "Custom Accent Color",
    wallpaperSection = "Wallpaper & Glass Style",
    pickFromGallery = "Pick Photo from Tablet Gallery",
    wallpaperDimLabel = "Wallpaper Dimming",
    cardOpacityLabel = "Glass Card Opacity",
    languageSection = "Language & Layout",
    citySection = "Prayer Times City (Offline)",
    launcherSetupSection = "Launcher Setup",
    setAsDefaultLauncher = "Set Sakeena as Default Tablet Launcher",
    dhikrInterval = "Gentle Dhikr refresh interval",
    everyMinutes = "min",
    close = "Close",
    copiedToast = "Copied to clipboard",
    wallpaperUpdatedToast = "Wallpaper updated"
)

val LocalStrings = staticCompositionLocalOf { ArabicStrings }
