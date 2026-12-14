package com.leciel.design.feature.catalog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leciel.design.core.data.model.catalog.CatalogCollection
import com.leciel.design.core.data.model.catalog.CatalogContent
import com.leciel.design.core.data.model.catalog.CatalogFilterEngine
import com.leciel.design.core.data.model.catalog.CatalogProduct
import com.leciel.design.core.data.model.catalog.CatalogSortOption
import com.leciel.design.core.data.repository.CatalogRepository
import com.leciel.design.core.data.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductCatalogUiState(
    val content: CatalogContent? = null,
    val loading: Boolean = true,
    val error: Boolean = false,
    val query: String = "",
    val selectedCollectionId: String? = null,
    val sortOption: CatalogSortOption = CatalogSortOption.NAME_ASC,
    val favoriteIds: Set<String> = emptySet()
) {
    val collections: List<CatalogCollection>
        get() = content?.collections.orEmpty()

    val hasSortableDates: Boolean
        get() = content?.products?.let(CatalogFilterEngine::hasSortableDates) == true

    val filteredProducts: List<CatalogProduct>
        get() = content?.let {
            CatalogFilterEngine.filterAndSort(it, query, selectedCollectionId, sortOption)
        }.orEmpty()

    val selectedCollection: CatalogCollection?
        get() = selectedCollectionId?.let { id -> collections.find { it.id == id } }

    val hasActiveFilters: Boolean
        get() = query.isNotBlank() || selectedCollectionId != null
}

@HiltViewModel
class ProductCatalogViewModel @Inject constructor(
    private val repository: CatalogRepository,
    private val wishlistRepository: WishlistRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProductCatalogUiState())
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null
    private var initialCollectionApplied = false

    init {
        load()
        viewModelScope.launch {
            wishlistRepository.observeFavoriteIds().collect { ids ->
                _uiState.value = _uiState.value.copy(favoriteIds = ids)
            }
        }
    }

    fun applyInitialCollection(collectionId: String?) {
        if (initialCollectionApplied) return
        initialCollectionApplied = true
        if (collectionId != null) {
            _uiState.value = _uiState.value.copy(selectedCollectionId = collectionId)
        }
    }

    fun load() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = false)
            try {
                val catalog = repository.loadCatalog()
                val current = _uiState.value
                val validSelectedId = current.selectedCollectionId?.takeIf { id ->
                    catalog.collections.any { it.id == id }
                }
                val validSort = if (
                    current.sortOption == CatalogSortOption.NEWEST &&
                    !CatalogFilterEngine.hasSortableDates(catalog.products)
                ) {
                    CatalogSortOption.NAME_ASC
                } else {
                    current.sortOption
                }
                _uiState.value = current.copy(
                    content = catalog,
                    loading = false,
                    error = false,
                    selectedCollectionId = validSelectedId,
                    sortOption = validSort
                )
            } catch (_: IOException) {
                _uiState.value = _uiState.value.copy(loading = false, error = true)
            }
        }
    }

    fun onQueryChange(value: String) {
        _uiState.value = _uiState.value.copy(query = value)
    }

    fun onSelectCollection(collectionId: String?) {
        _uiState.value = _uiState.value.copy(selectedCollectionId = collectionId)
    }

    fun onSelectSort(option: CatalogSortOption) {
        _uiState.value = _uiState.value.copy(sortOption = option)
    }

    fun onResetFilters() {
        _uiState.value = _uiState.value.copy(query = "", selectedCollectionId = null)
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            wishlistRepository.toggle(productId)
        }
    }
}
