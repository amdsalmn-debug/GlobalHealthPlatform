package com.salman.health.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.salman.health.shared.calc.BmrCalculator
import com.salman.health.shared.model.Gender
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HomePlaceholder()
                }
            }
        }
    }
}

@Composable
private fun HomePlaceholder() {
    // Faz 1 doğrulaması: :shared modülündeki hesaplama motoru :mobile'dan çağrılabiliyor.
    val sampleBmr = BmrCalculator.calculate(weightKg = 75.0, heightCm = 178.0, ageYears = 29, gender = Gender.MALE)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Global Sağlık Platformu — Faz 1 iskeleti hazır (örnek BMR: $sampleBmr kcal)")
    }
}
