package com.novatech.terratech.monitoring.presentation.state

import com.novatech.terratech.monitoring.domain.entity.FieldWeather
import com.novatech.terratech.monitoring.domain.entity.SatelliteImage
import com.novatech.terratech.monitoring.domain.entity.VegetationComparison

/** Weather, satellite image and vegetation comparison of one field. */
data class FieldInsightsState(
    val fieldId: Int? = null,
    val weather: FieldWeather? = null,
    val weatherBusy: Boolean = false,
    val weatherError: String? = null,
    val satelliteImage: SatelliteImage? = null,
    val satelliteBusy: Boolean = false,
    val satelliteError: String? = null,
    val isSatelliteView: Boolean = false,
    val comparisonResult: VegetationComparison? = null,
    val comparisonBusy: Boolean = false,
    val comparisonError: String? = null,
)
