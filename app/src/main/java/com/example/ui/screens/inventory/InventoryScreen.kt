package com.example.ui.screens.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FishItem
import com.example.data.model.StockLog
import com.example.ui.components.StatCard
import com.example.ui.components.StockBadge
import com.example.ui.theme.MarineBluePrimary
import com.example.ui.theme.SeaGreenSuccess
import com.example.ui.theme.StockLowWarning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InventoryScreen(
    fishList: List<FishItem>,
    stockLogs: List<StockLog>,
    onAddFish: () -> Unit,
    onEditFish: (FishItem) -> Unit,
    onDeleteFish: (FishItem) -> Unit,
    onRestockFish: (FishItem) -> Unit,
    onWastageFish: (FishItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0: Stock Overview, 1: Stock Movement Logs
    var stockFilter by remember { mutableStateOf("All") } // All, Low Stock, Out of Stock
    var fishToDelete by remember { mutableStateOf<FishItem?>(null) }

    val totalWeightKg = fishList.sumOf { it.stockKg }
    val totalInventoryValue = fishList.sumOf { it.stockKg * it.costPricePerKg }
    val lowStockCount = fishList.count { it.isLowStock || it.isOutOfStock }

    val filteredList = fishList.filter { fish ->
        when (stockFilter) {
            "Low Stock" -> fish.isLowStock
            "Out of Stock" -> fish.isOutOfStock
            "Sea Fish" -> fish.category == "Sea Fish"
            "Shellfish & Prawns" -> fish.category == "Shellfish & Prawns"
            "River Fish" -> fish.category == "River Fish"
            else -> true
        }
    }

    Scaffold(
        floatingActionButton = {
            if (selectedSubTab == 0) {
                FloatingActionButton(
                    onClick = onAddFish,
                    containerColor = MarineBluePrimary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_fish_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add New Fish")
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Sub-tabs: Inventory Catalogue vs Stock Logs
            TabRow(
                selectedTabIndex = selectedSubTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = { Text("Fish Stock (${fishList.size})", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("Movement Logs", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            if (selectedSubTab == 0) {
                // Stock Overview Tab
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Stat Cards
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatCard(
                                title = "Total In Stock",
                                value = "${String.format(Locale.US, "%.1f", totalWeightKg)} kg",
                                subtitle = "${fishList.size} varieties",
                                icon = Icons.Default.Scale,
                                iconColor = MarineBluePrimary,
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                title = "Stock Valuation",
                                value = "₹${String.format(Locale.US, "%.0f", totalInventoryValue)}",
                                subtitle = "$lowStockCount need restock",
                                icon = Icons.Default.MonetizationOn,
                                iconColor = SeaGreenSuccess,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Filter chips row
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val filterOptions = listOf("All", "Low Stock", "Out of Stock", "Sea Fish", "Shellfish & Prawns", "River Fish")
                            items(filterOptions) { opt ->
                                FilterChip(
                                    selected = stockFilter == opt,
                                    onClick = { stockFilter = opt },
                                    label = { Text(opt, fontSize = 12.sp) }
                                )
                            }
                        }
                    }

                    // Fish Inventory items
                    items(filteredList, key = { it.id }) { fish ->
                        InventoryFishCard(
                            fish = fish,
                            onRestock = { onRestockFish(fish) },
                            onWastage = { onWastageFish(fish) },
                            onEdit = { onEditFish(fish) },
                            onDelete = { fishToDelete = fish }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(70.dp))
                    }
                }
            } else {
                // Movement Audit Logs Tab
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (stockLogs.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No stock logs recorded yet.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(stockLogs, key = { it.id }) { log ->
                            StockLogCard(log = log)
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }
        }
    }

    // Delete confirmation dialog
    if (fishToDelete != null) {
        val f = fishToDelete!!
        AlertDialog(
            onDismissRequest = { fishToDelete = null },
            title = { Text("Delete ${f.name}?") },
            text = { Text("Are you sure you want to remove this fish from the catalogue? Existing sales orders won't be deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteFish(f)
                        fishToDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { fishToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun InventoryFishCard(
    fish: FishItem,
    onRestock: () -> Unit,
    onWastage: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Title & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fish.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (fish.localName.isNotBlank()) {
                        Text(
                            text = "${fish.localName} • ${fish.category}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                StockBadge(stockKg = fish.stockKg, minAlertKg = fish.minStockAlertKg)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Pricing & Margins
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Retail Price", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹${String.format(Locale.US, "%.0f", fish.pricePerKg)}/kg", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Column {
                    Text("Wholesale Cost", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹${String.format(Locale.US, "%.0f", fish.costPricePerKg)}/kg", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
                Column {
                    val margin = fish.pricePerKg - fish.costPricePerKg
                    val marginPct = if (fish.pricePerKg > 0) (margin / fish.pricePerKg) * 100 else 0.0
                    Text("Margin", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("+₹${String.format(Locale.US, "%.0f", margin)} (${marginPct.toInt()}%)", color = SeaGreenSuccess, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Real-time Stock Bar
            val maxCap = maxOf(25.0, fish.minStockAlertKg * 3.0)
            val progress = (fish.stockKg / maxCap).toFloat().coerceIn(0f, 1f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stock: ${String.format(Locale.US, "%.2f", fish.stockKg)} kg",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "Min Alert: ${String.format(Locale.US, "%.1f", fish.minStockAlertKg)} kg",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (fish.isLowStock) StockLowWarning else if (fish.isOutOfStock) Color(0xFFC62828) else SeaGreenSuccess,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onRestock,
                        colors = ButtonDefaults.buttonColors(containerColor = SeaGreenSuccess),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.AddBusiness, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ Restock", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = onWastage,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Wastage", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                    }
                }

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Fish", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Fish", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun StockLogCard(log: StockLog, modifier: Modifier = Modifier) {
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(log.timestamp))

    val (badgeBg, badgeText, badgeLabel) = when (log.type) {
        "RESTOCK" -> Triple(Color(0xFFE8F5E9), SeaGreenSuccess, "+ Restock")
        "SALE" -> Triple(Color(0xFFE1F5FE), MarineBluePrimary, "- Sale")
        "WASTAGE" -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "- Wastage")
        "VOID_RESTORE" -> Triple(Color(0xFFFFF3E0), StockLowWarning, "+ Bill Void Restore")
        else -> Triple(Color(0xFFF5F5F5), Color.DarkGray, log.type)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(badgeBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeLabel,
                            color = badgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = log.fishName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${log.reason} • $dateStr",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "${if (log.changeKg > 0) "+" else ""}${String.format(Locale.US, "%.2f", log.changeKg)} kg",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = if (log.changeKg > 0) SeaGreenSuccess else Color(0xFFC62828)
            )
        }
    }
}
