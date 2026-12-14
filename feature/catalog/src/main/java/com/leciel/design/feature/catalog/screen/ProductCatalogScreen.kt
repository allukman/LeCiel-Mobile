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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leciel.design.core.common.ui.component.AppTopBar
import com.leciel.design.core.common.ui.component.LeCielButton
import com.leciel.design.core.common.ui.component.LeCielButtonStyle
import com.leciel.design.core.common.ui.component.LeCielChoiceRow
import com.leciel.design.core.common.ui.component.LeCielFilterChip
import com.leciel.design.core.common.ui.component.LeCielLoadingState
import com.leciel.design.core.common.ui.component.LeCielMessageState
import com.leciel.design.core.common.ui.component.LeCielProductCard
import com.leciel.design.core.common.ui.component.LeCielSearchField
import com.leciel.design.core.common.ui.component.attr.AppTopBarAttr
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.data.model.catalog.CatalogSortOption
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.CatalogGraph.ProductCatalogRoute
import com.leciel.design.feature.catalog.R
import com.leciel.design.feature.catalog.viewmodel.ProductCatalogUiState
import com.leciel.design.feature.catalog.viewmodel.ProductCatalogViewModel

private enum class CatalogPlaceholder { Detail, Wishlist }

@Composable
internal fun ProductCatalogRouteScreen(
    navigator: Navigator,
    args: ProductCatalogRoute,
    viewModel: ProductCatalogViewModel = hiltViewModel()
) {
    LaunchedEffect(args.collectionId) {
        viewModel.applyInitialCollection(args.collectionId)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProductCatalogScreen(
        state = state,
        initialSearchFocus = args.initialSearchFocus,
        onBack = navigator::goBack,
        onRetry = viewModel::load,
        onQueryChange = viewModel::onQueryChange,
        onSelectCollection = viewModel::onSelectCollection,
        onSelectSort = viewModel::onSelectSort,
        onResetFilters = viewModel::onResetFilters
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProductCatalogScreen(
    state: ProductCatalogUiState,
    initialSearchFocus: Boolean = false,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectCollection: (String?) -> Unit,
    onSelectSort: (CatalogSortOption) -> Unit,
    onResetFilters: () -> Unit
) {
    var showSortSheet by rememberSaveable { mutableStateOf(false) }
    var placeholder by rememberSaveable { mutableStateOf<CatalogPlaceholder?>(null) }
    var selectedProductName by rememberSaveable { mutableStateOf<String?>(null) }
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(initialSearchFocus) {
        if (initialSearchFocus) {
            searchFocusRequester.requestFocus()
        }
    }

    val title = state.selectedCollection?.name ?: stringResource(R.string.catalog_screen_title)
    val sortLabel = sortOptionLabel(state.sortOption)
    val unnamedCollection = stringResource(R.string.catalog_unnamed_collection)
    val unnamedProduct = stringResource(R.string.catalog_unnamed_product)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
        ) {
            AppTopBar(
                topBarArgs = AppTopBarAttr.TopBarArgs(
                    title = title,
                    onClickBack = onBack
                ),
                centerTopBar = false
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = LeCielSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(LeCielSpacing.md)
            ) {
                item(key = "search-field", contentType = "search") {
                    LeCielSearchField(
                        query = state.query,
                        onQueryChange = onQueryChange,
                        modifier = Modifier
                            .padding(horizontal = LeCielSpacing.screen)
                            .focusRequester(searchFocusRequester),
                        label = stringResource(R.string.catalog_search_label),
                        clearLabel = stringResource(R.string.catalog_search_clear)
                    )
                }

                if (state.collections.isNotEmpty()) {
                    item(key = "filter-chips", contentType = "filters") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = LeCielSpacing.screen),
                            horizontalArrangement = Arrangement.spacedBy(LeCielSpacing.sm)
                        ) {
                            item(key = "filter-all", contentType = "chip") {
                                LeCielFilterChip(
                                    label = stringResource(R.string.catalog_all_collections),
                                    selected = state.selectedCollectionId == null,
                                    onClick = { onSelectCollection(null) }
                                )
                            }
                            items(
                                items = state.collections,
                                key = { "filter-${it.id}" },
                                contentType = { "chip" }
                            ) { collection ->
                                LeCielFilterChip(
                                    label = collection.name ?: unnamedCollection,
                                    selected = state.selectedCollectionId == collection.id,
                                    onClick = {
                                        val next = if (state.selectedCollectionId == collection.id) null else collection.id
                                        onSelectCollection(next)
                                    }
                                )
                            }
                        }
                    }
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

                    if (content.products.isEmpty()) {
                        item(key = "empty-catalog", contentType = "state") {
                            LeCielMessageState(
                                title = stringResource(R.string.catalog_empty_products_title),
                                message = stringResource(R.string.catalog_empty_products_body),
                                actionLabel = stringResource(R.string.catalog_retry),
                                onAction = onRetry
                            )
                        }
                    } else {
                        val filtered = state.filteredProducts
                        item(key = "toolbar", contentType = "toolbar") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = LeCielSpacing.screen),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.catalog_results_count, filtered.size),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LeCielButton(
                                    text = stringResource(R.string.catalog_sort_button, sortLabel),
                                    onClick = { showSortSheet = true },
                                    style = LeCielButtonStyle.Text
                                )
                            }
                        }

                        if (filtered.isEmpty()) {
                            item(key = "no-results", contentType = "state") {
                                LeCielMessageState(
                                    title = stringResource(R.string.catalog_no_results_title),
                                    message = stringResource(R.string.catalog_no_results_body),
                                    actionLabel = if (state.hasActiveFilters) stringResource(R.string.catalog_reset_filter) else null,
                                    onAction = if (state.hasActiveFilters) onResetFilters else null
                                )
                            }
                        } else {
                            items(
                                items = filtered.chunked(2),
                                key = { row -> "catalog-row-${row.first().id}" },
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
                                            val collectionName = content.collections
                                                .find { it.id == product.collectionId }
                                                ?.name ?: unnamedCollection
                                            LeCielProductCard(
                                                name = displayName,
                                                collection = collectionName,
                                                imageUrl = null,
                                                favorite = false,
                                                onClick = {
                                                    selectedProductName = displayName
                                                    placeholder = CatalogPlaceholder.Detail
                                                },
                                                onFavoriteChange = {
                                                    selectedProductName = displayName
                                                    placeholder = CatalogPlaceholder.Wishlist
                                                },
                                                modifier = Modifier.weight(1f),
                                                imageRes = catalogImage(product.imageKey)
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

    if (showSortSheet) {
        ModalBottomSheet(onDismissRequest = { showSortSheet = false }) {
            SortSheetContent(
                selected = state.sortOption,
                showNewestOption = state.hasSortableDates,
                onSelect = { option ->
                    onSelectSort(option)
                    showSortSheet = false
                }
            )
        }
    }

    placeholder?.let { current ->
        val name = selectedProductName ?: unnamedProduct
        val (dialogTitle, dialogBody) = when (current) {
            CatalogPlaceholder.Detail ->
                stringResource(R.string.catalog_detail_unavailable_title) to
                    stringResource(R.string.catalog_detail_unavailable_body, name)
            CatalogPlaceholder.Wishlist ->
                stringResource(R.string.catalog_wishlist_unavailable_title) to
                    stringResource(R.string.catalog_wishlist_unavailable_body, name)
        }
        AlertDialog(
            onDismissRequest = { placeholder = null },
            title = { Text(dialogTitle) },
            text = { Text(dialogBody) },
            confirmButton = {
                TextButton(onClick = { placeholder = null }) {
                    Text(stringResource(R.string.catalog_placeholder_close))
                }
            }
        )
    }
}

@Composable
internal fun SortSheetContent(
    selected: CatalogSortOption,
    showNewestOption: Boolean,
    onSelect: (CatalogSortOption) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LeCielSpacing.screen)
            .padding(bottom = LeCielSpacing.xl)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(LeCielSpacing.sm)
    ) {
        Text(
            text = stringResource(R.string.catalog_sort_sheet_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = LeCielSpacing.xs)
        )
        LeCielChoiceRow(
            title = stringResource(R.string.catalog_sort_name_asc),
            selected = selected == CatalogSortOption.NAME_ASC,
            onClick = { onSelect(CatalogSortOption.NAME_ASC) }
        )
        LeCielChoiceRow(
            title = stringResource(R.string.catalog_sort_name_desc),
            selected = selected == CatalogSortOption.NAME_DESC,
            onClick = { onSelect(CatalogSortOption.NAME_DESC) }
        )
        if (showNewestOption) {
            LeCielChoiceRow(
                title = stringResource(R.string.catalog_sort_newest),
                selected = selected == CatalogSortOption.NEWEST,
                onClick = { onSelect(CatalogSortOption.NEWEST) }
            )
        }
    }
}

@Composable
private fun sortOptionLabel(option: CatalogSortOption): String = when (option) {
    CatalogSortOption.NAME_ASC -> stringResource(R.string.catalog_sort_name_asc)
    CatalogSortOption.NAME_DESC -> stringResource(R.string.catalog_sort_name_desc)
    CatalogSortOption.NEWEST -> stringResource(R.string.catalog_sort_newest)
}
