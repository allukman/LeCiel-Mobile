package com.leciel.design.feature.catalog.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leciel.design.core.common.ui.component.LeCielButton
import com.leciel.design.core.common.ui.component.LeCielButtonStyle
import com.leciel.design.core.common.ui.component.LeCielLoadingState
import com.leciel.design.core.common.ui.component.LeCielMessageState
import com.leciel.design.core.common.ui.component.LeCielProductImage
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.data.model.catalog.CatalogCollection
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.CatalogGraph.ProductCatalogRoute
import com.leciel.design.feature.catalog.R
import com.leciel.design.feature.catalog.viewmodel.CollectionsUiState
import com.leciel.design.feature.catalog.viewmodel.CollectionsViewModel
import androidx.compose.foundation.layout.aspectRatio

@Composable
internal fun CollectionsRoute(
    navigator: Navigator,
    viewModel: CollectionsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CollectionsScreen(
        state = state,
        onRetry = viewModel::load,
        onOpenSearch = { navigator.navigate(ProductCatalogRoute(initialSearchFocus = true)) },
        onOpenAllProducts = { navigator.navigate(ProductCatalogRoute()) },
        onOpenCollection = { collectionId -> navigator.navigate(ProductCatalogRoute(collectionId = collectionId)) }
    )
}

@Composable
internal fun CollectionsScreen(
    state: CollectionsUiState,
    onRetry: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAllProducts: () -> Unit,
    onOpenCollection: (String) -> Unit
) {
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
                Text(stringResource(R.string.catalog_collections_title), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.catalog_collections_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = LeCielSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(LeCielSpacing.md)
            ) {
                item(key = "search", contentType = "search") {
                    LeCielButton(
                        text = stringResource(R.string.catalog_search_cta),
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = LeCielSpacing.screen),
                        style = LeCielButtonStyle.Secondary
                    )
                }

                item(key = "demo-notice", contentType = "notice") {
                    Text(
                        text = stringResource(R.string.catalog_demo_notice),
                        modifier = Modifier.padding(horizontal = LeCielSpacing.screen),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (state.content == null) {
                    item(key = "initial-state", contentType = "state") {
                        if (state.loading) {
                            LeCielLoadingState(label = stringResource(R.string.catalog_loading))
                        } else if (state.error) {
                            LeCielMessageState(
                                title = stringResource(R.string.catalog_error_title),
                                message = stringResource(R.string.catalog_error_body),
                                actionLabel = stringResource(R.string.catalog_retry),
                                onAction = onRetry,
                                isError = true
                            )
                        }
                    }
                }

                state.content?.let { content ->
                    if (state.loading || state.error) {
                        item(key = "refresh-state", contentType = "state") {
                            if (state.loading) {
                                LeCielLoadingState(label = stringResource(R.string.catalog_loading))
                            } else {
                                LeCielMessageState(
                                    title = stringResource(R.string.catalog_refresh_error),
                                    message = stringResource(R.string.catalog_error_body),
                                    actionLabel = stringResource(R.string.catalog_retry),
                                    onAction = onRetry,
                                    isError = true
                                )
                            }
                        }
                    }

                    if (content.collections.isEmpty()) {
                        item(key = "empty-collections", contentType = "state") {
                            LeCielMessageState(
                                title = stringResource(R.string.catalog_empty_collections_title),
                                message = stringResource(R.string.catalog_empty_collections_body),
                                actionLabel = stringResource(R.string.catalog_retry),
                                onAction = onRetry
                            )
                        }
                    } else {
                        item(key = "all-products", contentType = "action") {
                            LeCielButton(
                                text = stringResource(R.string.catalog_view_all_products),
                                onClick = onOpenAllProducts,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = LeCielSpacing.screen),
                                style = LeCielButtonStyle.Primary
                            )
                        }

                        items(
                            items = content.collections,
                            key = { it.id },
                            contentType = { "collection-card" }
                        ) { collection ->
                            val productCount = content.products.count { it.collectionId == collection.id }
                            CollectionListItem(
                                collection = collection,
                                productCount = productCount,
                                onClick = { onOpenCollection(collection.id) },
                                modifier = Modifier.padding(horizontal = LeCielSpacing.screen)
                            )
                        }
                    }

                    item(key = "refresh-action", contentType = "action") {
                        LeCielButton(
                            text = stringResource(R.string.catalog_refresh),
                            onClick = onRetry,
                            modifier = Modifier.padding(horizontal = LeCielSpacing.screen),
                            style = LeCielButtonStyle.Text
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionListItem(
    collection: CatalogCollection,
    productCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small
    ) {
        LeCielProductImage(
            imageUrl = null,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.6f),
            imageRes = catalogImage(collection.imageKey)
        )
        Column(
            modifier = Modifier.padding(LeCielSpacing.md),
            verticalArrangement = Arrangement.spacedBy(LeCielSpacing.xs)
        ) {
            Text(
                text = collection.name ?: stringResource(R.string.catalog_unnamed_collection),
                style = MaterialTheme.typography.headlineSmall
            )
            collection.description?.let { description ->
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = stringResource(R.string.catalog_collection_count, productCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
