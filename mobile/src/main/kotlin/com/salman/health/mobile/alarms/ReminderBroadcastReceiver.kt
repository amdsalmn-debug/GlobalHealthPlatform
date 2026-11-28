package com.salman.health.mobile.alarms

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.salman.health.shared.db.entity.ReminderEntity
import com.salman.health.shared.db.entity.ReminderType
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * AlarmManager tarafından tetiklenen hatırlatıcı bildirimini gösterir ve aynı saat için
 * ertesi güne yeniden kurar (exact alarm'lar tek seferliktir, tekrar eden alarm bu şekilde
 * manuel olarak sağlanır).
 */
@AndroidEntryPoint
class ReminderBroadcastReceiver : BroadcastReceiver() {

    @Inject lateinit var reminderScheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_REMINDER_ID, 0L)
        val typeName = intent.getStringExtra(EXTRA_REMINDER_TYPE) ?: ReminderType.WATER.name
        val label = intent.getStringExtra(EXTRA_REMINDER_LABEL)
        val hour = intent.getIntExtra(EXTRA_REMINDER_HOUR, 9)
        val minute = intent.getIntExtra(EXTRA_REMINDER_MINUTE, 0)

        showNotification(context, id, typeName, label)

        // Bir sonraki gün için yeniden kur.
        reminderScheduler.schedule(
            ReminderEntity(id = id, type = typeName, hour = hour, minute = minute, enabled = true, label = label),
        )
    }

    private fun showNotification(context: Context, id: Long, typeName: String, label: String?) {
        val channel = NotificationChannel(CHANNEL_ID, "Hatırlatıcılar", NotificationManager.IMPORTANCE_DEFAULT)
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)

        val type = runCatching { ReminderType.valueOf(typeName) }.getOrDefault(ReminderType.WATER)
        val title = label?.takeIf { it.isNotBlank() } ?: defaultTitleFor(type)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(defaultBodyFor(type))
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setAutoCancel(true)
            .build()

        manager.notify(id.toInt(), notification)
    }

    private fun defaultTitleFor(type: ReminderType): String = when (type) {
        ReminderType.WATER -> "Su içme zamanı"
        ReminderType.MEAL -> "Öğün zamanı"
        ReminderType.EXERCISE -> "Egzersiz zamanı"
        ReminderType.BLOOD_PRESSURE -> "Tansiyon ölçüm zamanı"
    }

    private fun defaultBodyFor(type: ReminderType): String = when (type) {
        ReminderType.WATER -> "Bir bardak su içmeyi unutmayın."
        ReminderType.MEAL -> "Öğününüzü kaydetmek için uygulamayı açın."
        ReminderType.EXERCISE -> "Kısa bir egzersiz veya koşu için harika bir zaman."
        ReminderType.BLOOD_PRESSURE -> "Tansiyonunuzu ölçüp uygulamaya kaydedin."
    }

    companion object {
        const val EXTRA_REMINDER_ID = "reminder_id"
        const val EXTRA_REMINDER_TYPE = "reminder_type"
        const val EXTRA_REMINDER_LABEL = "reminder_label"
        const val EXTRA_REMINDER_HOUR = "reminder_hour"
        const val EXTRA_REMINDER_MINUTE = "reminder_minute"
        private const val CHANNEL_ID = "reminders_channel"
    }
}
