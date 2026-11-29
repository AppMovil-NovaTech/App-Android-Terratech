package com.novatech.terratech.monitoring.application.usecase

import com.novatech.terratech.monitoring.domain.entity.FieldWeather
import com.novatech.terratech.monitoring.domain.repository.FieldWeatherRepository

class GetFieldWeather(
    private val repository: FieldWeatherRepository,
) {
    suspend operator fun invoke(fieldId: Int, forceRefresh: Boolean = false): Result<FieldWeather> =
        repository.getWeather(fieldId, forceRefresh)
}
