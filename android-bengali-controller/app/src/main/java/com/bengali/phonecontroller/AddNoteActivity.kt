package com.bengali.phonecontroller

import android.os.Bundle
import android.widget.*

class AddNoteActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView
    private lateinit var tvTitle: TextView
    private lateinit var tvContent: TextView

    private enum class VoiceStep { IDLE, AWAITING_TITLE, AWAITING_CONTENT }
    private var step = VoiceStep.IDLE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_note)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)
        tvTitle = findViewById(R.id.tvTitleValue)
        tvContent = findViewById(R.id.tvContentValue)

        setupMicButton(micBtn, statusText)

        val voiceMode = intent.getBooleanExtra("voice_mode", false)
        if (voiceMode) {
            step = VoiceStep.AWAITING_TITLE
            tts.speak("নোটের শিরোনাম বলুন") { startListening(statusText) }
        } else {
            step = VoiceStep.AWAITING_TITLE
            tts.speak("নতুন নোট। মাইকে চেপে শিরোনাম বলুন।")
        }
    }

    override fun onVoiceResult(spokenText: String) {
        when (step) {
            VoiceStep.AWAITING_TITLE -> {
                tvTitle.text = spokenText.trim()
                step = VoiceStep.AWAITING_CONTENT
                tts.speak("নোটের বিষয়বস্তু বলুন") { startListening(statusText) }
            }
            VoiceStep.AWAITING_CONTENT -> {
                tvContent.text = spokenText.trim()
                step = VoiceStep.IDLE
                saveNote()
            }
            VoiceStep.IDLE -> {
                handleGlobalCommand(VoiceCommandProcessor.parse(spokenText), spokenText)
            }
        }
    }

    private fun saveNote() {
        val title = tvTitle.text.toString().trim().ifBlank { "নোট" }
        val content = tvContent.text.toString().trim()
        if (content.isBlank()) {
            tts.speak("বিষয়বস্তু খালি আছে")
            return
        }
        NotesActivity.addNote(this, title, content)
        tts.speak(getString(R.string.tts_note_saved))
        finish()
    }
}
