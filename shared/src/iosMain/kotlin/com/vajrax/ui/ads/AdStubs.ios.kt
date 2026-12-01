package com.vajrax.ui.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

actual val isAdsSupported: Boolean = false

@Composable
actual fun rememberAdsVisible(): Boolean = false

/** iOS stub — AdMob iOS SDK is not wired in this KMP project yet. */
@Composable
actual fun AdBanner(adUnitId: String, modifier: Modifier) {
    // No-op on iOS
}

@Composable
actual fun rememberRewardedAdState(adUnitId: String): RewardedAdState = RewardedAdState()

@Stable
actual class RewardedAdState {
    actual val isReady: Boolean get() = false
    actual val isLoading: Boolean get() = false
    actual fun show(onReward: () -> Unit, onDismiss: () -> Unit) {
        onDismiss()
    }
}

@Composable
actual fun rememberBreakAd(adUnitId: String): BreakAd = BreakAd()

@Stable
actual class BreakAd {
    actual fun prepare() = Unit

    actual fun showAtBreak(onDone: () -> Unit) = onDone()
}
