package com.bengali.phonecontroller

import android.app.*
import android.content.Intent
import android.os.*
import android.speech.*
import android.speech.RecognizerIntent.*

class AloWakeWordService : Service() {

    companion object {
        const val ACTION_WAKE_DETECTED  = "com.bengali.phonecontroller.WAKE_DETECTED"
        const val ACTION_DEGRADED_MODE  = "com.bengali.phonecontroller.DEGRADED_MODE"
        private const val CHANNEL_ID    = "alo_wake_channel"
        private const val NOTIF_ID      = 1001
    }

    private var recognizer: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var active = false
    private var degraded = false   // true = tap-only, wake word off

    override fun onCreate() {
        super.onCreate()
        AloLogger.init(this)
        AloCrashGuard.installCrashCatcher(Thread.getDefaultUncaughtExceptionHandler())
        createNotificationChannel()
        startForeground(NOTIF_ID, buildNotification())
        AloLogger.log("SERVICE", "onCreate — service starting")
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
        AloLogger.log("SERVICE", "onDestroy")
        super.onDestroy()
    }

    private fun startListening() {
        if (!active || degraded) return

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            AloLogger.log("SERVICE", "SpeechRecognizer unavailable — retrying in 30 s", "WARN")
            handler.postDelayed({ startListening() }, 30_000)
            return
        }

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
        } catch (e: Exception) {
            AloLogger.logException("SERVICE", e)
            if (active && !degraded) handler.postDelayed({ startListening() }, 2_000)
        }
    }

    private val listener = object : RecognitionListener {
        override fun onResults(results: Bundle?) {
            val text = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull() ?: ""
            if (isWakeWord(text.lowercase())) sendWakeBroadcast()
            if (active && !degraded) handler.postDelayed({ startListening() }, 500)
        }

        override fun onError(error: Int) {
            val delay = AloCrashGuard.handleSpeechError(error, this@AloWakeWordService)
            if (delay >= 0 && active && !degraded) {
                handler.postDelayed({ startListening() }, delay)
            } else if (delay < 0) {
                // Fatal — AloCrashGuard already broadcast degraded mode
                degraded = true
            }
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
            .setContentText(if (degraded) "সীমিত মোড" else "ওয়েক ওয়ার্ড শুনছে…")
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
