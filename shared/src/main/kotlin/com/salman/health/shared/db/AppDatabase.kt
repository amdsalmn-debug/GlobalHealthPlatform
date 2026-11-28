package com.salman.health.shared.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.salman.health.shared.db.dao.BloodPressureRecordDao
import com.salman.health.shared.db.dao.FoodItemDao
import com.salman.health.shared.db.dao.MealEntryDao
import com.salman.health.shared.db.dao.ReminderDao
import com.salman.health.shared.db.dao.UserProfileDao
import com.salman.health.shared.db.dao.VitalsRecordDao
import com.salman.health.shared.db.entity.BloodPressureRecordEntity
import com.salman.health.shared.db.entity.FoodItemEntity
import com.salman.health.shared.db.entity.MealEntryEntity
import com.salman.health.shared.db.entity.ReminderEntity
import com.salman.health.shared.db.entity.UserProfileEntity
import com.salman.health.shared.db.entity.VitalsRecordEntity

@Database(
    entities = [
        UserProfileEntity::class,
        FoodItemEntity::class,
        MealEntryEntity::class,
        VitalsRecordEntity::class,
        BloodPressureRecordEntity::class,
        ReminderEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun foodItemDao(): FoodItemDao
    abstract fun mealEntryDao(): MealEntryDao
    abstract fun vitalsRecordDao(): VitalsRecordDao
    abstract fun bloodPressureRecordDao(): BloodPressureRecordDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        const val DATABASE_NAME = "global_health_platform.db"
    }
}
