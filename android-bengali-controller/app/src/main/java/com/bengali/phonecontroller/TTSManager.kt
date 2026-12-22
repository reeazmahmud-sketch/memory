package com.bengali.phonecontroller

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

/**
 * Manages Bengali text-to-speech output.
 * Uses Google TTS engine which supports Bengali (bn-IN / bn-BD).
 */
class TTSManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var isReady = false
    private val pendingQueue = mutableListOf<Pair<String, (() -> Unit)?>>()

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val langResult = tts?.setLanguage(Locale("bn", "IN"))
                if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                    langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Try alternate Bengali locale
                    val altResult = tts?.setLanguage(Locale("bn", "BD"))
                    if (altResult == TextToSpeech.LANG_MISSING_DATA ||
                        altResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        Log.w("TTS", "Bengali not supported; using default")
                    }
                }
                tts?.setSpeechRate(0.9f)
                tts?.setPitch(1.0f)
                isReady = true
                flushPendingQueue()
            } else {
                Log.e("TTS", "TTS initialization failed: $status")
            }
        }
    }

    private fun flushPendingQueue() {
        pendingQueue.forEach { (text, callback) ->
            speakInternal(text, callback)
        }
        pendingQueue.clear()
    }

    fun speak(text: String, onDone: (() -> Unit)? = null) {
        if (isReady) {
            speakInternal(text, onDone)
        } else {
            pendingQueue.add(Pair(text, onDone))
        }
    }

    private fun speakInternal(text: String, onDone: (() -> Unit)?) {
        val utteranceId = System.currentTimeMillis().toString()
        if (onDone != null) {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    // UtteranceProgressListener callbacks can arrive on a background thread.
                    // SpeechRecognizer.startListening() requires the main thread, so post there.
                    android.os.Handler(android.os.Looper.getMainLooper()).post { onDone() }
                }
                override fun onError(utteranceId: String?) {}
            })
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun speakQueue(text: String) {
        if (!isReady) return
        val utteranceId = System.currentTimeMillis().toString()
        tts?.speak(text, TextToSpeech.QUEUE_ADD, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
    }

    fun destroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }

    fun isSpeaking(): Boolean = tts?.isSpeaking == true
}
