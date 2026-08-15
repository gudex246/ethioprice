package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AgriPriceDatabase
import com.example.data.local.MarketplaceListingEntity
import com.example.data.local.PriceAlertEntity
import com.example.data.local.PriceReportEntity
import com.example.data.model.*
import com.example.data.remote.GeminiAiService
import com.example.data.repository.AgriMarketRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AiChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "User" or "Gemini AI"
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isUser: Boolean
)

class AgriMarketViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AgriPriceDatabase.getDatabase(application)
    private val geminiService = GeminiAiService()
    val repository = AgriMarketRepository(database.agriPriceDao(), geminiService)

    // Language & Role State
    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _currentRole = MutableStateFlow(UserRole.FARMER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    // Navigation & Selected States
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _selectedCommodity = MutableStateFlow<Commodity?>(repository.commodities.firstOrNull())
    val selectedCommodity: StateFlow<Commodity?> = _selectedCommodity.asStateFlow()

    private val _selectedCategory = MutableStateFlow<CommodityCategory?>(null)
    val selectedCategory: StateFlow<CommodityCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMarketFilter = MutableStateFlow<String?>(null)
    val selectedMarketFilter: StateFlow<String?> = _selectedMarketFilter.asStateFlow()

    private val _chartTimeRange = MutableStateFlow("7d")
    val chartTimeRange: StateFlow<String> = _chartTimeRange.asStateFlow()

    // Toast/Snackbar notification event
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    // AI Advisor Chat State
    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(listOf(
        AiChatMessage(
            sender = "Gemini AI",
            message = "Selam! I am your AI Market Intelligence Advisor for Ethiopian Agriculture. Ask me anything about crop prices, seasonal trends, transport arbitrage between regional markets, or best timing to sell.",
            isUser = false
        )
    ))
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Room Persistent Flows
    val favorites: StateFlow<Set<String>> = repository.allFavorites
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val alerts: StateFlow<List<PriceAlertEntity>> = repository.allAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userListings: StateFlow<List<MarketplaceListingEntity>> = repository.allListings
        .map { dbListings ->
            if (dbListings.isEmpty()) repository.sampleListings else dbListings + repository.sampleListings
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.sampleListings)

    val priceReports: StateFlow<List<PriceReportEntity>> = repository.allCustomPriceReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Commodities list based on search and category
    val filteredCommodities: StateFlow<List<Commodity>> = combine(
        _searchQuery,
        _selectedCategory,
        _currentLanguage
    ) { query, category, lang ->
        repository.commodities.filter { comm ->
            val matchesCategory = category == null || comm.category == category
            val localizedName = comm.getLocalizedName(lang)
            val matchesQuery = query.isBlank() ||
                    comm.nameEn.contains(query, ignoreCase = true) ||
                    comm.nameAm.contains(query, ignoreCase = true) ||
                    comm.nameOm.contains(query, ignoreCase = true) ||
                    comm.primaryRegion.contains(query, ignoreCase = true) ||
                    localizedName.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.commodities)

    // Top Gainers / Movers
    val topGainers: List<Commodity>
        get() = repository.commodities.sortedByDescending { it.priceChangePercent }.take(5)

    // Highest and Lowest priced crops
    val highestPricedCommodity: Commodity
        get() = repository.commodities.maxByOrNull { it.basePrice } ?: repository.commodities.first()

    val lowestPricedCommodity: Commodity
        get() = repository.commodities.minByOrNull { it.basePrice } ?: repository.commodities.first()

    // Actions
    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        _statusMessage.value = "Language changed to ${language.displayName}"
    }

    fun setRole(role: UserRole) {
        _currentRole.value = role
        val roleName = AppStrings.get(role.titleKey, _currentLanguage.value)
        _statusMessage.value = "Switched to $roleName mode"
    }

    fun setTab(index: Int) {
        _selectedTab.value = index
    }

    fun selectCommodity(commodity: Commodity) {
        _selectedCommodity.value = commodity
    }

    fun setCategory(category: CommodityCategory?) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setMarketFilter(marketId: String?) {
        _selectedMarketFilter.value = marketId
    }

    fun setChartTimeRange(range: String) {
        _chartTimeRange.value = range
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun toggleFavorite(commodityId: String) {
        viewModelScope.launch {
            val isFav = favorites.value.contains(commodityId)
            repository.toggleFavorite(commodityId, isFav)
            _statusMessage.value = if (!isFav) "Added to watchlist" else "Removed from watchlist"
        }
    }

    fun createPriceAlert(commodity: Commodity, marketName: String, targetPrice: Double, condition: String) {
        viewModelScope.launch {
            repository.addPriceAlert(
                PriceAlertEntity(
                    commodityId = commodity.id,
                    commodityName = commodity.getLocalizedName(_currentLanguage.value),
                    marketName = marketName,
                    targetPrice = targetPrice,
                    condition = condition
                )
            )
            _statusMessage.value = AppStrings.get("alert_created", _currentLanguage.value)
        }
    }

    fun deletePriceAlert(alert: PriceAlertEntity) {
        viewModelScope.launch {
            repository.deletePriceAlert(alert)
            _statusMessage.value = "Alert removed"
        }
    }

    fun togglePriceAlertStatus(alert: PriceAlertEntity) {
        viewModelScope.launch {
            repository.togglePriceAlert(alert.id, !alert.isActive)
        }
    }

    fun postMarketplaceListing(
        sellerName: String,
        sellerRole: String,
        commodity: Commodity,
        quantity: Double,
        price: Double,
        location: String,
        region: String,
        phone: String,
        payments: List<String>,
        notes: String
    ) {
        viewModelScope.launch {
            val newListing = MarketplaceListingEntity(
                sellerName = sellerName,
                sellerRole = sellerRole,
                commodityId = commodity.id,
                commodityName = "${commodity.getLocalizedName(_currentLanguage.value)} ($quantity Q)",
                quantityQuintals = quantity,
                pricePerQuintal = price,
                marketLocation = location,
                region = region,
                contactPhone = phone,
                acceptedPayments = payments.joinToString(","),
                isVerified = true,
                notes = notes
            )
            repository.createMarketplaceListing(newListing)
            _statusMessage.value = "Crop offer listed successfully in marketplace!"
        }
    }

    fun deleteListing(listing: MarketplaceListingEntity) {
        viewModelScope.launch {
            repository.deleteMarketplaceListing(listing)
            _statusMessage.value = "Listing removed"
        }
    }

    fun submitPriceReport(
        commodity: Commodity,
        market: Market,
        price: Double,
        supply: String,
        demand: String,
        enumerator: String
    ) {
        viewModelScope.launch {
            val report = PriceReportEntity(
                commodityId = commodity.id,
                commodityName = commodity.nameEn,
                marketId = market.id,
                marketName = market.nameEn,
                region = market.region,
                pricePerQuintal = price,
                supplyLevel = supply,
                demandLevel = demand,
                enumeratorName = enumerator,
                isVerified = true
            )
            repository.submitPriceReport(report)
            _statusMessage.value = "Market price report submitted & ECX verified!"
        }
    }

    fun sendAiPrompt(promptText: String) {
        if (promptText.isBlank()) return
        val userMsg = AiChatMessage(
            sender = "User",
            message = promptText,
            isUser = true
        )
        _aiChatMessages.value = _aiChatMessages.value + userMsg
        _isAiLoading.value = true

        viewModelScope.launch {
            val currentLang = _currentLanguage.value
            val context = buildString {
                appendLine("Current tracked prices in Ethiopia:")
                repository.commodities.take(8).forEach {
                    appendLine("- ${it.nameEn}: ${it.basePrice} ETB/${it.unit} (${it.supplyLevel} supply, ${it.demandLevel} demand)")
                }
                appendLine("Active Regional Markets: Addis Ababa (Mercato), Adama, Bahir Dar, Hawassa, Jimma, Dire Dawa, Harar, Shashemene, Gondar, Mekelle.")
            }

            val aiResponseText = repository.queryGeminiAdvisor(promptText, currentLang, context)
            val aiMsg = AiChatMessage(
                sender = "Gemini AI",
                message = aiResponseText,
                isUser = false
            )
            _aiChatMessages.value = _aiChatMessages.value + aiMsg
            _isAiLoading.value = false
        }
    }

    fun exportMarketDataCsv(): String {
        return buildString {
            appendLine("Commodity_ID,Commodity_Name,Category,Grade,Base_Price_ETB,Previous_Price_ETB,Change_Percent,Supply_Level,Demand_Level,Primary_Region")
            repository.commodities.forEach { c ->
                appendLine("${c.id},\"${c.nameEn}\",${c.category.name},\"${c.grade}\",${c.basePrice},${c.previousPrice},${"%.2f".format(c.priceChangePercent)}%,${c.supplyLevel},${c.demandLevel},\"${c.primaryRegion}\"")
            }
        }
    }
}
