package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sale_order_items",
    foreignKeys = [
        ForeignKey(
            entity = SaleOrder::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("orderId")]
)
data class SaleOrderItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val orderId: Long = 0,
    val fishId: Long,
    val fishName: String,
    val localName: String = "",
    val weightKg: Double,
    val ratePerKg: Double,
    val cutType: String = "Whole Cleaned",
    val cuttingFee: Double = 0.0,
    val costPricePerKg: Double = 0.0,
    val itemTotal: Double
)
