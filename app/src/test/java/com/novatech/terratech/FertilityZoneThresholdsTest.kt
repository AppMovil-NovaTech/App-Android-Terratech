package com.novatech.terratech

import com.novatech.terratech.monitoring.domain.entity.FertilityZoneThresholds
import com.novatech.terratech.monitoring.domain.entity.Reading
import com.novatech.terratech.monitoring.domain.valueobject.FertilityLevel
import com.novatech.terratech.monitoring.domain.valueobject.evaluateReadingFertility
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FertilityZoneThresholdsTest {
    private val thresholds = FertilityZoneThresholds(1, 25.0, 75.0, 20.0, 40.0, 15.0, 30.0, 30.0, 50.0)
    private val now = Instant.parse("2026-11-29T12:00:00Z")

    private fun levelFor(moisture: Double, nitrogen: Double, phosphorus: Double, potassium: Double) =
        evaluateReadingFertility(
            Reading(1, 11, now.minusSeconds(60), moisture, 22.0, nitrogen, phosphorus, potassium, "SENSOR"),
            now,
            thresholds.npkRanges(),
        )

    @Test
    fun nutrientsInsideMinMaxAreOptimal() {
        assertEquals(FertilityLevel.OPTIMAL, levelFor(70.0, 30.0, 20.0, 40.0))
    }

    @Test
    fun nutrientBelowMinIsCritical() {
        assertEquals(FertilityLevel.CRITICAL, levelFor(70.0, 19.9, 20.0, 40.0))
    }

    @Test
    fun moderateComesOnlyFromMoisture() {
        assertEquals(FertilityLevel.MODERATE, levelFor(45.0, 30.0, 20.0, 40.0))
    }

    @Test
    fun invalidThresholdsLeaveZoneUnclassified() {
        assertNull(thresholds.copy(nitrogenMin = 50.0).npkRanges())
    }
}
