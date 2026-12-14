package com.leciel.design.feature.catalog.screen

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leciel.design.core.common.R as CommonR
import com.leciel.design.core.common.ui.component.LeCielButton
import com.leciel.design.core.common.ui.component.LeCielFavoriteButton
import com.leciel.design.core.common.ui.component.LeCielLoadingState
import com.leciel.design.core.common.ui.component.LeCielMessageState
import com.leciel.design.core.common.ui.component.LeCielProductCard
import com.leciel.design.core.common.ui.component.LeCielProductImage
import com.leciel.design.core.common.ui.component.LeCielSectionHeader
import com.leciel.design.core.common.ui.component.LeCielWishlistActiveColor
import com.leciel.design.core.common.ui.component.leCielAssetUri
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.CatalogGraph.ProductCatalogRoute
import com.leciel.design.core.navigation.route.CatalogGraph.ProductDetailRoute
import com.leciel.design.feature.catalog.R
import com.leciel.design.feature.catalog.viewmodel.ProductDetailUiState
import com.leciel.design.feature.catalog.viewmodel.ProductDetailViewModel

@Composable
internal fun ProductDetailRouteScreen(
    navigator: Navigator,
    args: ProductDetailRoute,
    viewModel: ProductDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(args.productId) {
        viewModel.load(args.productId)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProductDetailScreen(
        state = state,
        onBack = navigator::goBack,
        onRetry = viewModel::retry,
        onOpenCollection = { collectionId ->
            navigator.navigate(ProductCatalogRoute(collectionId = collectionId))
        },
        onOpenRelatedProduct = { productId ->
            navigator.navigate(ProductDetailRoute(productId = productId))
        },
        onToggleFavorite = viewModel::toggleFavorite
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProductDetailScreen(
    state: ProductDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenCollection: (String) -> Unit,
    onOpenRelatedProduct: (String) -> Unit,
    onToggleFavorite: (String) -> Unit = {}
) {
    var consultProductName by rememberSaveable { mutableStateOf<String?>(null) }
    var viewerStartPage by rememberSaveable { mutableStateOf<Int?>(null) }

    val context = LocalContext.current
    val addedToast = stringResource(R.string.wishlist_added_toast)
    val removedToast = stringResource(R.string.wishlist_removed_toast)
    val unnamedProduct = stringResource(R.string.catalog_unnamed_product)
    val unnamedCollection = stringResource(R.string.catalog_unnamed_collection)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        ) {
            when {
                state.loading && state.detail == null -> {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LeCielLoadingState(label = stringResource(R.string.detail_loading))
                    }
                }
                state.notFound -> {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LeCielMessageState(
                            title = stringResource(R.string.detail_not_found_title),
                            message = stringResource(R.string.detail_not_found_body),
                            actionLabel = stringResource(R.string.detail_back_action),
                            onAction = onBack
                        )
                    }
                }
                state.error && state.detail == null -> {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LeCielMessageState(
                            title = stringResource(R.string.detail_error_title),
                            message = stringResource(R.string.detail_error_body),
                            actionLabel = stringResource(R.string.catalog_retry),
                            onAction = onRetry,
                            isError = true
                        )
                    }
                }
                state.detail != null -> {
                    val detail = state.detail
                    val product = detail.product
                    val displayName = product.name ?: unnamedProduct
                    val collectionName = detail.collection?.name ?: unnamedCollection
                    val galleryKeys = product.galleryImageKeys

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(top = 8.dp, bottom = LeCielSpacing.xl),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Rounded hero gallery card with floating circular Back button (Screen 3 reference)
                        item(key = "gallery", contentType = "gallery") {
                            ProductHeroGallery(
                                galleryKeys = galleryKeys,
                                productName = displayName,
                                onBack = onBack,
                                onOpenViewer = { page -> viewerStartPage = page }
                            )
                        }

                        // Collection badge + Title + Description
                        item(key = "header", contentType = "header") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = LeCielSpacing.screen),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val collectionId = detail.collection?.id
                                Text(
                                    text = collectionName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = if (collectionId != null) {
                                        Modifier.clickable(role = Role.Button) { onOpenCollection(collectionId) }
                                    } else Modifier
                                )
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = product.description ?: stringResource(R.string.detail_description_empty),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Pill style tags (inspired by Size / Style pills in Screen 3 reference)
                        if (product.tags.isNotEmpty()) {
                            item(key = "tags", contentType = "tags") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = LeCielSpacing.screen),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.detail_tags_heading),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        product.tags.forEachIndexed { index, tag ->
                                            val highlight = index == 0
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (highlight) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = tag.replaceFirstChar { it.uppercase() },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (highlight) MaterialTheme.colorScheme.onPrimary
                                                    else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (product.attributes.isNotEmpty()) {
                            item(key = "attributes", contentType = "attributes") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = LeCielSpacing.screen),
                                    verticalArrangement = Arrangement.spacedBy(LeCielSpacing.sm)
                                ) {
                                    Text(
                                        text = stringResource(R.string.detail_attributes_heading),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    product.attributes.forEach { (attrKey, attrValue) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = attrKey,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = attrValue,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    }
                                }
                            }
                        }

                        if (detail.relatedProducts.isNotEmpty()) {
                            item(key = "related-heading", contentType = "heading") {
                                LeCielSectionHeader(
                                    title = stringResource(R.string.detail_related_heading),
                                    modifier = Modifier.padding(horizontal = LeCielSpacing.screen)
                                )
                            }
                            item(key = "related-list", contentType = "related") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = LeCielSpacing.screen),
                                    horizontalArrangement = Arrangement.spacedBy(LeCielSpacing.md)
                                ) {
                                    items(
                                        items = detail.relatedProducts,
                                        key = { it.id },
                                        contentType = { "related-card" }
                                    ) { related ->
                                        val relatedName = related.name ?: unnamedProduct
                                        LeCielProductCard(
                                            name = relatedName,
                                            collection = collectionName,
                                            imageUrl = leCielAssetUri(related.imageKey),
                                            favorite = related.id in state.favoriteIds,
                                            onClick = { onOpenRelatedProduct(related.id) },
                                            modifier = Modifier.width(172.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Reference Screen 3 Bottom Bar: circular icon button + wide taupe pill CTA
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                                .padding(horizontal = LeCielSpacing.screen, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val isFavorite = product.id in state.favoriteIds
                            Surface(
                                shape = CircleShape,
                                color = if (isFavorite) LeCielWishlistActiveColor.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (isFavorite) BorderStroke(1.dp, LeCielWishlistActiveColor.copy(alpha = 0.4f))
                                else null,
                                modifier = Modifier.size(54.dp)
                            ) {
                                LeCielFavoriteButton(
                                    favorite = isFavorite,
                                    onFavoriteChange = {
                                        onToggleFavorite(product.id)
                                        Toast.makeText(
                                            context,
                                            if (isFavorite) removedToast else addedToast,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }
                            LeCielButton(
                                text = stringResource(R.string.detail_consult_cta),
                                onClick = { consultProductName = displayName },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                            )
                        }
                    }

                    viewerStartPage?.let { initialPage ->
                        if (galleryKeys.isNotEmpty()) {
                            FullScreenGalleryDialog(
                                galleryKeys = galleryKeys,
                                initialPage = initialPage.coerceIn(0, galleryKeys.lastIndex),
                                productName = displayName,
                                onDismiss = { viewerStartPage = null }
                            )
                        }
                    }
                }
            }
        }
    }

    consultProductName?.let { name ->
        AlertDialog(
            onDismissRequest = { consultProductName = null },
            title = { Text(stringResource(R.string.detail_consult_unavailable_title)) },
            text = { Text(stringResource(R.string.detail_consult_unavailable_body, name)) },
            confirmButton = {
                TextButton(onClick = { consultProductName = null }) {
                    Text(stringResource(R.string.catalog_placeholder_close))
                }
            }
        )
    }
}

@Composable
private fun ProductHeroGallery(
    galleryKeys: List<String>,
    productName: String,
    onBack: () -> Unit,
    onOpenViewer: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.95f)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            if (galleryKeys.isEmpty()) {
                LeCielProductImage(
                    imageUrl = null,
                    contentDescription = productName,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                val pagerState = rememberPagerState(pageCount = { galleryKeys.size })
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    LeCielProductImage(
                        imageUrl = leCielAssetUri(galleryKeys[page]),
                        contentDescription = productName,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { onOpenViewer(page) }
                    )
                }

                // Bottom-center translucent pill zoom hint / counter
                if (galleryKeys.size > 1) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp),
                        shape = RoundedCornerShape(50),
                        color = Color(0x88241E1A),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeat(galleryKeys.size) { index ->
                                val active = index == pagerState.currentPage
                                Box(
                                    modifier = Modifier
                                        .size(if (active) 7.dp else 5.dp)
                                        .clip(CircleShape)
                                        .background(if (active) Color.White else Color.White.copy(alpha = 0.45f))
                                )
                            }
                            Text(
                                text = stringResource(R.string.detail_photo_counter, pagerState.currentPage + 1, galleryKeys.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Floating translucent circular Back button at top-left (matching Screen 3 reference)
            Surface(
                shape = CircleShape,
                color = Color(0x80241E1A),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onBack)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = ImageVector.vectorResource(CommonR.drawable.ic_back),
                        contentDescription = stringResource(R.string.detail_back_action),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FullScreenGalleryDialog(
    galleryKeys: List<String>,
    initialPage: Int,
    productName: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { galleryKeys.size })
        var scale by remember { mutableFloatStateOf(1f) }

        LaunchedEffect(pagerState.currentPage) {
            scale = 1f
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {
            Box(Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(page) {
                                detectTransformGestures { _, _, zoom, _ ->
                                    scale = (scale * zoom).coerceIn(1f, 3f)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        LeCielProductImage(
                            imageUrl = leCielAssetUri(galleryKeys[page]),
                            contentDescription = productName,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.9f)
                                .graphicsLayer(scaleX = scale, scaleY = scale)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .padding(LeCielSpacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.detail_photo_counter, pagerState.currentPage + 1, galleryKeys.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(LeCielSpacing.sm)) {
                        if (scale > 1.05f) {
                            TextButton(onClick = { scale = 1f }) {
                                Text(stringResource(R.string.detail_viewer_zoom_reset), color = Color.White)
                            }
                        }
                        TextButton(onClick = onDismiss) {
                            Text(stringResource(R.string.detail_viewer_close), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
