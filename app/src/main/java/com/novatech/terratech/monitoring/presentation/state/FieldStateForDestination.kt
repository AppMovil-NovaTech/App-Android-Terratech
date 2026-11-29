package com.novatech.terratech.monitoring.presentation.state

fun MonitoringState.forField(fieldId: Int): MonitoringState =
    if (this.fieldId == fieldId) this
    else
        copy(
            fieldId = fieldId,
            deviceId = null,
            readings = emptyList(),
            download = null,
        )

/** Until the insights catch up with a newly opened field, show an empty state instead of the previous field's. */
fun FieldInsightsState.forField(fieldId: Int): FieldInsightsState =
    if (this.fieldId == fieldId) this else FieldInsightsState(fieldId = fieldId)
