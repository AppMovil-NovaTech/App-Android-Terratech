package com.novatech.terratech

import com.novatech.terratech.core.domain.Failure
import com.novatech.terratech.notifications.infrastructure.remote.NotificationApi
import com.novatech.terratech.notifications.infrastructure.remote.dto.CreateNotificationDto
import com.novatech.terratech.notifications.infrastructure.remote.dto.NotificationDto

class FakeNotificationApi : NotificationApi {
    var offline = false

    override suspend fun getNotifications(profileId: Int?): List<NotificationDto> {
        if (offline) throw Failure("OFFLINE")
        return listOf(NotificationDto(10, profileId ?: 0, "Alerta de humedad", "Riego sugerido", false, true))
    }

    override suspend fun markAsRead(notificationId: Int) = Unit

    override suspend fun createNotification(body: CreateNotificationDto): NotificationDto =
        throw UnsupportedOperationException()
}
