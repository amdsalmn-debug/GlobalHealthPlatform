package com.salman.health.mobile.health

import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.salman.health.shared.health.HealthConnectManager
import com.salman.health.shared.health.WearDataLayerContract
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

/**
 * Wear OS saatinden Wear Data Layer MessageClient ile gelen canlı nabız mesajlarını dinler.
 * Gelen her nabız: (1) ekranda göstermek üzere WearSyncState'e yazılır, (2) best-effort olarak
 * Health Connect'e tek örneklik bir HeartRateRecord olarak kaydedilir.
 */
@AndroidEntryPoint
class WearMessageListenerService : WearableListenerService() {

    @Inject lateinit var healthConnectManager: HealthConnectManager

    private val serviceScope = CoroutineScope(Dispatchers.Default)

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path != WearDataLayerContract.HEART_RATE_PATH) return

        val payload = String(messageEvent.data, Charsets.UTF_8)
        val parts = payload.split("|")
        val bpm = parts.getOrNull(0)?.toIntOrNull() ?: return
        val timestampMs = parts.getOrNull(1)?.toLongOrNull() ?: System.currentTimeMillis()

        WearSyncState.update(WearHeartRateSample(bpm = bpm, receivedAtEpochMs = timestampMs))

        serviceScope.launch {
            runCatching {
                healthConnectManager.writeHeartRateSamples(listOf(Instant.ofEpochMilli(timestampMs) to bpm.toLong()))
            }
        }
    }
}
