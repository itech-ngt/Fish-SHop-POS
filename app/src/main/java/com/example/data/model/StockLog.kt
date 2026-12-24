package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_logs")
data class StockLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fishId: Long,
    val fishName: String,
    val changeKg: Double, // + positive for arrival/restock, - negative for sale or wastage
    val type: String, // RESTOCK, SALE, WASTAGE, MANUAL_ADJUSTMENT, VOID_RESTORE
    val reason: String = "",
    val costImpact: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)
