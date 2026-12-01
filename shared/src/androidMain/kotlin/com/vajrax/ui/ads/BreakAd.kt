package com.vajrax.ui.ads

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.vajrax.core.log.VxLog
import java.lang.ref.WeakReference

@Composable
actual fun rememberBreakAd(adUnitId: String): BreakAd {
    val context = LocalContext.current
    val unitId = AdMobConfig.resolveInterstitialId(adUnitId)
    // One per ad unit for the whole process, like the rewarded ad.
    val ad = remember(unitId) { BreakAd.forUnit(unitId) }
    val activity = context.findActivity()
    SideEffect {
        ad.host = activity?.let(::WeakReference)
        ad.appContext = context.applicationContext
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
    internal var appContext: Context? = null

    actual fun prepare() {
        val context = appContext ?: return
        val blocked = blockReason(context)
        if (blocked == null) loadIfNeeded(context) else VxLog.w(TAG, "Break ad not loaded: $blocked")
    }

    actual fun showAtBreak(onDone: () -> Unit) {
        val activity = host?.get()?.takeIf { it.isInForeground() }
        val ad = interstitial?.takeIf { System.currentTimeMillis() - loadedAtMs < MAX_AGE_MS }
        val skip = when {
            activity == null -> "app not in front"
            ad == null -> "no ad loaded"
            else -> blockReason(activity)
        }
        if (skip != null || activity == null || ad == null) {
            VxLog.w(TAG, "Break ad skipped: $skip")
            onDone()
            return
        }
        interstitial = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                VxLog.w(TAG, "Break ad shown")
                prefs(activity).edit().putLong(KEY_LAST_SHOWN, System.currentTimeMillis()).apply()
                // The ad covers the screen now: navigate behind it, so nothing depends on the close
                // callback (lost if the process dies or the activity is recreated meanwhile).
                onDone()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) = onDone()
        }
        ad.show(activity)
    }

    /** Why no break ad may show now (consent, ad-free day, new-user grace, 6-hour cap), or null. */
    private fun blockReason(context: Context): String? {
        val now = System.currentTimeMillis()
        return when {
            !AdsGate.canRequestAds -> "no ad consent yet"
            now < AdsGate.adFreeUntilMs -> "ad-free day"
            now - installedAt(context) < AdMobConfig.breakAdGraceMs -> "new install grace"
            now - prefs(context).getLong(KEY_LAST_SHOWN, 0L) < AD_BREAK_INTERVAL_HOURS * HOUR_MS -> "6-hour cap"
            else -> null
        }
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
                    VxLog.w(TAG, "Break ad loaded")
                    interstitial = ad
                    loadedAtMs = System.currentTimeMillis()
                    loading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    VxLog.w(TAG, "Break ad not loaded: error ${error.code}")
                    interstitial = null
                    loading = false
                }
            }
        )
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Never over another app or a closing screen (the activation can finish after the user left). */
    private fun Activity.isInForeground(): Boolean =
        !isFinishing && !isDestroyed &&
            (this as? LifecycleOwner)?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) == true

    internal companion object {
        private const val TAG = "Ads"
        private const val PREFS = "vajrax_ads"
        private const val KEY_LAST_SHOWN = "break_ad_last_shown_ms"
        private const val HOUR_MS = 60L * 60L * 1000L
        private const val MAX_AGE_MS = 55L * 60L * 1000L
        private val byUnit = mutableMapOf<String, BreakAd>()

        @Volatile
        private var installTimeMs = -1L

        /** First install time, read once (a binder call) instead of on every check. */
        private fun installedAt(context: Context): Long {
            if (installTimeMs < 0) {
                installTimeMs = runCatching {
                    context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime
                }.getOrDefault(0L)
            }
            return installTimeMs
        }

        fun forUnit(unitId: String): BreakAd = byUnit.getOrPut(unitId) { BreakAd(unitId) }
    }
}
