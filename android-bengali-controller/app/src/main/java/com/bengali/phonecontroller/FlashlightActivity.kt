package com.bengali.phonecontroller

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat

class FlashlightActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView
    private lateinit var flashSwitch: SwitchCompat
    private lateinit var sosSwitch: SwitchCompat
    private lateinit var tvFlashState: TextView

    private var sosRunning = false
    private val sosHandler = Handler(Looper.getMainLooper())
    private val sosPattern = longArrayOf(200, 200, 200, 200, 200, 400, 600, 200, 600, 200, 600, 400, 200, 200, 200, 200, 200)
    private var sosIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_flashlight)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)
        flashSwitch = findViewById(R.id.switchFlash)
        sosSwitch = findViewById(R.id.switchSOS)
        tvFlashState = findViewById(R.id.tvFlashState)

        setupMicButton(micBtn, statusText)

        if (!FlashlightHelper.hasFlash(this)) {
            Toast.makeText(this, getString(R.string.flashlight_no_flash), Toast.LENGTH_LONG).show()
            tts.speak(getString(R.string.flashlight_no_flash))
            flashSwitch.isEnabled = false
            sosSwitch.isEnabled = false
        }

        flashSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                FlashlightHelper.turnOn(this)
                tvFlashState.text = getString(R.string.flashlight_on)
                tts.speak(getString(R.string.tts_flashlight_on))
            } else {
                FlashlightHelper.turnOff(this)
                tvFlashState.text = getString(R.string.flashlight_off)
                tts.speak(getString(R.string.tts_flashlight_off))
            }
        }

        sosSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                startSOS()
                tts.speak(getString(R.string.tts_sos_on))
            } else {
                stopSOS()
                tts.speak(getString(R.string.tts_sos_off))
            }
        }

        // If launched from voice command to start SOS
        if (intent.getBooleanExtra("start_sos", false)) {
            sosSwitch.isChecked = true
        }

        tts.speak(getString(R.string.flashlight_title) + "। " +
                "টর্চ চালু করতে বলুন টর্চ চালু। বন্ধ করতে বলুন টর্চ বন্ধ।")
    }

    private fun startSOS() {
        sosRunning = true
        sosIndex = 0
        runSosStep()
    }

    private fun runSosStep() {
        if (!sosRunning) return
        val delay = sosPattern[sosIndex % sosPattern.size]
        val isFlashOn = sosIndex % 2 == 0
        if (isFlashOn) FlashlightHelper.turnOn(this) else FlashlightHelper.turnOff(this)
        sosIndex++
        sosHandler.postDelayed({ runSosStep() }, delay)
    }

    private fun stopSOS() {
        sosRunning = false
        sosHandler.removeCallbacksAndMessages(null)
        FlashlightHelper.turnOff(this)
        flashSwitch.isChecked = false
    }

    override fun onVoiceResult(spokenText: String) {
        val cmd = VoiceCommandProcessor.parse(spokenText)
        when (cmd) {
            is VoiceCommandProcessor.VoiceCommand.FlashlightOn -> {
                flashSwitch.isChecked = true
            }
            is VoiceCommandProcessor.VoiceCommand.FlashlightOff -> {
                flashSwitch.isChecked = false
                sosSwitch.isChecked = false
            }
            is VoiceCommandProcessor.VoiceCommand.FlashlightSOS -> {
                sosSwitch.isChecked = !sosSwitch.isChecked
            }
            else -> handleGlobalCommand(cmd, spokenText)
        }
    }

    override fun onDestroy() {
        stopSOS()
        super.onDestroy()
    }
}
