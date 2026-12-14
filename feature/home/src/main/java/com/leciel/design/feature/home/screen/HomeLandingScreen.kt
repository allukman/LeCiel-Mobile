package com.leciel.design.feature.home.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.leciel.design.core.common.ui.component.*
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.data.model.home.HomeCollection
import com.leciel.design.core.data.model.home.HomeProduct
import com.leciel.design.feature.home.R
import com.leciel.design.feature.home.viewmodel.HomeUiState

@Composable
internal fun HomeLandingScreen(
    state: HomeUiState,
    onRetry: () -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenCollections: () -> Unit = {},
    onOpenCatalog: (String?) -> Unit = {},
    onOpenProduct: (String) -> Unit = {},
    onOpenConsultation: () -> Unit = {},
    onToggleFavorite: (String) -> Unit = {}
) {
    var selectedFilterId by rememberSaveable { mutableStateOf<String?>(null) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        ) {
            // Minimalist top brand bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LeCielSpacing.screen, vertical = LeCielSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.home_brand),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = stringResource(R.string.home_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Pill search bar matching screen reference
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
                                text = stringResource(R.string.home_search),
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

                // Refined editorial Appointment banner (rental is initiated from Product Detail)
                item(key = "appointment-banner", contentType = "campaign") {
                    EditorialAppointmentBanner(
                        onOpenAppointment = onOpenConsultation,
                        modifier = Modifier.padding(horizontal = LeCielSpacing.screen)
                    )
                }

                if (state.content == null) {
                    item(key = "initial-state", contentType = "state") {
                        if (state.loading) {
                            LeCielLoadingState(label = stringResource(R.string.home_loading))
                        } else if (state.error) {
                            LeCielMessageState(
                                title = stringResource(R.string.home_error_title),
                                message = stringResource(R.string.home_error_body),
                                actionLabel = stringResource(R.string.home_retry),
                                onAction = onRetry,
                                isError = true
                            )
                        }
                    }
                }

                state.content?.let { content ->
                    if (state.loading || state.error) {
                        item(key = "update", contentType = "state") {
                            if (state.loading) {
                                LeCielLoadingState(label = stringResource(R.string.home_loading))
                            } else {
                                LeCielMessageState(
                                    title = stringResource(R.string.home_refresh_error),
                                    message = stringResource(R.string.home_error_body),
                                    actionLabel = stringResource(R.string.home_retry),
                                    onAction = onRetry,
                                    isError = true
                                )
                            }
                        }
                    }

                    if (content.banner == null && content.collections.isEmpty() && content.products.isEmpty()) {
                        item(key = "empty", contentType = "state") {
                            LeCielMessageState(
                                title = stringResource(R.string.home_empty_title),
                                message = stringResource(R.string.home_empty_body)
                            )
                        }
                    }

                    // Horizontal pill filter tabs (Semua + Collections)
                    if (content.collections.isNotEmpty()) {
                        item(key = "pill-tabs", contentType = "filters") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = LeCielSpacing.screen),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item(key = "tab-all") {
                                    LeCielFilterChip(
                                        label = stringResource(R.string.home_all_filter),
                                        selected = selectedFilterId == null,
                                        onClick = { selectedFilterId = null }
                                    )
                                }
                                items(content.collections, key = { "tab-${it.id}" }) { collection ->
                                    LeCielFilterChip(
                                        label = collection.name ?: stringResource(R.string.home_unnamed_collection),
                                        selected = selectedFilterId == collection.id,
                                        onClick = {
                                            selectedFilterId = if (selectedFilterId == collection.id) null else collection.id
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // "Semua Koleksi" + compact horizontal category cards (like All Categories in reference)
                    item(key = "collections-heading", contentType = "heading") {
                        LeCielSectionHeader(
                            title = stringResource(R.string.home_collections),
                            modifier = Modifier.padding(horizontal = LeCielSpacing.screen),
                            actionLabel = stringResource(R.string.home_view_all),
                            onAction = onOpenCollections
                        )
                    }

                    item(key = "collections", contentType = "collections") {
                        if (content.collections.isEmpty()) {
                            LeCielNotice(
                                message = stringResource(R.string.home_collections_empty),
                                modifier = Modifier.padding(horizontal = LeCielSpacing.screen)
                            )
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = LeCielSpacing.screen),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(content.collections, key = { it.id }, contentType = { "collection" }) { collection ->
                                    CompactCategoryCard(
                                        collection = collection,
                                        productCount = content.products.count { it.collectionId == collection.id },
                                        onClick = { onOpenCatalog(collection.id) }
                                    )
                                }
                            }
                        }
                    }

                    // Showcase editorial product cards
                    val visibleProducts = if (selectedFilterId == null) {
                        content.products
                    } else {
                        content.products.filter { it.collectionId == selectedFilterId }
                    }

                    item(key = "products-heading", contentType = "heading") {
                        LeCielSectionHeader(
                            title = stringResource(R.string.home_products),
                            modifier = Modifier.padding(horizontal = LeCielSpacing.screen),
                            actionLabel = stringResource(R.string.home_view_all),
                            onAction = { onOpenCatalog(selectedFilterId) }
                        )
                    }

                    if (visibleProducts.isEmpty()) {
                        item(key = "products-empty", contentType = "state") {
                            LeCielNotice(
                                message = stringResource(R.string.home_products_empty),
                                modifier = Modifier.padding(horizontal = LeCielSpacing.screen)
                            )
                        }
                    } else {
                        items(visibleProducts, key = { "showcase-${it.id}" }, contentType = { "showcase" }) { product ->
                            val collectionName = content.collections
                                .find { it.id == product.collectionId }
                                ?.name ?: stringResource(R.string.home_unnamed_collection)
                            EditorialShowcaseCard(
                                product = product,
                                collectionName = collectionName,
                                isWishlisted = product.id in state.favoriteIds,
                                onOpenProduct = { onOpenProduct(product.id) },
                                onOpenCollection = { onOpenCatalog(product.collectionId) },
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
private fun EditorialAppointmentBanner(
    onOpenAppointment: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onOpenAppointment,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            LeCielProductImage(
                imageUrl = leCielAssetUri("dikala_3.jpg"),
                contentDescription = stringResource(R.string.home_appointment_title),
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xE6221C18),
                            0.65f to Color(0xBD221C18),
                            1.0f to Color(0x66221C18)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.home_appointment_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE5D2BE)
                    )
                    Text(
                        text = stringResource(R.string.home_appointment_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.home_appointment_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.clip(RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.home_appointment_cta),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "→",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactCategoryCard(
    collection: HomeCollection,
    productCount: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.width(214.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LeCielProductImage(
                imageUrl = leCielAssetUri(collection.imageKey),
                contentDescription = collection.name,
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = collection.name ?: stringResource(R.string.home_unnamed_collection),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (productCount > 0) "$productCount pilihan" else stringResource(R.string.home_explore),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EditorialShowcaseCard(
    product: HomeProduct,
    collectionName: String,
    isWishlisted: Boolean,
    onOpenProduct: () -> Unit,
    onOpenCollection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayName = product.name ?: stringResource(R.string.home_unnamed_product)
    Card(
        onClick = onOpenProduct,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.12f),
        shape = RoundedCornerShape(26.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            LeCielProductImage(
                imageUrl = leCielAssetUri(product.imageKey),
                contentDescription = displayName,
                modifier = Modifier.fillMaxSize()
            )

            // Soft bottom gradient for readability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.45f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.62f)
                        )
                    )
            )

            if (isWishlisted) {
                LeCielWishlistBadge(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                )
            }

            // Frosted bottom info + action pill bar matching reference
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0x99241E1A),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = collectionName,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(role = Role.Button, onClick = onOpenCollection)
                        ) {
                            Text(
                                text = stringResource(R.string.home_collection_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(role = Role.Button, onClick = onOpenProduct)
                        ) {
                            Text(
                                text = stringResource(R.string.home_detail_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
