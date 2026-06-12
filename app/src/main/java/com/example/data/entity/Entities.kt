package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_analyses")
data class WaterAnalysisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ph: Double,
    val tds: Double,
    val hardness: Double,
    val nitrate: Double,
    val fluoride: Double,
    val chlorine: Double,
    val iron: Double,
    val timestamp: Long,
    val score: Int,
    val status: String, // 'عالی', 'خوب', 'قابل قبول', 'نیاز به بررسی', 'نامناسب'
    val interpretation: String
)

@Entity(tableName = "purifiers")
data class PurifierEntity(
    @PrimaryKey val id: Long = 1, // Let's simplify and enforce single active purifier for general households
    val name: String,
    val brand: String,
    val installDate: Long
)

@Entity(tableName = "filters")
data class FilterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val purifierId: Long = 1,
    val name: String,
    val installDate: Long,
    val expectedLifetimeMonths: Int,
    val typeCode: Int // 1: PP, 2: GAC/UDF, 3: Memb, 4: Post
)

@Entity(tableName = "maintenance_records")
data class MaintenanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val filterId: Long,
    val filterName: String,
    val maintenanceDate: Long,
    val actionType: String // e.g., 'تعویض فیلتر' / 'سرویس'
)

@Entity(tableName = "ro_calculations")
data class ROCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val feedTds: Double,
    val productTds: Double,
    val rejectionPercentage: Double,
    val condition: String, // 'عالی', 'خوب', 'متوسط', 'ضعیف'
    val timestamp: Long
)

@Entity(tableName = "favorite_articles")
data class FavoriteArticleEntity(
    @PrimaryKey val articleId: String
)
