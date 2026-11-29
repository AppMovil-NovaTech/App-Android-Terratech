package com.novatech.terratech

import com.novatech.terratech.monitoring.domain.entity.SatelliteImage
import com.novatech.terratech.monitoring.domain.repository.SatelliteImageRepository
import kotlinx.coroutines.flow.flowOf

/** Fails every call with [error]. */
class FakeSatelliteImageRepository(private val error: Exception) : SatelliteImageRepository {
    override fun latestImage(fieldId: Int) = flowOf<SatelliteImage?>(null)

    override suspend fun getLatestImage(fieldId: Int, forceRefresh: Boolean) =
        Result.failure<SatelliteImage>(error)

    override suspend fun getImageByDate(fieldId: Int, targetDate: String) =
        Result.failure<SatelliteImage>(error)
}
