package com.example.ui.screens.receipt

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.data.model.SaleOrder
import com.example.data.model.SaleOrderItem
import com.example.data.model.ShopInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReceiptPrinterHelper {

    fun formatDigitalReceiptText(
        order: SaleOrder,
        items: List<SaleOrderItem>,
        shopInfo: ShopInfo
    ): String {
        val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val dateString = dateFormat.format(Date(order.timestamp))

        val sb = StringBuilder()
        sb.appendLine("🐟 =============================== 🐟")
        sb.appendLine("       ${shopInfo.shopName.uppercase(Locale.getDefault())}       ")
        sb.appendLine("  ${shopInfo.tagline}")
        sb.appendLine("  ${shopInfo.address}")
        sb.appendLine("  Ph: ${shopInfo.phone}")
        if (shopInfo.gstNumber.isNotBlank()) {
            sb.appendLine("  GST: ${shopInfo.gstNumber}")
        }
        sb.appendLine("-----------------------------------")
        sb.appendLine("BILL NO  : ${order.billNumber}")
        sb.appendLine("DATE/TIME: $dateString")
        if (order.customerName.isNotBlank()) {
            sb.appendLine("CUSTOMER : ${order.customerName}")
        }
        if (order.customerPhone.isNotBlank()) {
            sb.appendLine("CONTACT  : ${order.customerPhone}")
        }
        sb.appendLine("PAYMENT  : ${order.paymentMethod}")
        sb.appendLine("-----------------------------------")
        sb.appendLine(String.format(Locale.US, "%-16s %5s %5s %6s", "ITEM / CUT", "KG", "RATE", "TOTAL"))
        sb.appendLine("-----------------------------------")

        for (item in items) {
            val nameDisplay = if (item.localName.isNotBlank()) {
                "${item.fishName} (${item.localName})"
            } else {
                item.fishName
            }
            sb.appendLine(nameDisplay)
            val cutAndQty = String.format(
                Locale.US,
                "  %-12s %5.2fkg @₹%-4.0f ₹%6.2f",
                "[${item.cutType}]",
                item.weightKg,
                item.ratePerKg,
                item.itemTotal
            )
            sb.appendLine(cutAndQty)
            if (item.cuttingFee > 0) {
                sb.appendLine("  ↳ Clean/Cut Fee: +₹${String.format(Locale.US, "%.2f", item.cuttingFee)}")
            }
        }

        sb.appendLine("-----------------------------------")
        sb.appendLine(String.format(Locale.US, "%-22s : ₹%8.2f", "Subtotal", order.subtotal))
        if (order.cuttingCharges > 0) {
            sb.appendLine(String.format(Locale.US, "%-22s : ₹%8.2f", "Cutting / Cleaning", order.cuttingCharges))
        }
        if (order.discountAmount > 0) {
            sb.appendLine(String.format(Locale.US, "%-22s : -₹%7.2f", "Discount", order.discountAmount))
        }
        sb.appendLine("===================================")
        sb.appendLine(String.format(Locale.US, "%-22s : ₹%8.2f", "GRAND TOTAL", order.totalAmount))
        sb.appendLine("===================================")

        if (order.paymentMethod == "CASH" && order.amountTendered > 0) {
            sb.appendLine(String.format(Locale.US, "%-22s : ₹%8.2f", "Cash Received", order.amountTendered))
            sb.appendLine(String.format(Locale.US, "%-22s : ₹%8.2f", "Change Returned", order.changeReturned))
        }

        sb.appendLine("\n${shopInfo.receiptFooterNote}")
        sb.appendLine("🐟 =============================== 🐟")
        return sb.toString()
    }

    fun shareReceipt(context: Context, receiptText: String, billNumber: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Fresh Catch Bill - $billNumber")
            putExtra(Intent.EXTRA_TEXT, receiptText)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Receipt via"))
    }

    fun printReceipt(
        context: Context,
        order: SaleOrder,
        items: List<SaleOrderItem>,
        shopInfo: ShopInfo
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            Toast.makeText(context, "Printing not supported on this device", Toast.LENGTH_SHORT).show()
            return
        }

        val htmlContent = buildHtmlReceipt(order, items, shopInfo)

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printAdapter = webView.createPrintDocumentAdapter("Receipt_${order.billNumber}")
                val printAttributes = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A5)
                    .setResolution(PrintAttributes.Resolution("pos_print", "POS Print", 300, 300))
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()

                printManager.print("FreshFish_Bill_${order.billNumber}", printAdapter, printAttributes)
            }
        }
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    }

    private fun buildHtmlReceipt(
        order: SaleOrder,
        items: List<SaleOrderItem>,
        shopInfo: ShopInfo
    ): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault())
        val dateString = dateFormat.format(Date(order.timestamp))

        val itemsHtml = StringBuilder()
        for (item in items) {
            itemsHtml.append(
                """
                <tr>
                    <td style="padding: 4px 0; text-align: left;">
                        <strong>${item.fishName}</strong><br/>
                        <span style="font-size: 11px; color: #555;">${item.localName} [${item.cutType}]</span>
                    </td>
                    <td style="padding: 4px 0; text-align: center;">${String.format(Locale.US, "%.2f", item.weightKg)}</td>
                    <td style="padding: 4px 0; text-align: right;">₹${String.format(Locale.US, "%.0f", item.ratePerKg)}</td>
                    <td style="padding: 4px 0; text-align: right; font-weight: bold;">₹${String.format(Locale.US, "%.2f", item.itemTotal)}</td>
                </tr>
                """.trimIndent()
            )
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8"/>
                <style>
                    body {
                        font-family: 'Courier New', Courier, monospace, sans-serif;
                        margin: 0;
                        padding: 12px;
                        color: #111;
                        font-size: 13px;
                        max-width: 380px;
                        margin: 0 auto;
                    }
                    .text-center { text-align: center; }
                    .text-right { text-align: right; }
                    .dashed-line {
                        border-top: 1px dashed #444;
                        margin: 8px 0;
                    }
                    .double-line {
                        border-top: 2px solid #222;
                        margin: 8px 0;
                    }
                    table {
                        width: 100%;
                        border-collapse: collapse;
                    }
                    th {
                        border-bottom: 1px dashed #444;
                        padding-bottom: 4px;
                        font-size: 12px;
                    }
                    .highlight-box {
                        background: #f0f7f9;
                        padding: 6px;
                        border-radius: 4px;
                        margin: 8px 0;
                    }
                </style>
            </head>
            <body>
                <div class="text-center">
                    <h2 style="margin: 0; padding: 0; font-size: 20px; color: #004b5a;">${shopInfo.shopName}</h2>
                    <div style="font-size: 11px; margin-top: 2px;">${shopInfo.tagline}</div>
                    <div style="font-size: 11px; margin-top: 2px;">${shopInfo.address}</div>
                    <div style="font-size: 11px;">Ph: ${shopInfo.phone}</div>
                    ${if (shopInfo.gstNumber.isNotBlank()) "<div style=\"font-size: 11px;\">GSTIN: " + shopInfo.gstNumber + "</div>" else ""}
                </div>

                <div class="dashed-line"></div>

                <table>
                    <tr>
                        <td><strong>Bill No:</strong> ${order.billNumber}</td>
                        <td class="text-right"><strong>Pay:</strong> ${order.paymentMethod}</td>
                    </tr>
                    <tr>
                        <td colspan="2"><strong>Date:</strong> $dateString</td>
                    </tr>
                    ${if (order.customerName.isNotBlank() || order.customerPhone.isNotBlank()) """
                    <tr>
                        <td colspan="2"><strong>Cust:</strong> ${order.customerName} ${if (order.customerPhone.isNotBlank()) "(${order.customerPhone})" else ""}</td>
                    </tr>
                    """ else ""}
                </table>

                <div class="dashed-line"></div>

                <table>
                    <thead>
                        <tr>
                            <th style="text-align: left;">Item</th>
                            <th style="text-align: center;">Kg</th>
                            <th style="text-align: right;">Rate</th>
                            <th style="text-align: right;">Total</th>
                        </tr>
                    </thead>
                    <tbody>
                        $itemsHtml
                    </tbody>
                </table>

                <div class="dashed-line"></div>

                <table>
                    <tr>
                        <td>Subtotal:</td>
                        <td class="text-right">₹${String.format(Locale.US, "%.2f", order.subtotal)}</td>
                    </tr>
                    ${if (order.cuttingCharges > 0) """
                    <tr>
                        <td>Cleaning/Cutting:</td>
                        <td class="text-right">+₹${String.format(Locale.US, "%.2f", order.cuttingCharges)}</td>
                    </tr>
                    """ else ""}
                    ${if (order.discountAmount > 0) """
                    <tr>
                        <td>Discount:</td>
                        <td class="text-right">-₹${String.format(Locale.US, "%.2f", order.discountAmount)}</td>
                    </tr>
                    """ else ""}
                </table>

                <div class="double-line"></div>

                <table style="font-size: 16px;">
                    <tr>
                        <td><strong>GRAND TOTAL:</strong></td>
                        <td class="text-right"><strong>₹${String.format(Locale.US, "%.2f", order.totalAmount)}</strong></td>
                    </tr>
                </table>

                <div class="double-line"></div>

                ${if (order.paymentMethod == "CASH" && order.amountTendered > 0) """
                <table>
                    <tr>
                        <td>Cash Tendered:</td>
                        <td class="text-right">₹${String.format(Locale.US, "%.2f", order.amountTendered)}</td>
                    </tr>
                    <tr>
                        <td>Change Returned:</td>
                        <td class="text-right">₹${String.format(Locale.US, "%.2f", order.changeReturned)}</td>
                    </tr>
                </table>
                <div class="dashed-line"></div>
                """ else ""}

                <div class="text-center" style="margin-top: 12px; font-size: 11px;">
                    <p style="margin: 4px 0;"><strong>${shopInfo.receiptFooterNote}</strong></p>
                    <p style="margin: 4px 0; color: #666;">Generated via FreshFish POS</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }
}
