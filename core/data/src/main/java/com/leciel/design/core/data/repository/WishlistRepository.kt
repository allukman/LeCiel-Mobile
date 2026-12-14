package com.leciel.design.core.data.repository

import com.leciel.design.core.data.model.catalog.CatalogContent
import com.leciel.design.core.data.model.catalog.CatalogProduct
import com.leciel.design.core.data.source.local.WishlistDao
import com.leciel.design.core.data.source.local.WishlistEntity
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface WishlistRepository {
    fun observeFavoriteIds(): Flow<Set<String>>
    fun observeOrderedFavoriteIds(): Flow<List<String>>
    suspend fun toggle(productId: String): Boolean
    suspend fun remove(productId: String)
}

class RoomWishlistRepository @Inject constructor(
    private val dao: WishlistDao
) : WishlistRepository {
    override fun observeFavoriteIds(): Flow<Set<String>> =
        dao.observeProductIds().map { it.toSet() }

    override fun observeOrderedFavoriteIds(): Flow<List<String>> =
        dao.observeProductIds()

    override suspend fun toggle(productId: String): Boolean = withContext(Dispatchers.IO) {
        val cleanId = productId.trim()
        if (cleanId.isEmpty()) return@withContext false
        if (dao.exists(cleanId)) {
            dao.deleteByProductId(cleanId)
            false
        } else {
            dao.insert(WishlistEntity(productId = cleanId, createdAt = System.currentTimeMillis()))
            true
        }
    }

    override suspend fun remove(productId: String) = withContext(Dispatchers.IO) {
        val cleanId = productId.trim()
        if (cleanId.isNotEmpty()) {
            dao.deleteByProductId(cleanId)
        }
    }
}

object WishlistResolver {
    fun resolveSavedProducts(
        catalog: CatalogContent,
        orderedFavoriteIds: List<String>
    ): List<CatalogProduct> {
        val productsById = catalog.products.associateBy { it.id }
        return orderedFavoriteIds.distinct().mapNotNull { productsById[it] }
    }
}
