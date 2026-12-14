package com.leciel.design.core.data.model.home

data class HomeCollection(val id: String, val name: String?, val imageKey: String?)
data class HomeProduct(val id: String, val collectionId: String?, val name: String?, val imageKey: String?)
data class HomeBanner(val title: String, val description: String?, val collectionId: String, val imageKey: String?)
data class HomeContent(
    val banner: HomeBanner?,
    val collections: List<HomeCollection>,
    val products: List<HomeProduct>
)
