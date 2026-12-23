package com.bengali.phonecontroller

import android.app.*
import android.content.Intent
import android.os.*
import android.speech.*
import android.speech.RecognizerIntent.*

class AloWakeWordService : Service() {

    companion object {
        const val ACTION_WAKE_DETECTED = "com.bengali.phonecontroller.WAKE_DETECTED"
        private const val CHANNEL_ID = "alo_wake_channel"
        private const val NOTIF_ID = 1001
    }

    private var recognizer: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var active = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIF_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        active = true
        handler.post { startListening() }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        active = false
        handler.removeCallbacksAndMessages(null)
        recognizer?.destroy()
        recognizer = null
        super.onDestroy()
    }

    private fun startListening() {
        if (!active) return
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { stopSelf(); return }
        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)
            recognizer?.setRecognitionListener(listener)
            val intent = Intent(ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(EXTRA_LANGUAGE_MODEL, LANGUAGE_MODEL_FREE_FORM)
                putExtra(EXTRA_LANGUAGE, "bn-IN")
                putExtra(EXTRA_LANGUAGE_PREFERENCE, "bn-IN")
                putExtra(EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            }
            recognizer?.startListening(intent)
        } catch (_: Exception) {
            if (active) handler.postDelayed({ startListening() }, 2000)
        }
    }

    private val listener = object : RecognitionListener {
        override fun onResults(results: Bundle?) {
            val text = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull() ?: ""
            if (isWakeWord(text.lowercase())) sendWakeBroadcast()
            if (active) handler.postDelayed({ startListening() }, 500)
        }
        override fun onError(error: Int) {
            if (active) handler.postDelayed({ startListening() }, 1000)
        }
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
        override fun onPartialResults(partialResults: Bundle?) {}
    }

    private fun isWakeWord(lower: String) =
        lower.contains("আলো") || lower.contains("alo") ||
        lower.contains("hello") || lower.contains("হ্যালো") ||
        lower.contains("আলে") || lower.contains("এলো")

    private fun sendWakeBroadcast() {
        sendBroadcast(Intent(ACTION_WAKE_DETECTED).setPackage(packageName))
    }

    private fun buildNotification(): Notification {
        val pi = PendingIntent.getActivity(this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("আলো")
            .setContentText("ওয়েক ওয়ার্ড শুনছে…")
            .setOngoing(true)
            .setContentIntent(pi)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL_ID, "আলো ওয়েক ওয়ার্ড",
                NotificationManager.IMPORTANCE_LOW).apply {
                setSound(null, null)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }
}
