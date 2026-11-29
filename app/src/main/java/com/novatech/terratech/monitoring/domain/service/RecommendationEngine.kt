package com.novatech.terratech.monitoring.domain.service

import com.novatech.terratech.monitoring.domain.entity.Reading
import com.novatech.terratech.monitoring.domain.entity.Recommendation
import com.novatech.terratech.monitoring.domain.valueobject.RecommendationSeverity
import com.novatech.terratech.monitoring.domain.valueobject.RecommendationText
import com.novatech.terratech.monitoring.domain.valueobject.RecommendationType

object RecommendationEngine {
    fun evaluate(
        reading: Reading,
        zoneName: String,
        texts: RecommendationTexts,
        minimumMoisture: Double = 30.0,
        maximumMoisture: Double = 80.0,
    ): List<Recommendation> =
        listOfNotNull(
            evaluateWatering(reading, zoneName, texts, minimumMoisture, maximumMoisture),
            evaluateFertilizer(reading, zoneName, texts),
        )
}

private fun recommendation(
    reading: Reading,
    type: RecommendationType,
    severity: RecommendationSeverity,
    title: String,
    message: String,
    action: String,
) = Recommendation(
    deviceId = reading.deviceId,
    readingId = reading.id,
    type = type,
    severity = severity,
    title = title,
    message = message,
    actionSuggested = action,
    createdAt = reading.recordedAt
)

private fun evaluateWatering(
    reading: Reading,
    zoneName: String,
    texts: RecommendationTexts,
    minThreshold: Double,
    maxThreshold: Double,
): Recommendation? {
    val moisture = reading.moisturePercent
    val watering = RecommendationType.WATERING

    return when {
        moisture < minThreshold ->
            recommendation(
                reading, watering, RecommendationSeverity.CRITICAL,
                texts.text(RecommendationText.WATERING_URGENT_TITLE, zoneName),
                texts.text(RecommendationText.WATERING_URGENT_MESSAGE, moisture, minThreshold),
                texts.text(RecommendationText.WATERING_URGENT_ACTION, zoneName),
            )
        moisture > maxThreshold ->
            recommendation(
                reading, watering, RecommendationSeverity.WARNING,
                texts.text(RecommendationText.WATERING_SUSPEND_TITLE, zoneName),
                texts.text(RecommendationText.WATERING_SUSPEND_MESSAGE, moisture, maxThreshold),
                texts.text(RecommendationText.WATERING_SUSPEND_ACTION),
            )
        else ->
            recommendation(
                reading, watering, RecommendationSeverity.INFO,
                texts.text(RecommendationText.WATERING_OPTIMAL_TITLE),
                texts.text(RecommendationText.WATERING_OPTIMAL_MESSAGE, zoneName, moisture, minThreshold, maxThreshold),
                texts.text(RecommendationText.WATERING_OPTIMAL_ACTION),
            )
    }
}

private fun evaluateFertilizer(
    reading: Reading,
    zoneName: String,
    texts: RecommendationTexts,
): Recommendation? {
    val n = reading.nitrogenPpm
    val p = reading.phosphorusPpm
    val k = reading.potassiumPpm

    val lowN = n < 20.0
    val lowP = p < 15.0
    val lowK = k < 30.0
    val fertilizer = RecommendationType.FERTILIZER

    return when {
        (lowN && lowP) || (lowN && lowK) || (lowP && lowK) ->
            recommendation(
                reading, fertilizer, RecommendationSeverity.CRITICAL,
                texts.text(RecommendationText.NUTRIENTS_MULTIPLE_TITLE, zoneName),
                texts.text(RecommendationText.NUTRIENTS_MULTIPLE_MESSAGE, n, p, k),
                texts.text(RecommendationText.NUTRIENTS_MULTIPLE_ACTION),
            )
        lowN ->
            recommendation(
                reading, fertilizer, RecommendationSeverity.WARNING,
                texts.text(RecommendationText.NITROGEN_LOW_TITLE, zoneName),
                texts.text(RecommendationText.NITROGEN_LOW_MESSAGE, n),
                texts.text(RecommendationText.NITROGEN_LOW_ACTION, zoneName),
            )
        lowP ->
            recommendation(
                reading, fertilizer, RecommendationSeverity.WARNING,
                texts.text(RecommendationText.PHOSPHORUS_LOW_TITLE, zoneName),
                texts.text(RecommendationText.PHOSPHORUS_LOW_MESSAGE, p),
                texts.text(RecommendationText.PHOSPHORUS_LOW_ACTION),
            )
        lowK ->
            recommendation(
                reading, fertilizer, RecommendationSeverity.WARNING,
                texts.text(RecommendationText.POTASSIUM_LOW_TITLE, zoneName),
                texts.text(RecommendationText.POTASSIUM_LOW_MESSAGE, k),
                texts.text(RecommendationText.POTASSIUM_LOW_ACTION),
            )
        else ->
            recommendation(
                reading, fertilizer, RecommendationSeverity.INFO,
                texts.text(RecommendationText.NUTRIENTS_OK_TITLE, zoneName),
                texts.text(RecommendationText.NUTRIENTS_OK_MESSAGE, n, p, k),
                texts.text(RecommendationText.NUTRIENTS_OK_ACTION),
            )
    }
}
