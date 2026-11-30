package com.vajrax.ui.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

@Composable
actual fun rememberRewardedAdState(adUnitId: String): RewardedAdState {
    val context = LocalContext.current
    val unitId = AdMobConfig.resolveRewardedId(adUnitId)
    val state = remember(unitId) { RewardedAdState(context, unitId) }

    LaunchedEffect(state) {
        state.loadIfNeeded()
    }
    return state
}

@Stable
actual class RewardedAdState(
    private val context: Context,
    private val unitId: String
) {
    private var rewardedAd: RewardedAd? = null
    private var _isReady by mutableStateOf(false)
    private var _isLoading by mutableStateOf(false)
    actual val isReady: Boolean get() = _isReady
    actual val isLoading: Boolean get() = _isLoading

    fun loadIfNeeded() {
        if (_isLoading || _isReady) return
        _isLoading = true
        RewardedAd.load(
            context,
            unitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    _isReady = true
                    _isLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    _isLoading = false
                    _isReady = false
                }
            }
        )
    }

    actual fun show(onReward: () -> Unit, onDismiss: () -> Unit) {
        val ad = rewardedAd
        val activity = context.findActivity()
        if (ad == null || activity == null) {
            loadIfNeeded()
            onDismiss()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isReady = false
                loadIfNeeded()
                onDismiss()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                _isReady = false
                loadIfNeeded()
                onDismiss()
            }
        }
        ad.show(activity) { onReward() }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
