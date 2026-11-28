package com.salman.health.wear.health

import android.content.Context
import com.google.android.gms.wearable.Wearable
import com.salman.health.shared.health.WearDataLayerContract
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Saatte ölçülen canlı nabzı, eşleştirilmiş telefona Wear Data Layer MessageClient ile iletir.
 * Telefon tarafında bir WearableListenerService bu mesajları dinleyip Health Connect'e yazar.
 */
@Singleton
class WearPhoneSync @Inject constructor(@ApplicationContext private val context: Context) {

    suspend fun sendHeartRate(bpm: Int) {
        val messageClient = Wearable.getMessageClient(context)
        val nodeClient = Wearable.getNodeClient(context)
        val payload = "$bpm|${System.currentTimeMillis()}".toByteArray(Charsets.UTF_8)

        runCatching {
            val nodes = nodeClient.connectedNodes.await()
            nodes.forEach { node ->
                messageClient.sendMessage(node.id, WearDataLayerContract.HEART_RATE_PATH, payload).await()
            }
        }
    }
}
