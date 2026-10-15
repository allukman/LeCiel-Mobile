package com.leciel.design.feature.home.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.leciel.design.core.navigation.base.BaseNavGraph
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.HomeGraph.HomeFetchApiRoute
import com.leciel.design.core.navigation.route.HomeGraph.HomeLandingRoute
import com.leciel.design.core.navigation.route.HomeGraph.HomeReceivedObjectRoute
import com.leciel.design.feature.home.screen.HomeFetchApiScreen
import com.leciel.design.feature.home.screen.HomeLandingScreen
import com.leciel.design.feature.home.screen.HomeReceivedObjectScreen
import javax.inject.Inject

class HomeNavGraphImpl @Inject constructor() : BaseNavGraph {
    override fun EntryProviderScope<NavKey>.createGraph(navigator: Navigator) {
        entry<HomeLandingRoute> { HomeLandingScreen(navigator) }
        entry<HomeReceivedObjectRoute> { args -> HomeReceivedObjectScreen(navigator, args) }
        entry<HomeFetchApiRoute> { HomeFetchApiScreen(navigator) }
    }
}