package com.salman.health.shared.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.salman.health.shared.db.entity.MealEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealEntryDao {
    @Insert
    suspend fun insert(entry: MealEntryEntity): Long

    @Delete
    suspend fun delete(entry: MealEntryEntity)

    @Query("SELECT * FROM meal_entry WHERE epochDay = :epochDay ORDER BY loggedAtEpochMs ASC")
    fun observeForDay(epochDay: Long): Flow<List<MealEntryEntity>>
}
