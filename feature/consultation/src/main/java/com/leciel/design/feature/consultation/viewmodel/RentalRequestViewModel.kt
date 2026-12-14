package com.leciel.design.feature.consultation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leciel.design.core.data.model.auth.AuthSession
import com.leciel.design.core.data.model.consultation.Showroom
import com.leciel.design.core.data.model.request.CustomerRequest
import com.leciel.design.core.data.model.request.RentalRequestDraft
import com.leciel.design.core.data.model.request.RentalValidationError
import com.leciel.design.core.data.model.request.RequestFormatter
import com.leciel.design.core.data.repository.AuthRepository
import com.leciel.design.core.data.repository.RequestRepository
import com.leciel.design.core.data.repository.ShowroomRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RentalRequestUiState(
    val showrooms: List<Showroom> = emptyList(),
    val session: AuthSession = AuthSession.Guest,
    val draft: RentalRequestDraft = RentalRequestDraft(),
    val errors: Set<RentalValidationError> = emptySet(),
    val submitting: Boolean = false,
    val submitError: Boolean = false,
    val submittedRequest: CustomerRequest? = null
)

@HiltViewModel
class RentalRequestViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val requestRepository: RequestRepository,
    showroomRepository: ShowroomRepository
) : ViewModel() {
    private val showrooms = showroomRepository.getShowrooms()
    private val _uiState = MutableStateFlow(
        RentalRequestUiState(
            showrooms = showrooms,
            draft = RentalRequestDraft(showroomId = showrooms.firstOrNull()?.id.orEmpty())
        )
    )
    val uiState = _uiState.asStateFlow()
    private var productContextApplied = false

    init {
        viewModelScope.launch {
            authRepository.session.collect { session ->
                val current = _uiState.value
                val prefilledName = if (current.draft.customerName.isBlank() && session is AuthSession.SignedIn) {
                    session.user.displayName
                } else {
                    current.draft.customerName
                }
                _uiState.value = current.copy(
                    session = session,
                    draft = current.draft.copy(customerName = prefilledName)
                )
            }
        }
    }

    fun applyProductContext(productId: String?, productName: String?) {
        if (productContextApplied) return
        productContextApplied = true
        if (productId != null || productName != null) {
            _uiState.value = _uiState.value.copy(
                draft = _uiState.value.draft.copy(
                    productId = productId,
                    productName = productName
                )
            )
        }
    }

    fun onNameChange(value: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(customerName = value),
            errors = _uiState.value.errors - RentalValidationError.NAME_REQUIRED,
            submitError = false
        )
    }

    fun onPhoneChange(value: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(phone = value),
            errors = _uiState.value.errors - setOf(
                RentalValidationError.PHONE_REQUIRED,
                RentalValidationError.PHONE_INVALID
            ),
            submitError = false
        )
    }

    fun onEventDateChange(formattedDate: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(eventDate = formattedDate),
            errors = _uiState.value.errors - RentalValidationError.EVENT_DATE_REQUIRED,
            submitError = false
        )
    }

    fun onEventTypeSelect(eventType: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(eventType = eventType),
            errors = _uiState.value.errors - RentalValidationError.EVENT_TYPE_REQUIRED,
            submitError = false
        )
    }

    fun onSelectShowroom(showroomId: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(showroomId = showroomId),
            submitError = false
        )
    }

    fun onNotesChange(value: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(notes = value),
            submitError = false
        )
    }

    fun onConsentChange(accepted: Boolean) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(consentAccepted = accepted),
            errors = _uiState.value.errors - RentalValidationError.CONSENT_REQUIRED,
            submitError = false
        )
    }

    fun submit() {
        val current = _uiState.value
        if (current.submitting || current.submittedRequest != null) return

        val validationErrors = RequestFormatter.validateRental(current.draft)
        if (validationErrors.isNotEmpty()) {
            _uiState.value = current.copy(errors = validationErrors, submitError = false)
            return
        }

        val showroomCity = current.showrooms.find { it.id == current.draft.showroomId }?.city
        viewModelScope.launch {
            _uiState.value = current.copy(submitting = true, submitError = false, errors = emptySet())
            val result = requestRepository.submitRental(
                draft = current.draft,
                userId = current.session.currentUserId,
                showroomCity = showroomCity
            )
            result.fold(
                onSuccess = { saved ->
                    _uiState.value = _uiState.value.copy(
                        submitting = false,
                        submitError = false,
                        submittedRequest = saved
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(
                        submitting = false,
                        submitError = true
                    )
                }
            )
        }
    }
}
