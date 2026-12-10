package com.example.volpower

import android.accessibilityservice.AccessibilityService

/**
 * globalAction == null means the action is handled by [ActionRunner] itself
 * (volume, screen on, screen toggle). Actions are saved by NAME, so the order
 * here only affects the order inside the spinners.
 */
enum class Action(val label: Int, val globalAction: Int? = null) {
    VOLUME(R.string.a_volume),
    LOCK_SCREEN(R.string.a_lock, AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN),
    SCREEN_ON(R.string.a_screen_on),
    SCREEN_TOGGLE(R.string.a_screen_toggle),
    POWER_DIALOG(R.string.a_power, AccessibilityService.GLOBAL_ACTION_POWER_DIALOG),
    SCREENSHOT(R.string.a_screenshot, AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT),
    HOME(R.string.a_home, AccessibilityService.GLOBAL_ACTION_HOME),
    BACK(R.string.a_back, AccessibilityService.GLOBAL_ACTION_BACK),
    RECENTS(R.string.a_recents, AccessibilityService.GLOBAL_ACTION_RECENTS),
    NOTIFICATIONS(R.string.a_notifications, AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS),
    QUICK_SETTINGS(R.string.a_quick, AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS)
}

enum class Gesture(val id: String, val label: Int) {
    SHORT("short", R.string.gesture_short),
    LONG("long", R.string.gesture_long),
    DOUBLE("double", R.string.gesture_double)
}
