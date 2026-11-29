package com.novatech.terratech.monitoring.presentation.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.novatech.terratech.core.presentation.navigation.AppNavigator
import com.novatech.terratech.monitoring.presentation.state.MonitoringState
import com.novatech.terratech.monitoring.presentation.state.forField
import com.novatech.terratech.monitoring.presentation.ui.VegetationComparisonScreen
import com.novatech.terratech.monitoring.presentation.viewmodel.FieldInsightsViewModel

fun NavGraphBuilder.vegetationComparisonDestination(
    navigator: AppNavigator,
    state: MonitoringState,
    insightsViewModel: FieldInsightsViewModel,
) {
    composable<VegetationComparisonDestination> { entry ->
        val destination = entry.toRoute<VegetationComparisonDestination>()
        val insights by insightsViewModel.state.collectAsStateWithLifecycle()
        LaunchedEffect(destination.fieldId) { insightsViewModel.select(destination.fieldId) }
        VegetationComparisonScreen(
            fieldName = state.fields.find { it.id == destination.fieldId }?.name,
            insights = insights.forField(destination.fieldId),
            onBack = { navigator.back() },
            onCompare = insightsViewModel::compareVegetation,
        )
    }
}
