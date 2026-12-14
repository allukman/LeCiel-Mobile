package com.leciel.design.core.data.repository

import java.io.File
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogContentParserTest {
    @Test
    fun keepsMissingDisplayFieldsAndUnknownCollectionAsNull() {
        val catalog = CatalogContentParser.parse(
            """{
                "products":[{"id":"p1","collectionId":"missing","name":" ","description":" ","tags":["", " ", "bridal", "bridal"],"createdAt":" "}]
            }"""
        )
        val product = catalog.products.single()
        assertEquals("p1", product.id)
        assertNull(product.name)
        assertNull(product.description)
        assertNull(product.collectionId)
        assertNull(product.createdAt)
        assertEquals(listOf("bridal"), product.tags)
    }

    @Test
    fun dropsUnusableIdentityAndDeduplicatesForStableListKeys() {
        val catalog = CatalogContentParser.parse(
            """{
                "collections":[null,{},{"id":" "},{"id":"c1","name":"First"},{"id":"c1","name":"Dup"}],
                "products":[null,{},{"id":"p1","name":"One"},{"id":"p1","name":"Dup"}]
            }"""
        )
        assertEquals(listOf("c1"), catalog.collections.map { it.id })
        assertEquals(listOf("p1"), catalog.products.map { it.id })
    }

    @Test
    fun acceptsEmptyContent() {
        val catalog = CatalogContentParser.parse("{}")
        assertTrue(catalog.collections.isEmpty())
        assertTrue(catalog.products.isEmpty())
    }

    @Test(expected = IOException::class)
    fun malformedJsonThrowsIoException() {
        CatalogContentParser.parse("{ broken")
    }

    @Test
    fun bundledDemoHasValidReferencesUniqueIdsAndMatchesHomeDemoCollections() {
        val catalog = CatalogContentParser.parse(File("src/main/assets/catalog_demo.json").readText())
        val home = HomeContentParser.parse(File("src/main/assets/home_demo.json").readText())

        assertTrue(catalog.collections.size >= 5)
        assertTrue(catalog.products.size >= 10)
        assertTrue(catalog.products.all { product -> catalog.collections.any { it.id == product.collectionId } })
        assertTrue(catalog.collections.all { it.name?.startsWith("Contoh") == true })
        assertTrue(catalog.products.all { it.name?.startsWith("Contoh") == true })

        val catalogCollectionIds = catalog.collections.map { it.id }.toSet()
        assertTrue(home.collections.all { it.id in catalogCollectionIds })
    }
}
