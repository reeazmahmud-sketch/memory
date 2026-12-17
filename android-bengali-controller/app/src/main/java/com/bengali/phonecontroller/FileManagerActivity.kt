package com.bengali.phonecontroller

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.*
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FileItem(val file: File, val isDir: Boolean, val name: String, val size: Long, val modified: Long)

class FileManagerActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvCurrentPath: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var btnUp: Button

    private var currentDir = Environment.getExternalStorageDirectory()
    private val history = ArrayDeque<File>()
    private lateinit var adapter: FileAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_file_manager)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)
        recyclerView = findViewById(R.id.recyclerFiles)
        tvCurrentPath = findViewById(R.id.tvCurrentPath)
        tvEmpty = findViewById(R.id.tvEmpty)
        btnUp = findViewById(R.id.btnUp)

        setupMicButton(micBtn, statusText)

        adapter = FileAdapter(
            items = mutableListOf(),
            onClick = { item ->
                if (item.isDir) {
                    history.addLast(currentDir)
                    currentDir = item.file
                    loadDirectory()
                } else {
                    openFile(item.file)
                }
            },
            onSpeak = { item ->
                tts.speak("${item.name}। " +
                    if (item.isDir) "ফোল্ডার"
                    else "${formatSize(item.size)}")
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnUp.setOnClickListener { goUp() }

        loadDirectory()
        tts.speak("${getString(R.string.file_manager_title)}। ফাইল ব্রাউজ করুন।")
    }

    private fun loadDirectory() {
        tvCurrentPath.text = currentDir.absolutePath
        val files = currentDir.listFiles()
            ?.map { FileItem(it, it.isDirectory, it.name, it.length(), it.lastModified()) }
            ?.sortedWith(compareByDescending<FileItem> { it.isDir }.thenBy { it.name.lowercase() })
            ?: emptyList()

        adapter.updateList(files)
        tvEmpty.visibility = if (files.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        btnUp.isEnabled = history.isNotEmpty()
    }

    private fun goUp() {
        if (history.isNotEmpty()) {
            currentDir = history.removeLast()
            loadDirectory()
        }
    }

    private fun openFile(file: File) {
        try {
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            val mime = getMimeType(file.extension)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(intent)
        } catch (e: Exception) {
            tts.speak(getString(R.string.file_cant_open))
        }
    }

    private fun getMimeType(ext: String): String = when (ext.lowercase()) {
        "jpg", "jpeg", "png", "gif", "bmp", "webp" -> "image/*"
        "mp4", "mkv", "avi", "mov", "3gp" -> "video/*"
        "mp3", "aac", "wav", "ogg", "flac" -> "audio/*"
        "pdf" -> "application/pdf"
        "txt" -> "text/plain"
        "apk" -> "application/vnd.android.package-archive"
        "zip" -> "application/zip"
        else -> "*/*"
    }

    private fun formatSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "${bytes}B"
            bytes < 1024 * 1024 -> "${bytes / 1024}KB"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)}MB"
            else -> "${bytes / (1024 * 1024 * 1024)}GB"
        }
    }

    override fun onBackPressed() {
        if (history.isNotEmpty()) goUp() else super.onBackPressed()
    }

    override fun onVoiceResult(spokenText: String) {
        handleGlobalCommand(VoiceCommandProcessor.parse(spokenText), spokenText)
    }
}
