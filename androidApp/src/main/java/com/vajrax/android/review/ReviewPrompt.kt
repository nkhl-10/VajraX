package com.vajrax.android.review

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.android.play.core.review.ReviewManagerFactory
import com.vajrax.core.log.VxLog

/**
 * When to ask for a Google Play rating, and opening the store page.
 *
 * Asked only at a good moment (the user just finished every habit for the day), and only when:
 * the app was installed at least [MIN_INSTALL_DAYS] days ago, the user has had at least
 * [MIN_GOOD_DAYS] such days, and we haven't asked in the last [INTERVAL_DAYS] days. Google Play adds
 * its own quota and may show nothing. Nothing is offered in return for a rating (Play policy).
 */
object ReviewPrompt {
    private const val PREFS = "vajrax_review"
    private const val KEY_LAST_ASKED = "last_asked_ms"
    private const val KEY_GOOD_DAYS = "good_days"
    private const val KEY_LAST_GOOD_DAY = "last_good_epoch_day"
    private const val DAY_MS = 24L * 60L * 60L * 1000L
    private const val MIN_INSTALL_DAYS = 7
    private const val MIN_GOOD_DAYS = 3
    private const val INTERVAL_DAYS = 60

    fun onGoodMoment(activity: Activity, nowMs: Long = System.currentTimeMillis()) {
        val prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val today = nowMs / DAY_MS
        var goodDays = prefs.getInt(KEY_GOOD_DAYS, 0)
        if (prefs.getLong(KEY_LAST_GOOD_DAY, -1L) != today) {
            goodDays += 1
            prefs.edit().putInt(KEY_GOOD_DAYS, goodDays).putLong(KEY_LAST_GOOD_DAY, today).apply()
        }
        val installedAt = runCatching {
            activity.packageManager.getPackageInfo(activity.packageName, 0).firstInstallTime
        }.getOrDefault(nowMs)
        val due = nowMs - installedAt >= MIN_INSTALL_DAYS * DAY_MS &&
            goodDays >= MIN_GOOD_DAYS &&
            nowMs - prefs.getLong(KEY_LAST_ASKED, 0L) >= INTERVAL_DAYS * DAY_MS
        if (!due) return
        prefs.edit().putLong(KEY_LAST_ASKED, nowMs).apply()
        val manager = ReviewManagerFactory.create(activity)
        manager.requestReviewFlow().addOnCompleteListener { request ->
            if (request.isSuccessful && !activity.isFinishing) {
                manager.launchReviewFlow(activity, request.result)
            } else {
                VxLog.w("Review", "Review flow not available: ${request.exception?.message}")
            }
        }
    }

    /** Opens VAJRAX in the Play Store app, or on the web when the store app is missing. */
    fun openStoreListing(context: Context) {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(market)
        } catch (_: ActivityNotFoundException) {
            val web = Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, web).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }
}
