package com.novatech.terratech.monitoring.presentation.component

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.novatech.terratech.R
import com.novatech.terratech.core.presentation.component.FarmCard
import com.novatech.terratech.core.presentation.format.number
import com.novatech.terratech.monitoring.domain.entity.FertilityThresholdAlert
import com.novatech.terratech.monitoring.domain.entity.FertilityZoneThresholds
import com.novatech.terratech.monitoring.domain.entity.Reading
import com.novatech.terratech.monitoring.domain.entity.evaluateThresholds
import com.novatech.terratech.monitoring.domain.valueobject.SoilParameter
import com.novatech.terratech.ui.theme.FarmGreen
import com.novatech.terratech.ui.theme.Muted
import java.time.Instant

@Composable
fun FertilityThresholdAlertsCard(
    reading: Reading?,
    thresholds: FertilityZoneThresholds,
    now: Instant
) {
    FarmCard {
        Text(
            text = stringResource(R.string.zone_alerts_title),
            style = MaterialTheme.typography.titleMedium
        )

        when {
            reading == null -> {
                Text(
                    text = stringResource(R.string.zone_alerts_no_reading),
                    color = Muted
                )
            }

            reading.isStale(now) -> {
                Text(
                    text = stringResource(R.string.zone_alerts_stale),
                    color = Muted
                )
            }

            else -> {
                if (
                    reading.source.equals(
                        "SIMULATED",
                        ignoreCase = true
                    )
                ) {
                    Text(
                        text = stringResource(R.string.simulated),
                        color = Muted
                    )
                }

                val alerts = reading.evaluateThresholds(thresholds)

                if (alerts.isEmpty()) {
                    Text(
                        text = stringResource(R.string.zone_alerts_ok),
                        color = FarmGreen
                    )
                } else {
                    alerts.forEach { alert ->
                        val unit = alert.parameter.unit

                        Text(
                            text = stringResource(R.string.zone_alert_title, stringResource(parameterName(alert.parameter))),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFFC62828)
                        )

                        Text(
                            text = stringResource(
                                if (alert.aboveMaximum) R.string.zone_alert_above else R.string.zone_alert_below,
                                number(alert.currentValue),
                                unit,
                                number(alert.limit),
                            ),
                            color = Color(0xFFC62828)
                        )

                        Text(
                            text = stringResource(advice(alert))
                        )
                    }
                }
            }
        }
    }
}

@StringRes
private fun parameterName(parameter: SoilParameter): Int =
    when (parameter) {
        SoilParameter.MOISTURE -> R.string.moisture
        SoilParameter.NITROGEN -> R.string.nitrogen
        SoilParameter.PHOSPHORUS -> R.string.phosphorus
        SoilParameter.POTASSIUM -> R.string.potassium
    }

@StringRes
private fun advice(alert: FertilityThresholdAlert): Int =
    when (alert.parameter) {
        SoilParameter.MOISTURE ->
            if (alert.aboveMaximum) R.string.zone_advice_moisture_high else R.string.zone_advice_moisture_low
        SoilParameter.NITROGEN ->
            if (alert.aboveMaximum) R.string.zone_advice_nitrogen_high else R.string.zone_advice_nitrogen_low
        SoilParameter.PHOSPHORUS ->
            if (alert.aboveMaximum) R.string.zone_advice_phosphorus_high else R.string.zone_advice_phosphorus_low
        SoilParameter.POTASSIUM ->
            if (alert.aboveMaximum) R.string.zone_advice_potassium_high else R.string.zone_advice_potassium_low
    }
