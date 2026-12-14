package com.leciel.design.feature.consultation.viewmodel

import androidx.lifecycle.ViewModel
import com.leciel.design.core.data.model.consultation.ConsultationDraft
import com.leciel.design.core.data.model.consultation.ConsultationFormatter
import com.leciel.design.core.data.model.consultation.ConsultationValidationError
import com.leciel.design.core.data.model.consultation.Showroom
import com.leciel.design.core.data.repository.ShowroomRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ConsultationSubmission(
    val showroom: Showroom,
    val message: String,
    val whatsAppUri: String?
)

data class ConsultationUiState(
    val showrooms: List<Showroom> = emptyList(),
    val draft: ConsultationDraft = ConsultationDraft(),
    val errors: Set<ConsultationValidationError> = emptySet()
)

@HiltViewModel
class ConsultationViewModel @Inject constructor(
    showroomRepository: ShowroomRepository
) : ViewModel() {
    private val showrooms = showroomRepository.getShowrooms()
    private val _uiState = MutableStateFlow(
        ConsultationUiState(
            showrooms = showrooms,
            draft = ConsultationDraft(showroomId = showrooms.firstOrNull()?.id.orEmpty())
        )
    )
    val uiState = _uiState.asStateFlow()
    private var productContextApplied = false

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
            errors = _uiState.value.errors - ConsultationValidationError.SHOWROOM_REQUIRED
        )
    }

    fun onNameChange(value: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(customerName = value),
            errors = _uiState.value.errors - ConsultationValidationError.NAME_REQUIRED
        )
    }

    fun onContactChange(value: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(contact = value),
            errors = _uiState.value.errors - setOf(
                ConsultationValidationError.CONTACT_REQUIRED,
                ConsultationValidationError.CONTACT_INVALID
            )
        )
    }

    fun onPreferredDateChange(formattedDate: String?) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(preferredDate = formattedDate)
        )
    }

    fun onNotesChange(value: String) {
        _uiState.value = _uiState.value.copy(
            draft = _uiState.value.draft.copy(notes = value)
        )
    }

    fun prepareSubmission(): ConsultationSubmission? {
        val current = _uiState.value
        val errors = ConsultationFormatter.validate(current.draft)
        if (errors.isNotEmpty()) {
            _uiState.value = current.copy(errors = errors)
            return null
        }
        val showroom = current.showrooms.find { it.id == current.draft.showroomId } ?: run {
            _uiState.value = current.copy(errors = setOf(ConsultationValidationError.SHOWROOM_REQUIRED))
            return null
        }
        val message = ConsultationFormatter.buildMessage(current.draft, showroom)
        val whatsAppUri = ConsultationFormatter.buildWhatsAppUri(showroom.whatsappNumber, message)
        return ConsultationSubmission(
            showroom = showroom,
            message = message,
            whatsAppUri = whatsAppUri
        )
    }
}
