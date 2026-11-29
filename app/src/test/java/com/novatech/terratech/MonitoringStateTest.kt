package com.novatech.terratech

import androidx.lifecycle.ViewModelStore
import com.novatech.terratech.iam.domain.entity.Session
import com.novatech.terratech.monitoring.application.usecase.CompareVegetationPeriod
import com.novatech.terratech.monitoring.application.usecase.GetFieldWeather
import com.novatech.terratech.monitoring.application.usecase.GetSatelliteImage
import com.novatech.terratech.monitoring.application.usecase.MonitoringActions
import com.novatech.terratech.monitoring.domain.entity.FertilityZone
import com.novatech.terratech.monitoring.domain.entity.Field
import com.novatech.terratech.monitoring.domain.entity.Reading
import com.novatech.terratech.monitoring.domain.valueobject.FertilityLevel
import com.novatech.terratech.monitoring.presentation.viewmodel.MonitoringViewModel
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.single
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MonitoringStateTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun teardown() {
        store.clear()
        Dispatchers.resetMain()
    }

    private fun session(user: Int) =
        Session(user, "user$user@example.com", "Farmer", "private", Instant.now().plusSeconds(3600))

    private fun vm(
        repo: FakeMonitoringRepository,
        account: FakeAccountRepository,
    ): MonitoringViewModel {
        account.session.value = session(1)
        return MonitoringViewModel(MonitoringActions(repo), account).also {
            store.put("monitoring", it)
        }
    }

    @Test
    fun offlineKeepsCachedValuesAndDoesNotLookEmpty() =
        runTest(dispatcher) {
            try {
                val repo = FakeMonitoringRepository().apply { offline = true }
                val vm = vm(repo, FakeAccountRepository())
                runCurrent()
                assertTrue(vm.state.value.offline)
                assertEquals("OFFLINE", vm.state.value.error)
                assertEquals(42.0, vm.state.value.latest!!.moisturePercent, 0.0)
                assertEquals("North", vm.state.value.fields.single().name)
                assertFalse(vm.state.value.busy)
            } finally {
                store.clear()
            }
        }

    @Test
    fun secondAccountClearsSelectionAndCachedReadingsImmediately() =
        runTest(dispatcher) {
            try {
                val account = FakeAccountRepository()
                val vm = vm(FakeMonitoringRepository(), account)
                runCurrent()
                assertNotNull(vm.state.value.latest)
                account.session.value = session(2)
                runCurrent()
                assertTrue(vm.state.value.fields.isEmpty())
                assertTrue(vm.state.value.sensors.isEmpty())
                assertNull(vm.state.value.latest)
                assertNull(vm.state.value.fieldId)
                assertNull(vm.state.value.deviceId)
            } finally {
                store.clear()
            }
        }

    @Test
    fun creationEventSurvivesAutomaticRefreshUntilAcknowledged() =
        runTest(dispatcher) {
            try {
                val vm = vm(FakeMonitoringRepository(), FakeAccountRepository())
                runCurrent()
                vm.createField(1, "South", "Grapes", 1.25, "Loam", -12.1, -77.1)
                runCurrent()
                vm.refresh()
                runCurrent()
                assertTrue(vm.state.value.created)
                assertEquals(12500.0, vm.state.value.fields.last().sizeM2, 0.0)
                vm.clearMessage()
                assertFalse(vm.state.value.created)
            } finally {
                store.clear()
            }
        }

    @Test
    fun invalidSensorNeverReachesRepository() =
        runTest(dispatcher) {
            try {
                val repo = FakeMonitoringRepository()
                val vm = vm(repo, FakeAccountRepository())
                runCurrent()
                vm.registerSensor("INVALID", "North", "ONLINE")
                runCurrent()
                assertEquals("INVALID_SENSOR_CODE", vm.state.value.error)
                assertEquals(0, repo.registerCalls)
            } finally {
                store.clear()
            }
        }

    @Test
    fun occupiedSensorRetainsSelectionAndShowsConflict() =
        runTest(dispatcher) {
            try {
                val repo = FakeMonitoringRepository().apply { occupied = true }
                val vm = vm(repo, FakeAccountRepository())
                runCurrent()
                vm.registerSensor("00:00:00:00:00:02", "Other", "ONLINE")
                runCurrent()
                assertEquals("SENSOR_OCCUPIED", vm.state.value.error)
                assertEquals(11, vm.state.value.deviceId)
            } finally {
                store.clear()
            }
        }

    @Test
    fun emptyParcelClearsPreviousDeviceReadings() =
        runTest(dispatcher) {
            try {
                val repo = FakeMonitoringRepository()
                val vm = vm(repo, FakeAccountRepository())
                runCurrent()
                vm.createField(1, "South", "Grapes", 1.0, "Loam", -12.1, -77.1)
                runCurrent()
                vm.selectField(2)
                runCurrent()
                assertNull(vm.state.value.deviceId)
                assertNull(vm.state.value.latest)
                assertTrue(vm.state.value.fieldSensors.isEmpty())
            } finally {
                store.clear()
            }
        }

    @Test
    fun recoveryClearsOfflineFlagAfterSuccessfulRefresh() =
        runTest(dispatcher) {
            try {
                val repo = FakeMonitoringRepository().apply { offline = true }
                val vm = vm(repo, FakeAccountRepository())
                runCurrent()
                repo.offline = false
                vm.refresh()
                runCurrent()
                assertFalse(vm.state.value.offline)
                assertNull(vm.state.value.error)
            } finally {
                store.clear()
            }
        }

    @Test
    fun fertilityZoneIsColoredFromItsThresholdsAndLatestReading() =
        runTest(dispatcher) {
            try {
                val repo = FakeMonitoringRepository().apply {
                    zones = listOf(FertilityZone(1, 1, 11, "North zone", emptyList()))
                    // Potassium 10 ppm is below the zone minimum (30 ppm).
                    samples.value = listOf(Reading(9, 11, Instant.now(), 70.0, 23.0, 30.0, 20.0, 10.0, "SIMULATED"))
                }
                val vm = vm(repo, FakeAccountRepository())
                runCurrent()
                vm.selectField(1)
                runCurrent()
                assertEquals(FertilityLevel.CRITICAL, vm.state.value.zoneLevels[1])
            } finally {
                store.clear()
            }
        }

    @Test
    fun lateWeatherOfThePreviousFieldIsIgnored() =
        runTest(dispatcher) {
            try {
                val repo = FakeMonitoringRepository()
                repo.plots.value += Field(2, 1, "South", 3000.0, "Clay", -12.1, -77.1, "Grapes")
                val weather = FakeFieldWeatherRepository()
                val account = FakeAccountRepository().apply { session.value = session(1) }
                val vm =
                    MonitoringViewModel(MonitoringActions(repo), account, GetFieldWeather(weather))
                        .also { store.put("monitoring", it) }
                runCurrent()
                vm.selectField(1)
                runCurrent()
                vm.selectField(2)
                runCurrent()
                weather.complete(2)
                runCurrent()
                weather.complete(1)
                runCurrent()
                assertEquals(2, vm.state.value.weather?.fieldId)
            } finally {
                store.clear()
            }
        }

    @Test
    fun vegetationComparisonErrorIsACodeNotARawMessage() =
        runTest(dispatcher) {
            try {
                val satellite =
                    GetSatelliteImage(FakeSatelliteImageRepository(IOException("Unable to resolve host")))
                val account = FakeAccountRepository().apply { session.value = session(1) }
                val vm =
                    MonitoringViewModel(
                            MonitoringActions(FakeMonitoringRepository()),
                            account,
                            null,
                            satellite,
                            CompareVegetationPeriod(),
                        )
                        .also { store.put("monitoring", it) }
                runCurrent()
                vm.selectField(1)
                runCurrent()
                vm.compareVegetation("2026-10-01", "2026-11-01")
                runCurrent()
                assertEquals("OFFLINE", vm.state.value.comparisonError)
            } finally {
                store.clear()
            }
        }
}
