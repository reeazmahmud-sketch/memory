package com.bengali.phonecontroller

import android.os.Bundle
import android.widget.*

class AddContactActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView
    private lateinit var tvName: TextView
    private lateinit var tvPhone: TextView

    private enum class VoiceStep { IDLE, AWAITING_NAME, AWAITING_NUMBER, CONFIRM }
    private var step = VoiceStep.IDLE
    private var pendingName = ""
    private var pendingPhone = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_contact)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)
        tvName = findViewById(R.id.tvNameValue)
        tvPhone = findViewById(R.id.tvNumberValue)

        setupMicButton(micBtn, statusText)

        val voiceMode = intent.getBooleanExtra("voice_mode", false)
        if (voiceMode) {
            step = VoiceStep.AWAITING_NAME
            tts.speak(getString(R.string.tts_say_name)) { startListening(statusText) }
        } else {
            step = VoiceStep.AWAITING_NAME
            tts.speak("নতুন পরিচিতি। মাইকে চেপে নাম বলুন।")
        }
    }

    override fun onVoiceResult(spokenText: String) {
        when (step) {
            VoiceStep.AWAITING_NAME -> {
                pendingName = spokenText.trim()
                tvName.text = pendingName
                step = VoiceStep.AWAITING_NUMBER
                tts.speak(getString(R.string.tts_say_number)) { startListening(statusText) }
            }
            VoiceStep.AWAITING_NUMBER -> {
                pendingPhone = extractDigits(spokenText)
                tvPhone.text = pendingPhone
                step = VoiceStep.CONFIRM
                tts.speak("নাম: $pendingName। নম্বর: $pendingPhone। সংরক্ষণ করবো?") {
                    startListening(statusText)
                }
            }
            VoiceStep.CONFIRM -> {
                val cmd = VoiceCommandProcessor.parse(spokenText)
                if (cmd is VoiceCommandProcessor.VoiceCommand.Yes) {
                    saveContact()
                } else {
                    step = VoiceStep.IDLE
                    tts.speak(getString(R.string.tts_cancelled))
                }
            }
            VoiceStep.IDLE -> {
                handleGlobalCommand(VoiceCommandProcessor.parse(spokenText), spokenText)
            }
        }
    }

    private fun saveContact() {
        if (pendingName.isBlank() || pendingPhone.isBlank()) {
            tts.speak("নাম ও নম্বর দিন")
            return
        }
        val success = ContactsHelper.saveContact(this, pendingName, pendingPhone)
        if (success) {
            tts.speak("${getString(R.string.tts_name_saved_as)} $pendingName")
            finish()
        } else {
            tts.speak("সংরক্ষণ করা যায়নি")
        }
    }

    private fun extractDigits(text: String): String {
        val digitMap = mapOf(
            '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
            '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
        )
        return text.map { digitMap[it] ?: it }.joinToString("").filter { it.isDigit() || it == '+' }
    }
}
