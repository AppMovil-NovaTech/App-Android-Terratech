package com.novatech.terratech.monitoring.domain.service

import com.novatech.terratech.monitoring.domain.valueobject.RecommendationText

/** Gives the recommendation engine its texts in the phone's language. */
interface RecommendationTexts {
    fun text(key: RecommendationText, vararg args: Any): String
}
