package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.FishItem
import kotlinx.coroutines.flow.Flow

@Dao
interface FishDao {
    @Query("SELECT * FROM fish_items ORDER BY isAvailable DESC, name ASC")
    fun getAllFish(): Flow<List<FishItem>>

    @Query("SELECT * FROM fish_items WHERE id = :id LIMIT 1")
    suspend fun getFishById(id: Long): FishItem?

    @Query("SELECT COUNT(*) FROM fish_items")
    suspend fun getFishCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFish(item: FishItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<FishItem>)

    @Update
    suspend fun updateFish(item: FishItem)

    @Delete
    suspend fun deleteFish(item: FishItem)

    @Query("UPDATE fish_items SET stockKg = MAX(0.0, stockKg - :qty), updatedAt = :now WHERE id = :id")
    suspend fun deductStock(id: Long, qty: Double, now: Long = System.currentTimeMillis())

    @Query("UPDATE fish_items SET stockKg = stockKg + :qty, updatedAt = :now WHERE id = :id")
    suspend fun addStock(id: Long, qty: Double, now: Long = System.currentTimeMillis())

    @Query("UPDATE fish_items SET stockKg = :newStock, updatedAt = :now WHERE id = :id")
    suspend fun setStock(id: Long, newStock: Double, now: Long = System.currentTimeMillis())

    @Query("SELECT * FROM fish_items WHERE stockKg <= minStockAlertKg ORDER BY stockKg ASC")
    fun getLowStockFish(): Flow<List<FishItem>>
}
