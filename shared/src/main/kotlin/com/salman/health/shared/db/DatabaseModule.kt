package com.salman.health.shared.db

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .build()

    @Provides
    fun provideUserProfileDao(db: AppDatabase) = db.userProfileDao()

    @Provides
    fun provideFoodItemDao(db: AppDatabase) = db.foodItemDao()

    @Provides
    fun provideMealEntryDao(db: AppDatabase) = db.mealEntryDao()

    @Provides
    fun provideVitalsRecordDao(db: AppDatabase) = db.vitalsRecordDao()

    @Provides
    fun provideBloodPressureRecordDao(db: AppDatabase) = db.bloodPressureRecordDao()

    @Provides
    fun provideReminderDao(db: AppDatabase) = db.reminderDao()
}
