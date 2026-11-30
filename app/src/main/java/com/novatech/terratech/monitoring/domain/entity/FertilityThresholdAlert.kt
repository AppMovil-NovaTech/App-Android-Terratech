package com.novatech.terratech.monitoring.domain.entity

import com.novatech.terratech.monitoring.domain.valueobject.SoilParameter

data class FertilityThresholdAlert(
    val parameter: SoilParameter,
    val currentValue: Double,
    val limit: Double,
    val aboveMaximum: Boolean,
)

fun Reading.evaluateThresholds(
    thresholds: FertilityZoneThresholds
): List<FertilityThresholdAlert> {

    val alerts = mutableListOf<FertilityThresholdAlert>()

    fun check(
        parameter: SoilParameter,
        value: Double,
        minimum: Double,
        maximum: Double,
    ) {
        if (!value.isFinite()) return

        if (value < minimum) {
            alerts.add(FertilityThresholdAlert(parameter, value, minimum, aboveMaximum = false))
        } else if (value > maximum) {
            alerts.add(FertilityThresholdAlert(parameter, value, maximum, aboveMaximum = true))
        }
    }

    check(SoilParameter.MOISTURE, moisturePercent, thresholds.moistureMin, thresholds.moistureMax)
    check(SoilParameter.NITROGEN, nitrogenPpm, thresholds.nitrogenMin, thresholds.nitrogenMax)
    check(SoilParameter.PHOSPHORUS, phosphorusPpm, thresholds.phosphorusMin, thresholds.phosphorusMax)
    check(SoilParameter.POTASSIUM, potassiumPpm, thresholds.potassiumMin, thresholds.potassiumMax)

    return alerts
}
