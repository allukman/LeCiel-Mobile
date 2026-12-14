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
        assertTrue(catalog.collections.all { val name = it.name; !name.isNullOrBlank() && !name.contains("Contoh", ignoreCase = true) })
        assertTrue(catalog.products.all { val name = it.name; !name.isNullOrBlank() && !name.contains("Contoh", ignoreCase = true) })

        val catalogCollectionIds = catalog.collections.map { it.id }.toSet()
        assertTrue(home.collections.all { it.id in catalogCollectionIds })
        assertTrue(catalog.products.all { it.galleryImageKeys.isNotEmpty() })
        val catalogProductIds = catalog.products.map { it.id }.toSet()
        assertTrue(home.products.all { it.id in catalogProductIds })
    }

    @Test
    fun parsesGalleryFallbackAndOptionalAttributes() {
        val catalog = CatalogContentParser.parse(
            """{
                "products":[
                    {"id":"p1","imageKey":"bridal","attributes":{"Gaya":"Minimalis"," ":"kosong","Kosong":" "}},
                    {"id":"p2","imageKey":"bridal","galleryImageKeys":["detail"," ","jewelry"]}
                ]
            }"""
        )
        assertEquals(listOf("bridal"), catalog.products[0].galleryImageKeys)
        assertEquals(mapOf("Gaya" to "Minimalis"), catalog.products[0].attributes)
        assertEquals(listOf("detail", "jewelry"), catalog.products[1].galleryImageKeys)
    }
}
