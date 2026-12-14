package com.leciel.design.core.data.source.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customer_requests")
data class CustomerRequestEntity(
    @PrimaryKey val id: String,
    val referenceCode: String,
    val type: String,
    val userId: String?,
    val customerName: String,
    val phone: String,
    val productId: String?,
    val productName: String?,
    val showroomId: String?,
    val showroomCity: String?,
    val eventDate: String?,
    val eventType: String?,
    val preferredTime: String?,
    val purpose: String?,
    val notes: String,
    val status: String,
    val createdAt: Long
)
