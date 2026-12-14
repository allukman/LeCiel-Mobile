package com.leciel.design.core.navigation.route

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface ConsultationGraph : NavKey {
    @Serializable
    data class ConsultationRoute(
        val productId: String? = null,
        val productName: String? = null
    ) : ConsultationGraph

    @Serializable
    data class RentalRequestRoute(
        val productId: String? = null,
        val productName: String? = null
    ) : ConsultationGraph
}
