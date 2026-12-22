package com.bengali.phonecontroller

import android.content.Context
import android.content.pm.PackageManager

/**
 * Runs once per app version bump.  Add a new migration block each time a
 * SharedPreferences key is renamed, a feature is removed, or stored data
 * format changes — so upgrades never leave the app in a broken state.
 *
 * Call AppMigration.runIfNeeded(context) from SplashActivity.onCreate().
 */
object AppMigration {

    private const val PREFS = "alo_prefs"
    private const val KEY_LAST_VERSION = "last_migrated_version"

    fun runIfNeeded(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val currentVersion = getVersionCode(context)
        val lastVersion = prefs.getLong(KEY_LAST_VERSION, 0L)

        if (currentVersion <= lastVersion) return

        // ── Migration table ───────────────────────────────────────────────
        // Add a new block here whenever a future version changes stored data.
        // Keep old blocks: they guard against skipped-version upgrades.

        // v1 → v2 example (placeholder, safe to leave in):
        // if (lastVersion < 2) {
        //     prefs.edit().remove("deprecated_key").apply()
        // }

        // Always mark migration complete
        prefs.edit().putLong(KEY_LAST_VERSION, currentVersion).apply()
    }

    private fun getVersionCode(context: Context): Long {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        } catch (e: PackageManager.NameNotFoundException) {
            1L
        }
    }
}
