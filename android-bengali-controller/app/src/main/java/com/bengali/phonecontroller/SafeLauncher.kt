package com.bengali.phonecontroller

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/**
 * Wraps every startActivity / startActivityForResult call so that:
 * - Removed or renamed activities never crash the app
 * - Missing system intents (camera, browser, settings) fall back gracefully
 * - Any upgrade that changes activity structure keeps existing flows intact
 *
 * Usage: SafeLauncher.open(this, Intent(...)) { tts.speak("unavailable") }
 */
object SafeLauncher {

    fun open(
        context: Context,
        intent: Intent,
        onFailure: (() -> Unit)? = null
    ): Boolean {
        return try {
            if (!canResolve(context, intent)) {
                onFailure?.invoke()
                return false
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            onFailure?.invoke()
            false
        }
    }

    fun openForResult(
        activity: Activity,
        intent: Intent,
        requestCode: Int,
        onFailure: (() -> Unit)? = null
    ): Boolean {
        return try {
            if (!canResolve(activity, intent)) {
                onFailure?.invoke()
                return false
            }
            activity.startActivityForResult(intent, requestCode)
            true
        } catch (e: Exception) {
            onFailure?.invoke()
            false
        }
    }

    /** Returns true only if at least one app / activity can handle this intent. */
    private fun canResolve(context: Context, intent: Intent): Boolean {
        // Explicit intents (component set) always resolve — skip queryIntentActivities.
        // On Android 11+ (API 30), package visibility rules cause queryIntentActivities to
        // return empty for explicit same-app intents, which incorrectly blocks navigation.
        if (intent.component != null) return true
        return context.packageManager.queryIntentActivities(
            intent, PackageManager.MATCH_DEFAULT_ONLY
        ).isNotEmpty()
    }
}
