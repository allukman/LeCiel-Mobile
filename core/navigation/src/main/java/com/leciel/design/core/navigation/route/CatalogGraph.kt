package com.leciel.design.core.navigation.route

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface CatalogGraph : NavKey {
    @Serializable
    data object CollectionsLandingRoute : CatalogGraph

    @Serializable
    data object WishlistLandingRoute : CatalogGraph

    @Serializable
    data class ProductCatalogRoute(
        val collectionId: String? = null,
        val initialSearchFocus: Boolean = false
    ) : CatalogGraph

    @Serializable
    data class ProductDetailRoute(
        val productId: String
    ) : CatalogGraph
}
