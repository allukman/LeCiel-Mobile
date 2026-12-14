package com.leciel.design.feature.home.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.leciel.design.core.common.ui.component.*
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.feature.home.R
import com.leciel.design.feature.home.viewmodel.HomeUiState

private enum class HomeNotice { Search, Catalog, Detail, Wishlist, Consultation }

@Composable
internal fun HomeLandingScreen(state: HomeUiState, onRetry: () -> Unit) {
    var notice by rememberSaveable { mutableStateOf<HomeNotice?>(null) }
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    fun showNotice(value: HomeNotice, name: String? = null) {
        selectedName = name
        notice = value
    }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
            Column(Modifier.fillMaxWidth().padding(horizontal = LeCielSpacing.screen, vertical = LeCielSpacing.md)) {
                Text(stringResource(R.string.home_brand), style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.home_tagline), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = LeCielSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(LeCielSpacing.lg)
            ) {
                item(key = "search", contentType = "search") {
                    LeCielButton(stringResource(R.string.home_search), { showNotice(HomeNotice.Search) },
                        Modifier.fillMaxWidth().padding(horizontal = LeCielSpacing.screen), style = LeCielButtonStyle.Secondary)
                }
                item(key = "demo", contentType = "notice") {
                    Text(stringResource(R.string.home_demo_notice), Modifier.padding(horizontal = LeCielSpacing.screen),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (state.content == null) {
                    item(key = "initial-state", contentType = "state") {
                        if (state.loading) LeCielLoadingState(label = stringResource(R.string.home_loading))
                        else if (state.error) LeCielMessageState(stringResource(R.string.home_error_title),
                            stringResource(R.string.home_error_body), actionLabel = stringResource(R.string.home_retry),
                            onAction = onRetry, isError = true)
                    }
                }
                state.content?.let { content ->
                    if (state.loading || state.error) {
                        item(key = "update", contentType = "state") {
                            if (state.loading) LeCielLoadingState(label = stringResource(R.string.home_loading))
                            else LeCielMessageState(stringResource(R.string.home_refresh_error), stringResource(R.string.home_error_body),
                                actionLabel = stringResource(R.string.home_retry), onAction = onRetry, isError = true)
                        }
                    }
                    if (content.banner == null && content.collections.isEmpty() && content.products.isEmpty()) {
                        item(key = "empty", contentType = "state") {
                            LeCielMessageState(stringResource(R.string.home_empty_title), stringResource(R.string.home_empty_body))
                        }
                    }
                    content.banner?.let { banner ->
                        item(key = "hero", contentType = "campaign") {
                            LeCielCampaignBanner(banner.title, banner.description.orEmpty(), stringResource(R.string.home_explore),
                                { showNotice(HomeNotice.Catalog, content.collections.find { it.id == banner.collectionId }?.name) },
                                Modifier.padding(horizontal = LeCielSpacing.screen), imageRes = homeImage(banner.imageKey), imageAspectRatio = 1.3f)
                        }
                    }
                    item(key = "collections-heading", contentType = "heading") {
                        LeCielSectionHeader(stringResource(R.string.home_collections), Modifier.padding(horizontal = LeCielSpacing.screen),
                            stringResource(R.string.home_view_all), { showNotice(HomeNotice.Catalog) })
                    }
                    item(key = "collections", contentType = "collections") {
                        if (content.collections.isEmpty()) {
                            LeCielNotice(stringResource(R.string.home_collections_empty), Modifier.padding(horizontal = LeCielSpacing.screen))
                        } else LazyRow(contentPadding = PaddingValues(horizontal = LeCielSpacing.screen),
                            horizontalArrangement = Arrangement.spacedBy(LeCielSpacing.md)) {
                            items(content.collections, key = { it.id }, contentType = { "collection" }) { collection ->
                                LeCielCollectionCard(collection.name ?: stringResource(R.string.home_unnamed_collection), null,
                                    { showNotice(HomeNotice.Catalog, collection.name) },
                                    Modifier.width(LeCielSpacing.section * 5), imageRes = homeImage(collection.imageKey))
                            }
                        }
                    }
                    item(key = "products-heading", contentType = "heading") {
                        LeCielSectionHeader(stringResource(R.string.home_products), Modifier.padding(horizontal = LeCielSpacing.screen),
                            stringResource(R.string.home_view_all), { showNotice(HomeNotice.Catalog) })
                    }
                    if (content.products.isEmpty()) {
                        item(key = "products-empty", contentType = "state") {
                            LeCielNotice(stringResource(R.string.home_products_empty), Modifier.padding(horizontal = LeCielSpacing.screen))
                        }
                    }
                    items(content.products.chunked(2), key = { row -> "products-${row.first().id}" }, contentType = { "product-row" }) { row ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = LeCielSpacing.screen), horizontalArrangement = Arrangement.spacedBy(LeCielSpacing.md)) {
                            row.forEach { product ->
                                key(product.id) {
                                    LeCielProductCard(product.name ?: stringResource(R.string.home_unnamed_product),
                                        content.collections.find { it.id == product.collectionId }?.name ?: stringResource(R.string.home_unnamed_collection),
                                        null, false, { showNotice(HomeNotice.Detail, product.name) },
                                        { showNotice(HomeNotice.Wishlist, product.name) }, Modifier.weight(1f), homeImage(product.imageKey))
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                item(key = "consultation", contentType = "campaign") {
                    LeCielCampaignBanner(stringResource(R.string.home_consult_title), stringResource(R.string.home_consult_body),
                        stringResource(R.string.home_consult_action), { showNotice(HomeNotice.Consultation) },
                        Modifier.padding(horizontal = LeCielSpacing.screen))
                }
                item(key = "refresh", contentType = "action") {
                    LeCielButton(stringResource(R.string.home_refresh), onRetry, Modifier.padding(horizontal = LeCielSpacing.screen),
                        style = LeCielButtonStyle.Text, enabled = !state.loading)
                }
            }
        }
    }
    notice?.let { selected ->
        val message = when (selected) {
            HomeNotice.Search -> R.string.home_search_pending
            HomeNotice.Catalog -> R.string.home_catalog_pending
            HomeNotice.Detail -> R.string.home_detail_pending
            HomeNotice.Wishlist -> R.string.home_wishlist_pending
            HomeNotice.Consultation -> R.string.home_consult_pending
        }
        AlertDialog(onDismissRequest = { notice = null },
            title = { Text(selectedName ?: stringResource(R.string.home_pending_title)) },
            text = { Text(stringResource(message)) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text(stringResource(R.string.home_close)) } })
    }
}

internal fun homeImage(key: String?): Int? = when (key) {
    "bridal" -> R.drawable.home_editorial_bridal
    "jewelry" -> R.drawable.home_editorial_jewelry
    "detail" -> R.drawable.home_editorial_detail
    else -> null
}
