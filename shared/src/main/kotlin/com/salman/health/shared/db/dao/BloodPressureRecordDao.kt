package com.salman.health.shared.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.salman.health.shared.db.entity.BloodPressureRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BloodPressureRecordDao {
    @Insert
    suspend fun insert(record: BloodPressureRecordEntity): Long

    @Query(
        "SELECT * FROM blood_pressure_record WHERE recordedAtEpochMs BETWEEN :fromEpochMs AND :toEpochMs " +
            "ORDER BY recordedAtEpochMs ASC",
    )
    fun observeRange(fromEpochMs: Long, toEpochMs: Long): Flow<List<BloodPressureRecordEntity>>
}
