package com.leciel.design.core.data.model.request

import java.util.UUID

enum class RequestType {
    RENTAL,
    APPOINTMENT
}

enum class RequestStatus {
    PENDING,
    CONFIRMED,
    ONGOING,
    COMPLETED,
    CANCELLED,
    REJECTED
}

data class CustomerRequest(
    val id: String,
    val referenceCode: String,
    val type: RequestType,
    val userId: String?,
    val customerName: String,
    val phone: String,
    val productId: String? = null,
    val productName: String? = null,
    val showroomId: String? = null,
    val showroomCity: String? = null,
    val eventDate: String? = null,
    val eventType: String? = null,
    val preferredTime: String? = null,
    val purpose: String? = null,
    val notes: String = "",
    val status: RequestStatus = RequestStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

data class RentalRequestDraft(
    val productId: String? = null,
    val productName: String? = null,
    val customerName: String = "",
    val phone: String = "",
    val eventDate: String = "",
    val eventType: String = "",
    val showroomId: String = "",
    val notes: String = "",
    val consentAccepted: Boolean = false
)

enum class RentalValidationError {
    NAME_REQUIRED,
    PHONE_REQUIRED,
    PHONE_INVALID,
    EVENT_DATE_REQUIRED,
    EVENT_TYPE_REQUIRED,
    CONSENT_REQUIRED
}

data class AppointmentRequestDraft(
    val customerName: String = "",
    val contact: String = "",
    val showroomId: String = "",
    val productId: String? = null,
    val productName: String? = null,
    val preferredDate: String = "",
    val preferredTime: String = "",
    val purpose: String = "",
    val notes: String = "",
    val consentAccepted: Boolean = false
)

enum class AppointmentValidationError {
    NAME_REQUIRED,
    CONTACT_REQUIRED,
    CONTACT_INVALID,
    SHOWROOM_REQUIRED,
    PURPOSE_REQUIRED,
    CONSENT_REQUIRED
}

object RequestFormatter {
    fun validateRental(draft: RentalRequestDraft): Set<RentalValidationError> {
        val errors = mutableSetOf<RentalValidationError>()
        if (draft.customerName.trim().isEmpty()) {
            errors += RentalValidationError.NAME_REQUIRED
        }
        val cleanPhone = draft.phone.trim()
        if (cleanPhone.isEmpty()) {
            errors += RentalValidationError.PHONE_REQUIRED
        } else if (cleanPhone.count { it.isDigit() } < 8) {
            errors += RentalValidationError.PHONE_INVALID
        }
        if (draft.eventDate.trim().isEmpty()) {
            errors += RentalValidationError.EVENT_DATE_REQUIRED
        }
        if (draft.eventType.trim().isEmpty()) {
            errors += RentalValidationError.EVENT_TYPE_REQUIRED
        }
        if (!draft.consentAccepted) {
            errors += RentalValidationError.CONSENT_REQUIRED
        }
        return errors
    }

    fun validateAppointment(draft: AppointmentRequestDraft): Set<AppointmentValidationError> {
        val errors = mutableSetOf<AppointmentValidationError>()
        if (draft.customerName.trim().isEmpty()) {
            errors += AppointmentValidationError.NAME_REQUIRED
        }
        val cleanContact = draft.contact.trim()
        if (cleanContact.isEmpty()) {
            errors += AppointmentValidationError.CONTACT_REQUIRED
        } else {
            val digits = cleanContact.count { it.isDigit() }
            val looksLikeEmail = cleanContact.contains("@") && cleanContact.length >= 4
            if (digits < 8 && !looksLikeEmail) {
                errors += AppointmentValidationError.CONTACT_INVALID
            }
        }
        if (draft.showroomId.trim().isEmpty()) {
            errors += AppointmentValidationError.SHOWROOM_REQUIRED
        }
        if (draft.purpose.trim().isEmpty()) {
            errors += AppointmentValidationError.PURPOSE_REQUIRED
        }
        if (!draft.consentAccepted) {
            errors += AppointmentValidationError.CONSENT_REQUIRED
        }
        return errors
    }

    fun generateReferenceCode(type: RequestType): String {
        val prefix = when (type) {
            RequestType.RENTAL -> "LC-RNT"
            RequestType.APPOINTMENT -> "LC-APT"
        }
        val token = UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
        return "$prefix-$token"
    }

    /** Hybrid WhatsApp message with minimal PII, anchored on the backend reference code (PRD F-09). */
    fun buildHybridWhatsAppMessage(request: CustomerRequest): String = buildString {
        val typeLabel = when (request.type) {
            RequestType.RENTAL -> "Pengajuan Rental"
            RequestType.APPOINTMENT -> "Pengajuan Appointment"
        }
        val citySuffix = request.showroomCity?.takeIf(String::isNotBlank)?.let { " ($it)" }.orEmpty()
        appendLine("Halo tim Le Ciel Design$citySuffix,")
        appendLine("Saya telah mengirim $typeLabel melalui aplikasi Le Ciel Design.")
        appendLine()
        appendLine("Nomor Referensi: ${request.referenceCode}")
        request.productName?.takeIf(String::isNotBlank)?.let {
            appendLine("Aksesori: $it")
        }
        request.eventDate?.takeIf(String::isNotBlank)?.let { date ->
            val label = if (request.type == RequestType.RENTAL) "Tanggal Acara" else "Tanggal Preferensi"
            appendLine("$label: $date")
        }
        request.preferredTime?.takeIf(String::isNotBlank)?.let {
            appendLine("Waktu Preferensi: $it")
        }
        appendLine()
        append("Mohon konfirmasi ketersediaan dan jadwal selanjutnya. Terima kasih.")
    }
}
