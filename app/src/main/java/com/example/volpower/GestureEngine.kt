package com.example.volpower

import android.media.AudioManager
import android.os.Handler
import android.view.ViewConfiguration

/**
 * Turns raw "key down / key up" events into single, double and long press gestures
 * and runs the action the user mapped to each of them.
 * key is "up" or "down".
 */
class GestureEngine(
    private val handler: Handler,
    private val prefs: () -> Prefs,
    private val perform: (Action, Int) -> Unit
) {
    private class KeyState {
        var longFired = false
        var repeated = false
        var longRunnable: Runnable? = null
        var pendingSingle: Runnable? = null
    }

    private val states = mapOf("up" to KeyState(), "down" to KeyState())
    private val doublePressWindowMs = 300L

    private fun direction(key: String) =
        if (key == "up") AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER

    fun onDown(key: String, isRepeat: Boolean) {
        val long = prefs().get(key, Gesture.LONG)
        val state = states.getValue(key)
        val direction = direction(key)

        if (!isRepeat) {
            state.longFired = false
            state.repeated = false
            state.longRunnable?.let { handler.removeCallbacks(it) }
            state.longRunnable = null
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
    }

    fun onUp(key: String) {
        val p = prefs()
        val short = p.get(key, Gesture.SHORT)
        val double = p.get(key, Gesture.DOUBLE)
        val state = states.getValue(key)
        val direction = direction(key)

        state.longRunnable?.let { handler.removeCallbacks(it) }
        state.longRunnable = null
        if (state.longFired || state.repeated) return

        if (double == Action.VOLUME) {
            perform(short, direction)
            return
        }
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

    /** Forget a key that is still held (used when we lose track of it). */
    fun cancel(key: String) {
        val state = states.getValue(key)
        state.longRunnable?.let { handler.removeCallbacks(it) }
        state.longRunnable = null
    }
}
