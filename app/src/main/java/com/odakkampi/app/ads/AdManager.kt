package com.odakkampi.app.ads

import android.app.Activity
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.odakkampi.app.BuildConfig
import com.odakkampi.app.data.Repo
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Reklam kuralları (kullanıcıyı rahatsız etmemek için):
 *  - Odak sayacı çalışırken hiçbir reklam yok.
 *  - Banner sadece İstatistik ve Denemeler ekranlarının altında.
 *  - Geçiş reklamı yalnızca bir odak oturumu başarıyla bitince, en az 5 dakika arayla,
 *    uygulamanın ilk 2 gününde hiç gösterilmez.
 *  - Ödüllü reklam isteğe bağlıdır: izleyene 24 saat reklamsız kullanım.
 */
object AdManager {
    val ready = MutableStateFlow(false)
    private val started = AtomicBoolean(false)
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private var lastInterstitialAt = 0L

    private const val MIN_GAP_MS = 5 * 60 * 1000L
    private const val GRACE_DAYS_MS = 2 * 24 * 60 * 60 * 1000L

    fun init(activity: Activity) {
        val consent = UserMessagingPlatform.getConsentInformation(activity)
        val params = ConsentRequestParameters.Builder().build()
        consent.requestConsentInfoUpdate(activity, params, {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                if (consent.canRequestAds()) start(activity)
            }
        }, {
            if (consent.canRequestAds()) start(activity)
        })
        if (consent.canRequestAds()) start(activity)
    }

    private fun start(activity: Activity) {
        if (!started.compareAndSet(false, true)) return
        MobileAds.initialize(activity.applicationContext) {
            ready.value = true
            loadInterstitial(activity.applicationContext)
            loadRewarded(activity.applicationContext)
        }
    }

    private fun loadInterstitial(context: Context) {
        InterstitialAd.load(context, BuildConfig.INTERSTITIAL_ID, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad }
                override fun onAdFailedToLoad(error: LoadAdError) { interstitial = null }
            })
    }

    private fun loadRewarded(context: Context) {
        RewardedAd.load(context, BuildConfig.REWARDED_ID, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewarded = ad }
                override fun onAdFailedToLoad(error: LoadAdError) { rewarded = null }
            })
    }

    /** Oturum başarıyla bitince "Tamam"a basıldığında çağrılır. */
    fun maybeShowInterstitial(activity: Activity) {
        val now = System.currentTimeMillis()
        val p = Repo.profile.value
        if (!ready.value || Repo.isAdFree()) return
        if (now - p.installTime < GRACE_DAYS_MS) return
        if (now - lastInterstitialAt < MIN_GAP_MS) return
        val ad = interstitial ?: return
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitial = null
                loadInterstitial(activity.applicationContext)
            }
        }
        lastInterstitialAt = now
        ad.show(activity)
    }

    fun showRewarded(activity: Activity) {
        val ad = rewarded
        if (ad == null) {
            Toast.makeText(activity, "Video şu an hazır değil, birazdan tekrar dene.", Toast.LENGTH_SHORT).show()
            if (ready.value) loadRewarded(activity.applicationContext)
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewarded = null
                loadRewarded(activity.applicationContext)
            }
        }
        ad.show(activity) {
            Repo.grantAdFreeDay()
            Toast.makeText(activity, "24 saat reklamsız kullanım açıldı 🎉", Toast.LENGTH_LONG).show()
        }
    }
}

/** Ekranın altına yerleşen uyarlanabilir banner. Reklamsız günde gösterilmez. */
@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    val ready by AdManager.ready.collectAsState()
    val profile by Repo.profile.collectAsState()
    val adFree = System.currentTimeMillis() < profile.adFreeUntil
    if (!ready || adFree) return
    val widthDp = LocalConfiguration.current.screenWidthDp
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, widthDp))
                adUnitId = BuildConfig.BANNER_ID
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}
