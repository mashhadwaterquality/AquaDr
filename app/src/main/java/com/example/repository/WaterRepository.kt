package com.example.repository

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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class WaterRepository(
    private val waterAnalysisDao: WaterAnalysisDao,
    private val purifierDao: PurifierDao,
    private val maintenanceRecordDao: MaintenanceRecordDao,
    private val roCalculationDao: ROCalculationDao,
    private val favoriteArticleDao: FavoriteArticleDao
) {
    val allAnalyses: Flow<List<WaterAnalysisEntity>> = waterAnalysisDao.getAllAnalyses()
    val activePurifier: Flow<PurifierEntity?> = purifierDao.getPurifier()
    val activeFilters: Flow<List<FilterEntity>> = purifierDao.getFilters()
    val allMaintenanceRecords: Flow<List<MaintenanceRecordEntity>> = maintenanceRecordDao.getAllRecords()
    val allRoCalculations: Flow<List<ROCalculationEntity>> = roCalculationDao.getAllCalculations()
    val favoriteArticles: Flow<List<FavoriteArticleEntity>> = favoriteArticleDao.getFavorites()

    suspend fun insertAnalysis(analysis: WaterAnalysisEntity) {
        waterAnalysisDao.insertAnalysis(analysis)
    }

    suspend fun deleteAnalysis(analysis: WaterAnalysisEntity) {
        waterAnalysisDao.deleteAnalysis(analysis)
    }

    suspend fun registerPurifier(name: String, brand: String, installDate: Long) {
        val purifier = PurifierEntity(id = 1, name = name, brand = brand, installDate = installDate)
        purifierDao.insertPurifier(purifier)

        // Prepopulate standard filters:
        // 1. Stage 1: PP Sediment (Life: 3 months)
        // 2. Stage 2: Activated Carbon GAC (Life: 6 months)
        // 3. Stage 3: Carbon Block CTO (Life: 6 months) -> Let's group, or represent Carbon Block + Carbon GAC cleanly
        // 4. Stage 4: RO Membrane (Life: 24 months)
        // 5. Stage 5: Post Carbon (Life: 12 months)
        purifierDao.deleteFiltersByPurifier(1)

        val defaultFilters = listOf(
            FilterEntity(name = "فیلتر اول الیافی (PP)", installDate = installDate, expectedLifetimeMonths = 3, typeCode = 1),
            FilterEntity(name = "فیلتر دوم کربن فعال (GAC)", installDate = installDate, expectedLifetimeMonths = 6, typeCode = 2),
            FilterEntity(name = "فیلتر سوم کربن بلاک (CTO)", installDate = installDate, expectedLifetimeMonths = 6, typeCode = 2),
            FilterEntity(name = "فیلتر چهارم ممبران (RO)", installDate = installDate, expectedLifetimeMonths = 24, typeCode = 3),
            FilterEntity(name = "فیلتر پنجم پست کربن (Post Carbon)", installDate = installDate, expectedLifetimeMonths = 12, typeCode = 4)
        )
        purifierDao.insertFilters(defaultFilters)
    }

    suspend fun updateFilterInstallDate(filter: FilterEntity, newInstallDate: Long) {
        // Record maintenance history
        val record = MaintenanceRecordEntity(
            filterId = filter.id,
            filterName = filter.name,
            maintenanceDate = newInstallDate,
            actionType = "تعویض فیلتر"
        )
        maintenanceRecordDao.insertRecord(record)

        // Update the filter's install date to mock reset the remaining life
        val updated = filter.copy(installDate = newInstallDate)
        purifierDao.updateFilter(updated)
    }

    suspend fun insertROCalculation(calc: ROCalculationEntity) {
        roCalculationDao.insertCalculation(calc)
    }

    suspend fun deleteROCalculation(calc: ROCalculationEntity) {
        roCalculationDao.deleteCalculation(calc)
    }

    suspend fun toggleFavoriteArticle(articleId: String, isCurrentlyFav: Boolean) {
        val fav = FavoriteArticleEntity(articleId = articleId)
        if (isCurrentlyFav) {
            favoriteArticleDao.deleteFavorite(fav)
        } else {
            favoriteArticleDao.insertFavorite(fav)
        }
    }

    suspend fun initDefaultPurifierIfNone() {
        val current = activePurifier.firstOrNull()
        if (current == null) {
            val now = System.currentTimeMillis()
            registerPurifier(
                name = "تصفیه آب خانگی هوشمند صفا",
                brand = "Aqua Classic",
                installDate = now - (31 * 24 * 3600 * 1000L) // Install 1 month ago to show realistic remaining life
            )
        }
    }
}
