package com.example.data.model

data class CartItem(
    val fish: FishItem,
    val weightKg: Double,
    val cutType: String = "Whole Cleaned",
    val customRatePerKg: Double? = null,
    val cuttingFeeApplied: Double = 0.0
) {
    val ratePerKg: Double
        get() = customRatePerKg ?: fish.pricePerKg

    val itemTotal: Double
        get() = (weightKg * ratePerKg) + cuttingFeeApplied

    val costTotal: Double
        get() = weightKg * fish.costPricePerKg
}
