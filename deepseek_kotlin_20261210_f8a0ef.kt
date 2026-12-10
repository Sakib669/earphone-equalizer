package com.example.soundfx

import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private val shizukuPermissionCode = 1001
    private lateinit var audioManager: AudioManager
    private var activeSessionId: Int = 0

    // Listens for when apps start/stop playing audio
    private val playbackCallback = object : AudioManager.AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
            super.onPlaybackConfigChanged(configs)
            configs?.forEach { config ->
                if (config.isActive) {
                    activeSessionId = config.audioAttributes.usage // In a real app, you'd extract the actual session ID here using reflection/Shizuku
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager

        val btnOpenAccessibility = findViewById<Button>(R.id.btnOpenAccessibility)
        val btnRequestShizuku = findViewById<Button>(R.id.btnRequestShizuku)
        val switchGlobalEq = findViewById<Switch>(R.id.switchGlobalEq)

        // 1. Guide user to enable Accessibility (Button remapping)
        btnOpenAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        // 2. Request Shizuku Permission (System-level audio control)
        btnRequestShizuku.setOnClickListener {
            if (Shizuku.isPreV11() || Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                Snackbar.make(it, "Shizuku permission already granted", Snackbar.LENGTH_SHORT).show()
            } else {
                Shizuku.requestPermission(shizukuPermissionCode)
            }
        }

        // 3. Toggle Equalizer
        switchGlobalEq.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // Example: Boost bass by 500 millibels
                // Note: You must use Shizuku to properly retrieve the active session ID. 
                // For this example, we assume you have the activeSessionId.
                AudioEqController.applyGlobalEq(activeSessionId, 500)
                Snackbar.make(it, "Global EQ Enabled", Snackbar.LENGTH_SHORT).show()
            } else {
                AudioEqController.detachEq()
                Snackbar.make(it, "Global EQ Disabled", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Start listening for audio sessions
        audioManager.registerAudioPlaybackCallback(playbackCallback, null)
    }

    override fun onPause() {
        super.onPause()
        audioManager.unregisterAudioPlaybackCallback(playbackCallback)
    }
}