package com.novatech.terratech.core.infrastructure.di

import com.novatech.terratech.core.infrastructure.local.TerraDatabase
import com.novatech.terratech.iam.domain.repository.AccountRepository
import com.novatech.terratech.iam.infrastructure.implementation.AccountRepositoryImpl
import com.novatech.terratech.iam.infrastructure.local.SessionStore
import com.novatech.terratech.iam.infrastructure.remote.AccountApi
import com.novatech.terratech.inventory.domain.repository.InventoryRepository
import com.novatech.terratech.inventory.domain.repository.ProductReviewRepository
import com.novatech.terratech.inventory.infrastructure.implementation.InventoryRepositoryImpl
import com.novatech.terratech.inventory.infrastructure.implementation.ProductReviewRepositoryImpl
import com.novatech.terratech.inventory.infrastructure.remote.InventoryApi
import com.novatech.terratech.inventory.infrastructure.remote.ProductReviewApi
import com.novatech.terratech.monitoring.domain.repository.FieldWeatherRepository
import com.novatech.terratech.monitoring.domain.repository.MonitoringRepository
import com.novatech.terratech.monitoring.domain.repository.SatelliteImageRepository
import com.novatech.terratech.monitoring.infrastructure.implementation.FieldWeatherRepositoryImpl
import com.novatech.terratech.monitoring.infrastructure.implementation.MonitoringRepositoryImpl
import com.novatech.terratech.monitoring.infrastructure.implementation.ResourceRecommendationTexts
import com.novatech.terratech.monitoring.infrastructure.implementation.SatelliteImageRepositoryImpl
import com.novatech.terratech.monitoring.infrastructure.remote.MonitoringApi
import com.novatech.terratech.notifications.domain.repository.NotificationPreferencesRepository
import com.novatech.terratech.notifications.domain.repository.NotificationRepository
import com.novatech.terratech.notifications.infrastructure.implementation.NotificationPreferencesRepositoryImpl
import com.novatech.terratech.notifications.infrastructure.implementation.NotificationRepositoryImpl
import com.novatech.terratech.notifications.infrastructure.local.NotificationPreferencesStore
import com.novatech.terratech.notifications.infrastructure.remote.NotificationApi
import com.novatech.terratech.profile.domain.repository.ProfileRepository
import com.novatech.terratech.profile.infrastructure.implementation.ProfileRepositoryImpl
import com.novatech.terratech.profile.infrastructure.remote.ProfileApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides
    @Singleton
    fun accounts(
        api: AccountApi,
        store: SessionStore,
        db: TerraDatabase,
        scope: CoroutineScope,
    ): AccountRepository = AccountRepositoryImpl(api, store, db, scope)

    @Provides
    @Singleton
    fun profiles(api: ProfileApi, db: TerraDatabase): ProfileRepository =
        ProfileRepositoryImpl(api, db)

    @Provides
    @Singleton
    fun monitoring(
        api: MonitoringApi,
        db: TerraDatabase,
        store: SessionStore,
        texts: ResourceRecommendationTexts,
    ): MonitoringRepository = MonitoringRepositoryImpl(api, db, store, texts)

    @Provides
    @Singleton
    fun fieldWeather(
        api: MonitoringApi,
        db: TerraDatabase,
    ): FieldWeatherRepository = FieldWeatherRepositoryImpl(api, db)

    @Provides
    @Singleton
    fun inventory(api: InventoryApi): InventoryRepository = InventoryRepositoryImpl(api)

    @Provides
    @Singleton
    fun productReviews(api: ProductReviewApi): ProductReviewRepository =
        ProductReviewRepositoryImpl(api)

    @Provides
    @Singleton
    fun satelliteImage(
        api: MonitoringApi,
        db: TerraDatabase,
    ): SatelliteImageRepository = SatelliteImageRepositoryImpl(api, db)

    @Provides
    @Singleton
    fun notificationPreferences(store: NotificationPreferencesStore): NotificationPreferencesRepository =
        NotificationPreferencesRepositoryImpl(store)

    @Provides
    @Singleton
    fun notifications(api: NotificationApi): NotificationRepository =
        NotificationRepositoryImpl(api)
}
