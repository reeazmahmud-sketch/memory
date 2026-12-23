package com.bengali.phonecontroller

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class ControlsActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView
    private lateinit var seekBrightness: SeekBar
    private lateinit var seekVolume: SeekBar
    private lateinit var seekVoiceTimeout: SeekBar
    private lateinit var tvTimeoutLabel: TextView
    private lateinit var switchWifi: Switch
    private lateinit var switchBt: Switch
    private lateinit var switchWakeWord: Switch

    private val audioManager by lazy { getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_controls)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)
        seekBrightness = findViewById(R.id.seekBrightness)
        seekVolume = findViewById(R.id.seekVolume)
        seekVoiceTimeout = findViewById(R.id.seekVoiceTimeout)
        tvTimeoutLabel = findViewById(R.id.tvTimeoutLabel)
        switchWifi = findViewById(R.id.switchWifi)
        switchBt = findViewById(R.id.switchBluetooth)
        switchWakeWord = findViewById(R.id.switchWakeWord)

        setupMicButton(micBtn, statusText)

        switchWakeWord.isChecked = AloPrefs.isWakeWordEnabled(this)
        switchWakeWord.setOnCheckedChangeListener { _, checked ->
            AloPrefs.setWakeWordEnabled(this, checked)
            tts.speak(if (checked) "ওয়েক ওয়ার্ড চালু" else "ওয়েক ওয়ার্ড বন্ধ")
        }

        val savedTimeout = AloPrefs.getVoiceTimeoutMs(this)
        val seekProgress = ((savedTimeout / 1000L) - 5).coerceIn(0, 25).toInt()
        seekVoiceTimeout.progress = seekProgress
        tvTimeoutLabel.text = "${savedTimeout / 1000}s"

        seekVoiceTimeout.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val secs = progress + 5
                tvTimeoutLabel.text = "${secs}s"
                if (fromUser) AloPrefs.setVoiceTimeoutMs(this@ControlsActivity, secs * 1000L)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        switchWifi.setOnCheckedChangeListener { _, _ -> openWifiSettings() }
        switchBt.setOnCheckedChangeListener { _, _ -> toggleBluetooth() }

        seekVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) setVolume(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        seekBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) trySetBrightness(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        loadCurrentValues()
        tts.speak("${getString(R.string.controls_title)}। ওয়াইফাই বা ব্লুটুথ বলুন।")
    }

    private fun loadCurrentValues() {
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        seekVolume.progress = curVol

        try {
            val brightness = Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS)
            seekBrightness.progress = brightness
        } catch (_: Exception) {}

        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        switchWifi.isChecked = wifiManager.isWifiEnabled

        val btManager = getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        switchBt.isChecked = btManager?.adapter?.isEnabled == true
    }

    private fun openWifiSettings() {
        tts.speak("ওয়াইফাই সেটিংস খুলছে")
        startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    @Suppress("DEPRECATION")
    private fun toggleBluetooth() {
        val btManager = getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val bt = btManager?.adapter
        if (bt == null) { tts.speak("ব্লুটুথ পাওয়া যাচ্ছে না"); return }
        if (bt.isEnabled) {
            bt.disable()
            tts.speak(getString(R.string.tts_bt_off))
        } else {
            bt.enable()
            tts.speak(getString(R.string.tts_bt_on))
        }
    }

    private fun trySetBrightness(value: Int) {
        if (Settings.System.canWrite(this)) {
            Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
            val lp = window.attributes
            lp.screenBrightness = value / 255f
            window.attributes = lp
        } else {
            tts.speak("উজ্জ্বলতা পরিবর্তনের অনুমতি দিন")
            startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:$packageName")))
        }
    }

    private fun setVolume(value: Int) {
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, value, 0)
    }

    override fun onVoiceResult(spokenText: String) {
        val cmd = VoiceCommandProcessor.parse(spokenText)
        when (cmd) {
            is VoiceCommandProcessor.VoiceCommand.WifiOn,
            is VoiceCommandProcessor.VoiceCommand.WifiOff -> openWifiSettings()
            is VoiceCommandProcessor.VoiceCommand.BluetoothOn,
            is VoiceCommandProcessor.VoiceCommand.BluetoothOff -> toggleBluetooth()
            else -> handleGlobalCommand(cmd, spokenText)
        }
    }
}
