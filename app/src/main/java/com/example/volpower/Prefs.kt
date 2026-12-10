package com.example.volpower

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.applicationContext
        .getSharedPreferences("settings", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = sp.getBoolean("enabled", true)
        set(v) = sp.edit().putBoolean("enabled", v).apply()

    /** key: "up" or "down" */
    fun get(key: String, gesture: Gesture): Action {
        val name = sp.getString("${key}_${gesture.id}", Action.VOLUME.name)
        return runCatching { Action.valueOf(name!!) }.getOrDefault(Action.VOLUME)
    }

    fun set(key: String, gesture: Gesture, action: Action) {
        sp.edit().putString("${key}_${gesture.id}", action.name).apply()
    }
}
