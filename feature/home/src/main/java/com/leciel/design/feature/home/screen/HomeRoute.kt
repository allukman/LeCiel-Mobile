package com.leciel.design.feature.home.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.CatalogGraph.CollectionsLandingRoute
import com.leciel.design.core.navigation.route.CatalogGraph.ProductCatalogRoute
import com.leciel.design.core.navigation.route.CatalogGraph.ProductDetailRoute
import com.leciel.design.core.navigation.route.ConsultationGraph.ConsultationRoute
import com.leciel.design.feature.home.viewmodel.HomeViewModel

@Composable
internal fun HomeRoute(
    navigator: Navigator,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeLandingScreen(
        state = state,
        onRetry = viewModel::load,
        onOpenSearch = { navigator.navigate(ProductCatalogRoute(initialSearchFocus = true)) },
        onOpenCollections = { navigator.navigate(CollectionsLandingRoute) },
        onOpenCatalog = { collectionId -> navigator.navigate(ProductCatalogRoute(collectionId = collectionId)) },
        onOpenProduct = { productId -> navigator.navigate(ProductDetailRoute(productId = productId)) },
        onOpenConsultation = { navigator.navigate(ConsultationRoute()) },
        onToggleFavorite = viewModel::toggleFavorite
    )
}
