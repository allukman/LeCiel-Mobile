package com.leciel.design.feature.catalog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leciel.design.core.data.model.catalog.CatalogContent
import com.leciel.design.core.data.model.catalog.CatalogProduct
import com.leciel.design.core.data.repository.CatalogRepository
import com.leciel.design.core.data.repository.WishlistRepository
import com.leciel.design.core.data.repository.WishlistResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WishlistUiState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val catalog: CatalogContent? = null,
    val savedProducts: List<CatalogProduct> = emptyList()
)

@HiltViewModel
class WishlistViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
    private val wishlistRepository: WishlistRepository
) : ViewModel() {
    private val catalogState = MutableStateFlow<CatalogLoadState>(CatalogLoadState.Loading)
    private var loadJob: Job? = null

    val uiState: StateFlow<WishlistUiState> = combine(
        catalogState,
        wishlistRepository.observeOrderedFavoriteIds()
    ) { load, favoriteIds ->
        when (load) {
            CatalogLoadState.Loading -> WishlistUiState(loading = true)
            CatalogLoadState.Error -> WishlistUiState(loading = false, error = true)
            is CatalogLoadState.Loaded -> WishlistUiState(
                loading = false,
                error = false,
                catalog = load.content,
                savedProducts = WishlistResolver.resolveSavedProducts(load.content, favoriteIds)
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WishlistUiState(loading = true)
    )

    init {
        loadCatalog()
    }

    fun loadCatalog() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            catalogState.value = CatalogLoadState.Loading
            try {
                catalogState.value = CatalogLoadState.Loaded(catalogRepository.loadCatalog())
            } catch (_: IOException) {
                catalogState.value = CatalogLoadState.Error
            }
        }
    }

    fun removeFavorite(productId: String) {
        viewModelScope.launch {
            wishlistRepository.remove(productId)
        }
    }

    private sealed interface CatalogLoadState {
        data object Loading : CatalogLoadState
        data object Error : CatalogLoadState
        data class Loaded(val content: CatalogContent) : CatalogLoadState
    }
}
