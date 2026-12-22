package com.bengali.phonecontroller

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import com.bengali.phonecontroller.VoiceCommandProcessor.VoiceCommand

/**
 * Glass grid of all features — manual tap navigation for users who prefer
 * touching the emoji cards over voice. Voice still works here too.
 */
class ManualModeActivity : BaseVoiceActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manual)

        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        setupMicButton(findViewById(R.id.btnMic), tvStatus)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            tts.speak("আলো তে ফিরছি")
            finish()
        }

        setupCards()

        tts.speak("সব অ্যাপ খোলা হয়েছে। যেটায় চাপবেন সেটা খুলবে।")
    }

    private fun setupCards() {
        fun go(id: Int, msg: String, action: () -> Unit) =
            findViewById<LinearLayout>(id)?.setOnClickListener { tts.speak(msg); action() }

        go(R.id.cardFlashlight, "টর্চ") { startActivity(Intent(this, FlashlightActivity::class.java)) }
        go(R.id.cardContacts, "পরিচিতি") { startActivity(Intent(this, ContactsActivity::class.java)) }
        go(R.id.cardGallery, "ছবি") { startActivity(Intent(this, GalleryActivity::class.java)) }
        go(R.id.cardNotes, "নোট") { startActivity(Intent(this, NotesActivity::class.java)) }
        go(R.id.cardCalculator, "ক্যালকুলেটর") { startActivity(Intent(this, CalculatorActivity::class.java)) }
        go(R.id.cardPhoneInfo, "ফোন তথ্য") { startActivity(Intent(this, PhoneInfoActivity::class.java)) }
        go(R.id.cardControls, "সেটিংস") { startActivity(Intent(this, ControlsActivity::class.java)) }
        go(R.id.cardFiles, "ফাইল") { startActivity(Intent(this, FileManagerActivity::class.java)) }
        go(R.id.cardBrowser, "ব্রাউজার") {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com")))
            } catch (_: Exception) {
                tts.speak("ব্রাউজার খোলা যায়নি")
            }
        }
    }

    override fun onVoiceResult(spokenText: String) {
        // Natural-language voice still works on this screen
        if (!handleGlobalCommand(VoiceCommandProcessor.parse(spokenText), spokenText)) {
            tts.speak("বুঝতে পারিনি। কার্ডে চাপুন অথবা 'সাহায্য' বলুন।")
        }
    }
}
