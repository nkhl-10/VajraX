package com.vajrax.ui.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import kotlinx.coroutines.delay

actual val isAdsSupported: Boolean = true

@Composable
actual fun rememberAdsVisible(): Boolean {
    val allowed = AdsGate.canRequestAds
    val adFreeUntil = AdsGate.adFreeUntilMs
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    // Brings the banner back when an "Ad-free day" ends while the screen is open.
    LaunchedEffect(adFreeUntil) {
        now = System.currentTimeMillis()
        val wait = adFreeUntil - now
        if (wait > 0) {
            delay(wait)
            now = System.currentTimeMillis()
        }
    }
    return allowed && now >= adFreeUntil
}

@Composable
actual fun AdBanner(adUnitId: String, modifier: Modifier) {
    if (!rememberAdsVisible()) return
    // Offline (normal for this app): no slot at all, so no space is reserved and then dropped.
    val context = LocalContext.current
    val online = remember { context.hasInternet() }
    if (!online) return
    // No fill or offline: drop the slot instead of leaving an empty gap. Retried next time the screen opens.
    var failed by remember { mutableStateOf(false) }
    if (failed) return
    val unitId = AdMobConfig.resolveBannerId(adUnitId)
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        AnchoredBanner(unitId, maxWidth.value.toInt(), onFailed = { failed = true })
    }
}

/**
 * Anchored adaptive banner sized to the slot width. Its space is reserved before the ad arrives,
 * so nothing below it jumps under the user's finger; it pauses and resumes with the activity and is
 * destroyed when it leaves the screen.
 */
@Composable
private fun AnchoredBanner(unitId: String, widthDp: Int, onFailed: () -> Unit) {
    val context = LocalContext.current
    val adSize = remember(widthDp) {
        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
            .takeUnless { it == AdSize.INVALID } ?: AdSize.BANNER
    }
    val adView = remember(unitId, adSize) {
        AdView(context).apply {
            setAdSize(adSize)
            adUnitId = unitId
        }
    }
    val reportFailure by rememberUpdatedState(onFailed)
    val lifecycle = (context.findActivity() as? LifecycleOwner)?.lifecycle
    DisposableEffect(adView, lifecycle) {
        adView.adListener = object : AdListener() {
            override fun onAdFailedToLoad(error: LoadAdError) = reportFailure()
        }
        adView.loadAd(AdRequest.Builder().build())
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adView.resume()
                Lifecycle.Event.ON_PAUSE -> adView.pause()
                else -> Unit
            }
        }
        lifecycle?.addObserver(observer)
        onDispose {
            lifecycle?.removeObserver(observer)
            adView.destroy()
        }
    }
    key(adView) {
        AndroidView(factory = { adView }, modifier = Modifier.size(adSize.width.dp, adSize.height.dp))
    }
}

private fun Context.hasInternet(): Boolean {
    val cm = getSystemService(ConnectivityManager::class.java) ?: return false
    val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
    // VALIDATED: a captive portal or a dead Wi-Fi counts as offline, so no slot is reserved for nothing.
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
