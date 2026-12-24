package com.example.ui.screens.inventory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.FishItem
import com.example.ui.theme.MarineBluePrimary
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditFishDialog(
    fish: FishItem?,
    onDismiss: () -> Unit,
    onSave: (FishItem) -> Unit
) {
    val isEdit = fish != null

    var name by remember { mutableStateOf(fish?.name ?: "") }
    var localName by remember { mutableStateOf(fish?.localName ?: "") }
    var category by remember { mutableStateOf(fish?.category ?: "Sea Fish") }
    var priceText by remember { mutableStateOf(fish?.let { String.format(Locale.US, "%.0f", it.pricePerKg) } ?: "") }
    var costText by remember { mutableStateOf(fish?.let { String.format(Locale.US, "%.0f", it.costPricePerKg) } ?: "") }
    var stockText by remember { mutableStateOf(fish?.let { String.format(Locale.US, "%.2f", it.stockKg) } ?: "10.0") }
    var minAlertText by remember { mutableStateOf(fish?.let { String.format(Locale.US, "%.1f", it.minStockAlertKg) } ?: "5.0") }
    var cleaningFeeText by remember { mutableStateOf(fish?.let { String.format(Locale.US, "%.0f", it.cleaningFeePerKg) } ?: "15") }

    val categories = listOf("Sea Fish", "Shellfish & Prawns", "River Fish", "Exotic / Deep Sea")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEdit) "Edit Fish Item" else "Add New Catch to Catalogue",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Name & Local Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fish_name_input"),
                    label = { Text("Fish / Seafood Name *") },
                    placeholder = { Text("e.g. Seer Fish / King Mackerel") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = localName,
                    onValueChange = { localName = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fish_local_name_input"),
                    label = { Text("Local Name (Tamil / Regional)") },
                    placeholder = { Text("e.g. Vanjaram / வஞ்சிரம்") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Category Chips
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Price and Wholesale Cost
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fish_price_input"),
                        label = { Text("Selling Price / kg (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fish_cost_input"),
                        label = { Text("Wholesale Cost / kg (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Stock and Minimum Alert
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fish_stock_input"),
                        label = { Text("Current Stock (kg) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = minAlertText,
                        onValueChange = { minAlertText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fish_min_alert_input"),
                        label = { Text("Low Stock Alert (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Cleaning Fee
                OutlinedTextField(
                    value = cleaningFeeText,
                    onValueChange = { cleaningFeeText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fish_cleaning_fee_input"),
                    label = { Text("Cleaning / Cutting Fee per kg (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Save Button
                Button(
                    onClick = {
                        val price = priceText.toDoubleOrNull() ?: 0.0
                        val cost = costText.toDoubleOrNull() ?: (price * 0.75)
                        val stock = stockText.toDoubleOrNull() ?: 0.0
                        val minAlert = minAlertText.toDoubleOrNull() ?: 5.0
                        val cleanFee = cleaningFeeText.toDoubleOrNull() ?: 0.0

                        if (name.isNotBlank() && price > 0.0) {
                            val savedItem = FishItem(
                                id = fish?.id ?: 0L,
                                name = name.trim(),
                                localName = localName.trim(),
                                category = category,
                                pricePerKg = price,
                                costPricePerKg = cost,
                                stockKg = maxOf(0.0, stock),
                                minStockAlertKg = minAlert,
                                cleaningFeePerKg = cleanFee
                            )
                            onSave(savedItem)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_fish_button"),
                    enabled = name.isNotBlank() && (priceText.toDoubleOrNull() ?: 0.0) > 0.0,
                    colors = ButtonDefaults.buttonColors(containerColor = MarineBluePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Text(if (isEdit) "Update Fish" else "Add Fish to Inventory")
                }
            }
        }
    }
}
