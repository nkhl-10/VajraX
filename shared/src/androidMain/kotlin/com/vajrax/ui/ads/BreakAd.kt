package com.vajrax.ui.ads

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.lang.ref.WeakReference

@Composable
actual fun rememberBreakAd(adUnitId: String): BreakAd {
    val context = LocalContext.current
    val unitId = AdMobConfig.resolveInterstitialId(adUnitId)
    // One per ad unit for the whole process, like the rewarded ad.
    val ad = remember(unitId) { BreakAd.forUnit(unitId) }
    val activity = context.findActivity()
    SideEffect { ad.host = activity?.let(::WeakReference) }
    // Preload only while it could be shown: consent given, no ad-free day, and the cap allows it.
    val visible = rememberAdsVisible()
    LaunchedEffect(ad, visible) {
        if (visible && ad.allowedNow(context)) ad.loadIfNeeded(context.applicationContext)
    }
    return ad
}

@Stable
actual class BreakAd internal constructor(private val unitId: String) {
    private var interstitial: InterstitialAd? = null
    private var loadedAtMs = 0L
    private var loading = false

    /** The activity that shows the ad; weak so the process-wide state never leaks it. */
    internal var host: WeakReference<Activity>? = null

    actual fun showAtBreak(onDone: () -> Unit) {
        val activity = host?.get()
        val ad = interstitial?.takeIf { System.currentTimeMillis() - loadedAtMs < MAX_AGE_MS }
        if (activity == null || ad == null || !allowedNow(activity)) {
            onDone()
            return
        }
        interstitial = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                prefs(activity).edit().putLong(KEY_LAST_SHOWN, System.currentTimeMillis()).apply()
            }

            override fun onAdDismissedFullScreenContent() = onDone()

            override fun onAdFailedToShowFullScreenContent(error: AdError) = onDone()
        }
        ad.show(activity)
    }

    /** Consent, no ad-free day, past the new-user grace period and the 6-hour cap. */
    internal fun allowedNow(context: Context): Boolean {
        if (!AdsGate.canRequestAds) return false
        val now = System.currentTimeMillis()
        if (now < AdsGate.adFreeUntilMs) return false
        val installedAt = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime
        }.getOrDefault(0L)
        if (now - installedAt < AdMobConfig.breakAdGraceMs) return false
        val lastShown = prefs(context).getLong(KEY_LAST_SHOWN, 0L)
        return now - lastShown >= AD_BREAK_INTERVAL_HOURS * HOUR_MS
    }

    internal fun loadIfNeeded(context: Context) {
        if (loading) return
        if (interstitial != null && System.currentTimeMillis() - loadedAtMs < MAX_AGE_MS) return
        loading = true
        InterstitialAd.load(
            context,
            unitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitial = ad
                    loadedAtMs = System.currentTimeMillis()
                    loading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitial = null
                    loading = false
                }
            }
        )
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    internal companion object {
        private const val PREFS = "vajrax_ads"
        private const val KEY_LAST_SHOWN = "break_ad_last_shown_ms"
        private const val HOUR_MS = 60L * 60L * 1000L
        private const val MAX_AGE_MS = 55L * 60L * 1000L
        private val byUnit = mutableMapOf<String, BreakAd>()

        fun forUnit(unitId: String): BreakAd = byUnit.getOrPut(unitId) { BreakAd(unitId) }
    }
}
