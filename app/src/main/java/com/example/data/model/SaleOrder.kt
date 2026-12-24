package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sale_orders")
data class SaleOrder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val billNumber: String,
    val timestamp: Long = System.currentTimeMillis(),
    val customerName: String = "",
    val customerPhone: String = "",
    val subtotal: Double,
    val cuttingCharges: Double = 0.0,
    val discountAmount: Double = 0.0,
    val totalAmount: Double,
    val paymentMethod: String = "CASH", // CASH, UPI, CARD
    val amountTendered: Double = 0.0,
    val changeReturned: Double = 0.0,
    val totalCostOfGoods: Double = 0.0,
    val status: String = "COMPLETED", // COMPLETED, VOIDED
    val notes: String = ""
)
