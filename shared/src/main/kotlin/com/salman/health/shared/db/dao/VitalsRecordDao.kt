package com.salman.health.shared.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.salman.health.shared.db.entity.VitalsRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VitalsRecordDao {
    @Insert
    suspend fun insert(record: VitalsRecordEntity): Long

    @Query("SELECT * FROM vitals_record ORDER BY recordedAtEpochMs DESC LIMIT 1")
    fun observeLatest(): Flow<VitalsRecordEntity?>

    @Query(
        "SELECT * FROM vitals_record WHERE recordedAtEpochMs BETWEEN :fromEpochMs AND :toEpochMs " +
            "ORDER BY recordedAtEpochMs ASC",
    )
    fun observeRange(fromEpochMs: Long, toEpochMs: Long): Flow<List<VitalsRecordEntity>>
}
