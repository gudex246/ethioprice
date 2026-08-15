package com.example.data.model

data class Market(
    val id: String,
    val nameEn: String,
    val nameAm: String,
    val nameOm: String,
    val region: String,
    val zone: String,
    val mainMarketplace: String,
    val activeTraders: Int,
    val operatingDays: String = "Mon - Sat",
    val latitude: Double = 9.0,
    val longitude: Double = 38.7,
    val isEcxHub: Boolean = true
) {
    fun getLocalizedName(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.AMHARIC -> nameAm
        AppLanguage.AFAAN_OROMOO -> nameOm
    }
}
