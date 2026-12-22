package com.bengali.phonecontroller

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * First-launch voice onboarding — entirely spoken aloud in Bengali.
 * No reading required. Big emoji + TTS narration per step.
 * User taps "পরবর্তী" (next) or says "পরবর্তী" to advance.
 *
 * Stored in SharedPreferences so it only shows once.
 * Re-accessible via "শিখুন" / "onboarding" voice command from MainActivity.
 */
class OnboardingActivity : AppCompatActivity() {

    private data class Step(val emoji: String, val spoken: String, val hint: String)

    private val steps = listOf(
        Step("🌟",
            "স্বাগতম! আমি আলো। আপনার বাংলা ভয়েস সহকারী। আমি বাংলায় কথা বুঝি এবং সব কাজ করি।",
            "স্বাগতম"),
        Step("🔮",
            "আমাকে ডাকুন — আলো বলুন। বা গোলাকার বলটায় একবার চাপুন। আমি সাথে সাথে সাড়া দেব।",
            "আলো বলুন"),
        Step("🔦",
            "টর্চ জ্বালাতে বলুন: টর্চ চালু। অথবা বলুন: আলো দাও। বন্ধ করতে বলুন: টর্চ বন্ধ।",
            "টর্চ"),
        Step("📞",
            "কাউকে ফোন করতে বলুন: রহিমকে ফোন করো। আমি পরিচিতি থেকে নম্বর খুঁজে ফোন করব।",
            "ফোন করুন"),
        Step("💬",
            "বার্তা পাঠাতে বলুন: করিমকে এসএমএস দাও। তারপর বার্তাটা বলুন। আমি পাঠিয়ে দেব।",
            "বার্তা"),
        Step("📸",
            "ছবি দেখতে বলুন: ছবি দেখাও। ক্যামেরায় ছবি তুলতে বলুন: ছবি তুলো।",
            "ছবি"),
        Step("🔋",
            "ব্যাটারি জানতে বলুন: ব্যাটারি কত। ওয়াইফাই চালু করতে বলুন: ওয়াইফাই চালু।",
            "ফোনের তথ্য"),
        Step("🆘",
            "যেকোনো সময় ভুলে গেলে বলুন: সাহায্য। আমি সব কমান্ড বলে দেব। চিন্তা নেই।",
            "সাহায্য"),
        Step("✅",
            "সব শেষ! এখন বলুন — আলো — আর আমাকে যা করতে বলুন। আমি সবসময় আপনার পাশে আছি।",
            "শুরু করুন!"),
    )

    private lateinit var tts: TTSManager
    private lateinit var tvEmoji: TextView
    private lateinit var tvHint: TextView
    private lateinit var tvNextLabel: TextView
    private lateinit var btnNext: LinearLayout
    private lateinit var btnReplay: LinearLayout
    private lateinit var dotsLayout: LinearLayout
    private val handler = Handler(Looper.getMainLooper())

    private var currentStep = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        tvEmoji = findViewById(R.id.tvEmoji)
        tvHint = findViewById(R.id.tvHint)
        tvNextLabel = findViewById(R.id.tvNextLabel)
        btnNext = findViewById(R.id.btnNext)
        btnReplay = findViewById(R.id.btnReplay)
        dotsLayout = findViewById(R.id.dotsLayout)

        tts = TTSManager(this)
        buildDots()

        btnNext.setOnClickListener { advance() }
        btnReplay.setOnClickListener { speakCurrentStep() }

        handler.postDelayed({ showStep(0) }, 600)
    }

    private fun showStep(index: Int) {
        currentStep = index
        val step = steps[index]

        tvEmoji.text = step.emoji
        tvHint.text = step.hint
        tvNextLabel.text = if (index == steps.lastIndex) "শুরু করুন ✓" else "পরবর্তী →"

        updateDots()
        speakCurrentStep()
    }

    private fun speakCurrentStep() {
        tts.speak(steps[currentStep].spoken)
    }

    private fun advance() {
        if (currentStep < steps.lastIndex) {
            showStep(currentStep + 1)
        } else {
            finishOnboarding()
        }
    }

    private fun finishOnboarding() {
        markOnboardingDone()
        tts.speak("চলুন শুরু করি!")   // fire-and-forget; don't block navigation on TTS
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    // ── Dot indicators ──────────────────────────────────────────────────

    private fun buildDots() {
        dotsLayout.removeAllViews()
        val dp = resources.displayMetrics.density
        steps.forEachIndexed { i, _ ->
            val dot = View(this).apply {
                val size = (8 * dp).toInt()
                layoutParams = LinearLayout.LayoutParams(size, size).also { lp ->
                    lp.marginEnd = (6 * dp).toInt()
                }
                setBackgroundResource(if (i == currentStep) android.R.drawable.btn_default_small else 0)
                alpha = if (i == currentStep) 1f else 0.3f
            }
            dotsLayout.addView(dot)
        }
    }

    private fun updateDots() {
        val dp = resources.displayMetrics.density
        for (i in 0 until dotsLayout.childCount) {
            dotsLayout.getChildAt(i)?.alpha = if (i == currentStep) 1f else 0.3f
        }
    }

    // ── SharedPreferences helpers ────────────────────────────────────────

    override fun onDestroy() {
        super.onDestroy()
        tts.destroy()
        handler.removeCallbacksAndMessages(null)
    }

    companion object {
        private const val PREFS = "alo_prefs"
        private const val KEY_ONBOARDED = "onboarding_done"

        fun hasCompletedOnboarding(context: Context): Boolean =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ONBOARDED, false)

        fun markOnboardingDone(context: Context) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ONBOARDED, true).apply()
        }
    }

    private fun markOnboardingDone() = markOnboardingDone(this)
}
