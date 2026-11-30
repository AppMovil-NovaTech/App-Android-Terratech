
package com.novatech.terratech.monitoring.presentation.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.novatech.terratech.R
import com.novatech.terratech.core.presentation.component.FarmCard
import com.novatech.terratech.core.presentation.component.PrimaryButton
import com.novatech.terratech.core.presentation.format.errorText
import com.novatech.terratech.monitoring.domain.entity.FertilityZoneThresholds

@Composable
fun FertilityZoneThresholdsContent(
    thresholds: FertilityZoneThresholds,
    busy: Boolean,
    error: String?,
    saved: Boolean,
    onSave: (FertilityZoneThresholds) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit
) {
    var moistureMin by remember(thresholds) {
        mutableStateOf(thresholds.moistureMin.toString())
    }
    var moistureMax by remember(thresholds) {
        mutableStateOf(thresholds.moistureMax.toString())
    }
    var nitrogenMin by remember(thresholds) {
        mutableStateOf(thresholds.nitrogenMin.toString())
    }
    var nitrogenMax by remember(thresholds) {
        mutableStateOf(thresholds.nitrogenMax.toString())
    }
    var phosphorusMin by remember(thresholds) {
        mutableStateOf(thresholds.phosphorusMin.toString())
    }
    var phosphorusMax by remember(thresholds) {
        mutableStateOf(thresholds.phosphorusMax.toString())
    }
    var potassiumMin by remember(thresholds) {
        mutableStateOf(thresholds.potassiumMin.toString())
    }
    var potassiumMax by remember(thresholds) {
        mutableStateOf(thresholds.potassiumMax.toString())
    }

    var validationError by remember(thresholds) {
        mutableStateOf<Int?>(null)
    }

    FarmCard {
        Text(
            text = stringResource(R.string.zone_thresholds_title),
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = stringResource(R.string.threshold_section, stringResource(R.string.moisture), "%"),
            style = MaterialTheme.typography.titleSmall
        )

        ThresholdNumberField(
            stringResource(R.string.threshold_minimum, stringResource(R.string.moisture)),
            moistureMin,
            { moistureMin = it; validationError = null }
        )
        ThresholdNumberField(
            stringResource(R.string.threshold_maximum, stringResource(R.string.moisture)),
            moistureMax,
            { moistureMax = it; validationError = null }
        )

        Text(
            text = stringResource(R.string.threshold_section, stringResource(R.string.nitrogen), "ppm"),
            style = MaterialTheme.typography.titleSmall
        )

        ThresholdNumberField(
            stringResource(R.string.threshold_minimum, stringResource(R.string.nitrogen)),
            nitrogenMin,
            { nitrogenMin = it; validationError = null }
        )
        ThresholdNumberField(
            stringResource(R.string.threshold_maximum, stringResource(R.string.nitrogen)),
            nitrogenMax,
            { nitrogenMax = it; validationError = null }
        )

        Text(
            text = stringResource(R.string.threshold_section, stringResource(R.string.phosphorus), "ppm"),
            style = MaterialTheme.typography.titleSmall
        )

        ThresholdNumberField(
            stringResource(R.string.threshold_minimum, stringResource(R.string.phosphorus)),
            phosphorusMin,
            { phosphorusMin = it; validationError = null }
        )
        ThresholdNumberField(
            stringResource(R.string.threshold_maximum, stringResource(R.string.phosphorus)),
            phosphorusMax,
            { phosphorusMax = it; validationError = null }
        )

        Text(
            text = stringResource(R.string.threshold_section, stringResource(R.string.potassium), "ppm"),
            style = MaterialTheme.typography.titleSmall
        )

        ThresholdNumberField(
            stringResource(R.string.threshold_minimum, stringResource(R.string.potassium)),
            potassiumMin,
            { potassiumMin = it; validationError = null }
        )
        ThresholdNumberField(
            stringResource(R.string.threshold_maximum, stringResource(R.string.potassium)),
            potassiumMax,
            { potassiumMax = it; validationError = null }
        )

        validationError?.let {
            Text(
                text = stringResource(it),
                color = MaterialTheme.colorScheme.error
            )
        }

        error?.let {
            Text(
                text = errorText(it),
                color = MaterialTheme.colorScheme.error
            )
        }

        if (saved) {
            Text(
                text = stringResource(R.string.thresholds_saved),
                color = MaterialTheme.colorScheme.primary
            )
        }

        PrimaryButton(
            stringResource(R.string.save_thresholds),
            !busy
        ) {
            val values = listOf(
                moistureMin,
                moistureMax,
                nitrogenMin,
                nitrogenMax,
                phosphorusMin,
                phosphorusMax,
                potassiumMin,
                potassiumMax
            ).map { value ->
                value.trim().replace(',', '.').toDoubleOrNull()
            }

            if (values.any { it == null }) {
                validationError = R.string.thresholds_invalid_number
            } else {
                val numbers = values.map { it!! }

                val moistureValid = validRange(
                    numbers[0],
                    numbers[1],
                    100.0
                )

                val nitrogenValid = validRange(
                    numbers[2],
                    numbers[3]
                )

                val phosphorusValid = validRange(
                    numbers[4],
                    numbers[5]
                )

                val potassiumValid = validRange(
                    numbers[6],
                    numbers[7]
                )

                if (
                    !moistureValid ||
                    !nitrogenValid ||
                    !phosphorusValid ||
                    !potassiumValid
                ) {
                    validationError = R.string.thresholds_invalid_range
                } else {
                    validationError = null

                    onSave(
                        thresholds.copy(
                            moistureMin = numbers[0],
                            moistureMax = numbers[1],
                            nitrogenMin = numbers[2],
                            nitrogenMax = numbers[3],
                            phosphorusMin = numbers[4],
                            phosphorusMax = numbers[5],
                            potassiumMin = numbers[6],
                            potassiumMax = numbers[7]
                        )
                    )
                }
            }
        }

        PrimaryButton(
            stringResource(R.string.reset_thresholds),
            !busy,
            onReset
        )

        PrimaryButton(
            stringResource(R.string.close_thresholds),
            !busy,
            onClose
        )
    }
}

private fun validRange(
    minimum: Double,
    maximum: Double,
    maximumAllowed: Double = Double.MAX_VALUE
): Boolean {
    return minimum.isFinite() &&
        maximum.isFinite() &&
        minimum >= 0.0 &&
        maximum <= maximumAllowed &&
        minimum < maximum
}
