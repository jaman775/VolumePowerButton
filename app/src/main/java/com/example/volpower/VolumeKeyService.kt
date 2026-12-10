package com.example.volpower

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class VolumeKeyService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val runner = ActionRunner(this)
    private val engine = GestureEngine(handler, { Prefs(this) }) { action, direction ->
        runner.run(action, direction)
    }
    private val screenOffKeys = ScreenOffKeys(this, handler) { onScreenOffKey(it) }

    private var screenReceiver: BroadcastReceiver? = null
    private var heldKey: String? = null

    // ---------- Screen on: normal path (accessibility key filter) ----------

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val key = when (event.keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> "up"
            KeyEvent.KEYCODE_VOLUME_DOWN -> "down"
            else -> return false
        }
        val prefs = Prefs(this)
        if (!prefs.enabled) return false

        // Nothing configured for this key -> let the system handle it normally.
        val allDefault = Gesture.values().all { prefs.get(key, it) == Action.VOLUME }
        if (allDefault) return false

        when (event.action) {
            KeyEvent.ACTION_DOWN -> engine.onDown(key, event.repeatCount > 0)
            KeyEvent.ACTION_UP -> engine.onUp(key)
        }
        return true
    }

    // ---------- Screen off: media-session path ----------

    override fun onServiceConnected() {
        super.onServiceConnected()
        unregisterScreenReceiver()

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                when (intent.action) {
                    Intent.ACTION_SCREEN_OFF -> startScreenOffKeysIfWanted()
                    Intent.ACTION_SCREEN_ON -> stopScreenOffKeys()
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }
        screenReceiver = receiver

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (!pm.isInteractive) startScreenOffKeysIfWanted()
    }

    private fun startScreenOffKeysIfWanted() {
        val prefs = Prefs(this)
        if (prefs.enabled && prefs.screenOffEnabled && prefs.hasCustomActions()) {
            screenOffKeys.start()
        }
    }

    private fun stopScreenOffKeys() {
        screenOffKeys.stop()
        heldKey?.let { engine.cancel(it) }
        heldKey = null
    }

    /** direction: >0 Volume Up down, <0 Volume Down down, 0 key released. */
    private fun onScreenOffKey(direction: Int) {
        if (direction != 0) {
            val key = if (direction > 0) "up" else "down"
            val previous = heldKey
            if (previous == key) {
                engine.onDown(key, true)
            } else {
                previous?.let { engine.cancel(it) }
                heldKey = key
                engine.onDown(key, false)
            }
        } else {
            heldKey?.let { engine.onUp(it) }
            heldKey = null
        }
    }

    private fun unregisterScreenReceiver() {
        screenReceiver?.let {
            try { unregisterReceiver(it) } catch (e: Exception) { /* already gone */ }
        }
        screenReceiver = null
    }

    override fun onUnbind(intent: Intent?): Boolean {
        unregisterScreenReceiver()
        stopScreenOffKeys()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        unregisterScreenReceiver()
        stopScreenOffKeys()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
