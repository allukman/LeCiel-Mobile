package com.leciel.design.core.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.leciel.design.core.data.model.catalog.CatalogCollection
import com.leciel.design.core.data.model.catalog.CatalogContent
import com.leciel.design.core.data.model.catalog.CatalogFilterEngine
import com.leciel.design.core.data.model.catalog.CatalogProduct
import com.leciel.design.core.data.model.catalog.CatalogProductDetail
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface CatalogRepository {
    suspend fun loadCatalog(): CatalogContent
    suspend fun loadProductDetail(productId: String): CatalogProductDetail?
}

/** Explicit development fixture for F03/F04 catalog browsing, independent from official API. */
class DemoCatalogRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : CatalogRepository {
    override suspend fun loadCatalog(): CatalogContent = withContext(Dispatchers.IO) {
        context.assets.open("catalog_demo.json").bufferedReader().use {
            CatalogContentParser.parse(it.readText())
        }
    }

    override suspend fun loadProductDetail(productId: String): CatalogProductDetail? {
        val catalog = loadCatalog()
        return CatalogFilterEngine.resolveProductDetail(catalog, productId)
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
            val imageKey = item.imageKey?.trim()?.takeIf(String::isNotEmpty)
            val gallery = item.galleryImageKeys.orEmpty()
                .mapNotNull { it?.trim()?.takeIf(String::isNotEmpty) }
                .ifEmpty { listOfNotNull(imageKey) }
            val tags = item.tags.orEmpty()
                .mapNotNull { it?.trim()?.takeIf(String::isNotEmpty) }
                .distinct()
            val attributes = item.attributes.orEmpty()
                .entries
                .mapNotNull { (key, value) ->
                    val cleanKey = key?.trim()?.takeIf(String::isNotEmpty) ?: return@mapNotNull null
                    val cleanValue = value?.trim()?.takeIf(String::isNotEmpty) ?: return@mapNotNull null
                    cleanKey to cleanValue
                }
                .toMap()
            CatalogProduct(
                id = id,
                collectionId = collectionId,
                name = item.name?.trim()?.takeIf(String::isNotEmpty),
                description = item.description?.trim()?.takeIf(String::isNotEmpty),
                imageKey = imageKey,
                galleryImageKeys = gallery,
                tags = tags,
                attributes = attributes,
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
        val galleryImageKeys: List<String?>?,
        val tags: List<String?>?,
        val attributes: Map<String?, String?>?,
        val createdAt: String?
    )
}
