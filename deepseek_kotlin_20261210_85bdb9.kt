package com.example.soundfx

import android.media.audiofx.Equalizer
import android.util.Log

object AudioEqController {

    private var currentEqualizer: Equalizer? = null

    // sessionId is required to attach the EQ to a specific app's audio stream
    fun applyGlobalEq(sessionId: Int, bassBoostLevel: Short) {
        try {
            // Release previous instance if it exists
            currentEqualizer?.release()
            
            // Create Equalizer attached to the specific audio session
            currentEqualizer = Equalizer(0, sessionId).apply {
                enabled = true
                val range = bandLevelRange
                if (range != null && numberOfBands > 0) {
                    // Set the lowest band (bass) to the desired level (in millibels)
                    setBandLevel(0, bassBoostLevel)
                }
            }
            Log.d("AudioEqController", "EQ applied to session: $sessionId")
        } catch (e: Exception) {
            Log.e("AudioEqController", "Failed to apply EQ", e)
        }
    }

    fun detachEq() {
        currentEqualizer?.enabled = false
        currentEqualizer?.release()
        currentEqualizer = null
    }
}