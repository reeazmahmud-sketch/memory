package com.bengali.phonecontroller

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject

data class Note(val id: Long, val title: String, val content: String, val timestamp: Long)

class NotesActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var btnAdd: Button

    companion object {
        private const val PREFS = "bengali_notes"
        private const val KEY_NOTES = "notes_json"

        fun loadNotes(context: Context): MutableList<Note> {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val json = prefs.getString(KEY_NOTES, "[]") ?: "[]"
            val array = JSONArray(json)
            val notes = mutableListOf<Note>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                notes.add(Note(
                    id = obj.getLong("id"),
                    title = obj.getString("title"),
                    content = obj.getString("content"),
                    timestamp = obj.getLong("ts")
                ))
            }
            return notes.sortedByDescending { it.timestamp }.toMutableList()
        }

        fun saveNotes(context: Context, notes: List<Note>) {
            val array = JSONArray()
            notes.forEach { note ->
                val obj = JSONObject().apply {
                    put("id", note.id)
                    put("title", note.title)
                    put("content", note.content)
                    put("ts", note.timestamp)
                }
                array.put(obj)
            }
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_NOTES, array.toString()).apply()
        }

        fun addNote(context: Context, title: String, content: String) {
            val notes = loadNotes(context).toMutableList()
            notes.add(Note(System.currentTimeMillis(), title, content, System.currentTimeMillis()))
            saveNotes(context, notes)
        }

        fun deleteNote(context: Context, id: Long) {
            val notes = loadNotes(context).filter { it.id != id }
            saveNotes(context, notes)
        }
    }

    private var notes = mutableListOf<Note>()
    private lateinit var adapter: NotesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notes)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)
        recyclerView = findViewById(R.id.recyclerNotes)
        tvEmpty = findViewById(R.id.tvEmpty)
        btnAdd = findViewById(R.id.btnAdd)

        setupMicButton(micBtn, statusText)

        adapter = NotesAdapter(
            notes = notes,
            onRead = { note -> tts.speak("${note.title}। ${note.content}") },
            onDelete = { note ->
                deleteNote(this, note.id)
                loadNotes2()
                tts.speak(getString(R.string.note_saved))
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnAdd.setOnClickListener {
            startActivity(Intent(this, AddNoteActivity::class.java))
        }

        tts.speak("${getString(R.string.notes_title)}। নোট পড়তে নোটে চাপুন।")
    }

    override fun onResume() {
        super.onResume()
        loadNotes2()
    }

    private fun loadNotes2() {
        notes.clear()
        notes.addAll(loadNotes(this))
        adapter.notifyDataSetChanged()
        tvEmpty.visibility = if (notes.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }

    override fun onVoiceResult(spokenText: String) {
        val cmd = VoiceCommandProcessor.parse(spokenText)
        when (cmd) {
            is VoiceCommandProcessor.VoiceCommand.OpenNotes,
            is VoiceCommandProcessor.VoiceCommand.SaveNote -> {
                startActivity(Intent(this, AddNoteActivity::class.java)
                    .putExtra("voice_mode", true))
            }
            else -> handleGlobalCommand(cmd, spokenText)
        }
    }
}
