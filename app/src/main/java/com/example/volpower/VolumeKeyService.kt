package com.example.volpower

import android.accessibilityservice.AccessibilityService
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.ViewConfiguration
import android.view.accessibility.AccessibilityEvent

class VolumeKeyService : AccessibilityService() {

    private class KeyState {
        var longFired = false
        var repeated = false
        var longRunnable: Runnable? = null
        var pendingSingle: Runnable? = null
    }

    private val handler = Handler(Looper.getMainLooper())
    private val states = mapOf(
        KeyEvent.KEYCODE_VOLUME_UP to KeyState(),
        KeyEvent.KEYCODE_VOLUME_DOWN to KeyState()
    )
    private val doublePressWindowMs = 300L

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val key = when (event.keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> "up"
            KeyEvent.KEYCODE_VOLUME_DOWN -> "down"
            else -> return false
        }
        val prefs = Prefs(this)
        if (!prefs.enabled) return false

        val short = prefs.get(key, Gesture.SHORT)
        val long = prefs.get(key, Gesture.LONG)
        val double = prefs.get(key, Gesture.DOUBLE)
        // Nothing configured -> let the system handle the key normally.
        if (short == Action.VOLUME && long == Action.VOLUME && double == Action.VOLUME) return false

        val state = states.getValue(event.keyCode)
        val direction = if (key == "up") AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER

        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount == 0) {
                    state.longFired = false
                    state.repeated = false
                    if (long != Action.VOLUME) {
                        val r = Runnable {
                            state.longFired = true
                            perform(long, direction)
                        }
                        state.longRunnable = r
                        handler.postDelayed(r, ViewConfiguration.getLongPressTimeout().toLong())
                    }
                } else if (long == Action.VOLUME) {
                    // Holding the key keeps changing the volume.
                    state.repeated = true
                    perform(Action.VOLUME, direction)
                }
                return true
            }

            KeyEvent.ACTION_UP -> {
                state.longRunnable?.let { handler.removeCallbacks(it) }
                state.longRunnable = null
                if (state.longFired || state.repeated) return true

                if (double == Action.VOLUME) {
                    perform(short, direction)
                } else {
                    val pending = state.pendingSingle
                    if (pending != null) {
                        handler.removeCallbacks(pending)
                        state.pendingSingle = null
                        perform(double, direction)
                    } else {
                        val r = Runnable {
                            state.pendingSingle = null
                            perform(short, direction)
                        }
                        state.pendingSingle = r
                        handler.postDelayed(r, doublePressWindowMs)
                    }
                }
                return true
            }
        }
        return true
    }

    private fun perform(action: Action, direction: Int) {
        val global = action.globalAction
        if (global == null) {
            val audio = getSystemService(AUDIO_SERVICE) as AudioManager
            audio.adjustSuggestedStreamVolume(
                direction,
                AudioManager.USE_DEFAULT_STREAM_TYPE,
                AudioManager.FLAG_SHOW_UI
            )
        } else {
            performGlobalAction(global)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
