package com.salman.health.mobile.health

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BloodPressureScreen(viewModel: BloodPressureViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val formState by viewModel.formState.collectAsState()
    val history by viewModel.history.collectAsState()
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Tansiyon Takibi", style = MaterialTheme.typography.titleLarge)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = formState.systolic,
                onValueChange = viewModel::onSystolicChange,
                label = { Text("Büyük") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = formState.diastolic,
                onValueChange = viewModel::onDiastolicChange,
                label = { Text("Küçük") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = formState.pulse,
                onValueChange = viewModel::onPulseChange,
                label = { Text("Nabız") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = formState.timeOfDay == BpTimeOfDay.MORNING,
                onClick = { viewModel.onTimeOfDayChange(BpTimeOfDay.MORNING) },
                label = { Text("Sabah") },
            )
            FilterChip(
                selected = formState.timeOfDay == BpTimeOfDay.EVENING,
                onClick = { viewModel.onTimeOfDayChange(BpTimeOfDay.EVENING) },
                label = { Text("Akşam") },
            )
            FilterChip(
                selected = formState.arm == BpArm.LEFT,
                onClick = { viewModel.onArmChange(BpArm.LEFT) },
                label = { Text("Sol Kol") },
            )
            FilterChip(
                selected = formState.arm == BpArm.RIGHT,
                onClick = { viewModel.onArmChange(BpArm.RIGHT) },
                label = { Text("Sağ Kol") },
            )
        }

        OutlinedTextField(
            value = formState.note,
            onValueChange = viewModel::onNoteChange,
            label = { Text("Not (opsiyonel)") },
            modifier = Modifier.fillMaxWidth(),
        )

        Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth()) { Text("Kaydet") }
        if (formState.saved) {
            Text("Tansiyon ölçümü kaydedildi.", color = MaterialTheme.colorScheme.primary)
        }

        OutlinedButton(
            onClick = {
                val uri = BloodPressurePdfExporter.export(context, history)
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Tansiyon raporunu aç/paylaş"))
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("PDF Olarak Dışa Aktar")
        }

        Text("Geçmiş (son 90 gün)", style = MaterialTheme.typography.titleMedium)
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(history.sortedByDescending { it.recordedAtEpochMs }) { record ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${record.systolic}/${record.diastolic} mmHg · Nabız ${record.pulse}", style = MaterialTheme.typography.titleSmall)
                        Text(dateFormat.format(Date(record.recordedAtEpochMs)), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
