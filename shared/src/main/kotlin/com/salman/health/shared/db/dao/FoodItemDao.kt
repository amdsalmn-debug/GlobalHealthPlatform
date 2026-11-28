package com.salman.health.shared.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.salman.health.shared.db.entity.FoodItemEntity

@Dao
interface FoodItemDao {
    @Insert
    suspend fun insert(item: FoodItemEntity): Long

    @Query("SELECT * FROM food_item WHERE id = :id")
    suspend fun getById(id: Long): FoodItemEntity?

    @Query("SELECT * FROM food_item WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): FoodItemEntity?

    @Query("SELECT * FROM food_item WHERE name LIKE '%' || :query || '%' LIMIT 50")
    suspend fun search(query: String): List<FoodItemEntity>
}
