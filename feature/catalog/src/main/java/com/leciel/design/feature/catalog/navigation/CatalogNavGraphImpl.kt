package com.leciel.design.feature.catalog.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.leciel.design.core.navigation.base.BaseNavGraph
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.CatalogGraph.CollectionsLandingRoute
import com.leciel.design.core.navigation.route.CatalogGraph.ProductCatalogRoute
import com.leciel.design.core.navigation.route.CatalogGraph.ProductDetailRoute
import com.leciel.design.core.navigation.route.CatalogGraph.WishlistLandingRoute
import com.leciel.design.feature.catalog.screen.CollectionsRoute
import com.leciel.design.feature.catalog.screen.ProductCatalogRouteScreen
import com.leciel.design.feature.catalog.screen.ProductDetailRouteScreen
import com.leciel.design.feature.catalog.screen.WishlistRoute
import javax.inject.Inject

class CatalogNavGraphImpl @Inject constructor() : BaseNavGraph {
    override fun EntryProviderScope<NavKey>.createGraph(navigator: Navigator) {
        entry<CollectionsLandingRoute> { CollectionsRoute(navigator) }
        entry<WishlistLandingRoute> { WishlistRoute(navigator) }
        entry<ProductCatalogRoute> { args -> ProductCatalogRouteScreen(navigator, args) }
        entry<ProductDetailRoute> { args -> ProductDetailRouteScreen(navigator, args) }
    }
}
