package com.salman.health.mobile.alarms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.salman.health.shared.db.entity.ReminderEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Bir hatırlatıcıyı her gün aynı saatte tetiklenecek şekilde AlarmManager'a kaydeder/iptal eder.
 * SCHEDULE_EXACT_ALARM izni manifest'te zaten tanımlı. Cihaz yeniden başladığında
 * BootCompletedReceiver tüm aktif hatırlatıcıları yeniden kurar (exact alarm'lar reboot'ta silinir).
 */
@Singleton
class ReminderScheduler @Inject constructor(@ApplicationContext private val context: Context) {

    private val alarmManager = ContextCompat.getSystemService(context, AlarmManager::class.java)

    fun schedule(reminder: ReminderEntity) {
        if (!reminder.enabled) {
            cancel(reminder)
            return
        }
        val manager = alarmManager ?: return
        val triggerAtMillis = nextTriggerTime(reminder.hour, reminder.minute)
        val pendingIntent = buildPendingIntent(reminder)

        runCatching {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun cancel(reminder: ReminderEntity) {
        alarmManager?.cancel(buildPendingIntent(reminder))
    }

    private fun buildPendingIntent(reminder: ReminderEntity): PendingIntent {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            putExtra(ReminderBroadcastReceiver.EXTRA_REMINDER_ID, reminder.id)
            putExtra(ReminderBroadcastReceiver.EXTRA_REMINDER_TYPE, reminder.type)
            putExtra(ReminderBroadcastReceiver.EXTRA_REMINDER_LABEL, reminder.label)
            putExtra(ReminderBroadcastReceiver.EXTRA_REMINDER_HOUR, reminder.hour)
            putExtra(ReminderBroadcastReceiver.EXTRA_REMINDER_MINUTE, reminder.minute)
        }
        return PendingIntent.getBroadcast(
            context,
            reminder.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun nextTriggerTime(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        return next.timeInMillis
    }
}
