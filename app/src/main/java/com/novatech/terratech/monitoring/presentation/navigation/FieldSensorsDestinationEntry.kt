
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
import com.novatech.terratech.monitoring.presentation.ui.SensorsScreen
import com.novatech.terratech.monitoring.presentation.viewmodel.FieldInsightsViewModel

fun NavGraphBuilder.fieldSensorsDestination(
    navigator: AppNavigator,
    state: MonitoringState,
    actions: MonitoringNavigationActions,
    insightsViewModel: FieldInsightsViewModel,
) {
    composable<FieldSensorsDestination> { entry ->
        val destination = entry.toRoute<FieldSensorsDestination>()
        val insights by insightsViewModel.state.collectAsStateWithLifecycle()
        LaunchedEffect(destination.fieldId) { insightsViewModel.select(destination.fieldId) }

        LaunchedEffect(destination.fieldId, state.fields) {
            if (state.fieldId != destination.fieldId) {
                actions.selectField(destination.fieldId)
            }
        }

        SensorsScreen(
            state = state.forField(destination.fieldId),
            insights = insights.forField(destination.fieldId),

            onChoose = { deviceId ->
                navigator.sensor(deviceId)
            },
            onRegister = {
                navigator.registerSensor(destination.fieldId)
            },

            // US18: acciones para configurar los umbrales
            onLoadZoneThresholds = actions.loadZoneThresholds,
            onSaveZoneThresholds = actions.saveZoneThresholds,
            onResetZoneThresholds = actions.resetZoneThresholds,
            onCloseZoneThresholds = actions.closeZoneThresholds,

            // Acciones de clima e imágenes satelitales
            onRefreshWeather = insightsViewModel::refreshWeather,
            onSelectSatelliteDate = insightsViewModel::loadSatelliteByDate,
            onToggleSatelliteMode = insightsViewModel::toggleSatelliteMode,
            onCompareVegetation = {
                navigator.vegetationComparison(destination.fieldId)
            },
        )
    }
}
