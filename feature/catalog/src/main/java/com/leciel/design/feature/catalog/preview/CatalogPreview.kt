package com.leciel.design.feature.catalog.preview

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.leciel.design.core.common.ui.theme.LeCielDesignTheme
import com.leciel.design.core.data.model.catalog.CatalogCollection
import com.leciel.design.core.data.model.catalog.CatalogContent
import com.leciel.design.core.data.model.catalog.CatalogProduct
import com.leciel.design.core.data.model.catalog.CatalogProductDetail
import com.leciel.design.core.data.model.catalog.CatalogSortOption
import com.leciel.design.feature.catalog.screen.CollectionsScreen
import com.leciel.design.feature.catalog.screen.ProductCatalogScreen
import com.leciel.design.feature.catalog.screen.ProductDetailScreen
import com.leciel.design.feature.catalog.viewmodel.CollectionsUiState
import com.leciel.design.feature.catalog.viewmodel.ProductCatalogUiState
import com.leciel.design.feature.catalog.viewmodel.ProductDetailUiState

private val previewCatalog = CatalogContent(
    collections = listOf(
        CatalogCollection("bridal", "LeCiel Bridal", "Aksesori rambut pengantin modern", "blooming_bridal.jpg"),
        CatalogCollection("jalika", "Jalika by LeCiel", "Seri DI KA LA & keanggunan kontemporer", "dikala_1.jpg"),
        CatalogCollection("crown", "Crown & Tiara", "Mahkota & tiara kristal berkilau", "crown_aurelia_1.jpg")
    ),
    products = listOf(
        CatalogProduct("dikala-dawn", "jalika", "Di Ka La Dawn Headpiece", "Siluet lembut fajar hingga senja", "dikala_1.jpg", listOf("jalika"), "2026-10-08"),
        CatalogProduct("aurelia-crown", "crown", "Aurelia Crystal Crown", "Mahkota kristal berkilau", "crown_aurelia_1.jpg", listOf("crown"), "2026-10-09"),
        CatalogProduct("golden-bird", "bridal", "Golden Bird Hairpiece", "Sentuhan emas ethereal", "golden_bird_1.jpg", listOf("bridal"), "2026-10-06")
    )
)

@Preview(showBackground = true)
@Composable
private fun CollectionsLightPreview() {
    LeCielDesignTheme {
        CollectionsScreen(CollectionsUiState(previewCatalog, loading = false), {}, {}, {}, {})
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProductCatalogDarkPreview() {
    LeCielDesignTheme(darkTheme = true) {
        ProductCatalogScreen(
            state = ProductCatalogUiState(previewCatalog, loading = false, sortOption = CatalogSortOption.NEWEST),
            onBack = {},
            onRetry = {},
            onQueryChange = {},
            onSelectCollection = {},
            onSelectSort = {},
            onResetFilters = {}
        )
    }
}

@Preview(showBackground = true, fontScale = 1.5f)
@Composable
private fun ProductCatalogNoResultsPreview() {
    LeCielDesignTheme {
        ProductCatalogScreen(
            state = ProductCatalogUiState(previewCatalog, loading = false, query = "tiara berlian"),
            onBack = {},
            onRetry = {},
            onQueryChange = {},
            onSelectCollection = {},
            onSelectSort = {},
            onResetFilters = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductCatalogErrorPreview() {
    LeCielDesignTheme {
        ProductCatalogScreen(
            state = ProductCatalogUiState(content = null, loading = false, error = true),
            onBack = {},
            onRetry = {},
            onQueryChange = {},
            onSelectCollection = {},
            onSelectSort = {},
            onResetFilters = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductDetailLightPreview() {
    LeCielDesignTheme {
        ProductDetailScreen(
            state = ProductDetailUiState(
                detail = CatalogProductDetail(
                    product = CatalogProduct(
                        id = "dikala-dawn",
                        collectionId = "jalika",
                        name = "Di Ka La Dawn Headpiece",
                        description = "Terinspirasi dari transisi fajar hingga senja, menghadirkan siluet lembut untuk pengantin modern.",
                        imageKey = "dikala_1.jpg",
                        tags = listOf("jalika", "bridal", "headpiece"),
                        createdAt = "2026-10-08",
                        galleryImageKeys = listOf("dikala_1.jpg", "dikala_2.jpg", "dikala_3.jpg")
                    ),
                    collection = previewCatalog.collections.first(),
                    relatedProducts = previewCatalog.products.drop(1)
                ),
                loading = false
            ),
            onBack = {},
            onRetry = {},
            onOpenCollection = {},
            onOpenRelatedProduct = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductDetailNotFoundPreview() {
    LeCielDesignTheme {
        ProductDetailScreen(
            state = ProductDetailUiState(detail = null, loading = false, notFound = true),
            onBack = {},
            onRetry = {},
            onOpenCollection = {},
            onOpenRelatedProduct = {}
        )
    }
}
