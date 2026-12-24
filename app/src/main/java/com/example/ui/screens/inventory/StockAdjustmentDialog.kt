package com.example.ui.screens.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.FishItem
import com.example.ui.theme.MarineBluePrimary
import com.example.ui.theme.SeaGreenSuccess
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestockDialog(
    fish: FishItem,
    onDismiss: () -> Unit,
    onConfirm: (addedKg: Double, costPerKg: Double, note: String) -> Unit
) {
    var addedKgText by remember { mutableStateOf("10.0") }
    var costText by remember { mutableStateOf(String.format(Locale.US, "%.0f", fish.costPricePerKg)) }
    var note by remember { mutableStateOf("Morning Harbor Fresh Inward") }

    val quickWeights = listOf(5.0, 10.0, 15.0, 20.0, 25.0, 50.0)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Restock Catch: ${fish.name}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Current Stock: ${String.format(Locale.US, "%.2f", fish.stockKg)} kg",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = addedKgText,
                    onValueChange = { addedKgText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restock_kg_input"),
                    label = { Text("Weight Inward (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickWeights.forEach { qw ->
                        FilterChip(
                            selected = addedKgText == qw.toString(),
                            onClick = { addedKgText = qw.toString() },
                            label = { Text("+${qw.toInt()} kg", fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restock_cost_input"),
                    label = { Text("Purchase / Landed Cost per kg (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Supplier / Inward Note") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val addedKg = addedKgText.toDoubleOrNull() ?: 0.0
                        val cost = costText.toDoubleOrNull() ?: fish.costPricePerKg
                        if (addedKg > 0.0) {
                            onConfirm(addedKg, cost, note)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_restock_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = SeaGreenSuccess),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.AddBusiness, contentDescription = null)
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Text("Confirm Restock (+${addedKgText}kg)")
                }
            }
        }
    }
}

@Composable
fun WastageDialog(
    fish: FishItem,
    onDismiss: () -> Unit,
    onConfirm: (lostKg: Double, reason: String) -> Unit
) {
    var lostKgText by remember { mutableStateOf("1.0") }
    var reason by remember { mutableStateOf("Spoilage / Trimming Waste") }

    val presetReasons = listOf(
        "Spoilage / Bad Odor",
        "Trimming & Gills Waste",
        "Broken Shells / Soft Meat",
        "Ice Melting Drip Loss",
        "End of Day Wastage"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Log Wastage / Spoilage",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "${fish.name} • Available: ${String.format(Locale.US, "%.2f", fish.stockKg)} kg",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = lostKgText,
                    onValueChange = { lostKgText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wastage_kg_input"),
                    label = { Text("Wastage Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Select Reason",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                presetReasons.forEach { r ->
                    FilterChip(
                        selected = reason == r,
                        onClick = { reason = r },
                        label = { Text(r, fontSize = 12.sp) },
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val lost = lostKgText.toDoubleOrNull() ?: 0.0
                        if (lost > 0.0) {
                            onConfirm(lost, reason)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_wastage_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null)
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Text("Deduct Wastage (-${lostKgText}kg)")
                }
            }
        }
    }
}
