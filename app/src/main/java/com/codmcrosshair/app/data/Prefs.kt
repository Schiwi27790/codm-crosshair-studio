package com.codmcrosshair.app.data

import android.content.Context
import android.content.SharedPreferences
import com.codmcrosshair.app.model.CrosshairConfig
import com.codmcrosshair.app.model.CrosshairShape
import com.codmcrosshair.app.model.Presets
import com.codmcrosshair.app.model.normalizeCustomPattern

/**
 * Tiny SharedPreferences store. It is read by both the Compose UI and the overlay
 * service, which keeps the overlay in sync with the Studio without a database.
 */
object Prefs {
    private const val FILE = "crosshair_studio_prefs"
    private const val KEY_ACTIVE_PRESET = "active_preset"
    private const val KEY_LIQUID_GLASS = "liquid_glass"
    private const val KEY_AUTO_UPDATE = "auto_update"
    private const val KEY_LAST_UPDATE_CHECK = "last_update_check"

    private fun sp(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun loadConfig(context: Context): CrosshairConfig {
        val p = sp(context)
        val defaults = CrosshairConfig()
        val shapeName = p.getString("shape", null)
        return CrosshairConfig(
            shape = CrosshairShape.entries.firstOrNull { it.name == shapeName } ?: defaults.shape,
            color = p.getInt("color", defaults.color),
            size = p.getFloat("size", defaults.size),
            thickness = p.getFloat("thickness", defaults.thickness),
            gap = p.getFloat("gap", defaults.gap),
            dotSize = p.getFloat("dot_size", defaults.dotSize),
            outline = p.getBoolean("outline", defaults.outline),
            opacity = p.getFloat("opacity", defaults.opacity),
            offsetX = p.getFloat("offset_x", defaults.offsetX),
            offsetY = p.getFloat("offset_y", defaults.offsetY),
            customPattern = normalizeCustomPattern(p.getString("custom_pattern", null))
        )
    }

    fun saveConfig(context: Context, config: CrosshairConfig) {
        sp(context).edit()
            .putString("shape", config.shape.name)
            .putInt("color", config.color)
            .putFloat("size", config.size)
            .putFloat("thickness", config.thickness)
            .putFloat("gap", config.gap)
            .putFloat("dot_size", config.dotSize)
            .putBoolean("outline", config.outline)
            .putFloat("opacity", config.opacity)
            .putFloat("offset_x", config.offsetX)
            .putFloat("offset_y", config.offsetY)
            .putString("custom_pattern", normalizeCustomPattern(config.customPattern))
            .apply()
    }

    /**
     * Saves the crosshair and the equipped preset id in a single SharedPreferences edit.
     * One apply() instead of two means fewer disk writes while dragging studio sliders.
     */
    fun saveLoadout(context: Context, config: CrosshairConfig, presetId: String?) {
        sp(context).edit()
            .putString("shape", config.shape.name)
            .putInt("color", config.color)
            .putFloat("size", config.size)
            .putFloat("thickness", config.thickness)
            .putFloat("gap", config.gap)
            .putFloat("dot_size", config.dotSize)
            .putBoolean("outline", config.outline)
            .putFloat("opacity", config.opacity)
            .putFloat("offset_x", config.offsetX)
            .putFloat("offset_y", config.offsetY)
            .putString("custom_pattern", normalizeCustomPattern(config.customPattern))
            .putString(KEY_ACTIVE_PRESET, presetId.orEmpty())
            .apply()
    }

    fun loadLiquidGlass(context: Context): Boolean =
        sp(context).getBoolean(KEY_LIQUID_GLASS, true)

    fun saveLiquidGlass(context: Context, enabled: Boolean) {
        sp(context).edit().putBoolean(KEY_LIQUID_GLASS, enabled).apply()
    }

    fun loadAutoUpdate(context: Context): Boolean =
        sp(context).getBoolean(KEY_AUTO_UPDATE, true)

    fun saveAutoUpdate(context: Context, enabled: Boolean) {
        sp(context).edit().putBoolean(KEY_AUTO_UPDATE, enabled).apply()
    }

    fun loadLastUpdateCheck(context: Context): Long =
        sp(context).getLong(KEY_LAST_UPDATE_CHECK, 0L)

    fun saveLastUpdateCheck(context: Context, timestamp: Long) {
        sp(context).edit().putLong(KEY_LAST_UPDATE_CHECK, timestamp).apply()
    }

    /**
     * Returns the id of the equipped preset, or null when the user has a custom build.
     * On a fresh install the first preset is returned so the home screen has a name.
     */
    fun loadActivePreset(context: Context): String? {
        val p = sp(context)
        if (!p.contains(KEY_ACTIVE_PRESET)) return Presets.default.id
        return p.getString(KEY_ACTIVE_PRESET, null)?.takeIf { it.isNotEmpty() }
    }

    fun saveActivePreset(context: Context, id: String?) {
        val editor = sp(context).edit()
        if (id == null) editor.putString(KEY_ACTIVE_PRESET, "") else editor.putString(KEY_ACTIVE_PRESET, id)
        editor.apply()
    }
}
