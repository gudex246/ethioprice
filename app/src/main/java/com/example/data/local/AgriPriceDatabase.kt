package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteCommodityEntity::class,
        PriceAlertEntity::class,
        MarketplaceListingEntity::class,
        PriceReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AgriPriceDatabase : RoomDatabase() {
    abstract fun agriPriceDao(): AgriPriceDao

    companion object {
        @Volatile
        private var INSTANCE: AgriPriceDatabase? = null

        fun getDatabase(context: Context): AgriPriceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AgriPriceDatabase::class.java,
                    "agriprice_ethiopia.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
