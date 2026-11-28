package com.salman.health.mobile.settings

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.salman.health.mobile.BuildConfig
import com.salman.health.mobile.ads.AdsConsentManager

@Composable
fun AboutScreen() {
    val context = LocalContext.current
    val activity = context as? Activity
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Hakkında", style = MaterialTheme.typography.titleLarge)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Global Spor, Beslenme ve Sağlık Kontrol Platformu", fontWeight = FontWeight.SemiBold)
                Text("Sürüm ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodyMedium)
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text("Yapımcı", style = MaterialTheme.typography.titleSmall)
                Text("Murat Salman", style = MaterialTheme.typography.bodyLarge)
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Veri Kaynakları", style = MaterialTheme.typography.titleSmall)
                Text("• Open Food Facts (açık besin veritabanı)", style = MaterialTheme.typography.bodyMedium)
                Text("• USDA FoodData Central", style = MaterialTheme.typography.bodyMedium)
                Text("• Open-Meteo (hava durumu)", style = MaterialTheme.typography.bodyMedium)
                Text("• Health Connect (Android sağlık verisi standardı)", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Yasal", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Bu uygulama tıbbi tavsiye vermez; yalnızca bilgilendirme ve kişisel takip amaçlıdır. " +
                        "Ayrıntılı tıbbi sorumluluk reddi için uygulamayı ilk açtığınızda gösterilen metne " +
                        "bakınız.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    "Gizlilik politikası ve kullanım koşulları için Play Store uygulama sayfasındaki " +
                        "bağlantılara bakınız.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (activity != null) {
                    Button(onClick = { AdsConsentManager(activity).showPrivacyOptionsForm {} }) {
                        Text("Gizlilik Tercihleri (Reklam Onayı)")
                    }
                }
            }
        }
    }
}
