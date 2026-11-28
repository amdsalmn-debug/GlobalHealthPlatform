package com.salman.health.mobile.health

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.salman.health.mobile.alarms.ReminderScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val tabTitles = listOf("Vücut", "Tansiyon", "Koşu", "Hatırlatıcı")

@Composable
fun HealthScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val latestWearHeartRate by WearSyncState.latestHeartRate.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        latestWearHeartRate?.let { sample ->
            val timeFormat = remember { SimpleDateFormat("HH:mm", Locale("tr", "TR")) }
            Card(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                Text(
                    "Saatten senkronize nabız: ${sample.bpm} bpm (${timeFormat.format(Date(sample.receivedAtEpochMs))})",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        TabRow(selectedTabIndex = selectedTab) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) },
                )
            }
        }
        when (selectedTab) {
            0 -> BodyAnalysisScreen()
            1 -> BloodPressureScreen()
            2 -> RunScreen()
            else -> ReminderScreen()
        }
    }
}
