package com.leciel.design.feature.catalog.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leciel.design.core.common.ui.component.LeCielLoadingState
import com.leciel.design.core.common.ui.component.LeCielMessageState
import com.leciel.design.core.common.ui.component.LeCielNotice
import com.leciel.design.core.common.ui.component.LeCielProductCard
import com.leciel.design.core.common.ui.component.leCielAssetUri
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.CatalogGraph.CollectionsLandingRoute
import com.leciel.design.core.navigation.route.CatalogGraph.ProductDetailRoute
import com.leciel.design.feature.catalog.R
import com.leciel.design.feature.catalog.viewmodel.WishlistUiState
import com.leciel.design.feature.catalog.viewmodel.WishlistViewModel

@Composable
internal fun WishlistRoute(
    navigator: Navigator,
    viewModel: WishlistViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    WishlistScreen(
        state = state,
        onRetry = viewModel::loadCatalog,
        onExploreCollections = { navigator.navigate(CollectionsLandingRoute) },
        onOpenProduct = { productId -> navigator.navigate(ProductDetailRoute(productId = productId)) },
        onRemoveFavorite = viewModel::removeFavorite
    )
}

@Composable
internal fun WishlistScreen(
    state: WishlistUiState,
    onRetry: () -> Unit,
    onExploreCollections: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onRemoveFavorite: (String) -> Unit
) {
    val unnamedCollection = stringResource(R.string.catalog_unnamed_collection)
    val unnamedProduct = stringResource(R.string.catalog_unnamed_product)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LeCielSpacing.screen, vertical = LeCielSpacing.md)
            ) {
                Text(
                    text = stringResource(R.string.wishlist_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                val subtitle = if (state.savedProducts.isNotEmpty()) {
                    stringResource(R.string.wishlist_subtitle_count, state.savedProducts.size)
                } else {
                    stringResource(R.string.wishlist_subtitle_empty)
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(LeCielSpacing.md)
            ) {
                item(key = "offline-notice", contentType = "notice") {
                    LeCielNotice(
                        message = stringResource(R.string.wishlist_offline_notice),
                        modifier = Modifier.padding(horizontal = LeCielSpacing.screen)
                    )
                }

                when {
                    state.loading -> {
                        item(key = "loading", contentType = "state") {
                            LeCielLoadingState(label = stringResource(R.string.wishlist_loading))
                        }
                    }
                    state.error -> {
                        item(key = "error", contentType = "state") {
                            LeCielMessageState(
                                title = stringResource(R.string.wishlist_error_title),
                                message = stringResource(R.string.wishlist_error_body),
                                actionLabel = stringResource(R.string.catalog_retry),
                                onAction = onRetry,
                                isError = true
                            )
                        }
                    }
                    state.savedProducts.isEmpty() -> {
                        item(key = "empty", contentType = "state") {
                            LeCielMessageState(
                                title = stringResource(R.string.wishlist_empty_title),
                                message = stringResource(R.string.wishlist_empty_body),
                                actionLabel = stringResource(R.string.wishlist_explore_cta),
                                onAction = onExploreCollections
                            )
                        }
                    }
                    else -> {
                        val collections = state.catalog?.collections.orEmpty()
                        items(
                            items = state.savedProducts.chunked(2),
                            key = { row -> "wishlist-row-${row.first().id}" },
                            contentType = { "product-row" }
                        ) { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = LeCielSpacing.screen),
                                horizontalArrangement = Arrangement.spacedBy(LeCielSpacing.md)
                            ) {
                                row.forEach { product ->
                                    key(product.id) {
                                        val displayName = product.name ?: unnamedProduct
                                        val collectionName = collections
                                            .find { it.id == product.collectionId }
                                            ?.name ?: unnamedCollection
                                        LeCielProductCard(
                                            name = displayName,
                                            collection = collectionName,
                                            imageUrl = leCielAssetUri(product.imageKey),
                                            onClick = { onOpenProduct(product.id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
