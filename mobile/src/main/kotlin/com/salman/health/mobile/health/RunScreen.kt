package com.salman.health.mobile.health

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun RunScreen(viewModel: RunViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val snapshot by viewModel.snapshot.collectAsState()
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED,
        )
    }
    var hasNotificationPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED,
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasLocationPermission = granted
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasNotificationPermission = granted
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("GPS Koşu Takibi", style = MaterialTheme.typography.titleLarge)

        if (!hasLocationPermission || !hasNotificationPermission) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Koşunuzu GPS ile takip edebilmemiz için konum izni, bildirimler için de bildirim izni gerekiyor.")
                    Button(
                        onClick = {
                            if (!hasLocationPermission) {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                            } else if (!hasNotificationPermission) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("İzin Ver")
                    }
                }
            }
            return
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatDuration(snapshot.durationSeconds), style = MaterialTheme.typography.displaySmall)
                Text("${"%.2f".format(snapshot.distanceMeters / 1000.0)} km", style = MaterialTheme.typography.titleLarge)
                snapshot.averagePaceMinPerKm?.let { pace ->
                    Text("Ortalama tempo: ${formatPace(pace)} /km", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        if (snapshot.isTracking) {
            Button(onClick = viewModel::stopRun, modifier = Modifier.fillMaxWidth()) {
                Text("Koşuyu Bitir")
            }
        } else {
            Button(onClick = viewModel::startRun, modifier = Modifier.fillMaxWidth()) {
                Text("Koşuya Başla")
            }
        }

        Text(
            "Koşu sırasında ekranı kapatabilir veya uygulamadan çıkabilirsiniz; takip bildirim çubuğunda devam eder.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

private fun formatDuration(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%02d:%02d".format(minutes, seconds)
}

private fun formatPace(minutesPerKm: Double): String {
    val minutes = minutesPerKm.toInt()
    val seconds = ((minutesPerKm - minutes) * 60).toInt()
    return "%d:%02d".format(minutes, seconds)
}
