package com.tlatronik.caffeinate.data

import android.content.Context

/** The one keep-awake session that is running, saved so it survives leaving the screen. */
object CaffeineSession {

    private const val PREFS = "caffeine_session"
    private const val KEY_ACTIVE = "active"
    private const val KEY_END_AT = "end_at"

    /** [endAt] is null for "No timeout". */
    data class Active(val endAt: Long?)

    fun start(context: Context, minutes: Int) {
        val endAt = if (minutes == 0) null else System.currentTimeMillis() + minutes * 60_000L
        prefs(context).edit()
            .putBoolean(KEY_ACTIVE, true)
            .putLong(KEY_END_AT, endAt ?: 0L)
            .putBoolean("indefinite", minutes == 0)
            .apply()
    }

    /** The running session, or null once it has been stopped or has run out. */
    fun current(context: Context): Active? {
        val p = prefs(context)
        if (!p.getBoolean(KEY_ACTIVE, false)) return null
        if (p.getBoolean("indefinite", false)) return Active(null)
        val endAt = p.getLong(KEY_END_AT, 0L)
        return if (System.currentTimeMillis() < endAt) Active(endAt) else {
            stop(context)
            null
        }
    }

    fun stop(context: Context) {
        prefs(context).edit().clear().apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
