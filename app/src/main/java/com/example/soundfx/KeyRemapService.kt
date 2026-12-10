package com.example.soundfx

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.media.AudioManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class KeyRemapService : AccessibilityService() {

    companion object {
        const val PREFS_NAME = "soundfx_prefs"
        const val KEY_VOL_UP_ACTION = "vol_up_action"
        const val KEY_VOL_DOWN_ACTION = "vol_down_action"
        const val ACTION_DEFAULT = 0
        const val ACTION_NEXT_TRACK = 1
        const val ACTION_PREV_TRACK = 2
        const val ACTION_PLAY_PAUSE = 3
    }

    private var volumeDownPressed = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_VOLUME_UP && event.keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return super.onKeyEvent(event)
        }

        // Only remap when earphones/headphones are connected
        if (AudioEqController.getConnectedHeadphoneName(this) == null) {
            return super.onKeyEvent(event)
        }

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val volUpAction = prefs.getInt(KEY_VOL_UP_ACTION, ACTION_NEXT_TRACK)
        val volDownAction = prefs.getInt(KEY_VOL_DOWN_ACTION, ACTION_PLAY_PAUSE)

        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> {
                    if (volUpAction == ACTION_DEFAULT) return super.onKeyEvent(event)
                    dispatchAction(volUpAction)
                    return true
                }
                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    if (volDownAction == ACTION_DEFAULT) return super.onKeyEvent(event)
                    volumeDownPressed = true
                    return true
                }
            }
        } else if (event.action == KeyEvent.ACTION_UP) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> {
                    if (volUpAction != ACTION_DEFAULT) return true
                }
                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    if (volDownAction != ACTION_DEFAULT) {
                        if (volumeDownPressed) {
                            dispatchAction(volDownAction)
                            volumeDownPressed = false
                        }
                        return true
                    }
                }
            }
        }
        return super.onKeyEvent(event)
    }

    private fun dispatchAction(action: Int) {
        val keyCode = when (action) {
            ACTION_NEXT_TRACK -> KeyEvent.KEYCODE_MEDIA_NEXT
            ACTION_PREV_TRACK -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            ACTION_PLAY_PAUSE -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
            else -> return
        }
        try {
            val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
            audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
