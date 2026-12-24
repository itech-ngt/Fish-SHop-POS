package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fish_items")
data class FishItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val localName: String = "",
    val category: String, // Sea Fish, Shellfish & Prawns, River Fish, Exotic
    val pricePerKg: Double,
    val costPricePerKg: Double,
    val stockKg: Double,
    val minStockAlertKg: Double = 5.0,
    val unitType: String = "KG", // "KG" or "PIECE"
    val cleaningFeePerKg: Double = 0.0,
    val isAvailable: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isOutOfStock: Boolean
        get() = stockKg <= 0.05

    val isLowStock: Boolean
        get() = !isOutOfStock && stockKg <= minStockAlertKg
}
