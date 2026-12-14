package com.leciel.design.core.data.model.consultation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsultationFormatterTest {
    private val jakarta = Showroom(
        id = "jakarta",
        city = "Jakarta",
        locationNote = "Showroom Jakarta",
        serviceHours = "Dengan perjanjian",
        whatsappNumber = "+62 812-3456-7890",
        officialLink = "https://linktr.ee/leciel.design"
    )

    @Test
    fun validatesRequiredFieldsAndContactFormat() {
        val emptyErrors = ConsultationFormatter.validate(ConsultationDraft())
        assertEquals(
            setOf(
                ConsultationValidationError.NAME_REQUIRED,
                ConsultationValidationError.CONTACT_REQUIRED,
                ConsultationValidationError.SHOWROOM_REQUIRED
            ),
            emptyErrors
        )

        val invalidContact = ConsultationFormatter.validate(
            ConsultationDraft(customerName = "Clara", contact = "1234", showroomId = "jakarta")
        )
        assertEquals(setOf(ConsultationValidationError.CONTACT_INVALID), invalidContact)

        val validPhone = ConsultationFormatter.validate(
            ConsultationDraft(customerName = "Clara", contact = "08123456789", showroomId = "jakarta")
        )
        assertTrue(validPhone.isEmpty())

        val validEmail = ConsultationFormatter.validate(
            ConsultationDraft(customerName = "Clara", contact = "clara@mail.com", showroomId = "jakarta")
        )
        assertTrue(validEmail.isEmpty())
    }

    @Test
    fun buildsStructuredMessageWithOptionalFields() {
        val message = ConsultationFormatter.buildMessage(
            draft = ConsultationDraft(
                customerName = "Clara",
                contact = "08123456789",
                showroomId = "jakarta",
                productId = "dikala-dawn",
                productName = "Di Ka La Dawn Headpiece",
                preferredDate = "20 Desember 2026",
                notes = "Untuk acara pemberkatan pagi"
            ),
            showroom = jakarta
        )
        assertTrue(message.contains("Jakarta"))
        assertTrue(message.contains("Nama: Clara"))
        assertTrue(message.contains("Produk referensi: Di Ka La Dawn Headpiece"))
        assertTrue(message.contains("Tanggal preferensi: 20 Desember 2026"))
        assertTrue(message.contains("menunggu konfirmasi"))
        assertTrue(message.contains("Catatan: Untuk acara pemberkatan pagi"))
    }

    @Test
    fun buildsWhatsAppUriAndReturnsNullWhenNumberUnavailable() {
        val uri = ConsultationFormatter.buildWhatsAppUri("+62 812-3456-7890", "Halo Le Ciel")
        assertEquals("https://wa.me/6281234567890?text=Halo%20Le%20Ciel", uri)
        assertNull(ConsultationFormatter.buildWhatsAppUri(null, "Halo"))
        assertNull(ConsultationFormatter.buildWhatsAppUri("123", "Halo"))
    }
}
