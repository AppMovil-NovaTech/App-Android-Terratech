package com.novatech.terratech.monitoring.domain.valueobject

enum class SoilParameter(val unit: String) {
    MOISTURE("%"),
    NITROGEN("ppm"),
    PHOSPHORUS("ppm"),
    POTASSIUM("ppm"),
}
