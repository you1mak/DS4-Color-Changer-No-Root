package com.you1mak.ds4light.data

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color as AndroidColor
import com.you1mak.ds4light.Ds4ColorMath
import com.you1mak.ds4light.Ds4LightService
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class EffectMode(val serviceKey: String) {
    STATIC(Ds4LightService.EFFECT_STATIC),
    BREATHING(Ds4LightService.EFFECT_BREATHING),
    RAINBOW(Ds4LightService.EFFECT_RAINBOW),
    DUAL_PULSE(Ds4LightService.EFFECT_DUAL_PULSE),
    STROBE(Ds4LightService.EFFECT_STROBE),
    BATTERY_SYNC(Ds4LightService.EFFECT_BATTERY_SYNC);

    companion object {
        fun fromKey(key: String?): EffectMode =
            entries.firstOrNull { it.serviceKey == key } ?: STATIC
    }
}

enum class ThemeMode(val key: String) {
    AMOLED_NEON("amoled_neon"),
    DYNAMIC("dynamic"),
    SYSTEM("system"),
    LIGHT("light");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: AMOLED_NEON
    }
}

enum class AppLanguage(val key: String, val tag: String?) {
    SYSTEM("system", null),
    ENGLISH("en", "en"),
    ARABIC("ar", "ar");

    companion object {
        fun fromKey(key: String?): AppLanguage =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class AppTab {
    STUDIO,
    EFFECTS,
    PRESETS,
    SETTINGS
}

/**
 * Configuration for the futuristic floating pill bottom navigation bar.
 * When [useDefault] is true, all values resolve cleanly to balanced defaults.
 */
data class NavBarConfig(
    val useDefault: Boolean = true,
    val heightDp: Float = DEFAULT_HEIGHT_DP,
    val widthPercent: Float = DEFAULT_WIDTH_PERCENT,
    val bottomOffsetDp: Float = DEFAULT_BOTTOM_OFFSET_DP,
    val horizontalOffsetDp: Float = DEFAULT_HORIZONTAL_OFFSET_DP,
    val cornerRadiusDp: Float = DEFAULT_CORNER_RADIUS_DP,
    val borderWidthDp: Float = DEFAULT_BORDER_WIDTH_DP,
    val bgAlpha: Float = DEFAULT_BG_ALPHA,
    val bgColorArgb: Int = COLOR_DEFAULT,
    val accentColorArgb: Int = COLOR_DEFAULT,
    val iconScale: Float = DEFAULT_ICON_SCALE,
    val showLabels: Boolean = true
) {
    fun effective(): NavBarConfig = if (useDefault) NavBarConfig(useDefault = true) else this

    companion object {
        const val COLOR_DEFAULT = 0
        const val COLOR_MATCH_LIGHTBAR = -1

        const val DEFAULT_HEIGHT_DP = 64f
        const val DEFAULT_WIDTH_PERCENT = 92f
        const val DEFAULT_BOTTOM_OFFSET_DP = 12f
        const val DEFAULT_HORIZONTAL_OFFSET_DP = 0f
        const val DEFAULT_CORNER_RADIUS_DP = 34f
        const val DEFAULT_BORDER_WIDTH_DP = 1.2f
        const val DEFAULT_BG_ALPHA = 0.88f
        const val DEFAULT_ICON_SCALE = 1.0f
    }
}

data class ColorPreset(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val baseColor: Int,
    val brightness: Int = 100,
    val effectMode: EffectMode = EffectMode.STATIC,
    val secondaryColor: Int = AndroidColor.rgb(255, 0, 170),
    val speed: Float = 1.0f,
    val isBuiltIn: Boolean = false
)

data class ControllerInfo(
    val deviceId: Int,
    val name: String,
    val vendorId: Int,
    val productId: Int,
    val hasRgbLight: Boolean,
    val isLikelySupported: Boolean,
    val batteryPresent: Boolean,
    val batteryPercent: Int?,
    val batteryStatusCode: Int
)

object BuiltInPresets {
    val quickSwatches: List<ColorPreset> = listOf(
        ColorPreset("ps_blue", "PS Blue", AndroidColor.rgb(0, 80, 255), 100, isBuiltIn = true),
        ColorPreset("cyber_cyan", "Cyber Cyan", AndroidColor.rgb(0, 229, 255), 100, isBuiltIn = true),
        ColorPreset("neon_magenta", "Magenta", AndroidColor.rgb(255, 32, 160), 100, isBuiltIn = true),
        ColorPreset("galaxy_violet", "Violet", AndroidColor.rgb(140, 70, 255), 100, isBuiltIn = true),
        ColorPreset("emerald", "Emerald", AndroidColor.rgb(0, 230, 118), 100, isBuiltIn = true),
        ColorPreset("sunset", "Sunset", AndroidColor.rgb(255, 110, 20), 100, isBuiltIn = true),
        ColorPreset("crimson", "Crimson", AndroidColor.rgb(255, 25, 60), 100, isBuiltIn = true),
        ColorPreset("pure_white", "Pure White", AndroidColor.rgb(255, 255, 255), 75, isBuiltIn = true),
        ColorPreset("stealth_min", "Stealth", AndroidColor.rgb(1, 1, 1), 0, isBuiltIn = true)
    )

    val curatedProfiles: List<ColorPreset> = listOf(
        ColorPreset("p_ps4", "PlayStation Classic", AndroidColor.rgb(0, 64, 255), 90, EffectMode.STATIC, isBuiltIn = true),
        ColorPreset("p_cyberpunk", "Cyberpunk Duo", AndroidColor.rgb(0, 229, 255), 100, EffectMode.DUAL_PULSE, AndroidColor.rgb(255, 20, 147), 1.0f, true),
        ColorPreset("p_aurora", "Aurora Breath", AndroidColor.rgb(0, 255, 170), 85, EffectMode.BREATHING, speed = 0.7f, isBuiltIn = true),
        ColorPreset("p_rgb_flow", "Spectrum Wave", AndroidColor.rgb(255, 0, 128), 90, EffectMode.RAINBOW, speed = 0.9f, isBuiltIn = true),
        ColorPreset("p_esports", "Esports Crimson", AndroidColor.rgb(255, 16, 48), 100, EffectMode.BREATHING, speed = 1.4f, isBuiltIn = true),
        ColorPreset("p_battery", "Smart Battery", AndroidColor.rgb(0, 230, 118), 80, EffectMode.BATTERY_SYNC, speed = 1.0f, isBuiltIn = true),
        ColorPreset("p_night", "Stealth Night", AndroidColor.rgb(1, 1, 1), 0, EffectMode.STATIC, isBuiltIn = true),
        ColorPreset("p_amber", "Warm Amber", AndroidColor.rgb(255, 155, 20), 65, EffectMode.STATIC, isBuiltIn = true)
    )
}

class Ds4Preferences(context: Context) {
    private val prefs: SharedPreferences =
        (context.applicationContext ?: context).getSharedPreferences(Ds4LightService.PREFS, Context.MODE_PRIVATE)

    var baseColor: Int
        get() = prefs.getInt(Ds4LightService.PREF_BASE_COLOR, AndroidColor.rgb(0, 102, 255))
        set(value) { prefs.edit().putInt(Ds4LightService.PREF_BASE_COLOR, value).apply() }

    var secondaryColor: Int
        get() = prefs.getInt(Ds4LightService.PREF_SECONDARY_COLOR, AndroidColor.rgb(255, 32, 160))
        set(value) { prefs.edit().putInt(Ds4LightService.PREF_SECONDARY_COLOR, value).apply() }

    var brightness: Int
        get() = prefs.getInt(Ds4LightService.PREF_BRIGHTNESS, 100).coerceIn(0, 100)
        set(value) { prefs.edit().putInt(Ds4LightService.PREF_BRIGHTNESS, value.coerceIn(0, 100)).apply() }

    var effectMode: EffectMode
        get() = EffectMode.fromKey(prefs.getString(Ds4LightService.PREF_EFFECT_MODE, EffectMode.STATIC.serviceKey))
        set(value) { prefs.edit().putString(Ds4LightService.PREF_EFFECT_MODE, value.serviceKey).apply() }

    var effectSpeed: Float
        get() = prefs.getFloat(Ds4LightService.PREF_EFFECT_SPEED, 1.0f).coerceIn(0.25f, 3.0f)
        set(value) { prefs.edit().putFloat(Ds4LightService.PREF_EFFECT_SPEED, value.coerceIn(0.25f, 3.0f)).apply() }

    var allowPureBlack: Boolean
        get() = prefs.getBoolean(Ds4LightService.PREF_ALLOW_PURE_BLACK, false)
        set(value) {
            Ds4ColorMath.setAllowPureBlack(value)
            prefs.edit().putBoolean(Ds4LightService.PREF_ALLOW_PURE_BLACK, value).apply()
        }

    var themeMode: ThemeMode
        get() = ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.AMOLED_NEON.key))
        set(value) { prefs.edit().putString(KEY_THEME_MODE, value.key).apply() }

    var language: AppLanguage
        get() = AppLanguage.fromKey(prefs.getString(KEY_LANGUAGE, AppLanguage.SYSTEM.key))
        set(value) { prefs.edit().putString(KEY_LANGUAGE, value.key).apply() }

    var autoStartOnApply: Boolean
        get() = prefs.getBoolean(KEY_AUTO_START, false)
        set(value) { prefs.edit().putBoolean(KEY_AUTO_START, value).apply() }

    fun loadNavBarConfig(): NavBarConfig {
        val raw = prefs.getString(KEY_NAV_BAR_CONFIG, null) ?: return NavBarConfig()
        return runCatching {
            val obj = JSONObject(raw)
            NavBarConfig(
                useDefault = obj.optBoolean("useDefault", true),
                heightDp = obj.optDouble("heightDp", NavBarConfig.DEFAULT_HEIGHT_DP.toDouble()).toFloat().coerceIn(50f, 88f),
                widthPercent = obj.optDouble("widthPercent", NavBarConfig.DEFAULT_WIDTH_PERCENT.toDouble()).toFloat().coerceIn(65f, 100f),
                bottomOffsetDp = obj.optDouble("bottomOffsetDp", NavBarConfig.DEFAULT_BOTTOM_OFFSET_DP.toDouble()).toFloat().coerceIn(0f, 48f),
                horizontalOffsetDp = obj.optDouble("horizontalOffsetDp", NavBarConfig.DEFAULT_HORIZONTAL_OFFSET_DP.toDouble()).toFloat().coerceIn(-36f, 36f),
                cornerRadiusDp = obj.optDouble("cornerRadiusDp", NavBarConfig.DEFAULT_CORNER_RADIUS_DP.toDouble()).toFloat().coerceIn(8f, 44f),
                borderWidthDp = obj.optDouble("borderWidthDp", NavBarConfig.DEFAULT_BORDER_WIDTH_DP.toDouble()).toFloat().coerceIn(0f, 3.5f),
                bgAlpha = obj.optDouble("bgAlpha", NavBarConfig.DEFAULT_BG_ALPHA.toDouble()).toFloat().coerceIn(0.35f, 1.0f),
                bgColorArgb = obj.optInt("bgColorArgb", NavBarConfig.COLOR_DEFAULT),
                accentColorArgb = obj.optInt("accentColorArgb", NavBarConfig.COLOR_DEFAULT),
                iconScale = obj.optDouble("iconScale", NavBarConfig.DEFAULT_ICON_SCALE.toDouble()).toFloat().coerceIn(0.8f, 1.35f),
                showLabels = obj.optBoolean("showLabels", true)
            )
        }.getOrDefault(NavBarConfig())
    }

    fun saveNavBarConfig(config: NavBarConfig) {
        val obj = JSONObject().apply {
            put("useDefault", config.useDefault)
            put("heightDp", config.heightDp.toDouble())
            put("widthPercent", config.widthPercent.toDouble())
            put("bottomOffsetDp", config.bottomOffsetDp.toDouble())
            put("horizontalOffsetDp", config.horizontalOffsetDp.toDouble())
            put("cornerRadiusDp", config.cornerRadiusDp.toDouble())
            put("borderWidthDp", config.borderWidthDp.toDouble())
            put("bgAlpha", config.bgAlpha.toDouble())
            put("bgColorArgb", config.bgColorArgb)
            put("accentColorArgb", config.accentColorArgb)
            put("iconScale", config.iconScale.toDouble())
            put("showLabels", config.showLabels)
        }
        prefs.edit().putString(KEY_NAV_BAR_CONFIG, obj.toString()).apply()
    }

    fun saveLastColor(effectiveColor: Int) {
        prefs.edit().putInt(Ds4LightService.PREF_COLOR, Ds4ColorMath.enforceMinRgb(effectiveColor)).apply()
    }

    fun loadRecentColors(): List<Int> {
        val raw = prefs.getString(KEY_RECENT_COLORS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    add(Ds4ColorMath.enforceMinRgb(arr.getInt(i)))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun pushRecentColor(color: Int): List<Int> {
        val safe = Ds4ColorMath.enforceMinRgb(color)
        val updated = (listOf(safe) + loadRecentColors().filter { it != safe }).take(10)
        val arr = JSONArray()
        updated.forEach { arr.put(it) }
        prefs.edit().putString(KEY_RECENT_COLORS, arr.toString()).apply()
        return updated
    }

    fun loadCustomPresets(): List<ColorPreset> {
        val raw = prefs.getString(KEY_CUSTOM_PRESETS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        ColorPreset(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            name = obj.optString("name", "Preset"),
                            baseColor = obj.optInt("baseColor", AndroidColor.rgb(0, 102, 255)),
                            brightness = obj.optInt("brightness", 100).coerceIn(0, 100),
                            effectMode = EffectMode.fromKey(obj.optString("effectMode", EffectMode.STATIC.serviceKey)),
                            secondaryColor = obj.optInt("secondaryColor", AndroidColor.rgb(255, 32, 160)),
                            speed = obj.optDouble("speed", 1.0).toFloat().coerceIn(0.25f, 3.0f),
                            isBuiltIn = false
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomPresets(presets: List<ColorPreset>) {
        val arr = JSONArray()
        presets.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("baseColor", p.baseColor)
                    put("brightness", p.brightness)
                    put("effectMode", p.effectMode.serviceKey)
                    put("secondaryColor", p.secondaryColor)
                    put("speed", p.speed.toDouble())
                }
            )
        }
        prefs.edit().putString(KEY_CUSTOM_PRESETS, arr.toString()).apply()
    }

    companion object {
        private const val KEY_THEME_MODE = "ui_theme_mode"
        private const val KEY_LANGUAGE = "ui_language"
        private const val KEY_AUTO_START = "ui_auto_start_on_apply"
        private const val KEY_RECENT_COLORS = "ui_recent_colors"
        private const val KEY_CUSTOM_PRESETS = "ui_custom_presets"
        private const val KEY_NAV_BAR_CONFIG = "ui_nav_bar_config"
    }
}
