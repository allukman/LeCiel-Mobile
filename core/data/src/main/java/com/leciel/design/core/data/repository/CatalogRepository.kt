package com.leciel.design.core.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.leciel.design.core.data.model.catalog.CatalogCollection
import com.leciel.design.core.data.model.catalog.CatalogContent
import com.leciel.design.core.data.model.catalog.CatalogProduct
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface CatalogRepository {
    suspend fun loadCatalog(): CatalogContent
}

/** Explicit development fixture for F03 catalog browsing, independent from official API. */
class DemoCatalogRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : CatalogRepository {
    override suspend fun loadCatalog(): CatalogContent = withContext(Dispatchers.IO) {
        context.assets.open("catalog_demo.json").bufferedReader().use {
            CatalogContentParser.parse(it.readText())
        }
    }
}

internal object CatalogContentParser {
    fun parse(json: String): CatalogContent = try {
        val dto = Gson().fromJson(json, CatalogDto::class.java)
            ?: throw IOException("Missing catalog content")
        val collections = dto.collections.orEmpty().mapNotNull { item ->
            item ?: return@mapNotNull null
            val id = item.id?.trim()?.takeIf(String::isNotEmpty) ?: return@mapNotNull null
            CatalogCollection(
                id = id,
                name = item.name?.trim()?.takeIf(String::isNotEmpty),
                description = item.description?.trim()?.takeIf(String::isNotEmpty),
                imageKey = item.imageKey?.trim()?.takeIf(String::isNotEmpty)
            )
        }.distinctBy { it.id }

        val collectionIds = collections.map { it.id }.toSet()
        val products = dto.products.orEmpty().mapNotNull { item ->
            item ?: return@mapNotNull null
            val id = item.id?.trim()?.takeIf(String::isNotEmpty) ?: return@mapNotNull null
            val collectionId = item.collectionId?.trim()?.takeIf { it in collectionIds }
            val tags = item.tags.orEmpty()
                .mapNotNull { it?.trim()?.takeIf(String::isNotEmpty) }
                .distinct()
            CatalogProduct(
                id = id,
                collectionId = collectionId,
                name = item.name?.trim()?.takeIf(String::isNotEmpty),
                description = item.description?.trim()?.takeIf(String::isNotEmpty),
                imageKey = item.imageKey?.trim()?.takeIf(String::isNotEmpty),
                tags = tags,
                createdAt = item.createdAt?.trim()?.takeIf(String::isNotEmpty)
            )
        }.distinctBy { it.id }

        CatalogContent(collections = collections, products = products)
    } catch (error: JsonParseException) {
        throw IOException("Invalid catalog content", error)
    }

    private data class CatalogDto(
        val collections: List<CollectionDto?>?,
        val products: List<ProductDto?>?
    )

    private data class CollectionDto(
        val id: String?,
        val name: String?,
        val description: String?,
        val imageKey: String?
    )

    private data class ProductDto(
        val id: String?,
        val collectionId: String?,
        val name: String?,
        val description: String?,
        val imageKey: String?,
        val tags: List<String?>?,
        val createdAt: String?
    )
}
