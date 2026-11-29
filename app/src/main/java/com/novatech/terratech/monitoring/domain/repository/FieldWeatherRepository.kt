package com.novatech.terratech.monitoring.domain.repository

import com.novatech.terratech.monitoring.domain.entity.FieldWeather

interface FieldWeatherRepository {
    suspend fun getWeather(fieldId: Int, forceRefresh: Boolean = false): Result<FieldWeather>
}
