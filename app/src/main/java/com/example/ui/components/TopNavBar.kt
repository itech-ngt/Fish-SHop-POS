package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ShopInfo
import com.example.ui.theme.MarineBluePrimary
import com.example.ui.theme.SeaGreenSuccess
import com.example.ui.theme.StockLowWarning
import com.example.ui.viewmodel.PosTab

@Composable
fun TopHeaderBar(
    shopInfo: ShopInfo,
    lowStockCount: Int,
    cartItemCount: Int,
    onSettingsClick: () -> Unit,
    onLowStockClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MarineBluePrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🐟",
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = shopInfo.shopName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = shopInfo.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (lowStockCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(StockLowWarning.copy(alpha = 0.15f))
                                .clickable { onLowStockClick() }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Low Stock Alert",
                                    tint = StockLowWarning,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$lowStockCount Low",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StockLowWarning
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.testTag("shop_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Shop Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PosBottomNavigationBar(
    selectedTab: PosTab,
    cartItemCount: Int,
    lowStockCount: Int,
    onTabSelected: (PosTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == PosTab.BILLING,
            onClick = { onTabSelected(PosTab.BILLING) },
            icon = {
                BadgedBox(badge = {
                    if (cartItemCount > 0) {
                        Badge(containerColor = SeaGreenSuccess) {
                            Text(text = cartItemCount.toString())
                        }
                    }
                }) {
                    Icon(
                        imageVector = Icons.Default.PointOfSale,
                        contentDescription = "POS Terminal"
                    )
                }
            },
            label = { Text("POS Sale") },
            modifier = Modifier.testTag("nav_pos_tab"),
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            )
        )

        NavigationBarItem(
            selected = selectedTab == PosTab.INVENTORY,
            onClick = { onTabSelected(PosTab.INVENTORY) },
            icon = {
                BadgedBox(badge = {
                    if (lowStockCount > 0) {
                        Badge(containerColor = StockLowWarning) {
                            Text(text = lowStockCount.toString())
                        }
                    }
                }) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = "Inventory"
                    )
                }
            },
            label = { Text("Inventory") },
            modifier = Modifier.testTag("nav_inventory_tab"),
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            )
        )

        NavigationBarItem(
            selected = selectedTab == PosTab.HISTORY,
            onClick = { onTabSelected(PosTab.HISTORY) },
            icon = {
                Icon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = "Bills"
                )
            },
            label = { Text("Bills") },
            modifier = Modifier.testTag("nav_bills_tab"),
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            )
        )

        NavigationBarItem(
            selected = selectedTab == PosTab.REPORTS,
            onClick = { onTabSelected(PosTab.REPORTS) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Assessment,
                    contentDescription = "Reports"
                )
            },
            label = { Text("Reports") },
            modifier = Modifier.testTag("nav_reports_tab"),
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            )
        )
    }
}
