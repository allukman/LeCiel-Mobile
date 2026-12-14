package com.leciel.design.core.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.leciel.design.core.data.model.home.*
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface HomeRepository {
    suspend fun loadHome(): HomeContent
}

/** Explicit development fixture, independent from the old sample API. */
class DemoHomeRepository @Inject constructor(@ApplicationContext private val context: Context) : HomeRepository {
    override suspend fun loadHome(): HomeContent = withContext(Dispatchers.IO) {
        context.assets.open("home_demo.json").bufferedReader().use { HomeContentParser.parse(it.readText()) }
    }
}

internal object HomeContentParser {
    fun parse(json: String): HomeContent = try {
        val dto = Gson().fromJson(json, ContentDto::class.java) ?: throw IOException("Missing home content")
        val collections = dto.collections.orEmpty().mapNotNull { item ->
            item ?: return@mapNotNull null
            val id = item.id?.takeIf(String::isNotBlank) ?: return@mapNotNull null
            HomeCollection(id, item.name?.takeIf(String::isNotBlank), item.imageKey)
        }.distinctBy { it.id }
        val products = dto.products.orEmpty().mapNotNull { item ->
            item ?: return@mapNotNull null
            val id = item.id?.takeIf(String::isNotBlank) ?: return@mapNotNull null
            val collectionId = item.collectionId?.takeIf { key -> collections.any { it.id == key } }
            HomeProduct(id, collectionId, item.name?.takeIf(String::isNotBlank), item.imageKey)
        }.distinctBy { it.id }
        val banner = dto.banner?.let { item ->
            val collectionId = item.collectionId?.takeIf { key -> collections.any { it.id == key } }
            if (collectionId == null || item.title.isNullOrBlank()) null
            else HomeBanner(item.title, item.description, collectionId, item.imageKey)
        }
        HomeContent(banner, collections, products)
    } catch (error: JsonParseException) {
        throw IOException("Invalid home content", error)
    }

    private data class ContentDto(val banner: BannerDto?, val collections: List<CollectionDto?>?, val products: List<ProductDto?>?)
    private data class BannerDto(val title: String?, val description: String?, val collectionId: String?, val imageKey: String?)
    private data class CollectionDto(val id: String?, val name: String?, val imageKey: String?)
    private data class ProductDto(val id: String?, val collectionId: String?, val name: String?, val imageKey: String?)
}
