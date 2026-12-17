package com.bengali.phonecontroller

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bengali.phonecontroller.adapter.ContactsAdapter

class ContactsActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var btnAdd: Button
    private lateinit var searchView: SearchView

    private var allContacts = listOf<ContactItem>()
    private lateinit var adapter: ContactsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacts)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)
        recyclerView = findViewById(R.id.recyclerContacts)
        tvEmpty = findViewById(R.id.tvEmpty)
        btnAdd = findViewById(R.id.btnAdd)
        searchView = findViewById(R.id.searchView)

        setupMicButton(micBtn, statusText)
        setupRecycler()

        btnAdd.setOnClickListener {
            tts.speak(getString(R.string.contact_add))
            startActivity(Intent(this, AddContactActivity::class.java))
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                filterContacts(newText ?: "")
                return true
            }
        })

        tts.speak("${getString(R.string.contacts_title)}। ফোন করতে বলুন ফোন করো এবং নাম বলুন।")
    }

    override fun onResume() {
        super.onResume()
        loadContacts()
    }

    private fun loadContacts() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED) {
            tts.speak(getString(R.string.permission_required))
            return
        }
        allContacts = ContactsHelper.getAllContacts(this)
        filterContacts("")
    }

    private fun filterContacts(query: String) {
        val filtered = if (query.isBlank()) allContacts
        else allContacts.filter { it.name.contains(query, true) || it.phone.contains(query) }
        adapter.updateList(filtered)
        tvEmpty.visibility = if (filtered.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun setupRecycler() {
        adapter = ContactsAdapter(
            contacts = mutableListOf(),
            onCall = { contact ->
                tts.speak("${getString(R.string.tts_calling)} ${contact.name}")
                val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:${contact.phone}"))
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                    == PackageManager.PERMISSION_GRANTED) {
                    startActivity(intent)
                }
            },
            onSMS = { contact ->
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${contact.phone}"))
                intent.putExtra("sms_body", "")
                startActivity(intent)
            },
            onSpeak = { contact ->
                tts.speak("${contact.name}। ${contact.phone}")
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    override fun onVoiceResult(spokenText: String) {
        val cmd = VoiceCommandProcessor.parse(spokenText)
        when (cmd) {
            is VoiceCommandProcessor.VoiceCommand.CallPerson -> {
                val name = cmd.name
                if (name.isBlank()) {
                    tts.speak(getString(R.string.tts_say_name)) { startListening(statusText) }
                } else {
                    val number = ContactsHelper.findNumberByName(this, name)
                    if (number != null) {
                        tts.speak("${getString(R.string.tts_calling)} $name")
                        val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
                        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                            == PackageManager.PERMISSION_GRANTED) startActivity(intent)
                    } else {
                        tts.speak("$name ${getString(R.string.tts_contact_not_found)}")
                    }
                }
            }
            is VoiceCommandProcessor.VoiceCommand.SaveContact -> {
                startActivity(Intent(this, AddContactActivity::class.java)
                    .putExtra("voice_mode", true))
            }
            else -> handleGlobalCommand(cmd, spokenText)
        }
    }
}
