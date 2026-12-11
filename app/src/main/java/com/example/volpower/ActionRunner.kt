package com.example.volpower

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.media.AudioManager
import android.os.PowerManager

/** Executes an [Action]. Shared by the normal key path and the screen-off key path. */
class ActionRunner(private val service: AccessibilityService) {

    private val powerManager: PowerManager
        get() = service.getSystemService(Context.POWER_SERVICE) as PowerManager

    fun run(action: Action, direction: Int) {
        when (action) {
            Action.VOLUME -> adjustVolume(direction)
            Action.SCREEN_ON -> wakeScreen()
            Action.SCREEN_TOGGLE -> {
                if (powerManager.isInteractive) lockScreen() else wakeScreen()
            }
            else -> {
                val global = action.globalAction
                if (global != null) service.performGlobalAction(global)
            }
        }
    }

    private fun adjustVolume(direction: Int) {
        val audio = service.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audio.adjustSuggestedStreamVolume(
            direction,
            AudioManager.USE_DEFAULT_STREAM_TYPE,
            AudioManager.FLAG_SHOW_UI
        )
    }

    private fun lockScreen() {
        service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN)
    }

    /** Turns the screen on. A short wake lock is enough; the normal screen timeout takes over after it. */
    @Suppress("DEPRECATION")
    private fun wakeScreen() {
        val pm = powerManager
        if (pm.isInteractive) return
        val wl = pm.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                PowerManager.ACQUIRE_CAUSES_WAKEUP or
                PowerManager.ON_AFTER_RELEASE,
            "volpower:wake"
        )
        wl.acquire(5000L)
    }
}
