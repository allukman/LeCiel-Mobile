package com.leciel.design.core.data.model.request

import com.leciel.design.core.data.repository.RoomRequestRepository
import com.leciel.design.core.data.source.local.CustomerRequestDao
import com.leciel.design.core.data.source.local.CustomerRequestEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RequestFormatterTest {
    private class FakeCustomerRequestDao : CustomerRequestDao {
        private val items = MutableStateFlow<List<CustomerRequestEntity>>(emptyList())

        override suspend fun insert(entity: CustomerRequestEntity) {
            items.value = items.value.filterNot { it.id == entity.id } + entity
        }

        override fun observeByUserId(userId: String): Flow<List<CustomerRequestEntity>> =
            items.map { list -> list.filter { it.userId == userId }.sortedByDescending { it.createdAt } }

        override suspend fun getByIdForUser(id: String, userId: String): CustomerRequestEntity? =
            items.value.find { it.id == id && it.userId == userId }
    }

    @Test
    fun validatesRentalRequiredFieldsAndConsent() {
        val emptyErrors = RequestFormatter.validateRental(RentalRequestDraft())
        assertEquals(
            setOf(
                RentalValidationError.NAME_REQUIRED,
                RentalValidationError.PHONE_REQUIRED,
                RentalValidationError.EVENT_DATE_REQUIRED,
                RentalValidationError.EVENT_TYPE_REQUIRED,
                RentalValidationError.CONSENT_REQUIRED
            ),
            emptyErrors
        )

        val valid = RequestFormatter.validateRental(
            RentalRequestDraft(
                customerName = "Clara",
                phone = "08123456789",
                eventDate = "20 Desember 2026",
                eventType = "Wedding",
                consentAccepted = true
            )
        )
        assertTrue(valid.isEmpty())
    }

    @Test
    fun generatesPrefixedReferenceCodesAndMinimalPiiWhatsAppMessage() {
        val code = RequestFormatter.generateReferenceCode(RequestType.RENTAL)
        assertTrue(code.startsWith("LC-RNT-"))
        assertEquals(13, code.length)

        val request = CustomerRequest(
            id = "req-1",
            referenceCode = code,
            type = RequestType.RENTAL,
            userId = null,
            customerName = "Clara",
            phone = "08123456789",
            productId = "dikala-dawn",
            productName = "Di Ka La Dawn Headpiece",
            showroomCity = "Jakarta",
            eventDate = "20 Desember 2026"
        )
        val message = RequestFormatter.buildHybridWhatsAppMessage(request)
        assertTrue(message.contains(code))
        assertTrue(message.contains("Di Ka La Dawn Headpiece"))
        assertFalse(message.contains("08123456789"))
    }

    @Test
    fun isolatesGuestRequestsFromSignedInUserHistory() = runBlocking {
        val repo = RoomRequestRepository(FakeCustomerRequestDao())
        val draft = RentalRequestDraft(
            productId = "dikala-dawn",
            productName = "Di Ka La Dawn Headpiece",
            customerName = "Clara",
            phone = "08123456789",
            eventDate = "20 Desember 2026",
            eventType = "Wedding",
            consentAccepted = true
        )

        val guestSubmission = repo.submitRental(draft, userId = null, showroomCity = "Jakarta").getOrThrow()
        assertNull(guestSubmission.userId)

        val userASubmission = repo.submitRental(draft, userId = "user-a", showroomCity = "Jakarta").getOrThrow()
        repo.submitRental(draft, userId = "user-b", showroomCity = "Surabaya").getOrThrow()

        val userARequests = repo.observeUserRequests("user-a").first()
        assertEquals(listOf(userASubmission.id), userARequests.map { it.id })
        assertNull(repo.getUserRequestById("user-a", guestSubmission.id))
        assertTrue(repo.observeUserRequests("   ").first().isEmpty())
    }

    @Test
    fun validatesAndSubmitsHybridAppointmentRequest() = runBlocking {
        val emptyErrors = RequestFormatter.validateAppointment(AppointmentRequestDraft())
        assertEquals(
            setOf(
                AppointmentValidationError.NAME_REQUIRED,
                AppointmentValidationError.CONTACT_REQUIRED,
                AppointmentValidationError.SHOWROOM_REQUIRED,
                AppointmentValidationError.PURPOSE_REQUIRED,
                AppointmentValidationError.CONSENT_REQUIRED
            ),
            emptyErrors
        )

        val validDraft = AppointmentRequestDraft(
            customerName = "Clara",
            contact = "08123456789",
            showroomId = "jakarta",
            preferredDate = "22 Desember 2026",
            preferredTime = "Siang (13:00–15:00)",
            purpose = "Fitting Bridal",
            consentAccepted = true
        )
        assertTrue(RequestFormatter.validateAppointment(validDraft).isEmpty())

        val repo = RoomRequestRepository(FakeCustomerRequestDao())
        val saved = repo.submitAppointment(validDraft, userId = "user-a", showroomCity = "Jakarta").getOrThrow()
        assertTrue(saved.referenceCode.startsWith("LC-APT-"))
        assertEquals(RequestType.APPOINTMENT, saved.type)
        assertEquals("Fitting Bridal", saved.purpose)
        assertEquals("Siang (13:00–15:00)", saved.preferredTime)
    }
}
