package com.example.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ShopInfo
import com.example.ui.theme.MarineBluePrimary

@Composable
fun ShopSettingsDialog(
    currentInfo: ShopInfo,
    onDismiss: () -> Unit,
    onSave: (ShopInfo) -> Unit
) {
    var shopName by remember { mutableStateOf(currentInfo.shopName) }
    var tagline by remember { mutableStateOf(currentInfo.tagline) }
    var address by remember { mutableStateOf(currentInfo.address) }
    var phone by remember { mutableStateOf(currentInfo.phone) }
    var upiId by remember { mutableStateOf(currentInfo.upiId) }
    var gstNumber by remember { mutableStateOf(currentInfo.gstNumber) }
    var footerNote by remember { mutableStateOf(currentInfo.receiptFooterNote) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Store, contentDescription = null, tint = MarineBluePrimary)
                        Spacer(modifier = Modifier.padding(start = 8.dp))
                        Text(
                            text = "Shop & Receipt Setup",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = shopName,
                    onValueChange = { shopName = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shop_name_input"),
                    label = { Text("Shop Name *") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = tagline,
                    onValueChange = { tagline = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Shop Slogan / Tagline") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Address / Stall Location") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Contact Phone") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("UPI ID (for payments & QR)") },
                    placeholder = { Text("e.g. fishmarket@upi") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = gstNumber,
                    onValueChange = { gstNumber = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("GSTIN / FSSAI License (Optional)") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = footerNote,
                    onValueChange = { footerNote = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Receipt Footer Storage Note") },
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (shopName.isNotBlank()) {
                            onSave(
                                currentInfo.copy(
                                    shopName = shopName.trim(),
                                    tagline = tagline.trim(),
                                    address = address.trim(),
                                    phone = phone.trim(),
                                    upiId = upiId.trim(),
                                    gstNumber = gstNumber.trim(),
                                    receiptFooterNote = footerNote.trim()
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_shop_settings_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MarineBluePrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Text("Save Settings")
                }
            }
        }
    }
}
