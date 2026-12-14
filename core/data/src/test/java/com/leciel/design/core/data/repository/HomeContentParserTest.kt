package com.leciel.design.core.data.repository

import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class HomeContentParserTest {
    @Test
    fun keepsMissingDisplayFieldsAndUnknownCollectionAsNull() {
        val home = HomeContentParser.parse("""{
            "products":[{"id":"p1","collectionId":"missing","name":" "}]
        }""")
        assertEquals("p1", home.products.single().id)
        assertNull(home.products.single().name)
        assertNull(home.products.single().collectionId)
    }

    @Test
    fun dropsUnusableIdentityAndDeduplicatesForStableListKeys() {
        val home = HomeContentParser.parse("""{
            "collections":[null,{}, {"id":" "}, {"id":"c1"}, {"id":"c1"}],
            "products":[null,{}, {"id":"p1"}, {"id":"p1"}]
        }""")
        assertEquals(listOf("c1"), home.collections.map { it.id })
        assertEquals(listOf("p1"), home.products.map { it.id })
    }

    @Test
    fun onlyBuildsBannerWhenCollectionTargetExists() {
        val home = HomeContentParser.parse("""{
            "banner":{"title":"Campaign","collectionId":"missing"}
        }""")
        assertNull(home.banner)
    }

    @Test
    fun acceptsEmptyContent() {
        val home = HomeContentParser.parse("{}")
        assertNull(home.banner)
        assertTrue(home.products.isEmpty())
        assertTrue(home.collections.isEmpty())
    }

    @Test(expected = IOException::class)
    fun malformedJsonIsARecoverableLoadFailure() {
        HomeContentParser.parse("{ broken")
    }

    @Test
    fun bundledDemoHasValidReferencesAndUniqueIds() {
        val json = java.io.File("src/main/assets/home_demo.json").readText()
        val home = HomeContentParser.parse(json)
        assertNotNull(home.banner)
        assertTrue(home.collections.size >= 5)
        assertTrue(home.products.size >= 6)
        assertTrue(home.products.all { product -> home.collections.any { it.id == product.collectionId } })
        assertTrue(home.products.all { val name = it.name; !name.isNullOrBlank() && !name.contains("Contoh", ignoreCase = true) })
    }
}
