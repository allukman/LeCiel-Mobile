package com.leciel.design.feature.catalog.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leciel.design.core.common.ui.component.LeCielButton
import com.leciel.design.core.common.ui.component.LeCielButtonStyle
import com.leciel.design.core.common.ui.component.LeCielLoadingState
import com.leciel.design.core.common.ui.component.LeCielMessageState
import com.leciel.design.core.common.ui.component.LeCielProductImage
import com.leciel.design.core.common.ui.component.leCielAssetUri
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.data.model.catalog.CatalogCollection
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.CatalogGraph.ProductCatalogRoute
import com.leciel.design.feature.catalog.R
import com.leciel.design.feature.catalog.viewmodel.CollectionsUiState
import com.leciel.design.feature.catalog.viewmodel.CollectionsViewModel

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
                Text(
                    text = stringResource(R.string.catalog_collections_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = stringResource(R.string.catalog_collections_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "search", contentType = "search") {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = LeCielSpacing.screen)
                            .height(52.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(role = Role.Button, onClick = onOpenSearch)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.catalog_search_cta),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "⌕",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.45f),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            LeCielProductImage(
                imageUrl = leCielAssetUri(collection.imageKey),
                contentDescription = collection.name,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.65f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.72f)
                        )
                    )
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.88f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.catalog_collection_count, productCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF1F1D1B),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = collection.name ?: stringResource(R.string.catalog_unnamed_collection),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                collection.description?.let { description ->
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
