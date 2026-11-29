package com.novatech.terratech

import com.novatech.terratech.monitoring.domain.entity.CombinedRecommendation
import com.novatech.terratech.monitoring.domain.entity.FieldWeather
import com.novatech.terratech.monitoring.domain.repository.FieldWeatherRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flowOf

/** Holds each field's weather call open until the test completes it. */
class FakeFieldWeatherRepository : FieldWeatherRepository {
    val pending = mutableMapOf<Int, CompletableDeferred<Unit>>()

    override fun weather(fieldId: Int) = flowOf<FieldWeather?>(null)

    override suspend fun getWeather(fieldId: Int, forceRefresh: Boolean): Result<FieldWeather> {
        pending.getOrPut(fieldId) { CompletableDeferred() }.await()
        return Result.success(
            FieldWeather(fieldId, "Field $fieldId", "", 20.0, 50.0, 5.0, 0.0, 0.0, CombinedRecommendation(false, 0, ""))
        )
    }

    fun complete(fieldId: Int) {
        pending.getOrPut(fieldId) { CompletableDeferred() }.complete(Unit)
    }
}
