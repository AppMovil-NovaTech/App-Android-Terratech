package com.novatech.terratech.monitoring.domain.entity

import com.novatech.terratech.monitoring.domain.valueobject.NpkRanges
import com.novatech.terratech.monitoring.domain.valueobject.NutrientRanges

data class FertilityZoneThresholds(
    val zoneId: Int,
    val moistureMin: Double,
    val moistureMax: Double,
    val nitrogenMin: Double,
    val nitrogenMax: Double,
    val phosphorusMin: Double,
    val phosphorusMax: Double,
    val potassiumMin: Double,
    val potassiumMax: Double
) {
    // Team decision: no "medium" nutrient band; below min is low, min..max is optimal.
    fun npkRanges(): NpkRanges? =
        try {
            NpkRanges(
                NutrientRanges(nitrogenMin, nitrogenMin, nitrogenMax),
                NutrientRanges(phosphorusMin, phosphorusMin, phosphorusMax),
                NutrientRanges(potassiumMin, potassiumMin, potassiumMax),
            )
        } catch (invalidRange: IllegalArgumentException) {
            null
        }
}
