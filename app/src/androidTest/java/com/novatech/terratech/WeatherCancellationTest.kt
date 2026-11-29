package com.novatech.terratech

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.novatech.terratech.core.infrastructure.local.TerraDatabase
import com.novatech.terratech.core.infrastructure.remote.TerraApi
import com.novatech.terratech.monitoring.infrastructure.implementation.FieldWeatherRepositoryImpl
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@RunWith(AndroidJUnit4::class)
class WeatherCancellationTest {
    @Test
    fun cancelledWeatherLoadIsNotReportedAsAFailure() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, TerraDatabase::class.java).build()
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("{}").setHeadersDelay(5, TimeUnit.SECONDS))
        server.start()
        try {
            val api =
                Retrofit.Builder()
                    .baseUrl(server.url("/"))
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(TerraApi::class.java)
            val repository = FieldWeatherRepositoryImpl(api, db)

            var result: Result<*>? = null
            val load = launch { result = repository.getWeather(1, forceRefresh = true) }
            delay(300)
            load.cancel()
            load.join()

            // A swallowed cancellation returns Result.failure and the caller keeps running.
            assertNull(result)
        } finally {
            server.shutdown()
            db.close()
        }
    }
}
