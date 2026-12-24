package com.bengali.phonecontroller

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

/**
 * Base activity that all screens extend.
 * Provides Bengali TTS + Speech Recognition + floating mic button.
 */
abstract class BaseVoiceActivity : AppCompatActivity() {

    protected lateinit var tts: TTSManager
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false

    companion object {
        const val PERM_RECORD = Manifest.permission.RECORD_AUDIO
        const val REQ_AUDIO = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TTSManager(this)
    }

    /** Call after setContentView. Pass null if activity has no mic button. */
    protected fun setupMicButton(micBtn: ImageButton?, statusText: TextView? = null) {
        micBtn ?: return
        micBtn.setOnClickListener { view ->
            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            startListening(statusText)
        }
    }

    protected fun startListening(statusText: TextView? = null) {
        if (!hasAudioPermission()) {
            requestAudioPermission()
            return
        }
        if (isListening) {
            stopListening(statusText)
            return
        }
        tts.stop()
        statusText?.text = getString(R.string.voice_listening)
        isListening = true
        beginSpeechRecognition(statusText)
    }

    private fun beginSpeechRecognition(statusText: TextView?) {
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                statusText?.text = getString(R.string.voice_listening)
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                statusText?.text = getString(R.string.voice_processing)
                isListening = false
            }
            override fun onError(error: Int) {
                isListening = false
                AloLogger.logSpeechError(error)
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> getString(R.string.voice_not_understood)
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "মাইক ব্যস্ত আছে"
                    else -> getString(R.string.voice_not_understood)
                }
                statusText?.text = msg
                tts.speak(getString(R.string.voice_not_understood)) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        statusText?.text = getString(R.string.voice_tap_to_speak)
                    }, 1500)
                }
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                statusText?.text = text.ifBlank { getString(R.string.voice_tap_to_speak) }
                if (text.isNotBlank()) {
                    onVoiceResult(text)
                } else {
                    tts.speak(getString(R.string.voice_not_understood))
                }
            }
            override fun onPartialResults(partial: Bundle?) {
                val text = partial?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!text.isNullOrBlank()) statusText?.text = text
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-IN")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer?.startListening(intent)
    }

    private fun stopListening(statusText: TextView?) {
        isListening = false
        speechRecognizer?.stopListening()
        statusText?.text = getString(R.string.voice_tap_to_speak)
    }

    /** Override in subclasses to handle voice results specific to that screen. */
    protected open fun onVoiceResult(spokenText: String) {
        val cmd = VoiceCommandProcessor.parse(spokenText)
        handleGlobalCommand(cmd, spokenText)
    }

    /** Commands that work from any screen. */
    protected fun handleGlobalCommand(
        cmd: VoiceCommandProcessor.VoiceCommand,
        raw: String = ""
    ): Boolean {
        return when (cmd) {
            is VoiceCommandProcessor.VoiceCommand.FlashlightOn -> {
                tts.speak(getString(R.string.tts_flashlight_on))
                FlashlightHelper.turnOn(this)
                true
            }
            is VoiceCommandProcessor.VoiceCommand.FlashlightOff -> {
                tts.speak(getString(R.string.tts_flashlight_off))
                FlashlightHelper.turnOff(this)
                true
            }
            is VoiceCommandProcessor.VoiceCommand.FlashlightSOS -> {
                startActivity(Intent(this, FlashlightActivity::class.java)
                    .putExtra("start_sos", true))
                true
            }
            is VoiceCommandProcessor.VoiceCommand.GoHome -> {
                startActivity(Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))
                true
            }
            is VoiceCommandProcessor.VoiceCommand.GoBack -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            is VoiceCommandProcessor.VoiceCommand.Help -> {
                tts.speak(getString(R.string.tts_commands_help))
                true
            }
            is VoiceCommandProcessor.VoiceCommand.BatteryStatus -> {
                val level = BatteryHelper.getLevel(this)
                tts.speak("${getString(R.string.tts_battery)} $level ${getString(R.string.tts_percent)}")
                true
            }
            is VoiceCommandProcessor.VoiceCommand.OpenBrowser -> {
                tts.speak(getString(R.string.tts_open_browser))
                val browserIntent = Intent(Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://www.google.com"))
                startActivity(browserIntent)
                true
            }
            is VoiceCommandProcessor.VoiceCommand.OpenCalculator -> {
                startActivity(Intent(this, CalculatorActivity::class.java))
                true
            }
            is VoiceCommandProcessor.VoiceCommand.OpenContacts -> {
                tts.speak(getString(R.string.tts_open_contacts))
                startActivity(Intent(this, ContactsActivity::class.java))
                true
            }
            is VoiceCommandProcessor.VoiceCommand.TakePhoto -> {
                tts.speak(getString(R.string.tts_open_camera))
                startActivity(Intent(this, GalleryActivity::class.java)
                    .putExtra("open_camera", true))
                true
            }
            is VoiceCommandProcessor.VoiceCommand.OpenGallery -> {
                tts.speak(getString(R.string.tts_open_gallery))
                startActivity(Intent(this, GalleryActivity::class.java))
                true
            }
            is VoiceCommandProcessor.VoiceCommand.OpenNotes -> {
                startActivity(Intent(this, NotesActivity::class.java))
                true
            }
            is VoiceCommandProcessor.VoiceCommand.PhoneInfo -> {
                startActivity(Intent(this, PhoneInfoActivity::class.java))
                true
            }
            is VoiceCommandProcessor.VoiceCommand.OpenSettings -> {
                startActivity(Intent(this, ControlsActivity::class.java))
                true
            }
            is VoiceCommandProcessor.VoiceCommand.OpenFileManager -> {
                startActivity(Intent(this, FileManagerActivity::class.java))
                true
            }
            else -> false
        }
    }

    private fun hasAudioPermission() =
        ContextCompat.checkSelfPermission(this, PERM_RECORD) == PackageManager.PERMISSION_GRANTED

    private fun requestAudioPermission() {
        ActivityCompat.requestPermissions(this, arrayOf(PERM_RECORD), REQ_AUDIO)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_AUDIO) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                tts.speak(getString(R.string.tts_listening))
            } else {
                Toast.makeText(this, getString(R.string.permission_required), Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts.destroy()
        super.onDestroy()
    }

    override fun onPause() {
        super.onPause()
        speechRecognizer?.cancel()
        isListening = false
    }
}
