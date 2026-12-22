package com.bengali.phonecontroller

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Run any pending upgrade migrations before the user sees anything
        AppMigration.runIfNeeded(this)

        Handler(Looper.getMainLooper()).postDelayed({
            // MainActivity handles its own first-run redirect to OnboardingActivity
            SafeLauncher.open(this, Intent(this, MainActivity::class.java))
            finish()
        }, 2200)
    }
}
