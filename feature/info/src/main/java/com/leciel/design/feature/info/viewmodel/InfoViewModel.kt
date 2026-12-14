package com.leciel.design.feature.info.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leciel.design.core.data.model.auth.AuthSession
import com.leciel.design.core.data.model.consultation.Showroom
import com.leciel.design.core.data.repository.AuthRepository
import com.leciel.design.core.data.repository.ShowroomRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class InfoUiState(
    val session: AuthSession = AuthSession.Guest,
    val authBusy: Boolean = false,
    val showrooms: List<Showroom> = emptyList()
)

@HiltViewModel
class InfoViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    showroomRepository: ShowroomRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        InfoUiState(showrooms = showroomRepository.getShowrooms())
    )
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.session.collect { session ->
                _uiState.value = _uiState.value.copy(session = session)
            }
        }
    }

    fun signInWithGoogle(onResult: (Result<String>) -> Unit) {
        if (_uiState.value.authBusy) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(authBusy = true)
            val result = authRepository.signInWithGoogle()
            _uiState.value = _uiState.value.copy(authBusy = false)
            onResult(result.map { it.displayName })
        }
    }

    fun signOut(onDone: () -> Unit) {
        if (_uiState.value.authBusy) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(authBusy = true)
            authRepository.signOut()
            _uiState.value = _uiState.value.copy(authBusy = false)
            onDone()
        }
    }
}
