package com.vajrax.android.privacy

import android.content.Context
import android.content.pm.ApplicationInfo
import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Crashlytics runs only after the user has seen the Welcome notice ("Free with ads … crash reports")
 * and only while Profile › Crash reports is on. The manifest keeps collection off until then, and
 * reports captured before the notice (or while off) are deleted, never sent. Debug builds never send.
 */
object CrashReporting {
    private const val PREFS = "vajrax_privacy"
    private const val KEY_NOTICE_ACCEPTED = "privacy_notice_accepted"
    private const val KEY_CRASH_REPORTS = "crash_reports_enabled"

    fun noticeAccepted(context: Context): Boolean = prefs(context).getBoolean(KEY_NOTICE_ACCEPTED, false)

    /** The user's own switch (on by default once the notice was shown). */
    fun userEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_CRASH_REPORTS, true)

    fun acceptNotice(context: Context) {
        prefs(context).edit().putBoolean(KEY_NOTICE_ACCEPTED, true).apply()
        apply(context)
    }

    fun setUserEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_CRASH_REPORTS, enabled).apply()
        apply(context)
    }

    /** Pushes the current choice to Crashlytics. Call at start-up and after every change. */
    fun apply(context: Context) {
        val debug = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        val enabled = !debug && noticeAccepted(context) && userEnabled(context)
        val crashlytics = FirebaseCrashlytics.getInstance()
        crashlytics.isCrashlyticsCollectionEnabled = enabled
        if (!enabled) crashlytics.deleteUnsentReports()
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
