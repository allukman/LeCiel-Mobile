package com.leciel.design.feature.consultation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.leciel.design.core.navigation.base.BaseNavGraph
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.ConsultationGraph.ConsultationRoute
import com.leciel.design.core.navigation.route.ConsultationGraph.RentalRequestRoute
import com.leciel.design.feature.consultation.screen.ConsultationRouteScreen
import com.leciel.design.feature.consultation.screen.RentalRequestRouteScreen
import javax.inject.Inject

class ConsultationNavGraphImpl @Inject constructor() : BaseNavGraph {
    override fun EntryProviderScope<NavKey>.createGraph(navigator: Navigator) {
        entry<ConsultationRoute> { args -> ConsultationRouteScreen(navigator, args) }
        entry<RentalRequestRoute> { args -> RentalRequestRouteScreen(navigator, args) }
    }
}
