package com.leciel.design.core.data.model.catalog

import java.util.Locale

data class CatalogCollection(
    val id: String,
    val name: String?,
    val description: String?,
    val imageKey: String?
)

data class CatalogProduct(
    val id: String,
    val collectionId: String?,
    val name: String?,
    val description: String?,
    val imageKey: String?,
    val tags: List<String> = emptyList(),
    val createdAt: String? = null,
    val galleryImageKeys: List<String> = listOfNotNull(imageKey),
    val attributes: Map<String, String> = emptyMap()
)

data class CatalogProductDetail(
    val product: CatalogProduct,
    val collection: CatalogCollection?,
    val relatedProducts: List<CatalogProduct>
)

data class CatalogContent(
    val collections: List<CatalogCollection>,
    val products: List<CatalogProduct>
)

enum class CatalogSortOption {
    NAME_ASC,
    NAME_DESC,
    NEWEST
}

object CatalogFilterEngine {
    fun filterAndSort(
        content: CatalogContent,
        query: String,
        collectionId: String?,
        sortOption: CatalogSortOption
    ): List<CatalogProduct> {
        val normalizedQuery = query.trim().lowercase(Locale.ROOT)
        val collectionNamesById = content.collections.associate { it.id to it.name.orEmpty().lowercase(Locale.ROOT) }

        val filtered = content.products.filter { product ->
            val matchesCollection = collectionId == null || product.collectionId == collectionId
            if (!matchesCollection) return@filter false
            if (normalizedQuery.isEmpty()) return@filter true

            val nameMatches = product.name.orEmpty().lowercase(Locale.ROOT).contains(normalizedQuery)
            val descriptionMatches = product.description.orEmpty().lowercase(Locale.ROOT).contains(normalizedQuery)
            val tagMatches = product.tags.any { it.lowercase(Locale.ROOT).contains(normalizedQuery) }
            val collectionMatches = product.collectionId
                ?.let { collectionNamesById[it]?.contains(normalizedQuery) } == true

            nameMatches || descriptionMatches || tagMatches || collectionMatches
        }

        val nameKey: (CatalogProduct) -> String = { it.name.orEmpty().lowercase(Locale.ROOT) }
        return when (sortOption) {
            CatalogSortOption.NAME_ASC -> filtered.sortedWith(
                compareBy<CatalogProduct> { it.name.isNullOrBlank() }
                    .thenBy(nameKey)
                    .thenBy { it.id }
            )
            CatalogSortOption.NAME_DESC -> filtered.sortedWith(
                compareBy<CatalogProduct> { it.name.isNullOrBlank() }
                    .thenByDescending(nameKey)
                    .thenBy { it.id }
            )
            CatalogSortOption.NEWEST -> filtered.sortedWith(
                compareBy<CatalogProduct> { it.createdAt.isNullOrBlank() }
                    .thenByDescending { it.createdAt.orEmpty() }
                    .thenBy(nameKey)
                    .thenBy { it.id }
            )
        }
    }

    fun hasSortableDates(products: List<CatalogProduct>): Boolean =
        products.any { !it.createdAt.isNullOrBlank() }

    fun resolveProductDetail(
        content: CatalogContent,
        productId: String,
        maxRelated: Int = 6
    ): CatalogProductDetail? {
        val product = content.products.find { it.id == productId } ?: return null
        val collection = product.collectionId?.let { id -> content.collections.find { it.id == id } }
        val related = if (product.collectionId == null) {
            emptyList()
        } else {
            content.products
                .filter { it.id != product.id && it.collectionId == product.collectionId }
                .take(maxRelated)
        }
        return CatalogProductDetail(
            product = product,
            collection = collection,
            relatedProducts = related
        )
    }
}
