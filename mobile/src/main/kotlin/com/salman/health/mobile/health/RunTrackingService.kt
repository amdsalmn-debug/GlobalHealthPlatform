package com.salman.health.mobile.health

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.salman.health.shared.health.HealthConnectManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

/**
 * GPS koşu takibi için ön plan (foreground) servis. Uygulama arka plana alınsa bile konum
 * güncellemelerini almaya devam eder; bu yüzden FOREGROUND_SERVICE_LOCATION iznine ve bir
 * bildirime (notification) ihtiyaç duyar (Android 14+ zorunluluğu).
 */
@AndroidEntryPoint
class RunTrackingService : Service() {

    @Inject lateinit var healthConnectManager: HealthConnectManager

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Default + serviceJob)

    private lateinit var fusedLocationClient: com.google.android.gms.location.FusedLocationProviderClient
    private var lastLocation: Location? = null
    private var tickerJob: Job? = null

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val newLocation = result.lastLocation ?: return
            val previous = lastLocation
            if (previous != null) {
                val deltaMeters = previous.distanceTo(newLocation)
                // GPS sıçramalarını (jitter) filtrelemek için çok küçük/anlamsız sıçramaları yok say.
                if (deltaMeters in 1.0..100.0) {
                    RunTrackingState.update { it.copy(distanceMeters = it.distanceMeters + deltaMeters) }
                }
            }
            lastLocation = newLocation
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopTracking()
                return START_NOT_STICKY
            }
            else -> startTracking()
        }
        return START_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun startTracking() {
        val startedAt = System.currentTimeMillis()
        RunTrackingState.reset()
        RunTrackingState.update { it.copy(isTracking = true, startedAtEpochMs = startedAt) }
        lastLocation = null

        startForeground(NOTIFICATION_ID, buildNotification(elapsedSeconds = 0))

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3_000L)
            .setMinUpdateIntervalMillis(2_000L)
            .build()
        fusedLocationClient.requestLocationUpdates(request, locationCallback, mainLooper)

        tickerJob = serviceScope.launch {
            while (true) {
                kotlinx.coroutines.delay(1_000L)
                val elapsed = ((System.currentTimeMillis() - startedAt) / 1000L)
                RunTrackingState.update { it.copy(durationSeconds = elapsed) }
                updateNotification(elapsed)
            }
        }
    }

    private fun stopTracking() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
        tickerJob?.cancel()

        val snapshot = RunTrackingState.snapshot.value
        val startedAt = snapshot.startedAtEpochMs
        if (startedAt != null && snapshot.distanceMeters > 20.0) {
            serviceScope.launch {
                runCatching {
                    healthConnectManager.writeExerciseSession(
                        startTime = Instant.ofEpochMilli(startedAt),
                        endTime = Instant.now(),
                    )
                }
            }
        }

        RunTrackingState.update { it.copy(isTracking = false) }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        serviceJob.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Koşu Takibi",
            NotificationManager.IMPORTANCE_LOW,
        ).apply { description = "Aktif GPS koşu takibi sırasında gösterilen bildirim." }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(elapsedSeconds: Long): android.app.Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Koşu takip ediliyor")
            .setContentText(formatDuration(elapsedSeconds))
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(elapsedSeconds: Long) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification(elapsedSeconds))
    }

    private fun formatDuration(totalSeconds: Long): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d".format(minutes, seconds)
    }

    companion object {
        const val ACTION_START = "com.salman.health.mobile.action.START_RUN"
        const val ACTION_STOP = "com.salman.health.mobile.action.STOP_RUN"
        private const val CHANNEL_ID = "run_tracking_channel"
        private const val NOTIFICATION_ID = 1001
    }
}
