package com.example.data.model

data class MarketPriceRecord(
    val id: String,
    val commodityId: String,
    val marketId: String,
    val marketNameEn: String,
    val region: String,
    val pricePerQuintal: Double,
    val previousPrice: Double,
    val supplyLevel: String, // High, Normal, Low
    val demandLevel: String, // High, Normal, Low
    val grade: String = "Grade 1",
    val dateUpdated: String,
    val isVerified: Boolean = true,
    val enumeratorName: String = "MoA Market Enumerator",
    val transportCostToCapital: Double = 120.0 // ETB per quintal to Addis Ababa
) {
    val priceDifference: Double get() = pricePerQuintal - previousPrice
    val changePercent: Double get() = if (previousPrice > 0) (priceDifference / previousPrice) * 100.0 else 0.0
}

data class HistoricalPricePoint(
    val label: String, // e.g. "Mon", "Tue", "Jan", "Feb"
    val price: Double,
    val volumeQuintals: Int
)

data class AiMarketPrediction(
    val commodityId: String,
    val commodityName: String,
    val currentAvgPrice: Double,
    val predictedPrice7Days: Double,
    val predictedPrice30Days: Double,
    val trendDirection: String, // "UP", "DOWN", "STABLE"
    val confidencePercent: Int,
    val keyFactors: List<String>,
    val bestMarketToSell: String,
    val bestSellingPrice: Double,
    val transportArbitrageProfit: Double,
    val seasonalAdvice: String
)
