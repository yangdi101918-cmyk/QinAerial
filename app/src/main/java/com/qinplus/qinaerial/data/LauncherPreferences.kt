package com.qinplus.qinaerial.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "qin_aerial_prefs")

data class LauncherConfig(
    val isDarkMode: Boolean = true,
    val autoHeadlightTheme: Boolean = false,
    val clearGlassIcons: Boolean = true,
    val frostedGlassCards: Boolean = true,
    val wallpaperIndex: Int = 0,
    val guardEnabled: Boolean = false,
    val vehicleCardCarStyle: Boolean = true,
    val vehicleModules: Set<String> = DEFAULT_VEHICLE_MODULES,
    val hiddenPackages: Set<String> = emptySet(),
    val pinnedPackages: List<String> = DEFAULT_PINNED_PACKAGES,
    val customLabels: Map<String, String> = emptyMap(),
    val widgetOrder: List<String> = DEFAULT_WIDGET_ORDER,
    val appOrder: List<String> = emptyList(),
    val preferredNavPackage: String = "",
    val preferredMusicPackage: String = "",
    val heroMode: String = "both",
    val heroPos: String = "top-left",
    val heroSize: String = "md",
    val heroColor: String = "white",
    val bottomCards: List<String> = DEFAULT_BOTTOM_CARDS,
    val cachedWeather: String = ""
)

val DEFAULT_BOTTOM_CARDS = listOf("stock", "nav", "media", "apps", "settings")

val DEFAULT_WIDGET_ORDER = listOf("clock", "vehicle", "quick")

val DEFAULT_VEHICLE_MODULES = setOf("tpms", "econ50", "range")

val DEFAULT_PINNED_PACKAGES = listOf(
    "com.autonavi.amapauto",
    "com.tencent.qqmusiccar",
    "com.netease.cloudmusic.iot",
    "com.kugou.android.auto",
    "com.baidu.BaiduMap.auto",
    "com.android.settings"
)

class LauncherPreferences(private val context: Context) {

    private object Keys {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val AUTO_HEADLIGHT_THEME = booleanPreferencesKey("auto_headlight_theme")
        val CLEAR_GLASS_ICONS = booleanPreferencesKey("clear_glass_icons")
        val FROSTED_GLASS_CARDS = booleanPreferencesKey("frosted_glass_cards")
        val WALLPAPER_INDEX = intPreferencesKey("wallpaper_index")
        val GUARD_ENABLED = booleanPreferencesKey("guard_enabled")
        val VEHICLE_CARD_CAR_STYLE = booleanPreferencesKey("vehicle_card_car_style")
        val VEHICLE_MODULES = stringSetPreferencesKey("vehicle_modules")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val PINNED_PACKAGES = stringPreferencesKey("pinned_packages")
        val CUSTOM_LABELS_JSON = stringPreferencesKey("custom_labels_json")
        val WIDGET_ORDER = stringPreferencesKey("widget_order")
        val APP_ORDER = stringPreferencesKey("app_order")
        val PREFERRED_NAV_PACKAGE = stringPreferencesKey("preferred_nav_package")
        val PREFERRED_MUSIC_PACKAGE = stringPreferencesKey("preferred_music_package")
        val HERO_MODE = stringPreferencesKey("hero_mode")
        val HERO_POS = stringPreferencesKey("hero_pos")
        val HERO_SIZE = stringPreferencesKey("hero_size")
        val HERO_COLOR = stringPreferencesKey("hero_color")
        val BOTTOM_CARDS = stringPreferencesKey("bottom_cards")
        val CACHED_WEATHER = stringPreferencesKey("cached_weather")
    }

    val configFlow: Flow<LauncherConfig> = context.dataStore.data.map { prefs ->
        val pinnedRaw = prefs[Keys.PINNED_PACKAGES]
        val pinned = if (pinnedRaw.isNullOrBlank()) {
            DEFAULT_PINNED_PACKAGES
        } else {
            pinnedRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
        val orderRaw = prefs[Keys.WIDGET_ORDER]
        val parsedOrder = orderRaw
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it in DEFAULT_WIDGET_ORDER }
            ?.distinct()
            ?: emptyList()
        val widgetOrder = if (parsedOrder.size == DEFAULT_WIDGET_ORDER.size) parsedOrder else DEFAULT_WIDGET_ORDER
        val appOrder = prefs[Keys.APP_ORDER]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.distinct()
            ?: emptyList()
        LauncherConfig(
            isDarkMode = prefs[Keys.IS_DARK_MODE] ?: true,
            autoHeadlightTheme = prefs[Keys.AUTO_HEADLIGHT_THEME] ?: false,
            clearGlassIcons = prefs[Keys.CLEAR_GLASS_ICONS] ?: true,
            frostedGlassCards = prefs[Keys.FROSTED_GLASS_CARDS] ?: true,
            wallpaperIndex = prefs[Keys.WALLPAPER_INDEX] ?: 0,
            guardEnabled = prefs[Keys.GUARD_ENABLED] ?: false,
            vehicleCardCarStyle = prefs[Keys.VEHICLE_CARD_CAR_STYLE] ?: true,
            vehicleModules = prefs[Keys.VEHICLE_MODULES] ?: DEFAULT_VEHICLE_MODULES,
            hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            pinnedPackages = pinned,
            customLabels = parseLabelsJson(prefs[Keys.CUSTOM_LABELS_JSON]),
            widgetOrder = widgetOrder,
            appOrder = appOrder,
            preferredNavPackage = prefs[Keys.PREFERRED_NAV_PACKAGE] ?: "",
            preferredMusicPackage = prefs[Keys.PREFERRED_MUSIC_PACKAGE] ?: "",
            heroMode = prefs[Keys.HERO_MODE] ?: "both",
            heroPos = prefs[Keys.HERO_POS] ?: "top-left",
            heroSize = prefs[Keys.HERO_SIZE] ?: "md",
            heroColor = prefs[Keys.HERO_COLOR] ?: "white",
            bottomCards = prefs[Keys.BOTTOM_CARDS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.distinct()
                ?.let { list -> if ("settings" in list) list else list + "settings" }
                ?: DEFAULT_BOTTOM_CARDS,
            cachedWeather = prefs[Keys.CACHED_WEATHER] ?: ""
        )
    }

    suspend fun getCurrentConfig(): LauncherConfig = configFlow.first()

    suspend fun toggleDarkMode(current: Boolean) {
        context.dataStore.edit { it[Keys.IS_DARK_MODE] = !current }
    }

    suspend fun setAutoHeadlightTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_HEADLIGHT_THEME] = enabled }
    }

    suspend fun setClearGlassIcons(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CLEAR_GLASS_ICONS] = enabled }
    }

    suspend fun setFrostedGlassCards(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FROSTED_GLASS_CARDS] = enabled }
    }

    suspend fun setGlobalGlassMaterial(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.CLEAR_GLASS_ICONS] = enabled
            it[Keys.FROSTED_GLASS_CARDS] = enabled
        }
    }

    suspend fun setGuardEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GUARD_ENABLED] = enabled }
    }

    suspend fun toggleVehicleCardStyle(currentCarStyle: Boolean) {
        context.dataStore.edit { it[Keys.VEHICLE_CARD_CAR_STYLE] = !currentCarStyle }
    }

    suspend fun toggleVehicleModule(moduleKey: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.VEHICLE_MODULES] ?: DEFAULT_VEHICLE_MODULES
            prefs[Keys.VEHICLE_MODULES] = if (moduleKey in current) current - moduleKey else current + moduleKey
        }
    }

    suspend fun nextWallpaper(currentIndex: Int, totalCount: Int) {
        context.dataStore.edit { it[Keys.WALLPAPER_INDEX] = (currentIndex + 1) % totalCount }
    }

    suspend fun saveWidgetOrder(order: List<String>) {
        val valid = order.filter { it in DEFAULT_WIDGET_ORDER }.distinct()
        if (valid.size == DEFAULT_WIDGET_ORDER.size) {
            context.dataStore.edit { it[Keys.WIDGET_ORDER] = valid.joinToString(",") }
        }
    }

    suspend fun saveAppOrder(order: List<String>) {
        val clean = order.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        context.dataStore.edit { it[Keys.APP_ORDER] = clean.joinToString(",") }
    }

    suspend fun savePreferredNavPackage(pkg: String) {
        context.dataStore.edit { it[Keys.PREFERRED_NAV_PACKAGE] = pkg.trim() }
    }

    suspend fun savePreferredMusicPackage(pkg: String) {
        context.dataStore.edit { it[Keys.PREFERRED_MUSIC_PACKAGE] = pkg.trim() }
    }

    suspend fun toggleHiddenPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()
            prefs[Keys.HIDDEN_PACKAGES] = if (packageName in current) current - packageName else current + packageName
        }
    }

    suspend fun setHiddenPackage(packageName: String, hidden: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()
            prefs[Keys.HIDDEN_PACKAGES] = if (hidden) current + packageName else current - packageName
        }
    }

    suspend fun togglePinnedPackage(packageName: String, currentPinned: List<String>) {
        context.dataStore.edit { prefs ->
            val updated = if (packageName in currentPinned) {
                currentPinned.filterNot { it == packageName }
            } else {
                (currentPinned + packageName).takeLast(4)
            }
            prefs[Keys.PINNED_PACKAGES] = updated.joinToString(",")
        }
    }

    suspend fun setPinnedPackage(packageName: String, pinned: Boolean) {
        context.dataStore.edit { prefs ->
            val raw = prefs[Keys.PINNED_PACKAGES]
            val current = if (raw.isNullOrBlank()) DEFAULT_PINNED_PACKAGES
            else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val updated = if (pinned) {
                if (packageName in current) current else (current + packageName).takeLast(4)
            } else {
                current.filterNot { it == packageName }
            }
            prefs[Keys.PINNED_PACKAGES] = updated.joinToString(",")
        }
    }

    suspend fun setCustomLabel(packageName: String, label: String?) {
        context.dataStore.edit { prefs ->
            val map = parseLabelsJson(prefs[Keys.CUSTOM_LABELS_JSON]).toMutableMap()
            if (label.isNullOrBlank()) map.remove(packageName) else map[packageName] = label.trim()
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            prefs[Keys.CUSTOM_LABELS_JSON] = obj.toString()
        }
    }

    private fun parseLabelsJson(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optString(k, "")
                if (v.isNotBlank()) result[k] = v
            }
            result
        }.getOrDefault(emptyMap())
    }

    suspend fun saveHeroMode(mode: String) {
        context.dataStore.edit { it[Keys.HERO_MODE] = mode }
    }

    suspend fun saveHeroPos(pos: String) {
        context.dataStore.edit { it[Keys.HERO_POS] = pos }
    }

    suspend fun saveHeroSize(size: String) {
        context.dataStore.edit { it[Keys.HERO_SIZE] = size }
    }

    suspend fun saveHeroColor(color: String) {
        context.dataStore.edit { it[Keys.HERO_COLOR] = color }
    }

    suspend fun saveBottomCards(cards: List<String>) {
        val safe = if ("settings" in cards) cards else cards + "settings"
        context.dataStore.edit { it[Keys.BOTTOM_CARDS] = safe.distinct().joinToString(",") }
    }

    suspend fun resetBottomCards() {
        context.dataStore.edit { it.remove(Keys.BOTTOM_CARDS) }
    }

    suspend fun saveCachedWeather(text: String) {
        context.dataStore.edit { it[Keys.CACHED_WEATHER] = text }
    }
}
