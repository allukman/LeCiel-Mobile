package com.leciel.design.core.data.model.request

import com.leciel.design.core.data.model.consultation.ConsultationFormatter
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Client-side verification of PRD v2.0 acceptance criteria (AC-06, AC-07, AC-09, AC-11, AC-12, AC-13, AC-15).
 */
class PrdV2AcceptanceTest {
    private class InMemoryRequestDao : CustomerRequestDao {
        private val store = MutableStateFlow<List<CustomerRequestEntity>>(emptyList())

        override suspend fun insert(entity: CustomerRequestEntity) {
            store.value = store.value.filterNot { it.id == entity.id } + entity
        }

        override fun observeByUserId(userId: String): Flow<List<CustomerRequestEntity>> =
            store.map { rows -> rows.filter { it.userId == userId }.sortedByDescending { it.createdAt } }

        override suspend fun getByIdForUser(id: String, userId: String): CustomerRequestEntity? =
            store.value.find { it.id == id && it.userId == userId }
    }

    @Test
    fun ac06_ac07_guestCanSubmitRentalAndAppointmentWithPendingStatusAndRefCode() = runBlocking {
        val repo = RoomRequestRepository(InMemoryRequestDao())

        val rental = repo.submitRental(
            draft = RentalRequestDraft(
                productId = "dikala-dawn",
                productName = "Di Ka La Dawn Headpiece",
                customerName = "Nadia",
                phone = "08129998877",
                eventDate = "18 Januari 2027",
                eventType = "Wedding",
                showroomId = "jakarta",
                consentAccepted = true
            ),
            userId = null,
            showroomCity = "Jakarta"
        ).getOrThrow()

        assertNull(rental.userId)
        assertEquals(RequestStatus.PENDING, rental.status)
        assertTrue(rental.referenceCode.startsWith("LC-RNT-"))

        val appointment = repo.submitAppointment(
            draft = AppointmentRequestDraft(
                customerName = "Nadia",
                contact = "08129998877",
                showroomId = "jakarta",
                preferredDate = "10 Januari 2027",
                preferredTime = "Pagi (10:00–12:00)",
                purpose = "Fitting Bridal",
                consentAccepted = true
            ),
            userId = null,
            showroomCity = "Jakarta"
        ).getOrThrow()

        assertNull(appointment.userId)
        assertEquals(RequestStatus.PENDING, appointment.status)
        assertTrue(appointment.referenceCode.startsWith("LC-APT-"))
    }

    @Test
    fun ac09_hybridWhatsAppMessageCarriesReferenceCodeAndMinimizesPii() {
        val request = CustomerRequest(
            id = "id-1",
            referenceCode = "LC-APT-7F3A12",
            type = RequestType.APPOINTMENT,
            userId = null,
            customerName = "Nadia Putri",
            phone = "08129998877",
            showroomCity = "Jakarta",
            eventDate = "10 Januari 2027",
            preferredTime = "Pagi (10:00–12:00)",
            purpose = "Fitting Bridal"
        )
        val message = RequestFormatter.buildHybridWhatsAppMessage(request)
        assertTrue(message.contains("LC-APT-7F3A12"))
        assertTrue(message.contains("Jakarta"))
        assertFalse(message.contains("08129998877"))
        assertFalse(message.contains("Nadia Putri"))

        val waUri = ConsultationFormatter.buildWhatsAppUri("6281200001111", message)
        assertNotNull(waUri)
        assertTrue(waUri!!.startsWith("https://wa.me/6281200001111?text="))
    }

    @Test
    fun ac11_ac12_ac13_ac15_strictOwnershipAndGuestIsolation() = runBlocking {
        val repo = RoomRequestRepository(InMemoryRequestDao())
        val baseDraft = RentalRequestDraft(
            productId = "aurelia-crown",
            productName = "Aurelia Crystal Crown",
            customerName = "Clara",
            phone = "08123456789",
            eventDate = "24 Januari 2027",
            eventType = "Wedding",
            showroomId = "jakarta",
            consentAccepted = true
        )

        val guestReq = repo.submitRental(baseDraft, userId = null, showroomCity = "Jakarta").getOrThrow()
        val userAReq = repo.submitRental(baseDraft, userId = "user-a", showroomCity = "Jakarta").getOrThrow()
        val userBReq = repo.submitRental(baseDraft, userId = "user-b", showroomCity = "Surabaya").getOrThrow()

        // AC-11: User A sees only User A's requests
        assertEquals(listOf(userAReq.id), repo.observeUserRequests("user-a").first().map { it.id })
        // AC-12: Blank/guest identifier gets empty list
        assertTrue(repo.observeUserRequests("").first().isEmpty())
        // AC-13: User A cannot fetch User B's detail
        assertNull(repo.getUserRequestById("user-a", userBReq.id))
        // AC-15: Guest request is never exposed to signed-in User A
        assertNull(repo.getUserRequestById("user-a", guestReq.id))
        // User A can fetch their own detail
        assertEquals(userAReq.referenceCode, repo.getUserRequestById("user-a", userAReq.id)?.referenceCode)
    }
}
