package com.salman.health.shared.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Mass
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton

enum class HealthConnectAvailability { AVAILABLE, NOT_INSTALLED, NOT_SUPPORTED }

data class LatestVitals(val heartRateBpm: Int?, val stepsToday: Long?)

/**
 * Health Connect ile tüm yazma/okuma işlemlerini tek bir yerde toplar. Android telefonlarda
 * Google Fit'in yerini alan, farklı marka giyilebilir cihazların (Wear OS, Galaxy Watch, vb.)
 * verilerini tek bir standart üzerinden okumayı sağlayan Android sistem bileşenidir.
 */
@Singleton
class HealthConnectManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val requiredPermissions: Set<String> = setOf(
        HealthPermission.getWritePermission(WeightRecord::class),
        HealthPermission.getReadPermission(WeightRecord::class),
        HealthPermission.getWritePermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getWritePermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
    )

    fun availability(): HealthConnectAvailability = when (HealthConnectClient.getSdkStatus(context)) {
        HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.NOT_INSTALLED
        else -> HealthConnectAvailability.NOT_SUPPORTED
    }

    private val client: HealthConnectClient? by lazy {
        if (availability() == HealthConnectAvailability.AVAILABLE) HealthConnectClient.getOrCreate(context) else null
    }

    /** [PermissionController.createRequestPermissionResultContract] ile kullanılacak Activity Result contract'ı. */
    fun requestPermissionActivityContract() = PermissionController.createRequestPermissionResultContract()

    suspend fun hasAllPermissions(): Boolean {
        val currentClient = client ?: return false
        val granted = currentClient.permissionController.getGrantedPermissions()
        return granted.containsAll(requiredPermissions)
    }

    suspend fun writeWeight(weightKg: Double, time: Instant = Instant.now()) {
        val currentClient = client ?: return
        currentClient.insertRecords(
            listOf(
                WeightRecord(
                    time = time,
                    zoneOffset = ZoneId.systemDefault().rules.getOffset(time),
                    weight = Mass.kilograms(weightKg),
                    metadata = Metadata.manualEntry(),
                ),
            ),
        )
    }

    suspend fun writeExerciseSession(
        startTime: Instant,
        endTime: Instant,
        exerciseType: Int = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
    ) {
        val currentClient = client ?: return
        val zoneOffset = ZoneId.systemDefault().rules.getOffset(startTime)
        currentClient.insertRecords(
            listOf(
                ExerciseSessionRecord(
                    startTime = startTime,
                    startZoneOffset = zoneOffset,
                    endTime = endTime,
                    endZoneOffset = ZoneId.systemDefault().rules.getOffset(endTime),
                    exerciseType = exerciseType,
                    metadata = Metadata.manualEntry(),
                ),
            ),
        )
    }

    suspend fun writeHeartRateSamples(samples: List<Pair<Instant, Long>>) {
        if (samples.isEmpty()) return
        val currentClient = client ?: return
        val startTime = samples.minOf { it.first }
        val endTime = samples.maxOf { it.first }
        currentClient.insertRecords(
            listOf(
                HeartRateRecord(
                    startTime = startTime,
                    startZoneOffset = ZoneId.systemDefault().rules.getOffset(startTime),
                    endTime = endTime,
                    endZoneOffset = ZoneId.systemDefault().rules.getOffset(endTime),
                    samples = samples.map { (time, bpm) -> HeartRateRecord.Sample(time = time, beatsPerMinute = bpm) },
                    metadata = Metadata.manualEntry(),
                ),
            ),
        )
    }

    suspend fun readLatestVitals(): LatestVitals {
        val currentClient = client ?: return LatestVitals(null, null)
        val now = Instant.now()
        val dayStart = now.minusSeconds(24 * 60 * 60)

        val heartRate = runCatching {
            readLatestRecord<HeartRateRecord>(currentClient, dayStart, now)
                ?.samples?.lastOrNull()?.beatsPerMinute?.toInt()
        }.getOrNull()

        val steps = runCatching {
            currentClient.readRecords(
                ReadRecordsRequest(recordType = StepsRecord::class, timeRangeFilter = TimeRangeFilter.between(dayStart, now)),
            ).records.sumOf { it.count }
        }.getOrNull()

        return LatestVitals(heartRateBpm = heartRate, stepsToday = steps)
    }

    private suspend inline fun <reified T : Record> readLatestRecord(
        client: HealthConnectClient,
        from: Instant,
        to: Instant,
    ): T? = client.readRecords(ReadRecordsRequest(recordType = T::class, timeRangeFilter = TimeRangeFilter.between(from, to)))
        .records
        .maxByOrNull { recordInstantOf(it) }

    fun recordInstantOf(record: Record): Instant = when (record) {
        is HeartRateRecord -> record.endTime
        is WeightRecord -> record.time
        is ExerciseSessionRecord -> record.endTime
        else -> Instant.EPOCH
    }
}
