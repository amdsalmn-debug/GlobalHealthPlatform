package com.salman.health.wear.health

import android.content.Context
import androidx.health.services.client.HealthServices
import androidx.health.services.client.MeasureCallback
import androidx.health.services.client.data.Availability
import androidx.health.services.client.data.DataPointContainer
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.DataTypeAvailability
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

enum class HeartRateAvailability { AVAILABLE, UNAVAILABLE }

sealed interface HeartRateUpdate {
    data class Reading(val bpm: Int) : HeartRateUpdate
    data class AvailabilityChanged(val availability: HeartRateAvailability) : HeartRateUpdate
}

/**
 * Health Services'in MeasureClient'ı ile canlı nabız ölçümünü dinler. BODY_SENSORS izni
 * verilmemişse veya saat nabız sensörü desteklemiyorsa akış sessizce hiçbir değer üretmez.
 */
@Singleton
class HeartRateMonitor @Inject constructor(@ApplicationContext private val context: Context) {

    fun heartRateUpdates(): Flow<HeartRateUpdate> = callbackFlow {
        val measureClient = HealthServices.getClient(context).measureClient

        val callback = object : MeasureCallback {
            override fun onAvailabilityChanged(
                dataType: androidx.health.services.client.data.DeltaDataType<*, *>,
                availability: Availability,
            ) {
                if (availability is DataTypeAvailability) {
                    // Health Services, saat bilekte değilken veya sensör henüz veri toplarken
                    // AVAILABLE dışında başka durumlar da bildirebilir; hepsini tek bir
                    // "şu an veri yok" durumuna indirgemek, kesin olmayan alt sabit adlarına
                    // bağımlı olmaktan daha güvenli.
                    val mapped = if (availability == DataTypeAvailability.AVAILABLE) {
                        HeartRateAvailability.AVAILABLE
                    } else {
                        HeartRateAvailability.UNAVAILABLE
                    }
                    trySend(HeartRateUpdate.AvailabilityChanged(mapped))
                }
            }

            override fun onDataReceived(data: DataPointContainer) {
                data.getData(DataType.HEART_RATE_BPM).forEach { sample ->
                    trySend(HeartRateUpdate.Reading(sample.value.toInt()))
                }
            }
        }

        measureClient.registerMeasureCallback(DataType.HEART_RATE_BPM, callback)

        awaitClose {
            runBlocking {
                runCatching { measureClient.unregisterMeasureCallbackAsync(DataType.HEART_RATE_BPM, callback) }
            }
        }
    }
}
