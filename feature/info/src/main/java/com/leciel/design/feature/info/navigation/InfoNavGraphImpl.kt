package com.leciel.design.feature.info.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.leciel.design.core.navigation.base.BaseNavGraph
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.InfoGraph.InfoLandingRoute
import com.leciel.design.feature.info.screen.InfoLandingScreen
import javax.inject.Inject

class InfoNavGraphImpl @Inject constructor() : BaseNavGraph {
    override fun EntryProviderScope<NavKey>.createGraph(navigator: Navigator) {
        entry<InfoLandingRoute> { InfoLandingScreen() }
    }
}