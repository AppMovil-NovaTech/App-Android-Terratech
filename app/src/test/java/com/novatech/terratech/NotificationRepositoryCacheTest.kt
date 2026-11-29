package com.novatech.terratech

import com.novatech.terratech.core.domain.Failure
import com.novatech.terratech.notifications.infrastructure.implementation.NotificationRepositoryImpl
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class NotificationRepositoryCacheTest {
    @Test
    fun offlineReusesCacheOnlyForTheSameProfile() = runBlocking {
        val api = FakeNotificationApi()
        val repository = NotificationRepositoryImpl(api)
        repository.getNotifications(userId = 1, profileId = 1)

        api.offline = true

        assertEquals(1, repository.getNotifications(userId = 1, profileId = 1).single().profileId)
        assertThrows(Failure::class.java) {
            runBlocking { repository.getNotifications(userId = 2, profileId = 2) }
        }
        Unit
    }
}
