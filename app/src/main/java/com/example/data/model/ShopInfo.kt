package com.example.data.model

data class ShopInfo(
    val shopName: String = "FRESH OCEAN CATCH",
    val tagline: String = "Premium Seafood & Daily Fresh Catch",
    val address: String = "Harbor Market Road, Stall #12, Chennai",
    val phone: String = "+91 98401 23456",
    val upiId: String = "freshcatch@upi",
    val gstNumber: String = "33AAAAA0000A1Z5",
    val defaultCuttingChargePerKg: Double = 0.0,
    val receiptFooterNote: String = "Thank you for choosing Fresh Ocean Catch! Keep fresh seafood refrigerated at 0°C to 4°C."
)
