package com.leciel.design.core.data.repository

import com.leciel.design.core.data.model.consultation.Showroom
import javax.inject.Inject

interface ShowroomRepository {
    fun getShowrooms(): List<Showroom>
}

/**
 * Centralized showroom configuration for Jakarta and Surabaya.
 * Set verified official WhatsApp numbers (e.g. "62812xxxx") and street addresses here before release.
 */
class DefaultShowroomRepository @Inject constructor() : ShowroomRepository {
    override fun getShowrooms(): List<Showroom> = listOf(
        Showroom(
            id = "jakarta",
            city = "Jakarta",
            locationNote = "Showroom Le Ciel Design Jakarta · Alamat lengkap dikonfirmasi saat janji temu",
            serviceHours = "Kunjungan dengan perjanjian bersama tim showroom",
            whatsappNumber = null,
            officialLink = OFFICIAL_LINKTREE
        ),
        Showroom(
            id = "surabaya",
            city = "Surabaya",
            locationNote = "Showroom Le Ciel Design Surabaya · Alamat lengkap dikonfirmasi saat janji temu",
            serviceHours = "Kunjungan dengan perjanjian bersama tim showroom",
            whatsappNumber = null,
            officialLink = OFFICIAL_LINKTREE
        )
    )

    companion object {
        const val OFFICIAL_LINKTREE = "https://linktr.ee/leciel.design"
    }
}
