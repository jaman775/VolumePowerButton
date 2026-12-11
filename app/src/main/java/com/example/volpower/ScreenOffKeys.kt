package com.example.volpower

import android.content.Context
import android.media.VolumeProvider
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Handler

/**
 * While the screen is off, Android sends volume keys to the active media session
 * instead of to any window. An accessibility service usually can't see those keys,
 * so we register a tiny "remote volume" media session. Its VolumeProvider receives:
 *   direction > 0  -> Volume Up pressed
 *   direction < 0  -> Volume Down pressed
 *   direction == 0 -> key released
 *
 * The session must only exist while the screen is off, otherwise it would steal
 * the volume keys from the normal volume control.
 */
class ScreenOffKeys(
    private val context: Context,
    private val handler: Handler,
    private val onKey: (Int) -> Unit
) {
    private var session: MediaSession? = null

    fun start() {
        if (session != null) return
        try {
            val s = MediaSession(context, "VolumePowerScreenOff")
            // A callback is required for the provider callbacks to be delivered; run it on the main thread.
            s.setCallback(object : MediaSession.Callback() {}, handler)
            s.setPlaybackToRemote(
                object : VolumeProvider(VolumeProvider.VOLUME_CONTROL_RELATIVE, 100, 50) {
                    override fun onAdjustVolume(direction: Int) {
                        handler.post { onKey(direction) }
                    }
                }
            )
            s.setPlaybackState(
                PlaybackState.Builder()
                    .setState(PlaybackState.STATE_PLAYING, PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1f)
                    .build()
            )
            s.isActive = true
            session = s
        } catch (e: Exception) {
            session = null
        }
    }

    fun stop() {
        val s = session ?: return
        session = null
        try {
            s.isActive = false
            s.release()
        } catch (e: Exception) {
            // ignore
        }
    }
}
