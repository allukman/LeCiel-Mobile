package com.leciel.design.feature.info.viewmodel

import androidx.lifecycle.ViewModel
import com.leciel.design.core.data.model.consultation.Showroom
import com.leciel.design.core.data.repository.ShowroomRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class InfoUiState(
    val showrooms: List<Showroom> = emptyList()
)

@HiltViewModel
class InfoViewModel @Inject constructor(
    showroomRepository: ShowroomRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        InfoUiState(showrooms = showroomRepository.getShowrooms())
    )
    val uiState = _uiState.asStateFlow()
}
