package com.vajrax.ui.ads

/** Runtime AdMob unit IDs populated by VajraApplication from BuildConfig. */
object AdMobConfig {
    const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"

    @Volatile
    var bannerUnitId: String = ""

    @Volatile
    var rewardedUnitId: String = ""

    fun resolveBannerId(overrideId: String): String =
        overrideId.ifEmpty { bannerUnitId.ifEmpty { TEST_BANNER_ID } }

    fun resolveRewardedId(overrideId: String): String =
        overrideId.ifEmpty { rewardedUnitId.ifEmpty { TEST_REWARDED_ID } }
}
