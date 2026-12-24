/*
FILE: AloCrashGuard.kt
DATE: 12-24-2026
CREATED BY: Claude (Sonnet 4.6)
PROJECT: ALO Bengali Voice Assistant
VERSION: 1.0.0
================================================================================

Description:
Autonomous self-healing layer for ALO. Classifies every speech recognition
error and applies an in-app recovery strategy — no external agent or human
involvement required. Fatal errors trigger degraded mode (tap-only) rather
than a crash. Unhandled exceptions are logged before the process exits;
START_STICKY restarts the service automatically.

Recovery ladder:
  NO_MATCH / SPEECH_TIMEOUT  → retry fast (normal flow)
  RECOGNIZER_BUSY            → back off 3 s
  AUDIO / CLIENT             → destroy + recreate recognizer, back off 2 s
  SERVER                     → back off 10 s
  NETWORK / NETWORK_TIMEOUT  → back off 15 s
  INSUFFICIENT_PERMISSIONS   → degraded mode (tap-only, service stays alive)
  unknown                    → degraded mode

================================================================================
*/
package com.bengali.phonecontroller

import android.content.Context
import android.content.Intent
import android.speech.SpeechRecognizer

object AloCrashGuard {

    // Returns retry delay in ms. -1 means unrecoverable → enter degraded mode.
    fun handleSpeechError(errorCode: Int, context: Context): Long {
        AloLogger.logSpeechError(errorCode)
        return when (errorCode) {
            SpeechRecognizer.ERROR_NO_MATCH        -> 300L
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT  -> 500L
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> 3_000L
            SpeechRecognizer.ERROR_AUDIO           -> 2_000L
            SpeechRecognizer.ERROR_CLIENT          -> 2_000L
            SpeechRecognizer.ERROR_SERVER          -> 10_000L
            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> 15_000L
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                AloLogger.log("CRASH_GUARD", "FATAL: mic permission denied — degraded mode", "FATAL")
                enterDegradedMode(context)
                -1L
            }
            else -> {
                AloLogger.log("CRASH_GUARD", "Unknown error $errorCode — degraded mode", "FATAL")
                enterDegradedMode(context)
                -1L
            }
        }
    }

    // Install before service loop starts. Logs crash then lets START_STICKY revive the service.
    fun installCrashCatcher(previousHandler: Thread.UncaughtExceptionHandler?) {
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            AloLogger.log("CRASH_GUARD", "UNHANDLED CRASH on thread '${thread.name}'", "FATAL")
            AloLogger.logException("CRASH_GUARD", throwable)
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    // Degrade gracefully: broadcast tells MainActivity to show tap-only UI.
    // Service stays alive and foreground notification remains visible.
    private fun enterDegradedMode(context: Context) {
        AloLogger.log("CRASH_GUARD", "Entering degraded mode (tap-only)", "WARN")
        context.sendBroadcast(
            Intent(AloWakeWordService.ACTION_DEGRADED_MODE).setPackage(context.packageName)
        )
    }
}
