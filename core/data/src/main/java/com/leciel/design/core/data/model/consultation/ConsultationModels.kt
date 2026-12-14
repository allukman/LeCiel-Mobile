package com.leciel.design.core.data.model.consultation

import java.net.URLEncoder

data class Showroom(
    val id: String,
    val city: String,
    val locationNote: String,
    val serviceHours: String,
    val whatsappNumber: String?,
    val officialLink: String
)

data class ConsultationDraft(
    val customerName: String = "",
    val contact: String = "",
    val showroomId: String = "",
    val productId: String? = null,
    val productName: String? = null,
    val preferredDate: String? = null,
    val notes: String = ""
)

enum class ConsultationValidationError {
    NAME_REQUIRED,
    CONTACT_REQUIRED,
    CONTACT_INVALID,
    SHOWROOM_REQUIRED
}

object ConsultationFormatter {
    fun validate(draft: ConsultationDraft): Set<ConsultationValidationError> {
        val errors = mutableSetOf<ConsultationValidationError>()
        if (draft.customerName.trim().isEmpty()) {
            errors += ConsultationValidationError.NAME_REQUIRED
        }
        val cleanContact = draft.contact.trim()
        if (cleanContact.isEmpty()) {
            errors += ConsultationValidationError.CONTACT_REQUIRED
        } else {
            val digitCount = cleanContact.count { it.isDigit() }
            val looksLikeHandleOrEmail = cleanContact.contains("@") && cleanContact.length >= 4
            if (digitCount < 8 && !looksLikeHandleOrEmail) {
                errors += ConsultationValidationError.CONTACT_INVALID
            }
        }
        if (draft.showroomId.trim().isEmpty()) {
            errors += ConsultationValidationError.SHOWROOM_REQUIRED
        }
        return errors
    }

    fun buildMessage(draft: ConsultationDraft, showroom: Showroom): String = buildString {
        appendLine("Halo tim Le Ciel Design (${showroom.city}),")
        appendLine("Saya ingin mengajukan konsultasi dengan detail berikut:")
        appendLine()
        appendLine("Nama: ${draft.customerName.trim()}")
        appendLine("Kontak: ${draft.contact.trim()}")
        appendLine("Showroom pilihan: ${showroom.city}")
        draft.productName?.trim()?.takeIf(String::isNotEmpty)?.let { product ->
            appendLine("Produk referensi: $product")
        }
        draft.preferredDate?.trim()?.takeIf(String::isNotEmpty)?.let { date ->
            appendLine("Tanggal preferensi: $date (menunggu konfirmasi jadwal showroom)")
        }
        draft.notes.trim().takeIf(String::isNotEmpty)?.let { notes ->
            appendLine("Catatan: $notes")
        }
        appendLine()
        append("Terima kasih.")
    }

    fun buildWhatsAppUri(whatsappNumber: String?, message: String): String? {
        val digits = whatsappNumber.orEmpty().filter { it.isDigit() }
        if (digits.length < 8) return null
        val encoded = URLEncoder.encode(message, Charsets.UTF_8.name()).replace("+", "%20")
        return "https://wa.me/$digits?text=$encoded"
    }
}
