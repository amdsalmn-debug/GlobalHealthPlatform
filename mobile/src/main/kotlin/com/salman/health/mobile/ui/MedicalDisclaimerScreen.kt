package com.salman.health.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Uygulama ilk açılışta ve kalıcı onay verilene kadar bu ekranın arkasında kilitli kalır.
 * Bu, spesifikasyonun "zorunlu tıbbi sorumluluk reddi" gereksinimini karşılar: hiçbir
 * sağlık/beslenme özelliği bu onay olmadan kullanılamaz.
 */
@Composable
fun MedicalDisclaimerScreen(onAccept: () -> Unit) {
    var understood by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text("Tıbbi Sorumluluk Reddi", style = MaterialTheme.typography.titleLarge)
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    "Global Spor, Beslenme ve Sağlık Kontrol Platformu yalnızca genel bilgilendirme ve " +
                        "kişisel takip amaçlıdır. Bu uygulama bir tıbbi cihaz değildir, tanı koymaz, tedavi " +
                        "önermez ve bir doktor, diyetisyen veya sağlık profesyonelinin yerini tutmaz.",
                )
                Text(
                    "Uygulamadaki kalori, besin değeri, tansiyon, nabız, BMI/BMR/TDEE ve antrenman önerileri " +
                        "genel formüllere ve kullanıcı/AI tarafından sağlanan verilere dayanan tahminlerdir; " +
                        "bireysel sağlık durumunuza göre hatalı veya eksik olabilir.",
                )
                Text(
                    "Göğüs ağrısı, nefes darlığı, baş dönmesi, anormal tansiyon/nabız değerleri veya herhangi " +
                        "bir acil sağlık belirtisi yaşarsanız derhal bir sağlık kuruluşuna başvurun veya acil " +
                        "servisi (112) arayın. Egzersiz, beslenme veya ilaç düzeninizde değişiklik yapmadan " +
                        "önce mutlaka bir hekime danışın.",
                )
                Text(
                    "Yapay zeka destekli yemek fotoğrafı analizi yaklaşık bir tahmindir; alerji, intolerans " +
                        "veya tıbbi beslenme kısıtlaması olan kullanıcılar sonuçları tek başına esas almamalı, " +
                        "ambalaj etiketini veya uzman görüşünü doğrulamalıdır.",
                )
                Text(
                    "Bu uygulamayı kullanarak yukarıdaki sınırlamaları kabul ettiğinizi ve tüm sağlık " +
                        "kararlarının nihai sorumluluğunun size ve sağlık uzmanlarınıza ait olduğunu " +
                        "onaylamış olursunuz.",
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Checkbox(checked = understood, onCheckedChange = { understood = it })
                Text("Okudum, anladım ve kabul ediyorum.")
            }
            Button(
                onClick = onAccept,
                enabled = understood,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                Text("Devam Et")
            }
        }
    }
}
