package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CartItem
import com.example.data.model.FishItem
import com.example.data.model.SaleOrder
import com.example.data.model.SaleOrderItem
import com.example.data.model.ShopInfo
import com.example.data.model.StockLog
import com.example.data.repository.FishPosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class PosTab {
    BILLING,
    INVENTORY,
    REPORTS,
    HISTORY
}

enum class ReportPeriod {
    TODAY,
    YESTERDAY,
    LAST_7_DAYS,
    THIS_MONTH,
    ALL_TIME
}

data class PosUiState(
    val selectedTab: PosTab = PosTab.BILLING,
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val cartItems: List<CartItem> = emptyList(),
    val isCheckoutDialogVisible: Boolean = false,
    val activeReceiptOrder: SaleOrder? = null,
    val activeReceiptItems: List<SaleOrderItem> = emptyList(),
    val showReceiptDialog: Boolean = false,
    val showAddEditFishDialog: Boolean = false,
    val editingFish: FishItem? = null,
    val showRestockDialog: Boolean = false,
    val targetRestockFish: FishItem? = null,
    val showWastageDialog: Boolean = false,
    val targetWastageFish: FishItem? = null,
    val showShopSettingsDialog: Boolean = false,
    val reportPeriod: ReportPeriod = ReportPeriod.TODAY,
    val isCheckingOut: Boolean = false,
    val messageSnackbar: String? = null
)

data class SalesReportSummary(
    val totalRevenue: Double = 0.0,
    val totalCostOfGoods: Double = 0.0,
    val estimatedProfit: Double = 0.0,
    val profitMarginPercent: Double = 0.0,
    val ordersCount: Int = 0,
    val totalWeightSoldKg: Double = 0.0,
    val averageBillValue: Double = 0.0,
    val cashTotal: Double = 0.0,
    val upiTotal: Double = 0.0,
    val cardTotal: Double = 0.0,
    val topSellingFishes: List<Pair<String, Double>> = emptyList(), // Name to Kg
    val wastageLossKg: Double = 0.0,
    val wastageFinancialLoss: Double = 0.0
)

class PosViewModel(
    private val repository: FishPosRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PosUiState())
    val uiState: StateFlow<PosUiState> = _uiState.asStateFlow()

    private val _shopInfo = MutableStateFlow(ShopInfo())
    val shopInfo: StateFlow<ShopInfo> = _shopInfo.asStateFlow()

    val allFish: StateFlow<List<FishItem>> = repository.allFish
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockFish: StateFlow<List<FishItem>> = repository.lowStockFish
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<SaleOrder>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrderItems: StateFlow<List<SaleOrderItem>> = repository.allOrderItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentStockLogs: StateFlow<List<StockLog>> = repository.recentStockLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Fish List for POS / Inventory based on category and search query
    val filteredFishList: StateFlow<List<FishItem>> = combine(
        allFish,
        _uiState
    ) { fishList, state ->
        fishList.filter { fish ->
            val matchesCategory = state.selectedCategory == "All" || fish.category.equals(state.selectedCategory, ignoreCase = true)
            val matchesSearch = state.searchQuery.isBlank() ||
                    fish.name.contains(state.searchQuery, ignoreCase = true) ||
                    fish.localName.contains(state.searchQuery, ignoreCase = true) ||
                    fish.category.contains(state.searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.checkAndSeedInitialData()
        }
    }

    fun selectTab(tab: PosTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun setReportPeriod(period: ReportPeriod) {
        _uiState.value = _uiState.value.copy(reportPeriod = period)
    }

    // --- Cart Actions ---
    fun addToCart(fish: FishItem, weightKg: Double, cutType: String = "Whole Cleaned", customRate: Double? = null) {
        if (weightKg <= 0.0) return

        val existingCart = _uiState.value.cartItems.toMutableList()
        val existingIndex = existingCart.indexOfFirst { it.fish.id == fish.id && it.cutType == cutType }

        val cuttingFee = fish.cleaningFeePerKg * weightKg

        if (existingIndex >= 0) {
            val oldItem = existingCart[existingIndex]
            val newWeight = oldItem.weightKg + weightKg
            existingCart[existingIndex] = oldItem.copy(
                weightKg = newWeight,
                cuttingFeeApplied = fish.cleaningFeePerKg * newWeight
            )
        } else {
            existingCart.add(
                CartItem(
                    fish = fish,
                    weightKg = weightKg,
                    cutType = cutType,
                    customRatePerKg = customRate,
                    cuttingFeeApplied = cuttingFee
                )
            )
        }

        _uiState.value = _uiState.value.copy(cartItems = existingCart)
    }

    fun updateCartItemWeight(index: Int, newWeightKg: Double) {
        if (newWeightKg <= 0.0) {
            removeCartItem(index)
            return
        }
        val list = _uiState.value.cartItems.toMutableList()
        if (index in list.indices) {
            val item = list[index]
            list[index] = item.copy(
                weightKg = newWeightKg,
                cuttingFeeApplied = item.fish.cleaningFeePerKg * newWeightKg
            )
            _uiState.value = _uiState.value.copy(cartItems = list)
        }
    }

    fun updateCartItemCut(index: Int, cutType: String) {
        val list = _uiState.value.cartItems.toMutableList()
        if (index in list.indices) {
            val item = list[index]
            list[index] = item.copy(cutType = cutType)
            _uiState.value = _uiState.value.copy(cartItems = list)
        }
    }

    fun removeCartItem(index: Int) {
        val list = _uiState.value.cartItems.toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            _uiState.value = _uiState.value.copy(cartItems = list)
        }
    }

    fun clearCart() {
        _uiState.value = _uiState.value.copy(cartItems = emptyList())
    }

    // --- Checkout & Receipt ---
    fun openCheckoutDialog() {
        if (_uiState.value.cartItems.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(isCheckoutDialogVisible = true)
        }
    }

    fun closeCheckoutDialog() {
        _uiState.value = _uiState.value.copy(isCheckoutDialogVisible = false)
    }

    fun completeCheckout(
        customerName: String,
        customerPhone: String,
        paymentMethod: String,
        discountAmount: Double,
        amountTendered: Double,
        cuttingCharges: Double
    ) {
        val cart = _uiState.value.cartItems
        if (cart.isEmpty()) return

        _uiState.value = _uiState.value.copy(isCheckingOut = true)
        viewModelScope.launch {
            try {
                val (order, items) = repository.checkout(
                    cartItems = cart,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    paymentMethod = paymentMethod,
                    discountAmount = discountAmount,
                    amountTendered = amountTendered,
                    cuttingCharges = cuttingCharges
                )

                _uiState.value = _uiState.value.copy(
                    cartItems = emptyList(),
                    isCheckoutDialogVisible = false,
                    isCheckingOut = false,
                    activeReceiptOrder = order,
                    activeReceiptItems = items,
                    showReceiptDialog = true,
                    messageSnackbar = "Bill ${order.billNumber} created successfully! Stock updated."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isCheckingOut = false,
                    messageSnackbar = "Error processing sale: ${e.message}"
                )
            }
        }
    }

    fun showReceiptForOrder(order: SaleOrder) {
        viewModelScope.launch {
            val items = repository.getOrderItemsDirect(order.id)
            _uiState.value = _uiState.value.copy(
                activeReceiptOrder = order,
                activeReceiptItems = items,
                showReceiptDialog = true
            )
        }
    }

    fun closeReceiptDialog() {
        _uiState.value = _uiState.value.copy(
            showReceiptDialog = false,
            activeReceiptOrder = null,
            activeReceiptItems = emptyList()
        )
    }

    fun voidBill(order: SaleOrder) {
        viewModelScope.launch {
            try {
                repository.voidOrder(order)
                _uiState.value = _uiState.value.copy(
                    messageSnackbar = "Bill ${order.billNumber} voided. Stock returned to inventory."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    messageSnackbar = "Failed to void bill: ${e.message}"
                )
            }
        }
    }

    // --- Inventory Management Actions ---
    fun openAddFishDialog() {
        _uiState.value = _uiState.value.copy(
            showAddEditFishDialog = true,
            editingFish = null
        )
    }

    fun openEditFishDialog(fish: FishItem) {
        _uiState.value = _uiState.value.copy(
            showAddEditFishDialog = true,
            editingFish = fish
        )
    }

    fun closeAddEditFishDialog() {
        _uiState.value = _uiState.value.copy(
            showAddEditFishDialog = false,
            editingFish = null
        )
    }

    fun saveFish(fishItem: FishItem) {
        viewModelScope.launch {
            repository.saveFish(fishItem)
            _uiState.value = _uiState.value.copy(
                showAddEditFishDialog = false,
                editingFish = null,
                messageSnackbar = "${fishItem.name} saved."
            )
        }
    }

    fun deleteFish(fishItem: FishItem) {
        viewModelScope.launch {
            repository.deleteFish(fishItem)
            _uiState.value = _uiState.value.copy(
                messageSnackbar = "${fishItem.name} removed from inventory."
            )
        }
    }

    fun openRestockDialog(fish: FishItem) {
        _uiState.value = _uiState.value.copy(
            showRestockDialog = true,
            targetRestockFish = fish
        )
    }

    fun closeRestockDialog() {
        _uiState.value = _uiState.value.copy(
            showRestockDialog = false,
            targetRestockFish = null
        )
    }

    fun confirmRestock(fish: FishItem, addedKg: Double, costPerKg: Double, note: String) {
        viewModelScope.launch {
            repository.restockFish(fish.id, fish.name, addedKg, costPerKg, note)
            _uiState.value = _uiState.value.copy(
                showRestockDialog = false,
                targetRestockFish = null,
                messageSnackbar = "+${addedKg}kg added to ${fish.name}."
            )
        }
    }

    fun openWastageDialog(fish: FishItem) {
        _uiState.value = _uiState.value.copy(
            showWastageDialog = true,
            targetWastageFish = fish
        )
    }

    fun closeWastageDialog() {
        _uiState.value = _uiState.value.copy(
            showWastageDialog = false,
            targetWastageFish = null
        )
    }

    fun confirmWastage(fish: FishItem, lostKg: Double, reason: String) {
        viewModelScope.launch {
            repository.recordWastage(fish.id, fish.name, lostKg, fish.costPricePerKg, reason)
            _uiState.value = _uiState.value.copy(
                showWastageDialog = false,
                targetWastageFish = null,
                messageSnackbar = "${lostKg}kg wastage logged for ${fish.name}."
            )
        }
    }

    // --- Shop Settings ---
    fun openShopSettingsDialog() {
        _uiState.value = _uiState.value.copy(showShopSettingsDialog = true)
    }

    fun closeShopSettingsDialog() {
        _uiState.value = _uiState.value.copy(showShopSettingsDialog = false)
    }

    fun updateShopInfo(info: ShopInfo) {
        _shopInfo.value = info
        _uiState.value = _uiState.value.copy(
            showShopSettingsDialog = false,
            messageSnackbar = "Shop details updated."
        )
    }

    fun clearSnackbar() {
        _uiState.value = _uiState.value.copy(messageSnackbar = null)
    }

    // Calculate Sales Report Summary based on selected period
    fun computeReportSummary(
        orders: List<SaleOrder>,
        items: List<SaleOrderItem>,
        stockLogs: List<StockLog>,
        period: ReportPeriod
    ): SalesReportSummary {
        val (startTime, endTime) = getTimeBoundsForPeriod(period)

        val filteredOrders = orders.filter {
            it.status == "COMPLETED" && it.timestamp in startTime..endTime
        }

        val validOrderIds = filteredOrders.map { it.id }.toSet()
        val filteredItems = items.filter { it.orderId in validOrderIds }

        val filteredWastageLogs = stockLogs.filter {
            it.type == "WASTAGE" && it.timestamp in startTime..endTime
        }

        val totalRev = filteredOrders.sumOf { it.totalAmount }
        val totalCogs = filteredOrders.sumOf { it.totalCostOfGoods }
        val profit = totalRev - totalCogs
        val margin = if (totalRev > 0) (profit / totalRev) * 100 else 0.0

        val totalWeight = filteredItems.sumOf { it.weightKg }
        val count = filteredOrders.size
        val avgOrder = if (count > 0) totalRev / count else 0.0

        val cash = filteredOrders.filter { it.paymentMethod == "CASH" }.sumOf { it.totalAmount }
        val upi = filteredOrders.filter { it.paymentMethod == "UPI" }.sumOf { it.totalAmount }
        val card = filteredOrders.filter { it.paymentMethod == "CARD" }.sumOf { it.totalAmount }

        // Top selling species by volume
        val topFishes = filteredItems.groupBy { it.fishName }
            .mapValues { entry -> entry.value.sumOf { it.weightKg } }
            .toList()
            .sortedByDescending { it.second }
            .take(6)

        val wastageKg = filteredWastageLogs.sumOf { kotlin.math.abs(it.changeKg) }
        val wastageLoss = filteredWastageLogs.sumOf { kotlin.math.abs(it.costImpact) }

        return SalesReportSummary(
            totalRevenue = totalRev,
            totalCostOfGoods = totalCogs,
            estimatedProfit = profit,
            profitMarginPercent = margin,
            ordersCount = count,
            totalWeightSoldKg = totalWeight,
            averageBillValue = avgOrder,
            cashTotal = cash,
            upiTotal = upi,
            cardTotal = card,
            topSellingFishes = topFishes,
            wastageLossKg = wastageKg,
            wastageFinancialLoss = wastageLoss
        )
    }

    private fun getTimeBoundsForPeriod(period: ReportPeriod): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        val end = cal.timeInMillis

        return when (period) {
            ReportPeriod.TODAY -> {
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                Pair(cal.timeInMillis, end)
            }
            ReportPeriod.YESTERDAY -> {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis

                cal.set(Calendar.HOUR_OF_DAY, 23)
                cal.set(Calendar.MINUTE, 59)
                cal.set(Calendar.SECOND, 59)
                cal.set(Calendar.MILLISECOND, 999)
                Pair(start, cal.timeInMillis)
            }
            ReportPeriod.LAST_7_DAYS -> {
                cal.add(Calendar.DAY_OF_YEAR, -7)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                Pair(cal.timeInMillis, end)
            }
            ReportPeriod.THIS_MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                Pair(cal.timeInMillis, end)
            }
            ReportPeriod.ALL_TIME -> {
                Pair(0L, end)
            }
        }
    }
}
