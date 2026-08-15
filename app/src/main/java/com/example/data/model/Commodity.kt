package com.example.data.model

enum class CommodityCategory(val code: String, val stringKey: String) {
    CEREALS("cereals", "cat_cereals"),
    PULSES("pulses", "cat_pulses"),
    OILSEEDS("oilseeds", "cat_oilseeds"),
    VEGETABLES("vegetables", "cat_vegetables"),
    FRUITS("fruits", "cat_fruits"),
    CASH_CROPS("cash_crops", "cat_cash_crops")
}

data class Commodity(
    val id: String,
    val nameEn: String,
    val nameAm: String,
    val nameOm: String,
    val category: CommodityCategory,
    val unit: String = "Quintal (100kg)",
    val grade: String = "Grade 1",
    val basePrice: Double, // in ETB
    val previousPrice: Double, // in ETB
    val minPrice: Double,
    val maxPrice: Double,
    val supplyLevel: String = "Balanced",
    val demandLevel: String = "High",
    val primaryRegion: String = "Oromia / Amhara",
    val seasonalPeak: String = "Dec - Feb",
    val iconEmoji: String = "🌾",
    val description: String = ""
) {
    fun getLocalizedName(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.AMHARIC -> nameAm
        AppLanguage.AFAAN_OROMOO -> nameOm
    }

    val priceChangePercent: Double
        get() = if (previousPrice > 0) ((basePrice - previousPrice) / previousPrice) * 100.0 else 0.0
}
