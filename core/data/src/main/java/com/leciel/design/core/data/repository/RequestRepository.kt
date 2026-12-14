package com.leciel.design.core.data.repository

import com.leciel.design.core.data.model.request.AppointmentRequestDraft
import com.leciel.design.core.data.model.request.CustomerRequest
import com.leciel.design.core.data.model.request.RentalRequestDraft
import com.leciel.design.core.data.model.request.RequestFormatter
import com.leciel.design.core.data.model.request.RequestStatus
import com.leciel.design.core.data.model.request.RequestType
import com.leciel.design.core.data.source.local.CustomerRequestDao
import com.leciel.design.core.data.source.local.CustomerRequestEntity
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface RequestRepository {
    suspend fun submitRental(
        draft: RentalRequestDraft,
        userId: String?,
        showroomCity: String?
    ): Result<CustomerRequest>

    suspend fun submitAppointment(
        draft: AppointmentRequestDraft,
        userId: String?,
        showroomCity: String?
    ): Result<CustomerRequest>

    fun observeUserRequests(userId: String): Flow<List<CustomerRequest>>

    suspend fun getUserRequestById(userId: String, requestId: String): CustomerRequest?
}

/**
 * Local Room adapter for mobile-first development before Supabase persistence / Edge Functions
 * are connected. Guest requests store userId = null and are never returned by observeUserRequests.
 */
class RoomRequestRepository @Inject constructor(
    private val dao: CustomerRequestDao
) : RequestRepository {
    override suspend fun submitRental(
        draft: RentalRequestDraft,
        userId: String?,
        showroomCity: String?
    ): Result<CustomerRequest> = withContext(Dispatchers.IO) {
        val request = CustomerRequest(
            id = UUID.randomUUID().toString(),
            referenceCode = RequestFormatter.generateReferenceCode(RequestType.RENTAL),
            type = RequestType.RENTAL,
            userId = userId?.takeIf(String::isNotBlank),
            customerName = draft.customerName.trim(),
            phone = draft.phone.trim(),
            productId = draft.productId?.takeIf(String::isNotBlank),
            productName = draft.productName?.takeIf(String::isNotBlank),
            showroomId = draft.showroomId.takeIf(String::isNotBlank),
            showroomCity = showroomCity?.takeIf(String::isNotBlank),
            eventDate = draft.eventDate.trim().takeIf(String::isNotEmpty),
            eventType = draft.eventType.trim().takeIf(String::isNotEmpty),
            notes = draft.notes.trim(),
            status = RequestStatus.PENDING,
            createdAt = System.currentTimeMillis()
        )
        runCatching {
            dao.insert(request.toEntity())
            request
        }
    }

    override suspend fun submitAppointment(
        draft: AppointmentRequestDraft,
        userId: String?,
        showroomCity: String?
    ): Result<CustomerRequest> = withContext(Dispatchers.IO) {
        val request = CustomerRequest(
            id = UUID.randomUUID().toString(),
            referenceCode = RequestFormatter.generateReferenceCode(RequestType.APPOINTMENT),
            type = RequestType.APPOINTMENT,
            userId = userId?.takeIf(String::isNotBlank),
            customerName = draft.customerName.trim(),
            phone = draft.contact.trim(),
            productId = draft.productId?.takeIf(String::isNotBlank),
            productName = draft.productName?.takeIf(String::isNotBlank),
            showroomId = draft.showroomId.takeIf(String::isNotBlank),
            showroomCity = showroomCity?.takeIf(String::isNotBlank),
            eventDate = draft.preferredDate.trim().takeIf(String::isNotEmpty),
            preferredTime = draft.preferredTime.trim().takeIf(String::isNotEmpty),
            purpose = draft.purpose.trim().takeIf(String::isNotEmpty),
            notes = draft.notes.trim(),
            status = RequestStatus.PENDING,
            createdAt = System.currentTimeMillis()
        )
        runCatching {
            dao.insert(request.toEntity())
            request
        }
    }

    override fun observeUserRequests(userId: String): Flow<List<CustomerRequest>> {
        val cleanId = userId.trim()
        if (cleanId.isEmpty()) return flowOf(emptyList())
        return dao.observeByUserId(cleanId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getUserRequestById(userId: String, requestId: String): CustomerRequest? =
        withContext(Dispatchers.IO) {
            val cleanUserId = userId.trim()
            if (cleanUserId.isEmpty()) return@withContext null
            dao.getByIdForUser(requestId, cleanUserId)?.toDomain()
        }
}

private fun CustomerRequest.toEntity() = CustomerRequestEntity(
    id = id,
    referenceCode = referenceCode,
    type = type.name,
    userId = userId,
    customerName = customerName,
    phone = phone,
    productId = productId,
    productName = productName,
    showroomId = showroomId,
    showroomCity = showroomCity,
    eventDate = eventDate,
    eventType = eventType,
    preferredTime = preferredTime,
    purpose = purpose,
    notes = notes,
    status = status.name,
    createdAt = createdAt
)

private fun CustomerRequestEntity.toDomain() = CustomerRequest(
    id = id,
    referenceCode = referenceCode,
    type = runCatching { RequestType.valueOf(type) }.getOrDefault(RequestType.RENTAL),
    userId = userId,
    customerName = customerName,
    phone = phone,
    productId = productId,
    productName = productName,
    showroomId = showroomId,
    showroomCity = showroomCity,
    eventDate = eventDate,
    eventType = eventType,
    preferredTime = preferredTime,
    purpose = purpose,
    notes = notes,
    status = runCatching { RequestStatus.valueOf(status) }.getOrDefault(RequestStatus.PENDING),
    createdAt = createdAt
)
