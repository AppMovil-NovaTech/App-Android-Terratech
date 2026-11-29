package com.novatech.terratech.monitoring.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novatech.terratech.monitoring.application.usecase.CompareVegetationPeriod
import com.novatech.terratech.monitoring.application.usecase.GetFieldWeather
import com.novatech.terratech.monitoring.application.usecase.GetSatelliteImage
import com.novatech.terratech.monitoring.domain.entity.SatelliteImage
import com.novatech.terratech.monitoring.domain.entity.SatelliteNotFoundException
import com.novatech.terratech.monitoring.presentation.state.FieldInsightsState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Weather, satellite image and vegetation comparison for the field on screen. */
@HiltViewModel
class FieldInsightsViewModel
@Inject
constructor(
    private val getFieldWeather: GetFieldWeather,
    private val getSatelliteImage: GetSatelliteImage,
    private val compareVegetationPeriod: CompareVegetationPeriod,
) : ViewModel() {
    private val mutable = MutableStateFlow(FieldInsightsState())
    val state = mutable.asStateFlow()

    private var weatherJob: Job? = null
    private var satelliteJob: Job? = null
    private var comparisonJob: Job? = null

    /** Switches to [fieldId], cancelling the previous field's requests so their results never show here. */
    fun select(fieldId: Int?) {
        if (mutable.value.fieldId == fieldId) return
        weatherJob?.cancel()
        satelliteJob?.cancel()
        comparisonJob?.cancel()
        mutable.value = FieldInsightsState(fieldId = fieldId)
        if (fieldId != null) reload()
    }

    /** Loads weather (cache first) and the latest satellite image of the selected field. */
    fun reload() {
        loadWeather(forceRefresh = false)
        val fieldId = mutable.value.fieldId ?: return
        loadSatellite { getSatelliteImage.latest(fieldId) }
    }

    fun refreshWeather() = loadWeather(forceRefresh = true)

    fun loadSatelliteByDate(date: String) {
        val fieldId = mutable.value.fieldId ?: return
        loadSatellite { getSatelliteImage.byDate(fieldId, date) }
    }

    fun toggleSatelliteMode() {
        mutable.update { it.copy(isSatelliteView = !it.isSatelliteView) }
    }

    fun compareVegetation(dateA: String, dateB: String) {
        val fieldId = mutable.value.fieldId ?: return
        comparisonJob?.cancel()
        mutable.update { it.copy(comparisonBusy = true, comparisonError = null) }
        comparisonJob =
            viewModelScope.launch {
                val resA = getSatelliteImage.byDate(fieldId, dateA)
                val resB = getSatelliteImage.byDate(fieldId, dateB)
                if (resA.isSuccess && resB.isSuccess) {
                    val comparison = compareVegetationPeriod(resA.getOrThrow(), resB.getOrThrow())
                    mutable.update { it.copy(comparisonResult = comparison, comparisonBusy = false) }
                } else {
                    val error =
                        when (resA.exceptionOrNull() ?: resB.exceptionOrNull()) {
                            is SatelliteNotFoundException -> "SATELLITE_NOT_FOUND"
                            is IOException -> "OFFLINE"
                            else -> "UNKNOWN_ERROR"
                        }
                    mutable.update { it.copy(comparisonBusy = false, comparisonError = error) }
                }
            }
    }

    private fun loadWeather(forceRefresh: Boolean) {
        val fieldId = mutable.value.fieldId ?: return
        weatherJob?.cancel()
        mutable.update { it.copy(weatherBusy = true, weatherError = null) }
        weatherJob =
            viewModelScope.launch {
                getFieldWeather(fieldId, forceRefresh)
                    .onSuccess { weather -> mutable.update { it.copy(weather = weather, weatherBusy = false) } }
                    .onFailure { error ->
                        mutable.update { it.copy(weatherBusy = false, weatherError = error.message) }
                    }
            }
    }

    private fun loadSatellite(load: suspend () -> Result<SatelliteImage>) {
        satelliteJob?.cancel()
        mutable.update { it.copy(satelliteBusy = true, satelliteError = null) }
        satelliteJob =
            viewModelScope.launch {
                load()
                    .onSuccess { image -> mutable.update { it.copy(satelliteImage = image, satelliteBusy = false) } }
                    .onFailure { error ->
                        mutable.update { it.copy(satelliteBusy = false, satelliteError = error.message) }
                    }
            }
    }
}
