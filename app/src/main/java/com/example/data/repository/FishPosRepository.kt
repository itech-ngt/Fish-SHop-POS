package com.example.data.repository

import com.example.data.db.FishDao
import com.example.data.db.SaleOrderDao
import com.example.data.db.StockLogDao
import com.example.data.model.CartItem
import com.example.data.model.FishItem
import com.example.data.model.SaleOrder
import com.example.data.model.SaleOrderItem
import com.example.data.model.StockLog
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FishPosRepository(
    private val fishDao: FishDao,
    private val saleOrderDao: SaleOrderDao,
    private val stockLogDao: StockLogDao
) {
    val allFish: Flow<List<FishItem>> = fishDao.getAllFish()
    val lowStockFish: Flow<List<FishItem>> = fishDao.getLowStockFish()
    val allOrders: Flow<List<SaleOrder>> = saleOrderDao.getAllOrders()
    val allOrderItems: Flow<List<SaleOrderItem>> = saleOrderDao.getAllOrderItems()
    val recentStockLogs: Flow<List<StockLog>> = stockLogDao.getRecentLogs(100)

    suspend fun checkAndSeedInitialData() {
        if (fishDao.getFishCount() == 0) {
            val initialFishList = listOf(
                FishItem(
                    name = "Seer Fish / King Mackerel",
                    localName = "Vanjaram / வஞ்சிரம்",
                    category = "Sea Fish",
                    pricePerKg = 850.0,
                    costPricePerKg = 680.0,
                    stockKg = 18.5,
                    minStockAlertKg = 5.0,
                    cleaningFeePerKg = 20.0
                ),
                FishItem(
                    name = "White Pomfret",
                    localName = "Vellai Vavval / வெள்ளை வவ்வால்",
                    category = "Sea Fish",
                    pricePerKg = 750.0,
                    costPricePerKg = 590.0,
                    stockKg = 12.0,
                    minStockAlertKg = 4.0,
                    cleaningFeePerKg = 15.0
                ),
                FishItem(
                    name = "Black Pomfret",
                    localName = "Karuppu Vavval / கருப்பு வவ்வால்",
                    category = "Sea Fish",
                    pricePerKg = 550.0,
                    costPricePerKg = 430.0,
                    stockKg = 15.0,
                    minStockAlertKg = 4.0,
                    cleaningFeePerKg = 15.0
                ),
                FishItem(
                    name = "Tiger Prawns (Jumbo)",
                    localName = "Perum Eral / பெரிய இறால்",
                    category = "Shellfish & Prawns",
                    pricePerKg = 620.0,
                    costPricePerKg = 480.0,
                    stockKg = 9.5,
                    minStockAlertKg = 3.0,
                    cleaningFeePerKg = 30.0
                ),
                FishItem(
                    name = "Indian Mackerel",
                    localName = "Ayilai / அயிலை",
                    category = "Sea Fish",
                    pricePerKg = 260.0,
                    costPricePerKg = 180.0,
                    stockKg = 22.0,
                    minStockAlertKg = 5.0,
                    cleaningFeePerKg = 10.0
                ),
                FishItem(
                    name = "Sardine",
                    localName = "Mathi / சாளை / மத்தி",
                    category = "Sea Fish",
                    pricePerKg = 180.0,
                    costPricePerKg = 120.0,
                    stockKg = 25.0,
                    minStockAlertKg = 6.0,
                    cleaningFeePerKg = 10.0
                ),
                FishItem(
                    name = "Mud Crab",
                    localName = "Nandu / நண்டு",
                    category = "Shellfish & Prawns",
                    pricePerKg = 480.0,
                    costPricePerKg = 360.0,
                    stockKg = 7.5,
                    minStockAlertKg = 3.0,
                    cleaningFeePerKg = 20.0
                ),
                FishItem(
                    name = "Rohu / Freshwater Carp",
                    localName = "Kendai / கெண்டை மீன்",
                    category = "River Fish",
                    pricePerKg = 220.0,
                    costPricePerKg = 150.0,
                    stockKg = 16.0,
                    minStockAlertKg = 5.0,
                    cleaningFeePerKg = 15.0
                ),
                FishItem(
                    name = "Katla Fish",
                    localName = "Katla / கட்லா",
                    category = "River Fish",
                    pricePerKg = 240.0,
                    costPricePerKg = 165.0,
                    stockKg = 14.0,
                    minStockAlertKg = 4.0,
                    cleaningFeePerKg = 15.0
                ),
                FishItem(
                    name = "Yellowfin Tuna",
                    localName = "Soorai / சூரை",
                    category = "Sea Fish",
                    pricePerKg = 380.0,
                    costPricePerKg = 280.0,
                    stockKg = 11.5,
                    minStockAlertKg = 4.0,
                    cleaningFeePerKg = 15.0
                ),
                FishItem(
                    name = "Squid / Calamari",
                    localName = "Kanawa / கணவா",
                    category = "Sea Fish",
                    pricePerKg = 420.0,
                    costPricePerKg = 310.0,
                    stockKg = 8.0,
                    minStockAlertKg = 3.0,
                    cleaningFeePerKg = 20.0
                ),
                FishItem(
                    name = "Anchovy",
                    localName = "Nethili / நெத்திலி",
                    category = "Sea Fish",
                    pricePerKg = 280.0,
                    costPricePerKg = 190.0,
                    stockKg = 10.5,
                    minStockAlertKg = 3.0,
                    cleaningFeePerKg = 15.0
                ),
                FishItem(
                    name = "Red Snapper",
                    localName = "Sankara / சங்கரா",
                    category = "Sea Fish",
                    pricePerKg = 450.0,
                    costPricePerKg = 330.0,
                    stockKg = 13.0,
                    minStockAlertKg = 4.0,
                    cleaningFeePerKg = 15.0
                ),
                FishItem(
                    name = "Atlantic Salmon",
                    localName = "Pink Salmon / சால்மன்",
                    category = "Exotic / Deep Sea",
                    pricePerKg = 1200.0,
                    costPricePerKg = 920.0,
                    stockKg = 5.0,
                    minStockAlertKg = 2.0,
                    cleaningFeePerKg = 25.0
                )
            )
            fishDao.insertAll(initialFishList)
        }
    }

    suspend fun saveFish(fishItem: FishItem): Long {
        return if (fishItem.id == 0L) {
            val id = fishDao.insertFish(fishItem)
            stockLogDao.insertLog(
                StockLog(
                    fishId = id,
                    fishName = fishItem.name,
                    changeKg = fishItem.stockKg,
                    type = "INITIAL_STOCK",
                    reason = "Product added to catalogue",
                    costImpact = fishItem.stockKg * fishItem.costPricePerKg
                )
            )
            id
        } else {
            fishDao.updateFish(fishItem)
            fishItem.id
        }
    }

    suspend fun deleteFish(fishItem: FishItem) {
        fishDao.deleteFish(fishItem)
    }

    suspend fun restockFish(fishId: Long, fishName: String, addedKg: Double, costPerKg: Double, note: String) {
        fishDao.addStock(fishId, addedKg)
        stockLogDao.insertLog(
            StockLog(
                fishId = fishId,
                fishName = fishName,
                changeKg = addedKg,
                type = "RESTOCK",
                reason = if (note.isNotBlank()) note else "Fresh Catch Inward Delivery",
                costImpact = addedKg * costPerKg
            )
        )
    }

    suspend fun recordWastage(fishId: Long, fishName: String, lostKg: Double, costPerKg: Double, reason: String) {
        fishDao.deductStock(fishId, lostKg)
        stockLogDao.insertLog(
            StockLog(
                fishId = fishId,
                fishName = fishName,
                changeKg = -lostKg,
                type = "WASTAGE",
                reason = if (reason.isNotBlank()) reason else "Spoilage / Trimming Waste",
                costImpact = -(lostKg * costPerKg)
            )
        )
    }

    suspend fun manualStockCorrection(fishId: Long, fishName: String, newStockKg: Double, oldStockKg: Double, reason: String) {
        val diff = newStockKg - oldStockKg
        fishDao.setStock(fishId, newStockKg)
        stockLogDao.insertLog(
            StockLog(
                fishId = fishId,
                fishName = fishName,
                changeKg = diff,
                type = "MANUAL_ADJUSTMENT",
                reason = if (reason.isNotBlank()) reason else "Physical Inventory Count Audit"
            )
        )
    }

    /**
     * Completes checkout: creates order, creates line items, deducts stock atomically, records logs.
     */
    suspend fun checkout(
        cartItems: List<CartItem>,
        customerName: String,
        customerPhone: String,
        paymentMethod: String,
        discountAmount: Double,
        amountTendered: Double,
        cuttingCharges: Double
    ): Pair<SaleOrder, List<SaleOrderItem>> {
        val subtotal = cartItems.sumOf { it.itemTotal }
        val finalTotal = maxOf(0.0, (subtotal + cuttingCharges) - discountAmount)
        val change = if (paymentMethod == "CASH" && amountTendered > finalTotal) amountTendered - finalTotal else 0.0
        val totalCost = cartItems.sumOf { it.costTotal }

        val totalOrdersCount = saleOrderDao.getTotalOrdersCount()
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val dateStr = dateFormat.format(Date())
        val billNumber = "FP-$dateStr-${String.format(Locale.US, "%04d", totalOrdersCount + 1)}"

        val order = SaleOrder(
            billNumber = billNumber,
            timestamp = System.currentTimeMillis(),
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            subtotal = subtotal,
            cuttingCharges = cuttingCharges,
            discountAmount = discountAmount,
            totalAmount = finalTotal,
            paymentMethod = paymentMethod,
            amountTendered = if (paymentMethod == "CASH") amountTendered else finalTotal,
            changeReturned = change,
            totalCostOfGoods = totalCost,
            status = "COMPLETED"
        )

        val orderId = saleOrderDao.insertOrder(order)
        val finalOrder = order.copy(id = orderId)

        val orderItems = cartItems.map { item ->
            SaleOrderItem(
                orderId = orderId,
                fishId = item.fish.id,
                fishName = item.fish.name,
                localName = item.fish.localName,
                weightKg = item.weightKg,
                ratePerKg = item.ratePerKg,
                cutType = item.cutType,
                cuttingFee = item.cuttingFeeApplied,
                costPricePerKg = item.fish.costPricePerKg,
                itemTotal = item.itemTotal
            )
        }

        saleOrderDao.insertOrderItems(orderItems)

        // Deduct stock in real-time and log stock movement
        for (item in cartItems) {
            fishDao.deductStock(item.fish.id, item.weightKg)
            stockLogDao.insertLog(
                StockLog(
                    fishId = item.fish.id,
                    fishName = item.fish.name,
                    changeKg = -item.weightKg,
                    type = "SALE",
                    reason = "Sold on Bill $billNumber (${item.cutType})",
                    costImpact = -(item.weightKg * item.fish.costPricePerKg)
                )
            )
        }

        return Pair(finalOrder, orderItems)
    }

    suspend fun voidOrder(order: SaleOrder) {
        if (order.status == "VOIDED") return
        val items = saleOrderDao.getOrderItemsDirect(order.id)
        
        // Restore stock
        for (item in items) {
            fishDao.addStock(item.fishId, item.weightKg)
            stockLogDao.insertLog(
                StockLog(
                    fishId = item.fishId,
                    fishName = item.fishName,
                    changeKg = item.weightKg,
                    type = "VOID_RESTORE",
                    reason = "Restored from cancelled bill ${order.billNumber}"
                )
            )
        }

        saleOrderDao.updateOrder(order.copy(status = "VOIDED"))
    }

    suspend fun getOrderItemsDirect(orderId: Long): List<SaleOrderItem> {
        return saleOrderDao.getOrderItemsDirect(orderId)
    }
}
