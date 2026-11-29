package com.novatech.terratech.monitoring.presentation.state

import com.novatech.terratech.monitoring.domain.entity.DownloadState
import com.novatech.terratech.monitoring.domain.entity.FertilityZone
import com.novatech.terratech.monitoring.domain.entity.FertilityZoneThresholds
import com.novatech.terratech.monitoring.domain.entity.Field
import com.novatech.terratech.monitoring.domain.entity.Reading
import com.novatech.terratech.monitoring.domain.entity.Recommendation
import com.novatech.terratech.monitoring.domain.entity.Sensor
import com.novatech.terratech.monitoring.domain.valueobject.FertilityLevel
import java.time.Instant

data class MonitoringState(
    val userId: Int? = null,
    val fields: List<Field> = emptyList(),
    val sensors: List<Sensor> = emptyList(),
    val readings: List<Reading> = emptyList(),

    val fertilityZones: List<FertilityZone> = emptyList(),
    val fertilityZonesError: String? = null,
    val zoneLevels: Map<Int, FertilityLevel> = emptyMap(),

    val thresholdZoneId: Int? = null,
    val zoneThresholds: FertilityZoneThresholds? = null,
    val thresholdsBusy: Boolean = false,
    val thresholdsError: String? = null,
    val thresholdsSaved: Boolean = false,

    val recommendations: List<Recommendation> = emptyList(),
    val fieldId: Int? = null,
    val deviceId: Int? = null,
    val days: Int = 7,
    val download: DownloadState? = null,
    val busy: Boolean = false,
    val error: String? = null,
    val created: Boolean = false,
    val createdFieldId: Int? = null,
    val createdSensorId: Int? = null,
    val offline: Boolean = false,
    val now: Instant = Instant.now(),
) {
    val selectedField
        get() = fields.find { it.id == fieldId }

    val fieldSensors
        get() = sensors.filter { it.fieldId == fieldId }

    val selectedSensor
        get() = fieldSensors.find { it.id == deviceId }

    val latest
        get() = readings.maxByOrNull { it.recordedAt }

    val history
        get() = readings.filter { it.inRange(days, now) }
            .sortedBy { it.recordedAt }

    val deviceRecommendations
        get(): List<Recommendation> {
            val currentReading = latest ?: return emptyList()
            if (currentReading.deviceId != deviceId || currentReading.isStale(now) || currentReading.recordedAt.isAfter(now)) {
                return emptyList()
            }
            return recommendations.filter {
                it.deviceId == deviceId && it.readingId == currentReading.id
            }.sortedBy { it.type.ordinal }
        }
}
