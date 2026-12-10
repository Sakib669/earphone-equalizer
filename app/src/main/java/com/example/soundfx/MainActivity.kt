package com.example.soundfx

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.snackbar.Snackbar
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private val shizukuPermissionCode = 1001
    private lateinit var audioManager: AudioManager
    private var activeSessionId: Int = 0

    private lateinit var tvHeadphoneStatus: TextView
    private lateinit var tvButtonAssignmentSummary: TextView
    private lateinit var switchGlobalEq: MaterialSwitch

    private var selectedProfile: HeadphoneProfile = HeadphoneProfiles.presets.first()
    private var customBandsMb: ShortArray = selectedProfile.bandLevelsMb.clone()
    private var customBassStrength: Short = selectedProfile.bassBoostStrength
    private var customVirtualizerStrength: Short = selectedProfile.virtualizerStrength

    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            runOnUiThread { refreshHeadphoneStateAndEq() }
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            runOnUiThread { refreshHeadphoneStateAndEq() }
        }
    }

    private val playbackCallback = object : AudioManager.AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
            super.onPlaybackConfigChanged(configs)
            val activeConfig = configs?.firstOrNull { it.isActive } ?: return
            activeSessionId = extractSessionId(activeConfig)
            if (switchGlobalEq.isChecked && AudioEqController.getConnectedHeadphoneName(this@MainActivity) != null) {
                applyCurrentEq()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        tvHeadphoneStatus = findViewById(R.id.tvHeadphoneStatus)
        tvButtonAssignmentSummary = findViewById(R.id.tvButtonAssignmentSummary)
        switchGlobalEq = findViewById(R.id.switchGlobalEq)

        val btnOpenAccessibility = findViewById<Button>(R.id.btnOpenAccessibility)
        val btnRequestShizuku = findViewById<Button>(R.id.btnRequestShizuku)
        val rowAssignButtons = findViewById<LinearLayout>(R.id.rowAssignButtons)
        val rowEqualizer = findViewById<LinearLayout>(R.id.rowEqualizer)
        val rvProfiles = findViewById<RecyclerView>(R.id.rvHeadphoneProfiles)

        btnOpenAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        rowAssignButtons.setOnClickListener {
            showButtonAssignmentDialog()
        }

        btnRequestShizuku.setOnClickListener {
            if (Shizuku.isPreV11() || Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                Snackbar.make(it, "Shizuku permission already granted", Snackbar.LENGTH_SHORT).show()
            } else {
                Shizuku.requestPermission(shizukuPermissionCode)
            }
        }

        rowEqualizer.setOnClickListener {
            showEqualizerDialog()
        }

        switchGlobalEq.setOnCheckedChangeListener { view, isChecked ->
            if (isChecked) {
                val headphoneName = AudioEqController.getConnectedHeadphoneName(this)
                if (headphoneName == null) {
                    Snackbar.make(view, "Connect earphones/headphones to activate Sound Effects", Snackbar.LENGTH_SHORT).show()
                    AudioEqController.detachEq()
                } else {
                    applyCurrentEq()
                    Snackbar.make(view, "Sound Effects enabled for $headphoneName", Snackbar.LENGTH_SHORT).show()
                }
            } else {
                AudioEqController.detachEq()
                Snackbar.make(view, "Sound Effects disabled", Snackbar.LENGTH_SHORT).show()
            }
        }

        rvProfiles.layoutManager = GridLayoutManager(this, 2)
        rvProfiles.adapter = HeadphoneProfileAdapter(
            profiles = HeadphoneProfiles.presets,
            selectedId = selectedProfile.id
        ) { profile ->
            selectedProfile = profile
            customBandsMb = profile.bandLevelsMb.clone()
            customBassStrength = profile.bassBoostStrength
            customVirtualizerStrength = profile.virtualizerStrength
            if (switchGlobalEq.isChecked && AudioEqController.getConnectedHeadphoneName(this) != null) {
                applyCurrentEq()
            }
        }

        updateButtonSummary()
        refreshHeadphoneStateAndEq()
    }

    override fun onResume() {
        super.onResume()
        audioManager.registerAudioDeviceCallback(deviceCallback, null)
        audioManager.registerAudioPlaybackCallback(playbackCallback, null)
        refreshHeadphoneStateAndEq()
    }

    override fun onPause() {
        super.onPause()
        audioManager.unregisterAudioDeviceCallback(deviceCallback)
        audioManager.unregisterAudioPlaybackCallback(playbackCallback)
    }

    private fun refreshHeadphoneStateAndEq() {
        val headphoneName = AudioEqController.getConnectedHeadphoneName(this)
        if (headphoneName != null) {
            tvHeadphoneStatus.text = getString(R.string.headphone_status_connected, headphoneName)
            if (switchGlobalEq.isChecked) {
                applyCurrentEq()
            }
        } else {
            tvHeadphoneStatus.text = getString(R.string.headphone_status_disconnected)
            AudioEqController.detachEq()
        }
    }

    private fun applyCurrentEq() {
        AudioEqController.applyCustomEq(
            sessionId = activeSessionId,
            bandLevelsMb = customBandsMb,
            bassBoostStrength = customBassStrength,
            virtualizerStrength = customVirtualizerStrength
        )
    }

    private fun extractSessionId(config: AudioPlaybackConfiguration): Int {
        return try {
            val method = AudioPlaybackConfiguration::class.java.getMethod("getSessionId")
            (method.invoke(config) as? Int) ?: 0
        } catch (_: Exception) {
            0
        }
    }

    private fun showEqualizerDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_equalizer, null)
        val container = dialogView.findViewById<LinearLayout>(R.id.eqBandsContainer)
        val seekBass = dialogView.findViewById<SeekBar>(R.id.seekBassBoost)
        val seekVirt = dialogView.findViewById<SeekBar>(R.id.seekVirtualizer)

        val bands = customBandsMb.size
        for (i in 0 until bands) {
            val label = TextView(this).apply {
                val hz = AudioEqController.getCenterFreqHz(i)
                text = if (hz >= 1000) "${hz / 1000} kHz" else "$hz Hz"
            }
            val seek = SeekBar(this).apply {
                max = 3000
                progress = (customBandsMb[i] + 1500).coerceIn(0, 3000)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                        if (fromUser) customBandsMb[i] = (p - 1500).toShort()
                    }
                    override fun onStartTrackingTouch(sb: SeekBar?) {}
                    override fun onStopTrackingTouch(sb: SeekBar?) {}
                })
            }
            container.addView(label)
            container.addView(seek)
        }

        seekBass.progress = customBassStrength.toInt().coerceIn(0, 1000)
        seekBass.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                if (fromUser) customBassStrength = p.toShort()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        seekVirt.progress = customVirtualizerStrength.toInt().coerceIn(0, 1000)
        seekVirt.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                if (fromUser) customVirtualizerStrength = p.toShort()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        AlertDialog.Builder(this)
            .setTitle("Equalizer (${selectedProfile.name})")
            .setView(dialogView)
            .setPositiveButton("Apply") { _, _ ->
                if (switchGlobalEq.isChecked && AudioEqController.getConnectedHeadphoneName(this) != null) {
                    applyCurrentEq()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showButtonAssignmentDialog() {
        val options = arrayOf("Default Volume", "Next Track", "Previous Track", "Play / Pause")
        val prefs = getSharedPreferences(KeyRemapService.PREFS_NAME, Context.MODE_PRIVATE)
        var volUp = prefs.getInt(KeyRemapService.KEY_VOL_UP_ACTION, KeyRemapService.ACTION_NEXT_TRACK)

        AlertDialog.Builder(this)
            .setTitle("Volume Up Button Action")
            .setSingleChoiceItems(options, volUp) { _, which -> volUp = which }
            .setPositiveButton("Next") { _, _ ->
                var volDown = prefs.getInt(KeyRemapService.KEY_VOL_DOWN_ACTION, KeyRemapService.ACTION_PLAY_PAUSE)
                AlertDialog.Builder(this)
                    .setTitle("Volume Down Button Action")
                    .setSingleChoiceItems(options, volDown) { _, which -> volDown = which }
                    .setPositiveButton("Save") { _, _ ->
                        prefs.edit()
                            .putInt(KeyRemapService.KEY_VOL_UP_ACTION, volUp)
                            .putInt(KeyRemapService.KEY_VOL_DOWN_ACTION, volDown)
                            .apply()
                        updateButtonSummary()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateButtonSummary() {
        val labels = arrayOf("Default", "Next Track", "Previous Track", "Play/Pause")
        val prefs = getSharedPreferences(KeyRemapService.PREFS_NAME, Context.MODE_PRIVATE)
        val up = prefs.getInt(KeyRemapService.KEY_VOL_UP_ACTION, KeyRemapService.ACTION_NEXT_TRACK)
        val down = prefs.getInt(KeyRemapService.KEY_VOL_DOWN_ACTION, KeyRemapService.ACTION_PLAY_PAUSE)
        tvButtonAssignmentSummary.text = "Vol Up: ${labels.getOrElse(up) { "Default" }} • Vol Down: ${labels.getOrElse(down) { "Default" }}"
    }
}
