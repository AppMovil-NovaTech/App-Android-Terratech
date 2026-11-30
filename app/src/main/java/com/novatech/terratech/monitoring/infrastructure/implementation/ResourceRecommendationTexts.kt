package com.novatech.terratech.monitoring.infrastructure.implementation

import android.content.Context
import androidx.annotation.StringRes
import com.novatech.terratech.R
import com.novatech.terratech.monitoring.domain.service.RecommendationTexts
import com.novatech.terratech.monitoring.domain.valueobject.RecommendationText
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ResourceRecommendationTexts @Inject constructor(@ApplicationContext private val context: Context) :
    RecommendationTexts {
    override fun text(key: RecommendationText, vararg args: Any): String = context.getString(resource(key), *args)

    @StringRes
    private fun resource(key: RecommendationText): Int =
        when (key) {
            RecommendationText.WATERING_URGENT_TITLE -> R.string.rec_watering_urgent_title
            RecommendationText.WATERING_URGENT_MESSAGE -> R.string.rec_watering_urgent_message
            RecommendationText.WATERING_URGENT_ACTION -> R.string.rec_watering_urgent_action
            RecommendationText.WATERING_SUSPEND_TITLE -> R.string.rec_watering_suspend_title
            RecommendationText.WATERING_SUSPEND_MESSAGE -> R.string.rec_watering_suspend_message
            RecommendationText.WATERING_SUSPEND_ACTION -> R.string.rec_watering_suspend_action
            RecommendationText.WATERING_OPTIMAL_TITLE -> R.string.rec_watering_optimal_title
            RecommendationText.WATERING_OPTIMAL_MESSAGE -> R.string.rec_watering_optimal_message
            RecommendationText.WATERING_OPTIMAL_ACTION -> R.string.rec_watering_optimal_action
            RecommendationText.NUTRIENTS_MULTIPLE_TITLE -> R.string.rec_nutrients_multiple_title
            RecommendationText.NUTRIENTS_MULTIPLE_MESSAGE -> R.string.rec_nutrients_multiple_message
            RecommendationText.NUTRIENTS_MULTIPLE_ACTION -> R.string.rec_nutrients_multiple_action
            RecommendationText.NITROGEN_LOW_TITLE -> R.string.rec_nitrogen_low_title
            RecommendationText.NITROGEN_LOW_MESSAGE -> R.string.rec_nitrogen_low_message
            RecommendationText.NITROGEN_LOW_ACTION -> R.string.rec_nitrogen_low_action
            RecommendationText.PHOSPHORUS_LOW_TITLE -> R.string.rec_phosphorus_low_title
            RecommendationText.PHOSPHORUS_LOW_MESSAGE -> R.string.rec_phosphorus_low_message
            RecommendationText.PHOSPHORUS_LOW_ACTION -> R.string.rec_phosphorus_low_action
            RecommendationText.POTASSIUM_LOW_TITLE -> R.string.rec_potassium_low_title
            RecommendationText.POTASSIUM_LOW_MESSAGE -> R.string.rec_potassium_low_message
            RecommendationText.POTASSIUM_LOW_ACTION -> R.string.rec_potassium_low_action
            RecommendationText.NUTRIENTS_OK_TITLE -> R.string.rec_nutrients_ok_title
            RecommendationText.NUTRIENTS_OK_MESSAGE -> R.string.rec_nutrients_ok_message
            RecommendationText.NUTRIENTS_OK_ACTION -> R.string.rec_nutrients_ok_action
            RecommendationText.DEFAULT_ZONE -> R.string.rec_default_zone
        }
}
