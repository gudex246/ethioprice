package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteCommodityEntity(
    @PrimaryKey val commodityId: String,
    val dateAdded: Long = System.currentTimeMillis()
)

@Entity(tableName = "price_alerts")
data class PriceAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val commodityId: String,
    val commodityName: String,
    val marketName: String,
    val targetPrice: Double,
    val condition: String, // "ABOVE" or "BELOW"
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

@Entity(tableName = "marketplace_listings")
data class MarketplaceListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sellerName: String,
    val sellerRole: String, // Farmer, Cooperative, Trader
    val commodityId: String,
    val commodityName: String,
    val quantityQuintals: Double,
    val pricePerQuintal: Double,
    val marketLocation: String,
    val region: String,
    val contactPhone: String,
    val acceptedPayments: String, // Comma-separated: "Telebirr,CBE,Awash"
    val isVerified: Boolean = true,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_price_reports")
data class PriceReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val commodityId: String,
    val commodityName: String,
    val marketId: String,
    val marketName: String,
    val region: String,
    val pricePerQuintal: Double,
    val supplyLevel: String,
    val demandLevel: String,
    val enumeratorName: String,
    val isVerified: Boolean = true,
    val dateReported: Long = System.currentTimeMillis()
)
