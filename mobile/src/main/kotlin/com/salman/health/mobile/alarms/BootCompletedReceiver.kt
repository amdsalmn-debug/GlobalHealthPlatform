package com.salman.health.mobile.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.salman.health.shared.db.dao.ReminderDao
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Cihaz yeniden başlatıldığında tüm aktif hatırlatıcıları AlarmManager'a yeniden kaydeder
 * (exact alarm'lar reboot'ta sistem tarafından temizlenir).
 */
@AndroidEntryPoint
class BootCompletedReceiver : BroadcastReceiver() {

    @Inject lateinit var reminderDao: ReminderDao

    @Inject lateinit var reminderScheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                reminderDao.getEnabled().forEach { reminderScheduler.schedule(it) }
            }
            pendingResult.finish()
        }
    }
}
