package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AgriPriceDao {

    // Favorites
    @Query("SELECT * FROM favorites")
    fun getAllFavorites(): Flow<List<FavoriteCommodityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteCommodityEntity)

    @Query("DELETE FROM favorites WHERE commodityId = :commodityId")
    suspend fun deleteFavorite(commodityId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE commodityId = :commodityId)")
    fun isFavorite(commodityId: String): Flow<Boolean>

    // Price Alerts
    @Query("SELECT * FROM price_alerts ORDER BY createdAt DESC")
    fun getAllAlerts(): Flow<List<PriceAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: PriceAlertEntity)

    @Delete
    suspend fun deleteAlert(alert: PriceAlertEntity)

    @Query("UPDATE price_alerts SET isActive = :isActive WHERE id = :id")
    suspend fun toggleAlert(id: Long, isActive: Boolean)

    // Marketplace Listings
    @Query("SELECT * FROM marketplace_listings ORDER BY createdAt DESC")
    fun getAllListings(): Flow<List<MarketplaceListingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: MarketplaceListingEntity)

    @Delete
    suspend fun deleteListing(listing: MarketplaceListingEntity)

    // Custom Price Reports (from Enumerators & Admin)
    @Query("SELECT * FROM custom_price_reports ORDER BY dateReported DESC")
    fun getAllPriceReports(): Flow<List<PriceReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceReport(report: PriceReportEntity)

    @Query("UPDATE custom_price_reports SET isVerified = :isVerified WHERE id = :id")
    suspend fun updateReportVerification(id: Long, isVerified: Boolean)
}
