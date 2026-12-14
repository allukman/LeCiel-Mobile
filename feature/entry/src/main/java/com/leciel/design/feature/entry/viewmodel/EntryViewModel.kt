package com.leciel.design.feature.entry.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leciel.design.core.data.repository.AuthRepository
import com.leciel.design.core.data.source.local.AppDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class EntryStage { Loading, Onboarding, Ready, ReadError }

data class EntryUiState(
    val stage: EntryStage = EntryStage.Loading,
    val saving: Boolean = false,
    val saveError: Boolean = false,
    val authError: Boolean = false
)

@HiltViewModel
class EntryViewModel @Inject constructor(
    private val dataStore: AppDataStore,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(EntryUiState())
    val uiState = _uiState.asStateFlow()
    private var operation: Job? = null

    init { loadEntry() }

    fun loadEntry() {
        if (operation?.isActive == true) return
        operation = viewModelScope.launch {
            _uiState.value = EntryUiState()
            try {
                val completed = dataStore.onboardingCompleted.first()
                _uiState.value = EntryUiState(if (completed) EntryStage.Ready else EntryStage.Onboarding)
            } catch (_: IOException) {
                _uiState.value = EntryUiState(EntryStage.ReadError)
            }
        }
    }

    fun enterAsGuest() {
        if (operation?.isActive == true || _uiState.value.stage != EntryStage.Onboarding) return
        operation = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(saving = true, saveError = false, authError = false)
            try {
                dataStore.completeOnboarding()
                _uiState.value = EntryUiState(EntryStage.Ready)
            } catch (_: IOException) {
                _uiState.value = EntryUiState(EntryStage.Onboarding, saveError = true)
            }
        }
    }

    fun signInWithGoogle() {
        if (operation?.isActive == true || _uiState.value.stage != EntryStage.Onboarding) return
        operation = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(saving = true, saveError = false, authError = false)
            val result = authRepository.signInWithGoogle()
            if (result.isFailure) {
                _uiState.value = EntryUiState(EntryStage.Onboarding, authError = true)
                return@launch
            }
            try {
                dataStore.completeOnboarding()
                _uiState.value = EntryUiState(EntryStage.Ready)
            } catch (_: IOException) {
                _uiState.value = EntryUiState(EntryStage.Onboarding, saveError = true)
            }
        }
    }
}
