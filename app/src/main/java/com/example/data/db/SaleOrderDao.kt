package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.SaleOrder
import com.example.data.model.SaleOrderItem
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleOrderDao {
    @Query("SELECT * FROM sale_orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<SaleOrder>>

    @Query("SELECT * FROM sale_orders WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    fun getOrdersBetween(startTime: Long, endTime: Long): Flow<List<SaleOrder>>

    @Query("SELECT * FROM sale_orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: Long): SaleOrder?

    @Query("SELECT * FROM sale_orders WHERE billNumber = :billNumber LIMIT 1")
    suspend fun getOrderByBillNumber(billNumber: String): SaleOrder?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: SaleOrder): Long

    @Update
    suspend fun updateOrder(order: SaleOrder)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<SaleOrderItem>)

    @Query("SELECT * FROM sale_order_items WHERE orderId = :orderId")
    fun getOrderItems(orderId: Long): Flow<List<SaleOrderItem>>

    @Query("SELECT * FROM sale_order_items WHERE orderId = :orderId")
    suspend fun getOrderItemsDirect(orderId: Long): List<SaleOrderItem>

    @Query("SELECT * FROM sale_order_items ORDER BY id DESC")
    fun getAllOrderItems(): Flow<List<SaleOrderItem>>

    @Query("SELECT COUNT(*) FROM sale_orders")
    suspend fun getTotalOrdersCount(): Int
}
