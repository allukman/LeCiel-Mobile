package com.leciel.design.feature.consultation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leciel.design.core.data.model.auth.AuthSession
import com.leciel.design.core.data.model.consultation.Showroom
import com.leciel.design.core.data.model.request.AppointmentRequestDraft
import com.leciel.design.core.data.model.request.AppointmentValidationError
import com.leciel.design.core.data.model.request.CustomerRequest
import com.leciel.design.core.data.model.request.RequestFormatter
import com.leciel.design.core.data.repository.AuthRepository
import com.leciel.design.core.data.repository.RequestRepository
import com.leciel.design.core.data.repository.ShowroomRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ConsultationUiState(
    val showrooms: List<Showroom> = emptyList(),
    val session: AuthSession = AuthSession.Guest,
    val draft: AppointmentRequestDraft = AppointmentRequestDraft(),
    val errors: Set<AppointmentValidationError> = emptySet(),
    val submitting: Boolean = false,
    val submitError: Boolean = false,
    val submittedRequest: CustomerRequest? = null
)

@HiltViewModel
class ConsultationViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val requestRepository: RequestRepository,
    showroomRepository: ShowroomRepository
) : ViewModel() {
    private val showrooms = showroomRepository.getShowrooms()
    private val _uiState = MutableStateFlow(
        ConsultationUiState(
            showrooms = showrooms,
            draft = AppointmentRequestDraft(showroomId = showrooms.firstOrNull()?.id.orEmpty())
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

    fun onSelectShowroom(showroomId: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(showroomId = showroomId),
            errors = _uiState.value.errors - AppointmentValidationError.SHOWROOM_REQUIRED,
            submitError = false
        )
    }

    fun onNameChange(value: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(customerName = value),
            errors = _uiState.value.errors - AppointmentValidationError.NAME_REQUIRED,
            submitError = false
        )
    }

    fun onContactChange(value: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(contact = value),
            errors = _uiState.value.errors - setOf(
                AppointmentValidationError.CONTACT_REQUIRED,
                AppointmentValidationError.CONTACT_INVALID
            ),
            submitError = false
        )
    }

    fun onPreferredDateChange(formattedDate: String?) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(preferredDate = formattedDate.orEmpty()),
            submitError = false
        )
    }

    fun onPreferredTimeSelect(timeSlot: String) {
        val current = _uiState.value.draft.preferredTime
        val next = if (current == timeSlot) "" else timeSlot
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(preferredTime = next),
            submitError = false
        )
    }

    fun onPurposeSelect(purpose: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(purpose = purpose),
            errors = _uiState.value.errors - AppointmentValidationError.PURPOSE_REQUIRED,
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
            errors = _uiState.value.errors - AppointmentValidationError.CONSENT_REQUIRED,
            submitError = false
        )
    }

    fun submit() {
        val current = _uiState.value
        if (current.submitting || current.submittedRequest != null) return

        val errors = RequestFormatter.validateAppointment(current.draft)
        if (errors.isNotEmpty()) {
            _uiState.value = current.copy(errors = errors, submitError = false)
            return
        }

        val showroomCity = current.showrooms.find { it.id == current.draft.showroomId }?.city
        viewModelScope.launch {
            _uiState.value = current.copy(submitting = true, submitError = false, errors = emptySet())
            val result = requestRepository.submitAppointment(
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
