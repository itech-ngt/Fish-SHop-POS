package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.FishItem
import com.example.ui.components.PosBottomNavigationBar
import com.example.ui.components.TopHeaderBar
import com.example.ui.screens.inventory.AddEditFishDialog
import com.example.ui.screens.inventory.InventoryScreen
import com.example.ui.screens.inventory.RestockDialog
import com.example.ui.screens.inventory.WastageDialog
import com.example.ui.screens.pos.CheckoutDialog
import com.example.ui.screens.pos.PosCartSheet
import com.example.ui.screens.pos.PosScreen
import com.example.ui.screens.pos.QuickWeightDialog
import com.example.ui.screens.receipt.DigitalReceiptDialog
import com.example.ui.screens.reports.BillHistoryScreen
import com.example.ui.screens.reports.SalesReportsScreen
import com.example.ui.screens.settings.ShopSettingsDialog
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.PosTab
import com.example.ui.viewmodel.PosViewModel
import com.example.ui.viewmodel.PosViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FishPosApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FishPosApp() {
    val context = LocalContext.current
    val viewModel: PosViewModel = viewModel(factory = PosViewModelFactory(context))

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val shopInfo by viewModel.shopInfo.collectAsStateWithLifecycle()
    val fishList by viewModel.filteredFishList.collectAsStateWithLifecycle()
    val allFishRaw by viewModel.allFish.collectAsStateWithLifecycle()
    val lowStockList by viewModel.lowStockFish.collectAsStateWithLifecycle()
    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val allOrderItems by viewModel.allOrderItems.collectAsStateWithLifecycle()
    val recentStockLogs by viewModel.recentStockLogs.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedFishForWeight by remember { mutableStateOf<FishItem?>(null) }
    var isCartSheetVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.messageSnackbar) {
        uiState.messageSnackbar?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Handle back button behavior for sub-sheets and non-billing tabs
    BackHandler(enabled = isCartSheetVisible || uiState.selectedTab != PosTab.BILLING) {
        if (isCartSheetVisible) {
            isCartSheetVisible = false
        } else if (uiState.selectedTab != PosTab.BILLING) {
            viewModel.selectTab(PosTab.BILLING)
        }
    }

    Scaffold(
        topBar = {
            TopHeaderBar(
                shopInfo = shopInfo,
                lowStockCount = lowStockList.size,
                cartItemCount = uiState.cartItems.size,
                onSettingsClick = { viewModel.openShopSettingsDialog() },
                onLowStockClick = { viewModel.selectTab(PosTab.INVENTORY) }
            )
        },
        bottomBar = {
            PosBottomNavigationBar(
                selectedTab = uiState.selectedTab,
                cartItemCount = uiState.cartItems.size,
                lowStockCount = lowStockList.size,
                onTabSelected = { tab -> viewModel.selectTab(tab) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.selectedTab) {
                PosTab.BILLING -> {
                    PosScreen(
                        fishList = fishList,
                        cartItems = uiState.cartItems,
                        selectedCategory = uiState.selectedCategory,
                        searchQuery = uiState.searchQuery,
                        onCategorySelected = { viewModel.selectCategory(it) },
                        onSearchChanged = { viewModel.setSearchQuery(it) },
                        onFishSelected = { fish -> selectedFishForWeight = fish },
                        onOpenCart = { isCartSheetVisible = true },
                        onCheckout = { viewModel.openCheckoutDialog() }
                    )
                }

                PosTab.INVENTORY -> {
                    InventoryScreen(
                        fishList = allFishRaw,
                        stockLogs = recentStockLogs,
                        onAddFish = { viewModel.openAddFishDialog() },
                        onEditFish = { fish -> viewModel.openEditFishDialog(fish) },
                        onDeleteFish = { fish -> viewModel.deleteFish(fish) },
                        onRestockFish = { fish -> viewModel.openRestockDialog(fish) },
                        onWastageFish = { fish -> viewModel.openWastageDialog(fish) }
                    )
                }

                PosTab.REPORTS -> {
                    val reportSummary = viewModel.computeReportSummary(
                        orders = allOrders,
                        items = allOrderItems,
                        stockLogs = recentStockLogs,
                        period = uiState.reportPeriod
                    )

                    SalesReportsScreen(
                        summary = reportSummary,
                        selectedPeriod = uiState.reportPeriod,
                        onPeriodSelected = { viewModel.setReportPeriod(it) },
                        shopInfo = shopInfo
                    )
                }

                PosTab.HISTORY -> {
                    BillHistoryScreen(
                        orders = allOrders,
                        onSelectOrder = { order -> viewModel.showReceiptForOrder(order) },
                        onVoidOrder = { order -> viewModel.voidBill(order) }
                    )
                }
            }
        }
    }

    // Quick Weight Scale dialog
    if (selectedFishForWeight != null) {
        QuickWeightDialog(
            fish = selectedFishForWeight!!,
            onDismiss = { selectedFishForWeight = null },
            onAddToCart = { weightKg, cutType ->
                viewModel.addToCart(selectedFishForWeight!!, weightKg, cutType)
                selectedFishForWeight = null
            }
        )
    }

    // Modal Bottom Sheet for Cart
    if (isCartSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { isCartSheetVisible = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            PosCartSheet(
                cartItems = uiState.cartItems,
                onClose = { isCartSheetVisible = false },
                onUpdateWeight = { index, w -> viewModel.updateCartItemWeight(index, w) },
                onUpdateCut = { index, cut -> viewModel.updateCartItemCut(index, cut) },
                onRemoveItem = { index -> viewModel.removeCartItem(index) },
                onClearCart = {
                    viewModel.clearCart()
                    isCartSheetVisible = false
                },
                onCheckout = {
                    isCartSheetVisible = false
                    viewModel.openCheckoutDialog()
                }
            )
        }
    }

    // Checkout and Bill Generation Dialog
    if (uiState.isCheckoutDialogVisible) {
        CheckoutDialog(
            cartItems = uiState.cartItems,
            shopInfo = shopInfo,
            isProcessing = uiState.isCheckingOut,
            onDismiss = { viewModel.closeCheckoutDialog() },
            onConfirmCheckout = { name, phone, method, discount, tendered, cuttingFee ->
                viewModel.completeCheckout(name, phone, method, discount, tendered, cuttingFee)
            }
        )
    }

    // Digital & Printed Receipt Dialog
    if (uiState.showReceiptDialog && uiState.activeReceiptOrder != null) {
        DigitalReceiptDialog(
            order = uiState.activeReceiptOrder!!,
            items = uiState.activeReceiptItems,
            shopInfo = shopInfo,
            onDismiss = { viewModel.closeReceiptDialog() }
        )
    }

    // Add / Edit Fish in Catalogue Dialog
    if (uiState.showAddEditFishDialog) {
        AddEditFishDialog(
            fish = uiState.editingFish,
            onDismiss = { viewModel.closeAddEditFishDialog() },
            onSave = { fish -> viewModel.saveFish(fish) }
        )
    }

    // Restock Dialog
    if (uiState.showRestockDialog && uiState.targetRestockFish != null) {
        RestockDialog(
            fish = uiState.targetRestockFish!!,
            onDismiss = { viewModel.closeRestockDialog() },
            onConfirm = { addedKg, cost, note ->
                viewModel.confirmRestock(uiState.targetRestockFish!!, addedKg, cost, note)
            }
        )
    }

    // Spoilage / Wastage Dialog
    if (uiState.showWastageDialog && uiState.targetWastageFish != null) {
        WastageDialog(
            fish = uiState.targetWastageFish!!,
            onDismiss = { viewModel.closeWastageDialog() },
            onConfirm = { lostKg, reason ->
                viewModel.confirmWastage(uiState.targetWastageFish!!, lostKg, reason)
            }
        )
    }

    // Shop Settings Dialog
    if (uiState.showShopSettingsDialog) {
        ShopSettingsDialog(
            currentInfo = shopInfo,
            onDismiss = { viewModel.closeShopSettingsDialog() },
            onSave = { newInfo -> viewModel.updateShopInfo(newInfo) }
        )
    }
}
