package com.example.ui.screens.reports

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ShopInfo
import com.example.ui.components.StatCard
import com.example.ui.theme.MarineBluePrimary
import com.example.ui.theme.SeaGreenSuccess
import com.example.ui.theme.StockLowWarning
import com.example.ui.viewmodel.ReportPeriod
import com.example.ui.viewmodel.SalesReportSummary
import java.util.Locale

@Composable
fun SalesReportsScreen(
    summary: SalesReportSummary,
    selectedPeriod: ReportPeriod,
    onPeriodSelected: (ReportPeriod) -> Unit,
    shopInfo: ShopInfo,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val periods = listOf(
        Pair(ReportPeriod.TODAY, "Today"),
        Pair(ReportPeriod.YESTERDAY, "Yesterday"),
        Pair(ReportPeriod.LAST_7_DAYS, "Last 7 Days"),
        Pair(ReportPeriod.THIS_MONTH, "This Month"),
        Pair(ReportPeriod.ALL_TIME, "All Time")
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Period Filter Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(periods) { (period, label) ->
                    FilterChip(
                        selected = selectedPeriod == period,
                        onClick = { onPeriodSelected(period) },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }
        }

        // Primary KPI Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Total Sales Revenue",
                    value = "₹${String.format(Locale.US, "%.0f", summary.totalRevenue)}",
                    subtitle = "${summary.ordersCount} completed bills",
                    icon = Icons.Default.MonetizationOn,
                    iconColor = MarineBluePrimary,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "Estimated Gross Profit",
                    value = "₹${String.format(Locale.US, "%.0f", summary.estimatedProfit)}",
                    subtitle = "${String.format(Locale.US, "%.1f", summary.profitMarginPercent)}% margin",
                    icon = Icons.Default.TrendingUp,
                    iconColor = SeaGreenSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Total Catch Sold",
                    value = "${String.format(Locale.US, "%.1f", summary.totalWeightSoldKg)} kg",
                    subtitle = "Volume dispatched",
                    icon = Icons.Default.Scale,
                    iconColor = Color(0xFF00897B),
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "Average Bill",
                    value = "₹${String.format(Locale.US, "%.0f", summary.averageBillValue)}",
                    subtitle = "Per customer",
                    icon = Icons.Default.Receipt,
                    iconColor = Color(0xFFE65100),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Payment Methods Breakdown Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Collections by Payment Method",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val totalPay = maxOf(1.0, summary.cashTotal + summary.upiTotal + summary.cardTotal)

                    // Cash Row
                    PaymentBreakdownRow(
                        name = "Cash",
                        amount = summary.cashTotal,
                        percentage = (summary.cashTotal / totalPay) * 100,
                        icon = Icons.Default.LocalAtm,
                        color = SeaGreenSuccess
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // UPI Row
                    PaymentBreakdownRow(
                        name = "UPI / QR",
                        amount = summary.upiTotal,
                        percentage = (summary.upiTotal / totalPay) * 100,
                        icon = Icons.Default.QrCode2,
                        color = MarineBluePrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Card Row
                    PaymentBreakdownRow(
                        name = "Credit / Debit Card",
                        amount = summary.cardTotal,
                        percentage = (summary.cardTotal / totalPay) * 100,
                        icon = Icons.Default.CreditCard,
                        color = Color(0xFF7E57C2)
                    )
                }
            }
        }

        // Top Selling Fish Species
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Top Selling Catch (by Weight Sold)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (summary.topSellingFishes.isEmpty()) {
                        Text(
                            text = "No sales records for this period.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    } else {
                        val maxKg = summary.topSellingFishes.maxOfOrNull { it.second } ?: 1.0

                        summary.topSellingFishes.forEachIndexed { idx, (fishName, kg) ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "#${idx + 1} $fishName",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "${String.format(Locale.US, "%.2f", kg)} kg",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MarineBluePrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (kg / maxKg).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = MarineBluePrimary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Spoilage / Wastage Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.DeleteSweep,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Wastage & Spoilage Loss",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${String.format(Locale.US, "%.2f", summary.wastageLossKg)} kg discarded",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "₹${String.format(Locale.US, "%.0f", summary.wastageFinancialLoss)}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Share Sales Summary Action
        item {
            Button(
                onClick = {
                    shareSalesReportText(context, summary, selectedPeriod, shopInfo)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_sales_report_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MarineBluePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Sales Report Summary", fontWeight = FontWeight.Bold)
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun PaymentBreakdownRow(
    name: String,
    amount: Double,
    percentage: Double,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "₹${String.format(Locale.US, "%.2f", amount)}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${String.format(Locale.US, "%.1f", percentage)}%",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun shareSalesReportText(
    context: Context,
    summary: SalesReportSummary,
    period: ReportPeriod,
    shopInfo: ShopInfo
) {
    val periodStr = when (period) {
        ReportPeriod.TODAY -> "TODAY"
        ReportPeriod.YESTERDAY -> "YESTERDAY"
        ReportPeriod.LAST_7_DAYS -> "LAST 7 DAYS"
        ReportPeriod.THIS_MONTH -> "THIS MONTH"
        ReportPeriod.ALL_TIME -> "ALL TIME"
    }

    val sb = StringBuilder()
    sb.appendLine("📊 ===============================")
    sb.appendLine("      ${shopInfo.shopName.uppercase(Locale.getDefault())}       ")
    sb.appendLine("       SALES REPORT ($periodStr)      ")
    sb.appendLine("=================================")
    sb.appendLine("💰 Total Revenue   : ₹${String.format(Locale.US, "%.2f", summary.totalRevenue)}")
    sb.appendLine("📈 Gross Profit    : ₹${String.format(Locale.US, "%.2f", summary.estimatedProfit)} (${String.format(Locale.US, "%.1f", summary.profitMarginPercent)}%)")
    sb.appendLine("🧾 Completed Bills : ${summary.ordersCount}")
    sb.appendLine("⚖️ Fish Dispatched : ${String.format(Locale.US, "%.2f", summary.totalWeightSoldKg)} kg")
    sb.appendLine("🎯 Average Bill    : ₹${String.format(Locale.US, "%.2f", summary.averageBillValue)}")
    sb.appendLine("---------------------------------")
    sb.appendLine("💳 PAYMENT MODES:")
    sb.appendLine("  • Cash : ₹${String.format(Locale.US, "%.2f", summary.cashTotal)}")
    sb.appendLine("  • UPI  : ₹${String.format(Locale.US, "%.2f", summary.upiTotal)}")
    sb.appendLine("  • Card : ₹${String.format(Locale.US, "%.2f", summary.cardTotal)}")
    if (summary.topSellingFishes.isNotEmpty()) {
        sb.appendLine("---------------------------------")
        sb.appendLine("🐟 TOP SELLING CATCH:")
        summary.topSellingFishes.forEachIndexed { i, (name, kg) ->
            sb.appendLine("  ${i + 1}. $name : ${String.format(Locale.US, "%.2f", kg)} kg")
        }
    }
    if (summary.wastageLossKg > 0) {
        sb.appendLine("---------------------------------")
        sb.appendLine("⚠️ WASTAGE LOSS : ${String.format(Locale.US, "%.2f", summary.wastageLossKg)} kg (₹${String.format(Locale.US, "%.0f", summary.wastageFinancialLoss)})")
    }
    sb.appendLine("=================================")
    sb.appendLine("Generated via FreshFish POS")

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "${shopInfo.shopName} - Sales Report ($periodStr)")
        putExtra(Intent.EXTRA_TEXT, sb.toString())
    }
    context.startActivity(Intent.createChooser(intent, "Share Sales Report"))
}
