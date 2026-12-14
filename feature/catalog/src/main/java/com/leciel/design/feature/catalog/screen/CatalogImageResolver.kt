package com.leciel.design.feature.catalog.screen

import com.leciel.design.feature.catalog.R

internal fun catalogImage(imageKey: String?): Int? = when (imageKey) {
    "bridal" -> R.drawable.catalog_editorial_bridal
    "jewelry" -> R.drawable.catalog_editorial_jewelry
    "detail" -> R.drawable.catalog_editorial_detail
    else -> null
}
