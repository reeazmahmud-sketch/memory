package com.bengali.phonecontroller

import android.os.Bundle
import android.widget.*

/**
 * Add a contact. In voice_mode, the app asks for name and number by voice.
 */
class AddContactActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView
    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var btnSave: Button

    private enum class VoiceStep { IDLE, AWAITING_NAME, AWAITING_NUMBER, CONFIRM }
    private var step = VoiceStep.IDLE
    private var pendingName = ""
    private var pendingPhone = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_contact)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)
        etName = findViewById(R.id.etName)
        etPhone = findViewById(R.id.etPhone)
        btnSave = findViewById(R.id.btnSave)

        setupMicButton(micBtn, statusText)

        btnSave.setOnClickListener { saveContact() }

        val voiceMode = intent.getBooleanExtra("voice_mode", false)
        if (voiceMode) {
            step = VoiceStep.AWAITING_NAME
            tts.speak(getString(R.string.tts_say_name)) { startListening(statusText) }
        } else {
            tts.speak("নতুন পরিচিতি। নাম ও নম্বর লিখুন বা মাইকে বলুন।")
        }
    }

    override fun onVoiceResult(spokenText: String) {
        when (step) {
            VoiceStep.AWAITING_NAME -> {
                pendingName = spokenText.trim()
                etName.setText(pendingName)
                step = VoiceStep.AWAITING_NUMBER
                tts.speak("${getString(R.string.tts_say_number)}") { startListening(statusText) }
            }
            VoiceStep.AWAITING_NUMBER -> {
                // Convert spoken digits to numeric string
                pendingPhone = extractDigits(spokenText)
                etPhone.setText(pendingPhone)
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
                val cmd = VoiceCommandProcessor.parse(spokenText)
                handleGlobalCommand(cmd, spokenText)
            }
        }
    }

    private fun saveContact() {
        val name = etName.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        if (name.isBlank() || phone.isBlank()) {
            tts.speak("নাম ও নম্বর দিন")
            return
        }
        val success = ContactsHelper.saveContact(this, name, phone)
        if (success) {
            tts.speak("${getString(R.string.tts_name_saved_as)} $name")
            finish()
        } else {
            tts.speak("সংরক্ষণ করা যায়নি")
        }
    }

    private fun extractDigits(text: String): String {
        // Bengali digit to ASCII conversion
        val digitMap = mapOf(
            '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
            '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
        )
        return text.map { digitMap[it] ?: it }.joinToString("").filter { it.isDigit() || it == '+' }
    }
}
