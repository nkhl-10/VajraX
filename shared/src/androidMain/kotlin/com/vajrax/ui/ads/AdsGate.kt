package com.vajrax.ui.ads

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.vajrax.core.log.VxLog
import java.util.concurrent.atomic.AtomicBoolean

/**
 * The single gate in front of every ad request:
 * 1. Google UMP asks for consent where the law requires it (EEA, UK, Switzerland, US states).
 * 2. Only when [ConsentInformation.canRequestAds] is true, MobileAds is initialised once (PG max rating).
 * 3. Banners and the rewarded ad render / load only while [canRequestAds] is true.
 *
 * It also owns the rewarded "Ad-free day": a real reward that hides the banner for [AD_FREE_MS].
 * State is Compose snapshot state, so ad slots appear or disappear as soon as it changes.
 */
object AdsGate {
    const val AD_FREE_MS = 24L * 60L * 60L * 1000L
    private const val PREFS = "vajrax_ads"
    private const val KEY_AD_FREE_UNTIL = "ad_free_until_ms"

    private val sdkStarted = AtomicBoolean(false)
    private var consent: ConsentInformation? = null

    /** Consent allows ad requests and the SDK has been started. */
    var canRequestAds by mutableStateOf(false)
        private set

    /** Profile shows "Ad privacy options" only when UMP says the user must be able to change consent. */
    var privacyOptionsRequired by mutableStateOf(false)
        private set

    /** Epoch millis until which no banner is shown (earned with the rewarded ad). */
    var adFreeUntilMs by mutableLongStateOf(0L)
        private set

    /**
     * Call from the activity's onCreate on every launch (Google's recommended flow). A returning
     * user's stored consent is used at once; the form is shown only when it is required and not yet answered.
     */
    fun gatherConsent(activity: Activity) {
        adFreeUntilMs = prefs(activity).getLong(KEY_AD_FREE_UNTIL, 0L)
        val info = UserMessagingPlatform.getConsentInformation(activity)
        consent = info
        info.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) VxLog.w("Ads", "Consent form not shown: ${formError.message}")
                    refresh(activity)
                }
            },
            { requestError ->
                VxLog.w("Ads", "Consent status not updated: ${requestError.message}")
                refresh(activity)
            }
        )
        refresh(activity)
    }

    /** Re-opens the consent form so the user can change their choice (Profile › Ad privacy options). */
    fun showPrivacyOptions(activity: Activity, onError: () -> Unit = {}) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            if (formError != null) {
                VxLog.w("Ads", "Privacy options not shown: ${formError.message}")
                onError()
            }
            refresh(activity)
        }
    }

    /** The rewarded ad was watched to the end: no banner for the next 24 hours. */
    fun grantAdFreeDay(context: Context, nowMs: Long = System.currentTimeMillis()) {
        adFreeUntilMs = nowMs + AD_FREE_MS
        prefs(context).edit().putLong(KEY_AD_FREE_UNTIL, adFreeUntilMs).apply()
    }

    private fun refresh(context: Context) {
        val info = consent ?: return
        privacyOptionsRequired =
            info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        val allowed = info.canRequestAds()
        if (allowed && sdkStarted.compareAndSet(false, true)) {
            MobileAds.setRequestConfiguration(
                RequestConfiguration.Builder()
                    .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_PG)
                    .build()
            )
            val app = context.applicationContext
            // Google recommends initialising off the main thread; ad requests made meanwhile are queued.
            Thread({ MobileAds.initialize(app) {} }, "vajrax-ads-init").start()
        }
        canRequestAds = allowed
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
