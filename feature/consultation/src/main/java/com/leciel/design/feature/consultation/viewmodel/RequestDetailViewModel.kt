package com.leciel.design.feature.consultation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leciel.design.core.data.model.auth.AuthSession
import com.leciel.design.core.data.model.consultation.Showroom
import com.leciel.design.core.data.model.request.CustomerRequest
import com.leciel.design.core.data.repository.AuthRepository
import com.leciel.design.core.data.repository.RequestRepository
import com.leciel.design.core.data.repository.ShowroomRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class RequestDetailUiState(
    val loading: Boolean = true,
    val isSignedIn: Boolean = false,
    val request: CustomerRequest? = null,
    val showroom: Showroom? = null
)

@HiltViewModel
class RequestDetailViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val requestRepository: RequestRepository,
    showroomRepository: ShowroomRepository
) : ViewModel() {
    private val showrooms = showroomRepository.getShowrooms()
    private val _uiState = MutableStateFlow(RequestDetailUiState())
    val uiState = _uiState.asStateFlow()
    private var loadedId: String? = null

    fun load(requestId: String) {
        if (loadedId == requestId && !_uiState.value.loading) return
        loadedId = requestId
        viewModelScope.launch {
            _uiState.value = RequestDetailUiState(loading = true)
            val session = authRepository.session.first()
            if (session !is AuthSession.SignedIn) {
                _uiState.value = RequestDetailUiState(loading = false, isSignedIn = false, request = null)
                return@launch
            }
            val found = requestRepository.getUserRequestById(session.user.id, requestId)
            val showroom = found?.showroomId?.let { id -> showrooms.find { it.id == id } }
            _uiState.value = RequestDetailUiState(
                loading = false,
                isSignedIn = true,
                request = found,
                showroom = showroom
            )
        }
    }
}
