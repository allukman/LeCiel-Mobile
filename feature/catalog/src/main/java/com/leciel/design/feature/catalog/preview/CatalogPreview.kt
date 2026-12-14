package com.leciel.design.feature.catalog.preview

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.leciel.design.core.common.ui.theme.LeCielDesignTheme
import com.leciel.design.core.data.model.catalog.CatalogCollection
import com.leciel.design.core.data.model.catalog.CatalogContent
import com.leciel.design.core.data.model.catalog.CatalogProduct
import com.leciel.design.core.data.model.catalog.CatalogSortOption
import com.leciel.design.feature.catalog.screen.CollectionsScreen
import com.leciel.design.feature.catalog.screen.ProductCatalogScreen
import com.leciel.design.feature.catalog.viewmodel.CollectionsUiState
import com.leciel.design.feature.catalog.viewmodel.ProductCatalogUiState

private val previewCatalog = CatalogContent(
    collections = listOf(
        CatalogCollection("demo-bridal", "Contoh Bridal", "Aksesori rambut pengantin", "bridal"),
        CatalogCollection("demo-jewelry", "Contoh Jewelry", "Perhiasan mutiara lembut", "jewelry"),
        CatalogCollection("demo-details", "Contoh Detail", "Ornamen detail halus", "detail")
    ),
    products = listOf(
        CatalogProduct("p1", "demo-bridal", "Contoh Pearl Comb", "Sisir mutiara", "bridal", listOf("bridal"), "2026-09-18"),
        CatalogProduct("p2", "demo-jewelry", "Contoh Pearl Earrings", "Anting gantung", "jewelry", listOf("jewelry"), "2026-10-08"),
        CatalogProduct("p3", "demo-details", "Contoh Bridal Hairpiece", "Hiasan rambut", "detail", listOf("detail"), "2026-10-02")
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
