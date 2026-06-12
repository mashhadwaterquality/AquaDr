package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.FavoriteArticleDao
import com.example.data.dao.MaintenanceRecordDao
import com.example.data.dao.PurifierDao
import com.example.data.dao.ROCalculationDao
import com.example.data.dao.WaterAnalysisDao
import com.example.data.entity.FavoriteArticleEntity
import com.example.data.entity.FilterEntity
import com.example.data.entity.MaintenanceRecordEntity
import com.example.data.entity.PurifierEntity
import com.example.data.entity.ROCalculationEntity
import com.example.data.entity.WaterAnalysisEntity

@Database(
    entities = [
        WaterAnalysisEntity::class,
        PurifierEntity::class,
        FilterEntity::class,
        MaintenanceRecordEntity::class,
        ROCalculationEntity::class,
        FavoriteArticleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun waterAnalysisDao(): WaterAnalysisDao
    abstract fun purifierDao(): PurifierDao
    abstract fun maintenanceRecordDao(): MaintenanceRecordDao
    abstract fun roCalculationDao(): ROCalculationDao
    abstract fun favoriteArticleDao(): FavoriteArticleDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "doctor_ab_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
