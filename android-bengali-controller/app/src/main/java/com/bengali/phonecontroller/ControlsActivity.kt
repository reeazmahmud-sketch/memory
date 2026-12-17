package com.bengali.phonecontroller

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import com.google.android.material.slider.Slider

class ControlsActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView
    private lateinit var sliderBrightness: Slider
    private lateinit var sliderVolume: Slider
    private lateinit var tvWifiState: TextView
    private lateinit var tvBtState: TextView
    private lateinit var btnWifi: Button
    private lateinit var btnBt: Button
    private lateinit var btnWriteSettings: Button

    private val audioManager by lazy { getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_controls)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)
        sliderBrightness = findViewById(R.id.sliderBrightness)
        sliderVolume = findViewById(R.id.sliderVolume)
        tvWifiState = findViewById(R.id.tvWifiState)
        tvBtState = findViewById(R.id.tvBtState)
        btnWifi = findViewById(R.id.btnWifi)
        btnBt = findViewById(R.id.btnBluetooth)
        btnWriteSettings = findViewById(R.id.btnWriteSettings)

        setupMicButton(micBtn, statusText)

        btnWifi.setOnClickListener { openWifiSettings() }
        btnBt.setOnClickListener { toggleBluetooth() }
        btnWriteSettings.setOnClickListener { openBrightnessSettings() }

        sliderVolume.addOnChangeListener { _, value, fromUser ->
            if (fromUser) setVolume(value.toInt())
        }

        sliderBrightness.addOnChangeListener { _, value, fromUser ->
            if (fromUser) trySetBrightness(value.toInt())
        }

        loadCurrentValues()
        tts.speak("${getString(R.string.controls_title)}। ওয়াইফাই বা ব্লুটুথ বলুন।")
    }

    private fun loadCurrentValues() {
        // Volume
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        sliderVolume.valueTo = maxVol.toFloat()
        sliderVolume.value = curVol.toFloat()

        // Brightness
        try {
            val brightness = Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS)
            sliderBrightness.value = brightness.toFloat()
        } catch (_: Exception) {}

        // WiFi state
        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        tvWifiState.text = "${getString(R.string.ctrl_wifi)}: " +
            if (wifiManager.isWifiEnabled) getString(R.string.label_on) else getString(R.string.label_off)

        // Bluetooth
        val btManager = getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val bt = btManager?.adapter
        tvBtState.text = "${getString(R.string.ctrl_bluetooth)}: " +
            if (bt?.isEnabled == true) getString(R.string.label_on) else getString(R.string.label_off)
    }

    private fun openWifiSettings() {
        tts.speak("ওয়াইফাই সেটিংস খুলছে")
        startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    @Suppress("DEPRECATION")
    private fun toggleBluetooth() {
        val btManager = getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val bt = btManager?.adapter
        if (bt == null) {
            tts.speak("ব্লুটুথ পাওয়া যাচ্ছে না")
            return
        }
        if (bt.isEnabled) {
            bt.disable()
            tts.speak(getString(R.string.tts_bt_off))
            tvBtState.text = "${getString(R.string.ctrl_bluetooth)}: ${getString(R.string.label_off)}"
        } else {
            bt.enable()
            tts.speak(getString(R.string.tts_bt_on))
            tvBtState.text = "${getString(R.string.ctrl_bluetooth)}: ${getString(R.string.label_on)}"
        }
    }

    private fun openBrightnessSettings() {
        if (!Settings.System.canWrite(this)) {
            tts.speak("উজ্জ্বলতা পরিবর্তনের অনুমতি দিন")
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:$packageName"))
            startActivity(intent)
        } else {
            tts.speak(getString(R.string.ctrl_brightness))
        }
    }

    private fun trySetBrightness(value: Int) {
        if (Settings.System.canWrite(this)) {
            Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
            val lp = window.attributes
            lp.screenBrightness = value / 255f
            window.attributes = lp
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
