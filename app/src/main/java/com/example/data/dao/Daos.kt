package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterAnalysisDao {
    @Query("SELECT * FROM water_analyses ORDER BY timestamp DESC")
    fun getAllAnalyses(): Flow<List<WaterAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalysis(analysis: WaterAnalysisEntity): Long

    @Delete
    suspend fun deleteAnalysis(analysis: WaterAnalysisEntity)
}

@Dao
interface PurifierDao {
    @Query("SELECT * FROM purifiers WHERE id = 1 LIMIT 1")
    fun getPurifier(): Flow<PurifierEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurifier(purifier: PurifierEntity)

    @Query("SELECT * FROM filters WHERE purifierId = 1 ORDER BY typeCode ASC")
    fun getFilters(): Flow<List<FilterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFilter(filter: FilterEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFilters(filters: List<FilterEntity>)

    @Update
    suspend fun updateFilter(filter: FilterEntity)

    @Query("DELETE FROM filters WHERE purifierId = :purifierId")
    suspend fun deleteFiltersByPurifier(purifierId: Long)
}

@Dao
interface MaintenanceRecordDao {
    @Query("SELECT * FROM maintenance_records ORDER BY maintenanceDate DESC")
    fun getAllRecords(): Flow<List<MaintenanceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: MaintenanceRecordEntity): Long
}

@Dao
interface ROCalculationDao {
    @Query("SELECT * FROM ro_calculations ORDER BY timestamp DESC")
    fun getAllCalculations(): Flow<List<ROCalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(calc: ROCalculationEntity): Long

    @Delete
    suspend fun deleteCalculation(calc: ROCalculationEntity)
}

@Dao
interface FavoriteArticleDao {
    @Query("SELECT * FROM favorite_articles")
    fun getFavorites(): Flow<List<FavoriteArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteArticleEntity)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteArticleEntity)
}
