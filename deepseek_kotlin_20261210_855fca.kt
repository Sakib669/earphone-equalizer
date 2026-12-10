package com.example.soundfx

import android.accessibilityservice.AccessibilityService
import android.media.AudioManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class KeyRemapService : AccessibilityService() {

    private var volumeDownPressed = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        // Only listen to Volume Keys
        if (event.keyCode != KeyEvent.KEYCODE_VOLUME_UP && event.keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return super.onKeyEvent(event)
        }

        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> {
                    // Remap: Vol Up -> Next Track
                    sendMediaCommand(KeyEvent.KEYCODE_MEDIA_NEXT)
                    return true // Return true consumes the event (System volume won't change)
                }
                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    volumeDownPressed = true
                    return true
                }
            }
        } else if (event.action == KeyEvent.ACTION_UP) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> return true
                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    if (volumeDownPressed) {
                        // Remap: Vol Down -> Play/Pause
                        sendMediaCommand(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                        volumeDownPressed = false
                    }
                    return true
                }
            }
        }
        return super.onKeyEvent(event)
    }

    private fun sendMediaCommand(keyCode: Int) {
        try {
            val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
            audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}