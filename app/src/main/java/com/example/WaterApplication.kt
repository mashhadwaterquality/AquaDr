package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.repository.WaterRepository

class WaterApplication : Application() {
    private val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { 
        WaterRepository(
            database.waterAnalysisDao(),
            database.purifierDao(),
            database.maintenanceRecordDao(),
            database.roCalculationDao(),
            database.favoriteArticleDao()
        ) 
    }
}
