package com.bengali.phonecontroller

import android.Manifest
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bengali.phonecontroller.VoiceCommandProcessor.VoiceCommand

class MainActivity : AppCompatActivity() {

    private enum class AloState { IDLE, WAKE_LISTEN, ACTIVE_LISTEN, PROCESSING, SPEAKING }

    private lateinit var tts: TTSManager
    private var recognizer: SpeechRecognizer? = null
    private lateinit var orbView: View
    private lateinit var orbGlow: View
    private lateinit var tvStatus: TextView
    private lateinit var tvTranscript: TextView
    private lateinit var btnAllApps: LinearLayout
    private lateinit var ambientLight: AloAmbientLight

    private var state = AloState.IDLE
    private var pulseAnim: AnimatorSet? = null
    private val handler = Handler(Looper.getMainLooper())
    private var pendingCallName: String? = null
    private var pendingSmsName: String? = null
    private var missCount = 0

    private val degradedReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            handler.post { tvStatus.text = "সীমিত মোড — বোতাম চাপুন" }
        }
    }

    private val wakeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (state == AloState.IDLE || state == AloState.WAKE_LISTEN) {
                recognizer?.stopListening()
                activateAlo()
            }
        }
    }

    companion object {
        private val PERMISSIONS = arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CAMERA,
        )
        private const val REQ_PERMS = 200

        private const val HELP_SCRIPT = """আলো যা করতে পারে:
টর্চ জ্বালান বা নেভান — বলুন "টর্চ চালু" বা "আলো দাও"।
ফোন করুন — বলুন "রহিমকে ফোন করো"।
বার্তা পাঠান — বলুন "করিমকে এসএমএস দাও"।
ইমেইল খুলুন — বলুন "ইমেইল খোলো"।
ছবি দেখুন — বলুন "ছবি দেখাও"।
পরিচিতি খুলুন — বলুন "ফোন নম্বর দেখাও"।
হিসাব করুন — বলুন "ক্যালকুলেটর"।
ব্যাটারি জানুন — বলুন "ব্যাটারি কত"।
ইন্টারনেট চালু করুন — বলুন "ওয়াইফাই চালু"।
সব অ্যাপ — বলুন "সব দেখাও"।"""
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        AloLogger.init(this)

        if (!OnboardingActivity.hasCompletedOnboarding(this)) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        orbView = findViewById(R.id.orbView)
        orbGlow = findViewById(R.id.orbGlow)
        tvStatus = findViewById(R.id.tvStatus)
        tvTranscript = findViewById(R.id.tvTranscript)
        btnAllApps = findViewById(R.id.btnAllApps)
        ambientLight = findViewById(R.id.ambientLight)

        tts = TTSManager(this)
        orbView.setOnClickListener { onOrbTapped() }
        btnAllApps.setOnClickListener {
            startActivity(Intent(this, ManualModeActivity::class.java))
        }

        setupSpeechRecognizer()
        requestMissingPermissions()
        startIdlePulse()

        handler.postDelayed({
            tts.speak(getString(R.string.alo_welcome)) { startWakeListen() }
        }, 700)
    }

    // ── Wake broadcast receiver ───────────────────────────────────────────

    override fun onResume() {
        super.onResume()
        stopService(Intent(this, AloWakeWordService::class.java))
        val filter = IntentFilter(AloWakeWordService.ACTION_WAKE_DETECTED)
        registerReceiver(wakeReceiver, filter, RECEIVER_NOT_EXPORTED)
        registerReceiver(degradedReceiver, IntentFilter(AloWakeWordService.ACTION_DEGRADED_MODE), RECEIVER_NOT_EXPORTED)
        if (!isFinishing) handler.postDelayed({ startWakeListen() }, 600)
    }

    override fun onPause() {
        super.onPause()
        try { unregisterReceiver(wakeReceiver) } catch (_: Exception) {}
        try { unregisterReceiver(degradedReceiver) } catch (_: Exception) {}
        try { recognizer?.stopListening() } catch (_: Exception) {}
        if (AloPrefs.isWakeWordEnabled(this)) {
            ContextCompat.startForegroundService(this,
                Intent(this, AloWakeWordService::class.java))
        }
    }

    // ── Speech recognizer ─────────────────────────────────────────────────

    private fun setupSpeechRecognizer() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            tvStatus.text = "মাইক্রোফোন পাওয়া যায়নি। বোতাম চাপুন।"
            return
        }
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        if (recognizer == null) {
            tvStatus.text = "মাইক্রোফোন পাওয়া যায়নি। বোতাম চাপুন।"
            return
        }
        recognizer!!.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val text = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull() ?: run { restart(); return }
                onSpeechResult(text)
            }
            override fun onError(error: Int) { AloLogger.logSpeechError(error); restart() }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
            override fun onPartialResults(partialResults: Bundle?) {}
        })
    }

    private fun listenFor(language: String = "bn-IN", maxTimeoutMs: Long = 0L) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            if (maxTimeoutMs > 0) {
                putExtra("android.speech.extra.SPEECH_INPUT_MAXIMUM_LENGTH_MILLIS", maxTimeoutMs)
            }
        }
        try { recognizer?.startListening(intent) } catch (_: Exception) { restart() }
    }

    private fun startWakeListen() {
        if (recognizer == null) { setState(AloState.IDLE); return }
        setState(AloState.WAKE_LISTEN)
        listenFor("bn-IN")
    }

    private fun startCommandListen() {
        setState(AloState.ACTIVE_LISTEN)
        listenFor("bn-IN", AloPrefs.getVoiceTimeoutMs(this))
    }

    private fun restart() {
        handler.postDelayed({ if (!isDestroyed) startWakeListen() }, 400)
    }

    // ── Speech result routing ─────────────────────────────────────────────

    private fun onSpeechResult(text: String) {
        val lower = text.lowercase()
        when (state) {
            AloState.WAKE_LISTEN -> {
                val isWake = lower.contains("আলো") || lower.contains("alo") ||
                        lower.contains("hello") || lower.contains("হ্যালো") ||
                        lower.contains("আলে") || lower.contains("এলো")
                if (isWake) activateAlo() else restart()
            }
            AloState.ACTIVE_LISTEN -> {
                tvTranscript.text = text
                handlePendingConversation(text) ?: processCommand(text)
            }
            else -> restart()
        }
    }

    private fun activateAlo() {
        setState(AloState.SPEAKING)
        animateActivation()
        missCount = 0
        tts.speak(getString(R.string.alo_greeting)) { startCommandListen() }
    }

    private fun onOrbTapped() {
        if (state == AloState.WAKE_LISTEN || state == AloState.IDLE) {
            recognizer?.stopListening()
            activateAlo()
        }
    }

    // ── Pending conversation ──────────────────────────────────────────────

    private fun handlePendingConversation(text: String): Boolean? {
        val lower = text.lowercase()

        pendingCallName?.let { name ->
            pendingCallName = null
            if (lower.contains("হ্যাঁ") || lower.contains("করো") ||
                lower.contains("yes") || lower.contains("ঠিক")) {
                val number = ContactsHelper.findNumberByName(this, name)
                if (number != null && ContextCompat.checkSelfPermission(this,
                        Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                    say("$name কে ফোন করছি") {
                        startActivity(Intent(Intent.ACTION_CALL, android.net.Uri.parse("tel:$number")))
                        handler.postDelayed({ startWakeListen() }, 400)
                    }
                } else {
                    say("$name এর নম্বর পাওয়া যায়নি")
                }
            } else {
                say("ঠিক আছে, বাতিল করা হলো")
            }
            return true
        }

        pendingSmsName?.let { name ->
            pendingSmsName = null
            val number = ContactsHelper.findNumberByName(this, name)
            if (number != null) {
                try {
                    android.telephony.SmsManager.getDefault()
                        .sendTextMessage(number, null, text, null, null)
                    say("$name কে বার্তা পাঠানো হয়েছে")
                } catch (_: Exception) {
                    say("দুঃখিত, বার্তা পাঠানো যায়নি। আবার চেষ্টা করুন।")
                }
            } else {
                say("$name পরিচিতিতে নেই")
            }
            return true
        }

        return null
    }

    // ── Command processing ────────────────────────────────────────────────

    private fun processCommand(text: String) {
        setState(AloState.PROCESSING)
        val lower = text.lowercase()

        if (lower.contains("সাহায্য") || lower.contains("কী করতে") ||
            lower.contains("কি করতে") || lower.contains("কী বলবো") ||
            lower.contains("কি বলবো") || lower.contains("help") ||
            lower.contains("কী কী") || lower.contains("কি কি")) {
            say(HELP_SCRIPT)
            missCount = 0
            return
        }

        val cmd = VoiceCommandProcessor.parse(text)

        when (cmd) {
            is VoiceCommand.FlashlightOn -> {
                say("টর্চ চালু") {
                    FlashlightHelper.turnOn(this)
                    handler.postDelayed({ startWakeListen() }, 400)
                }
            }
            is VoiceCommand.FlashlightOff -> {
                say("টর্চ বন্ধ") {
                    FlashlightHelper.turnOff(this)
                    handler.postDelayed({ startWakeListen() }, 400)
                }
            }
            is VoiceCommand.FlashlightSOS -> launch(FlashlightActivity::class.java, "জরুরি সংকেত চালু করছি")
            is VoiceCommand.OpenContacts -> launch(ContactsActivity::class.java, "পরিচিতি খুলছি")
            is VoiceCommand.OpenGallery, is VoiceCommand.TakePhoto -> launch(GalleryActivity::class.java, "ছবি খুলছি")
            is VoiceCommand.OpenCalculator -> launch(CalculatorActivity::class.java, "ক্যালকুলেটর খুলছি")
            is VoiceCommand.PhoneInfo -> launch(PhoneInfoActivity::class.java, "ফোন তথ্য দেখাচ্ছি")
            is VoiceCommand.OpenSettings -> launch(ControlsActivity::class.java, "সেটিংস খুলছি")
            is VoiceCommand.OpenNotes -> launch(NotesActivity::class.java, "নোট খুলছি")
            is VoiceCommand.OpenFileManager -> launch(FileManagerActivity::class.java, "ফাইল খুলছি")
            is VoiceCommand.OpenBrowser -> {
                say("ব্রাউজার খুলছি") {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://www.google.com")))
                    } catch (_: Exception) { say("ব্রাউজার খোলা যায়নি") }
                    handler.postDelayed({ startWakeListen() }, 400)
                }
            }
            is VoiceCommand.OpenEmail -> {
                say("ইমেইল খুলছি") {
                    try {
                        val ei = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_APP_EMAIL)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        startActivity(ei)
                    } catch (_: Exception) {
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW,
                                android.net.Uri.parse("mailto:")))
                        } catch (_: Exception) { say("ইমেইল অ্যাপ পাওয়া যায়নি") }
                    }
                    handler.postDelayed({ startWakeListen() }, 400)
                }
            }
            is VoiceCommand.SendEmail -> {
                val recipient = cmd.recipient.trim()
                if (recipient.isBlank()) {
                    say("কাকে ইমেইল করবো?") { startCommandListen() }
                } else {
                    say("$recipient কে ইমেইল পাঠাচ্ছি") {
                        try {
                            startActivity(Intent(Intent.ACTION_SENDTO,
                                android.net.Uri.parse("mailto:$recipient")))
                        } catch (_: Exception) { say("ইমেইল পাঠানো যায়নি") }
                        handler.postDelayed({ startWakeListen() }, 400)
                    }
                }
            }
            is VoiceCommand.CallPerson -> {
                val name = cmd.name.trim()
                if (name.isBlank()) {
                    say("কার নাম বলুন?") { startCommandListen() }
                } else {
                    val number = ContactsHelper.findNumberByName(this, name)
                    if (number != null) {
                        say("$name কে ফোন করবো?") {
                            pendingCallName = name
                            startCommandListen()
                        }
                    } else {
                        say("$name এর নম্বর পরিচিতিতে নেই। পরিচিতি খুলবো?") {
                            pendingCallName = null
                            startActivity(Intent(this, ContactsActivity::class.java))
                            handler.postDelayed({ startWakeListen() }, 400)
                        }
                    }
                }
            }
            is VoiceCommand.SendSMS -> {
                val name = cmd.name.trim()
                if (name.isBlank()) {
                    say("কার কাছে বার্তা পাঠাবো?") { startCommandListen() }
                } else {
                    say("$name কে কী বলতে চান?") {
                        pendingSmsName = name
                        startCommandListen()
                    }
                }
            }
            is VoiceCommand.SaveContact -> {
                say("নতুন পরিচিতি যোগ করছি") {
                    startActivity(Intent(this, AddContactActivity::class.java)
                        .putExtra("voice_mode", true))
                    handler.postDelayed({ startWakeListen() }, 400)
                }
            }
            is VoiceCommand.StorageStatus -> {
                val stat = android.os.StatFs(android.os.Environment.getDataDirectory().path)
                val availMB = stat.availableBytes / (1024 * 1024)
                say("ফোনে ${availMB}MB জায়গা খালি আছে")
                missCount = 0
            }
            is VoiceCommand.GoHome -> restart()
            is VoiceCommand.GoBack -> restart()
            is VoiceCommand.SaveNote -> {
                say("কী লিখতে চান?") {
                    startActivity(Intent(this, NotesActivity::class.java)
                        .putExtra("voice_mode", true))
                    handler.postDelayed({ startWakeListen() }, 400)
                }
            }
            is VoiceCommand.BatteryStatus -> {
                val pct = BatteryHelper.getLevel(this)
                say("ব্যাটারি $pct শতাংশ")
                missCount = 0
            }
            is VoiceCommand.WifiOn -> {
                say("ওয়াইফাই সেটিংস খুলছি") {
                    try { startActivity(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)) }
                    catch (_: Exception) { launch(ControlsActivity::class.java, "") }
                    handler.postDelayed({ startWakeListen() }, 400)
                }
            }
            is VoiceCommand.WifiOff -> launch(ControlsActivity::class.java, "নেটওয়ার্ক সেটিংস খুলছি")
            is VoiceCommand.BluetoothOn -> {
                say("ব্লুটুথ সেটিংস খুলছি") {
                    try { startActivity(Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)) }
                    catch (_: Exception) { launch(ControlsActivity::class.java, "") }
                    handler.postDelayed({ startWakeListen() }, 400)
                }
            }
            is VoiceCommand.BluetoothOff -> {
                say("ব্লুটুথ সেটিংস খুলছি") {
                    try { startActivity(Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)) }
                    catch (_: Exception) { launch(ControlsActivity::class.java, "") }
                    handler.postDelayed({ startWakeListen() }, 400)
                }
            }
            else -> {
                missCount++
                val notUnderstood = when {
                    missCount >= 4 -> { missCount = 0; HELP_SCRIPT }
                    missCount >= 2 -> "বুঝতে পারিনি। বলুন 'টর্চ চালু', 'ফোন করো', বা 'সাহায্য' বলুন সব কমান্ড শুনতে।"
                    else -> "বুঝতে পারিনি। আবার বলুন।"
                }
                say(notUnderstood)
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private fun say(msg: String, then: (() -> Unit)? = null) {
        setState(AloState.SPEAKING)
        tts.speak(msg) {
            then?.invoke() ?: handler.postDelayed({ startWakeListen() }, 400)
        }
    }

    private fun launch(activity: Class<*>, msg: String) {
        say(msg) {
            startActivity(Intent(this, activity))
            handler.postDelayed({ startWakeListen() }, 400)
        }
    }

    // ── State & animation ─────────────────────────────────────────────────

    private fun setState(s: AloState) {
        state = s
        handler.post {
            tvStatus.text = when (s) {
                AloState.IDLE -> "চাপুন বা বলুন 'আলো'"
                AloState.WAKE_LISTEN -> "শুনছি…"
                AloState.ACTIVE_LISTEN -> "বলুন…"
                AloState.PROCESSING -> "বুঝছি…"
                AloState.SPEAKING -> "আলো বলছে…"
            }
            ambientLight.setState(when (s) {
                AloState.IDLE -> AloAmbientLight.State.IDLE
                AloState.WAKE_LISTEN -> AloAmbientLight.State.WAKE
                AloState.ACTIVE_LISTEN -> AloAmbientLight.State.LISTENING
                AloState.PROCESSING -> AloAmbientLight.State.PROCESSING
                AloState.SPEAKING -> AloAmbientLight.State.SPEAKING
            })
            when (s) {
                AloState.IDLE, AloState.WAKE_LISTEN -> startIdlePulse()
                AloState.ACTIVE_LISTEN -> startFastPulse()
                AloState.PROCESSING -> startSpinPulse()
                AloState.SPEAKING -> startSpeakPulse()
            }
        }
    }

    private fun startIdlePulse() {
        pulseAnim?.cancel()
        val sx = anim(orbView, "scaleX", 1f, 1.06f, 2000L)
        val sy = anim(orbView, "scaleY", 1f, 1.06f, 2000L)
        val ga = anim(orbGlow, "alpha", 0.3f, 0.55f, 2000L)
        pulseAnim = AnimatorSet().also { it.playTogether(sx, sy, ga); it.start() }
    }

    private fun startFastPulse() {
        pulseAnim?.cancel()
        val sx = anim(orbView, "scaleX", 1f, 1.18f, 450L)
        val sy = anim(orbView, "scaleY", 1f, 1.18f, 450L)
        val ga = anim(orbGlow, "alpha", 0.5f, 1f, 450L)
        pulseAnim = AnimatorSet().also { it.playTogether(sx, sy, ga); it.start() }
    }

    private fun startSpinPulse() {
        pulseAnim?.cancel()
        val rot = ObjectAnimator.ofFloat(orbView, "rotation", 0f, 360f).apply {
            repeatCount = ValueAnimator.INFINITE; duration = 1200; interpolator = LinearInterpolator()
        }
        val ga = anim(orbGlow, "alpha", 0.4f, 0.9f, 600L)
        pulseAnim = AnimatorSet().also { it.playTogether(rot, ga); it.start() }
    }

    private fun startSpeakPulse() {
        pulseAnim?.cancel()
        val sx = anim(orbView, "scaleX", 0.95f, 1.1f, 280L)
        val sy = anim(orbView, "scaleY", 1.1f, 0.95f, 280L)
        val ga = anim(orbGlow, "alpha", 0.6f, 1f, 280L)
        pulseAnim = AnimatorSet().also { it.playTogether(sx, sy, ga); it.start() }
    }

    private fun anim(v: View, prop: String, from: Float, to: Float, dur: Long) =
        ObjectAnimator.ofFloat(v, prop, from, to).apply {
            repeatCount = ValueAnimator.INFINITE; repeatMode = ValueAnimator.REVERSE; duration = dur
        }

    private fun animateActivation() {
        orbView.animate().scaleX(1.3f).scaleY(1.3f).setDuration(140).withEndAction {
            orbView.animate().scaleX(1f).scaleY(1f).setDuration(140).start()
        }.start()
    }

    // ── Permissions ───────────────────────────────────────────────────────

    private fun requestMissingPermissions() {
        val missing = PERMISSIONS.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) ActivityCompat.requestPermissions(this, missing.toTypedArray(), REQ_PERMS)
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────

    override fun onDestroy() {
        super.onDestroy()
        pulseAnim?.cancel()
        recognizer?.destroy()
        tts.destroy()
        handler.removeCallbacksAndMessages(null)
    }
}
