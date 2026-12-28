package com.codewall.studio.ads

import android.app.Activity
import android.content.Context
import com.codewall.studio.R
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class RewardedAdManager(private val context: Context) {

    private var rewardedAd: RewardedAd? = null
    private var isLoading = false

    fun preload(unitIdOverride: String? = null) {
        if (rewardedAd != null || isLoading) return
        isLoading = true
        val unitId = unitIdOverride?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.admob_rewarded_unit_id)

        RewardedAd.load(
            context,
            unitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isLoading = false
                }
            }
        )
    }

    fun show(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        val ad = rewardedAd
        if (ad == null) {
            preload()
            onUnavailable("Ad is still loading — please try again in a few seconds")
            return
        }

        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                preload()
                if (!earned) {
                    onUnavailable("Watch the full ad to unlock Premium wallpapers")
                }
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                preload()
                onUnavailable("Unable to show ad right now")
            }
        }

        ad.show(activity) {
            earned = true
            onRewardEarned()
        }
    }
}
