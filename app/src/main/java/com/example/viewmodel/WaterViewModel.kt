package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entity.*
import com.example.repository.WaterRepository
import com.example.util.WaterEvaluator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WaterViewModel(private val repository: WaterRepository) : ViewModel() {

    // Initial database checks
    init {
        viewModelScope.launch {
            repository.initDefaultPurifierIfNone()
        }
    }

    // --- State Streams from Database ---
    val allAnalyses: StateFlow<List<WaterAnalysisEntity>> = repository.allAnalyses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePurifier: StateFlow<PurifierEntity?> = repository.activePurifier
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeFilters: StateFlow<List<FilterEntity>> = repository.activeFilters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMaintenanceRecords: StateFlow<List<MaintenanceRecordEntity>> = repository.allMaintenanceRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRoCalculations: StateFlow<List<ROCalculationEntity>> = repository.allRoCalculations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteArticles: StateFlow<List<FavoriteArticleEntity>> = repository.favoriteArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Local UI States ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("همه")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    // --- Water Analysis Operations ---
    fun saveWaterAnalysis(
        ph: Double,
        tds: Double,
        hardness: Double,
        nitrate: Double,
        fluoride: Double,
        chlorine: Double,
        iron: Double
    ) {
        viewModelScope.launch {
            val eval = WaterEvaluator.evaluate(
                ph = ph,
                tds = tds,
                hardness = hardness,
                nitrate = nitrate,
                fluoride = fluoride,
                chlorine = chlorine,
                iron = iron
            )
            val analysis = WaterAnalysisEntity(
                ph = ph,
                tds = tds,
                hardness = hardness,
                nitrate = nitrate,
                fluoride = fluoride,
                chlorine = chlorine,
                iron = iron,
                timestamp = System.currentTimeMillis(),
                score = eval.score,
                status = eval.status,
                interpretation = eval.interpretations.joinToString("\n\n")
            )
            repository.insertAnalysis(analysis)
        }
    }

    fun deleteAnalysis(analysis: WaterAnalysisEntity) {
        viewModelScope.launch {
            repository.deleteAnalysis(analysis)
        }
    }

    // --- Water Purifier Actions ---
    fun registerNewPurifier(name: String, brand: String, installDate: Long) {
        viewModelScope.launch {
            repository.registerPurifier(name, brand, installDate)
        }
    }

    fun replaceFilter(filter: FilterEntity) {
        viewModelScope.launch {
            repository.updateFilterInstallDate(filter, System.currentTimeMillis())
        }
    }

    // --- RO Membrane Calculation ---
    fun calculateAndSaveRO(feedTds: Double, productTds: Double) {
        viewModelScope.launch {
            if (feedTds <= 0) return@launch
            val rejection = ((feedTds - productTds) / feedTds) * 100.0
            val condition = when {
                rejection >= 95.0 -> "عالی"
                rejection >= 90.0 -> "خوب"
                rejection >= 80.0 -> "متوسط"
                else -> "ضعیف"
            }
            val calc = ROCalculationEntity(
                feedTds = feedTds,
                productTds = productTds,
                rejectionPercentage = rejection,
                condition = condition,
                timestamp = System.currentTimeMillis()
            )
            repository.insertROCalculation(calc)
        }
    }

    fun deleteCalculation(calc: ROCalculationEntity) {
        viewModelScope.launch {
            repository.deleteROCalculation(calc)
        }
    }

    // --- Knowledge Favorites Toggle ---
    fun toggleFavoriteArticle(articleId: String) {
        viewModelScope.launch {
            val isFav = favoriteArticles.value.any { it.articleId == articleId }
            repository.toggleFavoriteArticle(articleId, isFav)
        }
    }

    // Factory Class for manual dependency injection
    class Factory(private val repository: WaterRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WaterViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return WaterViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
