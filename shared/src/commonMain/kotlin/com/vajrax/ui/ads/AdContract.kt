package com.vajrax.ui.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

/** Whether AdMob ads are supported on this platform (true on Android). */
expect val isAdsSupported: Boolean

/** Platform-specific banner ad (Android: AdMob; others: no-op). */
@Composable
expect fun AdBanner(
    adUnitId: String = "",
    modifier: Modifier = Modifier
)

/** Loads and manages a rewarded ad. Platform-specific. */
@Composable
expect fun rememberRewardedAdState(adUnitId: String = ""): RewardedAdState

/** Holds the loaded rewarded ad state and triggers presentation. */
@Stable
expect class RewardedAdState {
    val isReady: Boolean
    val isLoading: Boolean
    fun show(onReward: () -> Unit, onDismiss: () -> Unit = {})
}
