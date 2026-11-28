package com.salman.health.wear

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.salman.health.wear.health.HeartRateAvailability
import com.salman.health.wear.health.HeartRateViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WearHomeScreen()
            }
        }
    }
}

@Composable
private fun WearHomeScreen() {
    val context = LocalContext.current
    var hasBodySensorsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.BODY_SENSORS) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasBodySensorsPermission = granted
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Sağlık Platformu", style = MaterialTheme.typography.title3)

        if (!hasBodySensorsPermission) {
            Text("Nabız için izin gerekli", style = MaterialTheme.typography.caption1)
            Chip(
                onClick = { permissionLauncher.launch(Manifest.permission.BODY_SENSORS) },
                label = { Text("İzin Ver") },
            )
            return
        }

        val viewModel: HeartRateViewModel = hiltViewModel()
        val uiState by viewModel.uiState.collectAsState()

        Text(
            text = uiState.bpm?.let { "$it bpm" } ?: "-- bpm",
            style = MaterialTheme.typography.display2,
        )
        Text(
            text = if (uiState.availability == HeartRateAvailability.AVAILABLE) "Sensör aktif" else "Saati bileğinize takın",
            style = MaterialTheme.typography.caption2,
        )
        Chip(
            onClick = viewModel::toggleSync,
            label = { Text(if (uiState.isSyncing) "Durdur" else "Telefona Gönder") },
        )
    }
}
