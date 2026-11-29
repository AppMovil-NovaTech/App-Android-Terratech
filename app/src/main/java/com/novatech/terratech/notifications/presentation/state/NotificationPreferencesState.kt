package com.novatech.terratech.notifications.presentation.state

import androidx.annotation.StringRes
import com.novatech.terratech.notifications.domain.entity.NotificationPreferences

data class NotificationPreferencesState(
    val userId: Int = 0,
    val preferences: NotificationPreferences = NotificationPreferences(userId = 0),
    val busy: Boolean = false,
    @StringRes val message: Int? = null,
    val error: String? = null,
)
