package com.vajrax.ui.ads

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.lang.ref.WeakReference

@Composable
actual fun rememberRewardedAdState(adUnitId: String): RewardedAdState {
    val context = LocalContext.current
    val unitId = AdMobConfig.resolveRewardedId(adUnitId)
    // One state per ad unit for the whole process: switching tabs doesn't request a new ad each time.
    val state = remember(unitId) { RewardedAdState.forUnit(unitId) }
    val activity = context.findActivity()
    SideEffect { state.host = activity?.let(::WeakReference) }
    // Loads only after consent and outside an ad-free day (there is nothing to earn then).
    val visible = rememberAdsVisible()
    LaunchedEffect(state, visible) {
        if (visible) state.loadIfNeeded(context.applicationContext)
    }
    return state
}

@Stable
actual class RewardedAdState internal constructor(private val unitId: String) {
    private var rewardedAd: RewardedAd? = null
    private var loadedAtMs = 0L
    private var ready by mutableStateOf(false)
    private var loading by mutableStateOf(false)

    /** The activity that shows the ad; weak so the process-wide state never leaks it. */
    internal var host: WeakReference<Activity>? = null

    actual val isReady: Boolean get() = ready
    actual val isLoading: Boolean get() = loading

    internal fun loadIfNeeded(context: Context) {
        if (loading) return
        // A loaded rewarded ad expires after an hour; reload a stale one.
        if (ready && System.currentTimeMillis() - loadedAtMs < MAX_AGE_MS) return
        ready = false
        loading = true
        RewardedAd.load(
            context,
            unitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    loadedAtMs = System.currentTimeMillis()
                    ready = true
                    loading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    ready = false
                    loading = false
                }
            }
        )
    }

    actual fun show(onReward: () -> Unit, onDismiss: () -> Unit) {
        val ad = rewardedAd
        val activity = host?.get()
        if (ad == null || activity == null || !AdsGate.canRequestAds) {
            onDismiss()
            return
        }
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                used()
                // Closed early: offer it again. Earned: nothing to offer until the ad-free day ends.
                if (earned) onReward() else loadIfNeeded(activity.applicationContext)
                onDismiss()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                used()
                loadIfNeeded(activity.applicationContext)
                onDismiss()
            }
        }
        ad.show(activity) {
            // The reward is granted here, by the ads layer itself: 24 hours without banners.
            earned = true
            AdsGate.grantAdFreeDay(activity)
        }
    }

    /** A rewarded ad shows once; the next one loads when the offer is visible again. */
    private fun used() {
        rewardedAd = null
        ready = false
    }

    internal companion object {
        private const val MAX_AGE_MS = 55L * 60L * 1000L
        private val byUnit = mutableMapOf<String, RewardedAdState>()

        fun forUnit(unitId: String): RewardedAdState = byUnit.getOrPut(unitId) { RewardedAdState(unitId) }
    }
}
