package com.ediblefin.app.ui.guide

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ediblefin.app.data.FishRepository
import com.ediblefin.app.data.model.FishSpecies
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.Normalizer

enum class GuideCategoryTab { EDIBLE, HAZARDOUS }

data class GuideUiState(
    val selectedTab: GuideCategoryTab = GuideCategoryTab.EDIBLE,
    val searchQuery: String = "",
    val speciesList: List<FishSpecies> = emptyList(),
    val edibleList: List<FishSpecies> = emptyList(),
    val hazardousList: List<FishSpecies> = emptyList(),
    val isLoading: Boolean = true,
    val hasLoadError: Boolean = false
)

private fun String.normalizeForSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        .lowercase()
        .trim()

class GuideViewModel(private val repository: FishRepository) : ViewModel() {

    private val _allSpecies = MutableStateFlow<List<FishSpecies>>(emptyList())
    private val _selectedTab = MutableStateFlow(GuideCategoryTab.EDIBLE)
    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(true)
    private val _hasLoadError = MutableStateFlow(false)

    val uiState: StateFlow<GuideUiState> = combine(
        _allSpecies,
        _selectedTab,
        _searchQuery,
        _isLoading,
        _hasLoadError
    ) { all, tab, query, loading, hasError ->
        val allEdible = all.filter { !it.isHazardous }
        val allHazardous = all.filter { it.isHazardous }
        val activeCategoryList = if (tab == GuideCategoryTab.EDIBLE) allEdible else allHazardous

        val normalizedQuery = query.normalizeForSearch()
        val filtered = if (normalizedQuery.isEmpty()) {
            activeCategoryList
        } else {
            activeCategoryList.filter { sp ->
                sp.commonName.normalizeForSearch().contains(normalizedQuery) ||
                    sp.scientificName.normalizeForSearch().contains(normalizedQuery) ||
                    sp.localNames.ceb.any { it.normalizeForSearch().contains(normalizedQuery) } ||
                    sp.localNames.tl.any { it.normalizeForSearch().contains(normalizedQuery) } ||
                    sp.localNames.en.any { it.normalizeForSearch().contains(normalizedQuery) }
            }
        }
        GuideUiState(
            selectedTab = tab,
            searchQuery = query,
            speciesList = filtered,
            edibleList = allEdible,
            hazardousList = allHazardous,
            isLoading = loading,
            hasLoadError = hasError
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GuideUiState())

    init {
        loadCatalog(forceRefresh = false)
    }

    fun refreshCatalog() {
        loadCatalog(forceRefresh = true)
    }

    private fun loadCatalog(forceRefresh: Boolean) {
        viewModelScope.launch {
            // Only show the loading spinner if we genuinely have no data yet
            if (_allSpecies.value.isEmpty()) {
                _isLoading.value = true
            }
            _hasLoadError.value = false
            try {
                _allSpecies.value = repository.getAllSpecies(forceRefresh = forceRefresh)
            } catch (_: Exception) {
                _hasLoadError.value = true
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectTab(tab: GuideCategoryTab) {
        _selectedTab.value = tab
    }

    fun reset() {
        _selectedTab.value = GuideCategoryTab.EDIBLE
        _searchQuery.value = ""
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun findById(speciesId: String): FishSpecies? =
        _allSpecies.value.firstOrNull { it.id == speciesId || it.modelLabel == speciesId }
}
