package com.example.soundfx

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.util.Log

object AudioEqController {

    private const val TAG = "AudioEqController"
    private var currentEqualizer: Equalizer? = null
    private var currentBassBoost: BassBoost? = null
    private var currentVirtualizer: Virtualizer? = null

    /**
     * Returns the connected headphone/earphone name, or null if only speaker/earpiece is active.
     */
    fun getConnectedHeadphoneName(context: Context): String? {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val headphoneTypes = setOf(
            AudioDeviceInfo.TYPE_WIRED_HEADSET,
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_USB_HEADSET,
            AudioDeviceInfo.TYPE_BLE_HEADSET
        )
        val device = outputs.firstOrNull { it.type in headphoneTypes } ?: return null
        return device.productName?.toString()?.takeIf { it.isNotBlank() } ?: "Headphones"
    }

    fun applyProfile(sessionId: Int, profile: HeadphoneProfile) {
        applyCustomEq(
            sessionId = sessionId,
            bandLevelsMb = profile.bandLevelsMb,
            bassBoostStrength = profile.bassBoostStrength,
            virtualizerStrength = profile.virtualizerStrength
        )
    }

    fun applyCustomEq(
        sessionId: Int,
        bandLevelsMb: ShortArray,
        bassBoostStrength: Short,
        virtualizerStrength: Short
    ) {
        try {
            detachEq()

            currentEqualizer = Equalizer(0, sessionId).apply {
                enabled = true
                val range = bandLevelRange
                val bands = numberOfBands.toInt()
                if (range != null && bands > 0) {
                    val minMb = range[0]
                    val maxMb = range[1]
                    for (i in 0 until minOf(bands, bandLevelsMb.size)) {
                        val clamped = bandLevelsMb[i].coerceIn(minMb, maxMb)
                        setBandLevel(i.toShort(), clamped)
                    }
                }
            }

            currentBassBoost = BassBoost(0, sessionId).apply {
                if (strengthSupported) {
                    enabled = bassBoostStrength > 0
                    setStrength(bassBoostStrength.coerceIn(0, 1000))
                }
            }

            currentVirtualizer = Virtualizer(0, sessionId).apply {
                if (strengthSupported) {
                    enabled = virtualizerStrength > 0
                    setStrength(virtualizerStrength.coerceIn(0, 1000))
                }
            }

            Log.d(TAG, "EQ applied to session: $sessionId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply EQ to session $sessionId", e)
        }
    }

    fun getBandCount(): Int = currentEqualizer?.numberOfBands?.toInt() ?: 5

    fun getCenterFreqHz(band: Int): Int {
        val eq = currentEqualizer ?: return when (band) {
            0 -> 60
            1 -> 230
            2 -> 910
            3 -> 3600
            else -> 14000
        }
        return eq.getCenterFreq(band.toShort()) / 1000
    }

    fun detachEq() {
        runCatching {
            currentEqualizer?.enabled = false
            currentEqualizer?.release()
        }
        runCatching {
            currentBassBoost?.enabled = false
            currentBassBoost?.release()
        }
        runCatching {
            currentVirtualizer?.enabled = false
            currentVirtualizer?.release()
        }
        currentEqualizer = null
        currentBassBoost = null
        currentVirtualizer = null
    }
}
