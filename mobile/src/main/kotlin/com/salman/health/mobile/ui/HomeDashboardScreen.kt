package com.salman.health.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.salman.health.mobile.ads.BannerAdView

@Composable
fun HomeDashboardScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Bugüne Genel Bakış", style = MaterialTheme.typography.titleLarge)

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Tıbbi Bilgilendirme", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Buradaki değerler genel tahminlerdir, tıbbi tavsiye yerine geçmez. " +
                        "Ayrıntı için Ayarlar > Hakkında bölümüne bakın.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        DashboardMetricCard(title = "Beslenme", subtitle = "Kamera ile fotoğraf çekerek veya Beslenme sekmesinden manuel olarak öğün ekleyin.")
        DashboardMetricCard(title = "Koşu & Hava Durumu", subtitle = "Konumunuza göre koşu uygunluk skoru, kıyafet önerisi ve hava kötüyse otomatik ev antrenmanı için \"Koşu\" sekmesine bakın.")
        DashboardMetricCard(title = "Sağlık Takibi", subtitle = "BMI, BMR, TDEE, su ihtiyacı, tansiyon geçmişi, GPS koşu takibi ve hatırlatıcılar için \"Sağlık\" sekmesine bakın.")
        DashboardMetricCard(title = "Wear OS", subtitle = "Saatinizle canlı nabız senkronizasyonu \"Sağlık\" sekmesinde görüntülenir.")

        // Gizlilik onayı (UMP) tamamlanıp izin verilene kadar hiçbir şey göstermez.
        BannerAdView()
    }
}

@Composable
private fun DashboardMetricCard(title: String, subtitle: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
