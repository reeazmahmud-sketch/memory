package com.bengali.phonecontroller

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bengali.phonecontroller.VoiceCommandProcessor.VoiceCommand

/**
 * Home screen — large icon grid + big mic button.
 * No reading required: every tap speaks the action name, voice controls everything.
 */
class MainActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView

    companion object {
        private val RUNTIME_PERMISSIONS = arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CAMERA,
        )
        private const val REQ_ALL_PERMS = 200
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)

        setupMicButton(micBtn, statusText)
        setupMenuCards()
        requestAllPermissions()

        // Welcome message after a brief delay
        micBtn.postDelayed({
            tts.speak(getString(R.string.tts_welcome))
        }, 800)
    }

    private fun setupMenuCards() {
        cardAction(R.id.cardFlashlight, getString(R.string.menu_flashlight)) {
            tts.speak(getString(R.string.menu_flashlight))
            startActivity(Intent(this, FlashlightActivity::class.java))
        }
        cardAction(R.id.cardContacts, getString(R.string.menu_contacts)) {
            tts.speak(getString(R.string.menu_contacts))
            startActivity(Intent(this, ContactsActivity::class.java))
        }
        cardAction(R.id.cardGallery, getString(R.string.menu_gallery)) {
            tts.speak(getString(R.string.menu_gallery))
            startActivity(Intent(this, GalleryActivity::class.java))
        }
        cardAction(R.id.cardNotes, getString(R.string.menu_notes)) {
            tts.speak(getString(R.string.menu_notes))
            startActivity(Intent(this, NotesActivity::class.java))
        }
        cardAction(R.id.cardCalculator, getString(R.string.menu_calculator)) {
            tts.speak(getString(R.string.menu_calculator))
            startActivity(Intent(this, CalculatorActivity::class.java))
        }
        cardAction(R.id.cardPhoneInfo, getString(R.string.menu_phone_info)) {
            tts.speak(getString(R.string.menu_phone_info))
            startActivity(Intent(this, PhoneInfoActivity::class.java))
        }
        cardAction(R.id.cardControls, getString(R.string.menu_controls)) {
            tts.speak(getString(R.string.menu_controls))
            startActivity(Intent(this, ControlsActivity::class.java))
        }
        cardAction(R.id.cardFiles, getString(R.string.menu_file_manager)) {
            tts.speak(getString(R.string.menu_file_manager))
            startActivity(Intent(this, FileManagerActivity::class.java))
        }
        cardAction(R.id.cardBrowser, getString(R.string.menu_browser)) {
            tts.speak(getString(R.string.tts_open_browser))
            val intent = Intent(Intent.ACTION_VIEW,
                android.net.Uri.parse("https://www.google.com"))
            startActivity(intent)
        }
    }

    private fun cardAction(id: Int, speakText: String, action: () -> Unit) {
        findViewById<CardView>(id)?.setOnClickListener {
            action()
        }
    }

    override fun onVoiceResult(spokenText: String) {
        val cmd = VoiceCommandProcessor.parse(spokenText)

        // Handle call / SMS from home screen with multi-step flow
        when (cmd) {
            is VoiceCommand.CallPerson -> {
                if (cmd.name.isBlank()) {
                    tts.speak(getString(R.string.tts_say_name)) {
                        startListening(statusText)
                    }
                } else {
                    initiateCall(cmd.name)
                }
                return
            }
            is VoiceCommand.SendSMS -> {
                if (cmd.name.isBlank()) {
                    tts.speak(getString(R.string.tts_say_name)) {
                        startListening(statusText)
                    }
                } else {
                    initiateSMS(cmd.name)
                }
                return
            }
            is VoiceCommand.SaveContact -> {
                tts.speak(getString(R.string.tts_say_name)) {
                    startActivity(Intent(this, AddContactActivity::class.java)
                        .putExtra("voice_mode", true))
                }
                return
            }
            else -> {}
        }

        if (!handleGlobalCommand(cmd, spokenText)) {
            tts.speak(getString(R.string.voice_not_understood))
        }
    }

    private fun initiateCall(name: String) {
        val number = ContactsHelper.findNumberByName(this, name)
        if (number != null) {
            tts.speak("${getString(R.string.tts_calling)} $name")
            val callIntent = Intent(Intent.ACTION_CALL,
                android.net.Uri.parse("tel:$number"))
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
                startActivity(callIntent)
            } else {
                tts.speak(getString(R.string.permission_required))
            }
        } else {
            tts.speak("$name ${getString(R.string.tts_contact_not_found)}")
        }
    }

    private fun initiateSMS(name: String) {
        val number = ContactsHelper.findNumberByName(this, name)
        if (number != null) {
            tts.speak(getString(R.string.tts_say_message)) {
                startListening(statusText)
            }
            // Store pending SMS target
            pendingSmsNumber = number
            pendingSmsName = name
        } else {
            tts.speak("$name ${getString(R.string.tts_contact_not_found)}")
        }
    }

    private var pendingSmsNumber: String? = null
    private var pendingSmsName: String? = null

    private fun requestAllPermissions() {
        val missing = RUNTIME_PERMISSIONS.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), REQ_ALL_PERMS)
        }
    }
}
