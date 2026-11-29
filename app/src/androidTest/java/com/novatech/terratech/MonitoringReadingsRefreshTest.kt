package com.novatech.terratech

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.novatech.terratech.core.infrastructure.local.TerraDatabase
import com.novatech.terratech.core.infrastructure.remote.TerraApi
import com.novatech.terratech.iam.infrastructure.local.SessionStore
import com.novatech.terratech.monitoring.infrastructure.implementation.MonitoringRepositoryImpl
import com.novatech.terratech.monitoring.infrastructure.implementation.ResourceRecommendationTexts
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@RunWith(AndroidJUnit4::class)
class MonitoringReadingsRefreshTest {
    private val server = MockWebServer()
    private lateinit var db: TerraDatabase
    private lateinit var repository: MonitoringRepositoryImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, TerraDatabase::class.java).build()
        server.start()
        val api =
            Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(TerraApi::class.java)
        repository = MonitoringRepositoryImpl(api, db, SessionStore(context), ResourceRecommendationTexts(context))
    }

    @After
    fun tearDown() {
        server.shutdown()
        db.close()
    }

    private fun serve(minimumMoisture: Double, moistures: List<Double>) {
        val readings =
            moistures.mapIndexed { index, moisture ->
                """
                {"id": ${index + 1}, "deviceId": 7, "recordedAt": "2026-11-2${index}T06:00:00Z",
                 "moisturePercent": $moisture, "soilTemperatureC": 20.0, "nitrogenPpm": 30.0,
                 "phosphorusPpm": 20.0, "potassiumPpm": 40.0, "source": "SIMULATED"}
                """.trimIndent()
            }
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse =
                    when {
                        request.path!!.endsWith("/readings/latest") ->
                            MockResponse().setResponseCode(404).setBody("""{"code":"NO_READINGS"}""")
                        request.path!!.contains("/readings?days=") ->
                            MockResponse()
                                .setBody(
                                    """
                                    {"deviceId": 7, "fromUtc": "2026-11-01T00:00:00Z",
                                     "toUtc": "2026-11-30T00:00:00Z",
                                     "minimumMoisturePercent": $minimumMoisture,
                                     "readings": [${readings.joinToString(",")}]}
                                    """.trimIndent()
                                )
                        else -> MockResponse().setBody("[]")
                    }
            }
    }

    @Test
    fun firstDownloadUsesTheThresholdSentWithTheHistory() = runBlocking {
        serve(minimumMoisture = 40.0, moistures = listOf(35.0))

        repository.refreshReadings(user = 1, device = 7, days = 7)

        val watering = db.dao().recommendations(1, 7).first().single { it.type == "WATERING" }
        assertEquals("CRITICAL", watering.severity)
    }

    @Test
    fun onlyTheNewestReadingGetsRecommendations() = runBlocking {
        serve(minimumMoisture = 30.0, moistures = listOf(20.0, 50.0, 90.0))

        repository.refreshReadings(user = 1, device = 7, days = 30)

        assertEquals(setOf(3), db.dao().recommendations(1, 7).first().map { it.readingId }.toSet())
    }
}
