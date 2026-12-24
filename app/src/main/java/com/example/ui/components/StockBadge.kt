package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MarineBluePrimary
import com.example.ui.theme.SeaGreenSuccess
import com.example.ui.theme.StockLowWarning
import java.util.Locale

@Composable
fun StockBadge(
    stockKg: Double,
    minAlertKg: Double,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, label) = when {
        stockKg <= 0.05 -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "Out of Stock")
        stockKg <= minAlertKg -> Triple(Color(0xFFFFF3E0), StockLowWarning, "Low: ${String.format(Locale.US, "%.1f", stockKg)}kg")
        else -> Triple(Color(0xFFE8F5E9), SeaGreenSuccess, "${String.format(Locale.US, "%.1f", stockKg)} kg")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
