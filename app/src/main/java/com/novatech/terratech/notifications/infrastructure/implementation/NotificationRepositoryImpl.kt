package com.novatech.terratech.notifications.infrastructure.implementation

import com.novatech.terratech.core.infrastructure.remote.apiCall
import com.novatech.terratech.notifications.domain.entity.NotificationItem
import com.novatech.terratech.notifications.domain.entity.NotificationType
import com.novatech.terratech.notifications.domain.repository.NotificationRepository
import com.novatech.terratech.notifications.infrastructure.mapper.NotificationMapper
import com.novatech.terratech.notifications.infrastructure.remote.NotificationApi
import com.novatech.terratech.notifications.infrastructure.remote.dto.CreateNotificationDto
import kotlinx.coroutines.CancellationException

class NotificationRepositoryImpl(
    private val api: NotificationApi,
) : NotificationRepository {

    private val cachedNotifications = mutableListOf<NotificationItem>()
    private var cachedProfileId: Int? = null

    override suspend fun getNotifications(userId: Int, profileId: Int): List<NotificationItem> {
        if (cachedProfileId != profileId) {
            cachedNotifications.clear()
            cachedProfileId = profileId
        }
        val remoteItems = try {
            apiCall { api.getNotifications(profileId) }.map { NotificationMapper.toDomain(it) }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            // Offline: keep what was already loaded; with nothing loaded, surface the error instead of fake data.
            if (cachedNotifications.isEmpty()) throw exception
            return cachedNotifications.toList()
        }

        cachedNotifications.clear()
        cachedNotifications.addAll(remoteItems)
        return cachedNotifications.toList()
    }

    override suspend fun markAsRead(notificationId: Int): Boolean {
        try {
            apiCall { api.markAsRead(notificationId) }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            // Keep local state updated even if offline
        }

        val index = cachedNotifications.indexOfFirst { it.id == notificationId }
        if (index != -1) {
            val item = cachedNotifications[index]
            cachedNotifications[index] = item.copy(isRead = true)
            return true
        }
        return false
    }

    override suspend fun createNotification(
        profileId: Int,
        title: String,
        message: String,
        isAlert: Boolean,
    ): NotificationItem {
        val dto = try {
            apiCall {
                api.createNotification(
                    CreateNotificationDto(
                        profileId = profileId,
                        title = title,
                        message = message,
                        isAlert = isAlert,
                    )
                )
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        }

        val item = if (dto != null) {
            NotificationMapper.toDomain(dto)
        } else {
            val newId = (cachedNotifications.maxOfOrNull { it.id } ?: 100) + 1
            NotificationItem(
                id = newId,
                profileId = profileId,
                title = title,
                message = message,
                isRead = false,
                isAlert = isAlert,
                type = if (isAlert) NotificationType.SENSOR_ALERT else NotificationType.SYSTEM,
                timestamp = "Justo ahora",
            )
        }

        cachedNotifications.add(0, item)
        return item
    }
}
