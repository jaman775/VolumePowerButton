package com.example.volpower

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.applicationContext
        .getSharedPreferences("settings", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = sp.getBoolean("enabled", true)
        set(v) = sp.edit().putBoolean("enabled", v).apply()

    /** Also react to the volume keys while the screen is off (needed for "Screen on"). */
    var screenOffEnabled: Boolean
        get() = sp.getBoolean("screen_off_enabled", true)
        set(v) = sp.edit().putBoolean("screen_off_enabled", v).apply()

    /** key: "up" or "down" */
    fun get(key: String, gesture: Gesture): Action {
        val name = sp.getString("${key}_${gesture.id}", Action.VOLUME.name)
        return runCatching { Action.valueOf(name!!) }.getOrDefault(Action.VOLUME)
    }

    fun set(key: String, gesture: Gesture, action: Action) {
        sp.edit().putString("${key}_${gesture.id}", action.name).apply()
    }

    /** True if at least one key/gesture is mapped to something other than the default volume. */
    fun hasCustomActions(): Boolean =
        listOf("up", "down").any { k -> Gesture.values().any { g -> get(k, g) != Action.VOLUME } }
}
