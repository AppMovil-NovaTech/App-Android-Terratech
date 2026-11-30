package com.novatech.terratech

import com.novatech.terratech.monitoring.domain.entity.Reading
import com.novatech.terratech.monitoring.domain.service.RecommendationEngine
import com.novatech.terratech.monitoring.domain.service.RecommendationTexts
import com.novatech.terratech.monitoring.domain.valueobject.RecommendationSeverity
import com.novatech.terratech.monitoring.domain.valueobject.RecommendationText
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class RecommendationEngineTest {
    private val texts =
        object : RecommendationTexts {
            override fun text(key: RecommendationText, vararg args: Any) = "$key${args.toList()}"
        }

    private fun reading(moisture: Double, nitrogen: Double = 30.0, phosphorus: Double = 20.0, potassium: Double = 40.0) =
        Reading(7, 3, Instant.EPOCH, moisture, 24.0, nitrogen, phosphorus, potassium, "SENSOR")

    @Test
    fun dryReadingAsksForIrrigationWithTheLocalizedTexts() {
        val watering = RecommendationEngine.evaluate(reading(18.0), "North", texts, minimumMoisture = 25.0).first()
        assertEquals(RecommendationSeverity.CRITICAL, watering.severity)
        assertEquals("WATERING_URGENT_TITLE[North]", watering.title)
        assertEquals("WATERING_URGENT_MESSAGE[18.0, 25.0]", watering.message)
        assertEquals("WATERING_URGENT_ACTION[North]", watering.actionSuggested)
    }

    @Test
    fun twoLowNutrientsGiveTheMultipleDeficiencyAdvice() {
        val fertilizer = RecommendationEngine.evaluate(reading(50.0, nitrogen = 10.0, phosphorus = 5.0), "North", texts)[1]
        assertEquals(RecommendationSeverity.CRITICAL, fertilizer.severity)
        assertEquals("NUTRIENTS_MULTIPLE_MESSAGE[10.0, 5.0, 40.0]", fertilizer.message)
    }
}
