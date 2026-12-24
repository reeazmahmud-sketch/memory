/*
FILE: AloLogger.kt
DATE: 12-24-2026
CREATED BY: Claude (Sonnet 4.6)
PROJECT: ALO Bengali Voice Assistant
VERSION: 1.0.0
================================================================================

Description:
Lightweight file logger for ALO. Writes timestamped entries to external
storage for post-install diagnosis. Readable via file manager on device
or adb pull on Mac. Survives process death.

================================================================================
*/
package com.bengali.phonecontroller

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object AloLogger {
    private var logFile: File? = null
    private val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    fun init(context: Context) {
        val dir = context.getExternalFilesDir(null) ?: return
        logFile = File(dir, "alo-debug.log")
        log("LOGGER", "=== ALO session start ===")
    }

    fun log(tag: String, message: String, level: String = "INFO") {
        val line = "${fmt.format(Date())} [$level][$tag] $message\n"
        try { logFile?.appendText(line) } catch (_: Exception) {}
    }

    fun logSpeechError(errorCode: Int) {
        log("SPEECH", "onError code=$errorCode (${speechErrorName(errorCode)})", "WARN")
    }

    fun logException(tag: String, e: Throwable) {
        log(tag, "${e.javaClass.simpleName}: ${e.message}", "ERROR")
        log(tag, e.stackTraceToString().take(800), "ERROR")
    }

    fun speechErrorName(code: Int) = when (code) {
        1 -> "NETWORK_TIMEOUT"
        2 -> "NETWORK"
        3 -> "AUDIO"
        4 -> "SERVER"
        5 -> "CLIENT"
        6 -> "SPEECH_TIMEOUT"
        7 -> "NO_MATCH"
        8 -> "RECOGNIZER_BUSY"
        9 -> "INSUFFICIENT_PERMISSIONS"
        else -> "UNKNOWN_$code"
    }
}
