package com.salman.health.mobile.ads

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.salman.health.mobile.BuildConfig

/**
 * Yalnızca UMP onay akışı reklam isteğine izin verdiğinde (canRequestAds == true) banner reklamı
 * gösterir; aksi halde hiçbir şey çizmez. Sadece :mobile modülünde kullanılır, :wear'da YOKTUR.
 */
@Composable
fun BannerAdView() {
    val canRequestAds by AdsState.canRequestAds.collectAsState()
    if (!canRequestAds) return

    val context = LocalContext.current
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = {
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = BuildConfig.ADMOB_BANNER_UNIT_ID
                loadAd(AdRequest.Builder().build())
            }
        },
    )
}
