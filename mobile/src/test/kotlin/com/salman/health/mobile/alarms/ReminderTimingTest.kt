package com.salman.health.mobile.alarms

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderTimingTest {

    private fun calendarAt(hour: Int, minute: Int, second: Int = 0): Calendar =
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }

    @Test
    fun `saat henuz gelmediyse bugune kurulur`() {
        val now = calendarAt(hour = 8, minute = 0)
        val trigger = nextTriggerTime(hour = 9, minute = 30, now = now)

        val expected = calendarAt(hour = 9, minute = 30).timeInMillis
        assertEquals(expected, trigger)
    }

    @Test
    fun `saat gectiyse yarina kurulur`() {
        val now = calendarAt(hour = 10, minute = 0)
        val trigger = nextTriggerTime(hour = 9, minute = 30, now = now)

        val expected = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
        assertEquals(expected, trigger)
    }

    @Test
    fun `hedef dakika icinde ama saniyesi gecildiyse yarina kurulur`() {
        // 'now' 09:30:15 iken hedef 09:30:00'a yuvarlanir; bu an 'now'dan once oldugu icin
        // (saniye/milisaniye sifirlanir) bugunku pencere kacirilmis sayilir ve yarina kurulur.
        val now = calendarAt(hour = 9, minute = 30, second = 15)
        val trigger = nextTriggerTime(hour = 9, minute = 30, now = now)

        val expected = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
        assertEquals(expected, trigger)
    }
}
