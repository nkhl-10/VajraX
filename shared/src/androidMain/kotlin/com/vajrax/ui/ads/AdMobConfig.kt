package com.vajrax.ui.ads

/** Runtime AdMob unit IDs populated by VajraApplication from BuildConfig. */
object AdMobConfig {
    const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"
    const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"

    @Volatile
    var bannerUnitId: String = ""

    @Volatile
    var rewardedUnitId: String = ""

    @Volatile
    var interstitialUnitId: String = ""

    /** No break ads this long after install, so a new user first gets to know the app (debug: 0). */
    @Volatile
    var breakAdGraceMs: Long = 24L * 60L * 60L * 1000L

    fun resolveBannerId(overrideId: String): String =
        overrideId.ifEmpty { bannerUnitId.ifEmpty { TEST_BANNER_ID } }

    fun resolveRewardedId(overrideId: String): String =
        overrideId.ifEmpty { rewardedUnitId.ifEmpty { TEST_REWARDED_ID } }

    fun resolveInterstitialId(overrideId: String): String =
        overrideId.ifEmpty { interstitialUnitId.ifEmpty { TEST_INTERSTITIAL_ID } }
}
