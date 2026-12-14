package com.leciel.design.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leciel.design.core.data.model.home.HomeContent
import com.leciel.design.core.data.repository.HomeRepository
import com.leciel.design.core.data.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val content: HomeContent? = null,
    val loading: Boolean = true,
    val error: Boolean = false,
    val favoriteIds: Set<String> = emptySet()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HomeRepository,
    private val wishlistRepository: WishlistRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        load()
        viewModelScope.launch {
            wishlistRepository.observeFavoriteIds().collect { ids ->
                _uiState.value = _uiState.value.copy(favoriteIds = ids)
            }
        }
    }

    fun load() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = false)
            try {
                _uiState.value = _uiState.value.copy(content = repository.loadHome(), loading = false, error = false)
            } catch (_: IOException) {
                _uiState.value = _uiState.value.copy(loading = false, error = true)
            }
        }
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            wishlistRepository.toggle(productId)
        }
    }
}
