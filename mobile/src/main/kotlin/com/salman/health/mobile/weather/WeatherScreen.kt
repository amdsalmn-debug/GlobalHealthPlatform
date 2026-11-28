package com.salman.health.mobile.weather

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.location.LocationServices
import com.salman.health.shared.repository.RunningConditionReport
import com.salman.health.shared.weather.RunningConditionCategory
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

@Composable
fun WeatherScreen(viewModel: WeatherViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { granted -> hasLocationPermission = granted }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            val location = getLastKnownLocation(context)
            if (location != null) {
                viewModel.loadConditionsFor(location.first, location.second)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Koşu Uygunluğu & Hava Durumu", style = MaterialTheme.typography.titleLarge)

        if (!hasLocationPermission) {
            Text("Konumunuza göre koşu uygunluğu ve kıyafet önerisi için konum izni gerekiyor.")
            Button(onClick = { permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }) {
                Text("Konum İzni Ver")
            }
            return
        }

        when (val state = uiState) {
            is WeatherUiState.Idle -> Text("Konum alınıyor…")
            is WeatherUiState.Loading -> CircularProgressIndicator()
            is WeatherUiState.Failed -> Text("Hava durumu alınamadı: ${state.message}")
            is WeatherUiState.Loaded -> RunningConditionContent(state.report)
        }
    }
}

@Composable
private fun RunningConditionContent(report: RunningConditionReport) {
    val categoryLabel = when (report.category) {
        RunningConditionCategory.GOOD -> "İyi — Dışarıda koşmak için uygun"
        RunningConditionCategory.MODERATE -> "Orta — Dikkatli koşabilirsiniz"
        RunningConditionCategory.POOR -> "Kötü — Dışarıda koşmak önerilmez"
        RunningConditionCategory.UNSAFE -> "Güvensiz — Dışarı çıkmayın"
    }
    val containerColor = when (report.category) {
        RunningConditionCategory.GOOD -> MaterialTheme.colorScheme.primaryContainer
        RunningConditionCategory.MODERATE -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.errorContainer
    }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = containerColor)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Koşu Skoru: ${report.score}/100", style = MaterialTheme.typography.titleMedium)
            Text(categoryLabel, style = MaterialTheme.typography.bodyLarge)
            Text(
                "${report.temperatureC.toInt()}°C (hissedilen ${report.apparentTemperatureC.toInt()}°C) · " +
                    "${report.weatherDescription} · Rüzgar ${report.windSpeedKmh.toInt()} km/sa · " +
                    "Nem %${report.humidityPercent.toInt()}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Değerlendirme", style = MaterialTheme.typography.titleSmall)
            report.reasons.forEach { Text("• $it", modifier = Modifier.padding(top = 4.dp)) }
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Kıyafet Önerisi", style = MaterialTheme.typography.titleSmall)
            report.clothingAdvice.forEach { Text("• $it", modifier = Modifier.padding(top = 4.dp)) }
        }
    }

    report.homeWorkoutFallback?.let { plan ->
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(plan.title, style = MaterialTheme.typography.titleSmall)
                Text(plan.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                plan.exercises.forEach { exercise ->
                    val detail = when {
                        exercise.durationSeconds != null -> "${exercise.sets} set × ${exercise.durationSeconds} sn"
                        exercise.reps != null -> "${exercise.sets} set × ${exercise.reps} tekrar"
                        else -> "${exercise.sets} set"
                    }
                    Text("• ${exercise.name} ($detail)", modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun getLastKnownLocation(context: android.content.Context): Pair<Double, Double>? {
    val client = LocationServices.getFusedLocationProviderClient(context)
    return suspendCancellableCoroutine { continuation ->
        client.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    continuation.resume(location.latitude to location.longitude)
                } else {
                    continuation.resume(null)
                }
            }
            .addOnFailureListener { continuation.resume(null) }
    }
}
