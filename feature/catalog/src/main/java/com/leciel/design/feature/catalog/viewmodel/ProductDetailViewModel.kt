package com.leciel.design.feature.catalog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leciel.design.core.data.model.catalog.CatalogProductDetail
import com.leciel.design.core.data.repository.CatalogRepository
import com.leciel.design.core.data.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductDetailUiState(
    val detail: CatalogProductDetail? = null,
    val loading: Boolean = true,
    val error: Boolean = false,
    val notFound: Boolean = false,
    val favoriteIds: Set<String> = emptySet()
)

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val repository: CatalogRepository,
    private val wishlistRepository: WishlistRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null
    private var currentProductId: String? = null

    init {
        viewModelScope.launch {
            wishlistRepository.observeFavoriteIds().collect { ids ->
                _uiState.value = _uiState.value.copy(favoriteIds = ids)
            }
        }
    }

    fun load(productId: String, forceReload: Boolean = false) {
        if (!forceReload && currentProductId == productId && (_uiState.value.detail != null || _uiState.value.notFound)) {
            return
        }
        if (loadJob?.isActive == true && currentProductId == productId) return
        currentProductId = productId
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = false, notFound = false)
            try {
                val result = repository.loadProductDetail(productId)
                _uiState.value = if (result != null) {
                    _uiState.value.copy(detail = result, loading = false, error = false, notFound = false)
                } else {
                    _uiState.value.copy(detail = null, loading = false, error = false, notFound = true)
                }
            } catch (_: IOException) {
                _uiState.value = _uiState.value.copy(loading = false, error = true)
            }
        }
    }

    fun retry() {
        currentProductId?.let { load(it, forceReload = true) }
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            wishlistRepository.toggle(productId)
        }
    }
}
