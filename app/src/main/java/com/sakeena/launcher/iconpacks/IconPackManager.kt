package com.sakeena.launcher.iconpacks

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap
import com.sakeena.launcher.data.IconOverrideEntry
import com.sakeena.launcher.system.AppCatalog
import com.sakeena.launcher.system.InstalledAppInfo
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.util.concurrent.ConcurrentHashMap

data class InstalledIconPack(
    val packageName: String,
    val label: String
)

/**
 * Supports ADW/Nova-compatible icon pack APKs (org.adw.launcher.THEMES & com.novalauncher.THEME)
 * plus per-app icon overrides. Safely falls back to system icons if a pack is uninstalled or invalid.
 */
object IconPackManager {

    private val componentMapCache = ConcurrentHashMap<String, Map<String, String>>()

    fun discoverIconPacks(context: Context): List<InstalledIconPack> {
        val pm = context.packageManager
        val actions = listOf("org.adw.launcher.THEMES", "com.novalauncher.THEME")
        val seen = linkedMapOf<String, InstalledIconPack>()
        actions.forEach { action ->
            val resolved = runCatching { pm.queryIntentActivities(Intent(action), 0) }.getOrDefault(emptyList())
            resolved.forEach { ri ->
                val pkg = ri.activityInfo?.packageName ?: return@forEach
                if (!seen.containsKey(pkg)) {
                    val label = runCatching { ri.loadLabel(pm).toString() }.getOrDefault(pkg)
                    seen[pkg] = InstalledIconPack(pkg, label)
                }
            }
        }
        return seen.values.sortedBy { it.label.lowercase() }
    }

    fun isPackMissing(context: Context, packPackage: String): Boolean {
        if (packPackage.isBlank()) return false
        return !AppCatalog.isPackageInstalled(context, packPackage)
    }

    fun loadIconForApp(
        context: Context,
        app: InstalledAppInfo?,
        packageName: String,
        activePackPackage: String,
        perAppOverrides: Map<String, IconOverrideEntry>
    ): Bitmap? {
        val override = perAppOverrides[packageName]
        val cacheKey = "${packageName}|${activePackPackage}|${override?.iconPackPackage.orEmpty()}:${override?.drawableName.orEmpty()}"
        AppCatalog.getCachedIcon(cacheKey)?.let { return it }

        // 1. Try per-app explicit override first
        if (override != null && override.drawableName.isNotBlank()) {
            val packPkg = override.iconPackPackage.ifBlank { activePackPackage }
            if (packPkg.isNotBlank()) {
                loadDrawableFromPack(context, packPkg, override.drawableName)?.let { bmp ->
                    AppCatalog.putCachedIcon(cacheKey, bmp)
                    return bmp
                }
            }
        }

        // 2. Try global selected ADW/Nova icon pack
        if (activePackPackage.isNotBlank()) {
            val map = getAppFilterMap(context, activePackPackage)
            val exactKey = if (app != null) "${app.packageName}/${app.activityName}" else ""
            val drawableName = map[exactKey] ?: map[packageName]
            if (!drawableName.isNullOrBlank()) {
                loadDrawableFromPack(context, activePackPackage, drawableName)?.let { bmp ->
                    AppCatalog.putCachedIcon(cacheKey, bmp)
                    return bmp
                }
            }
        }

        // 3. Always safe fallback to system icon
        return AppCatalog.loadSystemIconBitmap(context, packageName, cacheKey)
    }

    fun listSampleDrawables(context: Context, packPackage: String, limit: Int = 80): List<String> {
        if (packPackage.isBlank()) return emptyList()
        return getAppFilterMap(context, packPackage).values.distinct().sorted().take(limit)
    }

    fun loadDrawableFromPack(context: Context, packPackage: String, drawableName: String): Bitmap? {
        return runCatching {
            val res = context.packageManager.getResourcesForApplication(packPackage)
            val id = res.getIdentifier(drawableName, "drawable", packPackage)
            if (id == 0) return null
            res.getDrawable(id, null)?.toBitmap(144, 144)
        }.getOrNull()
    }

    private fun getAppFilterMap(context: Context, packPackage: String): Map<String, String> {
        componentMapCache[packPackage]?.let { return it }
        val loaded = runCatching {
            val res = context.packageManager.getResourcesForApplication(packPackage)
            parseFromResources(res, packPackage)
        }.getOrDefault(emptyMap())
        componentMapCache[packPackage] = loaded
        return loaded
    }

    private fun parseFromResources(res: Resources, packPackage: String): Map<String, String> {
        val xmlId = res.getIdentifier("appfilter", "xml", packPackage)
        if (xmlId != 0) {
            return runCatching { parseXmlPullParser(res.getXml(xmlId)) }.getOrDefault(emptyMap())
        }
        return runCatching {
            res.assets.open("appfilter.xml").bufferedReader().use { reader ->
                parseAppFilterXmlText(reader.readText())
            }
        }.getOrDefault(emptyMap())
    }

    /**
     * Pure XML parser for Nova/ADW text appfilter.xml — works identically on Android and JVM unit tests.
     */
    fun parseAppFilterXmlText(xmlText: String): Map<String, String> {
        return runCatching {
            val dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance()
            val doc = dbf.newDocumentBuilder().parse(org.xml.sax.InputSource(StringReader(xmlText)))
            val nodes = doc.getElementsByTagName("item")
            val map = mutableMapOf<String, String>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? org.w3c.dom.Element ?: continue
                val component = el.getAttribute("component").orEmpty()
                val drawable = el.getAttribute("drawable").orEmpty()
                recordComponentMapping(map, component, drawable)
            }
            map
        }.getOrDefault(emptyMap())
    }

    private fun parseXmlPullParser(parser: XmlPullParser): Map<String, String> {
        val map = mutableMapOf<String, String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component").orEmpty()
                val drawable = parser.getAttributeValue(null, "drawable").orEmpty()
                recordComponentMapping(map, component, drawable)
            }
            event = parser.next()
        }
        return map
    }

    private fun recordComponentMapping(map: MutableMap<String, String>, component: String, drawable: String) {
        if (component.startsWith("ComponentInfo{") && component.endsWith("}") && drawable.isNotBlank()) {
            val inner = component.removePrefix("ComponentInfo{").removeSuffix("}")
            map[inner] = drawable
            val pkg = inner.substringBefore('/')
            if (pkg.isNotBlank() && !map.containsKey(pkg)) {
                map[pkg] = drawable
            }
        }
    }
}
