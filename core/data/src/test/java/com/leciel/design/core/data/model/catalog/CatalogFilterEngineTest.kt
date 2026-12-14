package com.leciel.design.core.data.model.catalog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogFilterEngineTest {
    private val sampleContent = CatalogContent(
        collections = listOf(
            CatalogCollection("c-bridal", "Contoh Bridal", "Aksesori pengantin", "bridal"),
            CatalogCollection("c-jewelry", "Contoh Jewelry", "Perhiasan mutiara", "jewelry")
        ),
        products = listOf(
            CatalogProduct("p1", "c-bridal", "Zara Tiara", "Tiara klasik", "bridal", listOf("crown", "bridal"), "2026-09-10"),
            CatalogProduct("p2", "c-jewelry", "Aurelia Earrings", "Anting mutiara", "jewelry", listOf("mutiara", "anting"), "2026-10-08"),
            CatalogProduct("p3", "c-bridal", "Bella Comb", "Sisir sanggul", "bridal", listOf("sanggul"), null),
            CatalogProduct("p4", "c-jewelry", null, "Produk tanpa nama", "jewelry", listOf("minimalis"), "2026-10-01")
        )
    )

    @Test
    fun filtersByCollectionId() {
        val result = CatalogFilterEngine.filterAndSort(
            content = sampleContent,
            query = "",
            collectionId = "c-bridal",
            sortOption = CatalogSortOption.NAME_ASC
        )
        assertEquals(listOf("p3", "p1"), result.map { it.id })
    }

    @Test
    fun searchesAcrossNameDescriptionTagsAndCollectionNameCaseInsensitively() {
        val byTag = CatalogFilterEngine.filterAndSort(sampleContent, "MUTIARA", null, CatalogSortOption.NAME_ASC)
        assertEquals(listOf("p2"), byTag.map { it.id })

        val byCollection = CatalogFilterEngine.filterAndSort(sampleContent, "jewelry", null, CatalogSortOption.NAME_ASC)
        assertEquals(listOf("p2", "p4"), byCollection.map { it.id })

        val byDescription = CatalogFilterEngine.filterAndSort(sampleContent, "sanggul", null, CatalogSortOption.NAME_ASC)
        assertEquals(listOf("p3"), byDescription.map { it.id })
    }

    @Test
    fun sortsByNameAscendingAndDescendingWithNullNamesLast() {
        val asc = CatalogFilterEngine.filterAndSort(sampleContent, "", null, CatalogSortOption.NAME_ASC)
        assertEquals(listOf("p2", "p3", "p1", "p4"), asc.map { it.id })

        val desc = CatalogFilterEngine.filterAndSort(sampleContent, "", null, CatalogSortOption.NAME_DESC)
        assertEquals(listOf("p1", "p3", "p2", "p4"), desc.map { it.id })
    }

    @Test
    fun sortsByNewestWithMissingDatesLast() {
        val newest = CatalogFilterEngine.filterAndSort(sampleContent, "", null, CatalogSortOption.NEWEST)
        assertEquals(listOf("p2", "p4", "p1", "p3"), newest.map { it.id })
    }

    @Test
    fun detectsSortableDates() {
        assertEquals("p1", sampleContent.products.first().id)
        assertTrue(CatalogFilterEngine.hasSortableDates(sampleContent.products))
        assertFalse(CatalogFilterEngine.hasSortableDates(listOf(CatalogProduct("p1", null, "A", null, null))))
    }

    @Test
    fun resolvesProductDetailWithRelatedProductsFromSameCollection() {
        val detail = CatalogFilterEngine.resolveProductDetail(sampleContent, "p1")
        assertEquals("p1", detail?.product?.id)
        assertEquals("c-bridal", detail?.collection?.id)
        assertEquals(listOf("p3"), detail?.relatedProducts?.map { it.id })
    }

    @Test
    fun returnsNullWhenProductIdDoesNotExist() {
        val detail = CatalogFilterEngine.resolveProductDetail(sampleContent, "missing")
        assertEquals(null, detail)
    }
}
