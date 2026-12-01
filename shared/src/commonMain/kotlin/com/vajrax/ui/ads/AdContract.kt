package com.vajrax.ui.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

/** Whether AdMob ads are supported on this platform (true on Android). */
expect val isAdsSupported: Boolean

/**
 * True while ads may show: consent allows ad requests and no "Ad-free day" reward is running.
 * Recomposes when either changes (consent answered, reward earned, reward expired).
 */
@Composable
expect fun rememberAdsVisible(): Boolean

/**
 * Platform-specific banner ad (Android: AdMob anchored adaptive banner; others: no-op).
 * Renders nothing, padding included, while [rememberAdsVisible] is false or no ad could be loaded.
 */
@Composable
expect fun AdBanner(
    adUnitId: String = "",
    modifier: Modifier = Modifier
)

/** Loads and manages the "Ad-free day" rewarded ad. Platform-specific. */
@Composable
expect fun rememberRewardedAdState(adUnitId: String = ""): RewardedAdState

/** Holds the loaded rewarded ad state and triggers presentation. */
@Stable
expect class RewardedAdState {
    val isReady: Boolean
    val isLoading: Boolean

    /**
     * Shows the ad. When the user earns the reward, the platform grants it (24 h without banners)
     * before [onReward] runs, so the reward never depends on the caller.
     */
    fun show(onReward: () -> Unit, onDismiss: () -> Unit = {})
}

/**
 * A full-screen ad for natural breaks (Android: AdMob interstitial), kept rare on purpose:
 * only after the user finishes a step (starting a routine from a template), never during
 * onboarding or when the app opens, at most once every [AD_BREAK_INTERVAL_HOURS] hours, never
 * during an "Ad-free day", and only if an ad is already loaded (it never makes the user wait).
 */
@Composable
expect fun rememberBreakAd(adUnitId: String = ""): BreakAd

const val AD_BREAK_INTERVAL_HOURS = 6

@Stable
expect class BreakAd {
    /** Loads an ad if one could be shown soon (call when the user is about to reach a break). */
    fun prepare()

    /**
     * Shows the ad if every rule above allows it. [onDone] runs once: as soon as the ad covers the
     * screen (so what's behind it can change unseen), or at once when no ad is shown.
     */
    fun showAtBreak(onDone: () -> Unit = {})
}
