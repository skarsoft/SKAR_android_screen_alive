package com.gointern.skarscreenalive

import android.content.Context
import android.provider.Settings

/**
 * Single source of truth for the "keep screen alive" toggle, shared by
 * [MainActivity] and [ScreenAliveTileService]. Rather than a wake lock or
 * foreground service, this works by directly rewriting the system screen-off
 * timeout, which holds regardless of which app is in the foreground and
 * needs no persistent notification.
 */
object ScreenAliveController {

    private const val PREFS_NAME = "screen_alive_prefs"
    private const val KEY_IS_ACTIVE = "is_active"
    private const val KEY_SAVED_TIMEOUT_MS = "saved_timeout_ms"

    /** Effectively "never" for [Settings.System.SCREEN_OFF_TIMEOUT] (~24.8 days). */
    const val NEVER_TIMEOUT_MS: Int = Int.MAX_VALUE

    /** Fallback timeout used when no prior value was ever saved. */
    const val DEFAULT_TIMEOUT_MS: Long = 30_000L

    /**
     * Given the timeout that was saved before enabling (or null if none was
     * ever saved), returns the value that should be restored when disabling.
     * Falls back to [DEFAULT_TIMEOUT_MS] if nothing was saved, or if the
     * saved value is non-positive (defensive: a zero/negative timeout would
     * leave the screen unusable).
     */
    fun computeRestoreTimeoutMs(savedTimeoutMs: Long?): Long {
        if (savedTimeoutMs == null || savedTimeoutMs <= 0L) {
            return DEFAULT_TIMEOUT_MS
        }
        return savedTimeoutMs
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasPermission(context: Context): Boolean =
        Settings.System.canWrite(context)

    /**
     * Whether the toggle is currently active. If the stored flag says active
     * but [WRITE_SETTINGS][hasPermission] has since been revoked, the app
     * can no longer guarantee the effect holds — this corrects the stored
     * flag to false as a side effect and returns false.
     */
    fun isActive(context: Context): Boolean {
        val storedActive = prefs(context).getBoolean(KEY_IS_ACTIVE, false)
        if (storedActive && !hasPermission(context)) {
            prefs(context).edit().putBoolean(KEY_IS_ACTIVE, false).apply()
            return false
        }
        return storedActive
    }

    /**
     * Saves the current screen timeout and sets it to [NEVER_TIMEOUT_MS].
     * Returns false (and makes no changes) if [hasPermission] is false or
     * the write is rejected at the OS level.
     */
    fun enable(context: Context): Boolean {
        if (!hasPermission(context)) return false
        return try {
            val current = Settings.System.getLong(
                context.contentResolver,
                Settings.System.SCREEN_OFF_TIMEOUT,
                DEFAULT_TIMEOUT_MS
            )
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_OFF_TIMEOUT,
                NEVER_TIMEOUT_MS
            )
            prefs(context).edit()
                .putLong(KEY_SAVED_TIMEOUT_MS, current)
                .putBoolean(KEY_IS_ACTIVE, true)
                .apply()
            true
        } catch (e: SecurityException) {
            false
        }
    }

    /**
     * Restores the previously saved screen timeout (or the default if none
     * was saved) and clears the active flag. Safe to call even if not
     * currently active.
     */
    fun disable(context: Context) {
        val saved = if (prefs(context).contains(KEY_SAVED_TIMEOUT_MS)) {
            prefs(context).getLong(KEY_SAVED_TIMEOUT_MS, DEFAULT_TIMEOUT_MS)
        } else {
            null
        }
        val restoreTo = computeRestoreTimeoutMs(saved)
        try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_OFF_TIMEOUT,
                restoreTo.toInt()
            )
        } catch (e: SecurityException) {
            // Permission was revoked; nothing more we can do here.
        }
        prefs(context).edit()
            .putBoolean(KEY_IS_ACTIVE, false)
            .apply()
    }
}
