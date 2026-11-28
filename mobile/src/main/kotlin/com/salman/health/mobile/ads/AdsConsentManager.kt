package com.salman.health.mobile.ads

import android.app.Activity
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import com.salman.health.mobile.BuildConfig

/**
 * AdMob reklamlarını göstermeden önce GDPR/UMP (User Messaging Platform) onay akışını yönetir.
 * Her uygulama açılışında çağrılmalıdır; UMP SDK'sı kullanıcının coğrafi bölgesine göre onay
 * formu gösterip göstermeyeceğine kendisi karar verir (ör. EEA/İngiltere dışında form gösterilmez).
 */
class AdsConsentManager(private val activity: Activity) {

    // UMP SDK, ConsentInformation'ı kendi içinde süreç genelinde tek bir örnek olarak tutar;
    // bu yüzden her çağrıda taze alınması (lateinit yerine) hangi sırayla/hangi Activity'den
    // kullanılırsa kullanılsın her zaman güncel durumu yansıtır.
    private val consentInformation: ConsentInformation
        get() = UserMessagingPlatform.getConsentInformation(activity)

    /** Her uygulama açılışında çağrılır. [onComplete] reklam isteği yapılabilir hale gelince tetiklenir. */
    fun gatherConsent(onComplete: (canRequestAds: Boolean) -> Unit) {
        val paramsBuilder = ConsentRequestParameters.Builder()

        if (BuildConfig.DEBUG) {
            // Sadece debug derlemelerinde: onay formunu EEA dışında da test edebilmek için.
            val debugSettings = ConsentDebugSettings.Builder(activity)
                .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                .build()
            paramsBuilder.setConsentDebugSettings(debugSettings)
        }

        consentInformation.requestConsentInfoUpdate(
            activity,
            paramsBuilder.build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    finishGathering(onComplete)
                }
            },
            {
                // Hata: UMP SDK önceki oturumdaki onay durumunu kullanır.
                finishGathering(onComplete)
            },
        )
    }

    private fun finishGathering(onComplete: (Boolean) -> Unit) {
        val canRequestAds = consentInformation.canRequestAds()
        if (canRequestAds) {
            MobileAds.initialize(activity)
        }
        onComplete(canRequestAds)
    }

    val isPrivacyOptionsRequired: Boolean
        get() = consentInformation.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    /** Ayarlar ekranındaki "Gizlilik Tercihleri" gibi bir giriş noktasından çağrılır. */
    fun showPrivacyOptionsForm(onDismissed: (FormError?) -> Unit) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity, onDismissed)
    }
}
