package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.FishItem
import com.example.data.model.SaleOrder
import com.example.data.model.SaleOrderItem
import com.example.data.model.StockLog

@Database(
    entities = [
        FishItem::class,
        SaleOrder::class,
        SaleOrderItem::class,
        StockLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fishDao(): FishDao
    abstract fun saleOrderDao(): SaleOrderDao
    abstract fun stockLogDao(): StockLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fresh_fish_pos.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
