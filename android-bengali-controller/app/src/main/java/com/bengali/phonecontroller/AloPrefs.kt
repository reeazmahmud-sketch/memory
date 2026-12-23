package com.bengali.phonecontroller

import android.content.Context

object AloPrefs {
    private const val PREFS = "alo_settings"
    private const val KEY_WAKE_ENABLED = "wake_word_enabled"
    private const val KEY_VOICE_TIMEOUT = "voice_timeout_ms"

    fun isWakeWordEnabled(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_WAKE_ENABLED, true)

    fun setWakeWordEnabled(ctx: Context, enabled: Boolean) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_WAKE_ENABLED, enabled).apply()
    }

    fun getVoiceTimeoutMs(ctx: Context): Long =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_VOICE_TIMEOUT, 10_000L)

    fun setVoiceTimeoutMs(ctx: Context, ms: Long) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putLong(KEY_VOICE_TIMEOUT, ms).apply()
    }
}
