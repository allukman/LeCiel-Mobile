package com.leciel.design.core.data.repository

import com.leciel.design.core.data.model.catalog.CatalogCollection
import com.leciel.design.core.data.model.catalog.CatalogContent
import com.leciel.design.core.data.model.catalog.CatalogProduct
import com.leciel.design.core.data.source.local.WishlistDao
import com.leciel.design.core.data.source.local.WishlistEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WishlistRepositoryTest {
    private class FakeWishlistDao : WishlistDao {
        private val items = MutableStateFlow<List<WishlistEntity>>(emptyList())

        override fun observeProductIds(): Flow<List<String>> =
            items.map { list -> list.sortedByDescending { it.createdAt }.map { it.productId } }

        override suspend fun exists(productId: String): Boolean =
            items.value.any { it.productId == productId }

        override suspend fun insert(entity: WishlistEntity) {
            if (items.value.none { it.productId == entity.productId }) {
                items.value = items.value + entity
            }
        }

        override suspend fun deleteByProductId(productId: String) {
            items.value = items.value.filterNot { it.productId == productId }
        }
    }

    @Test
    fun togglesAddAndRemoveWithoutDuplicates() = runBlocking {
        val repo = RoomWishlistRepository(FakeWishlistDao())

        assertTrue(repo.toggle("dikala-dawn"))
        assertEquals(setOf("dikala-dawn"), repo.observeFavoriteIds().first())

        assertTrue(repo.toggle("aurelia-crown"))
        assertEquals(setOf("dikala-dawn", "aurelia-crown"), repo.observeFavoriteIds().first())

        assertFalse(repo.toggle("dikala-dawn"))
        assertEquals(setOf("aurelia-crown"), repo.observeFavoriteIds().first())

        repo.remove("aurelia-crown")
        assertTrue(repo.observeFavoriteIds().first().isEmpty())
    }

    @Test
    fun ignoresBlankProductIds() = runBlocking {
        val repo = RoomWishlistRepository(FakeWishlistDao())
        assertFalse(repo.toggle("   "))
        assertTrue(repo.observeFavoriteIds().first().isEmpty())
    }

    @Test
    fun resolverPreservesFavoriteOrderAndSkipsUnknownIds() {
        val catalog = CatalogContent(
            collections = listOf(CatalogCollection("c1", "Bridal", null, null)),
            products = listOf(
                CatalogProduct("p1", "c1", "First", null, null),
                CatalogProduct("p2", "c1", "Second", null, null)
            )
        )
        val saved = WishlistResolver.resolveSavedProducts(catalog, listOf("p2", "missing", "p1", "p2"))
        assertEquals(listOf("p2", "p1"), saved.map { it.id })
    }
}
