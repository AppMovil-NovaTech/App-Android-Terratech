package com.novatech.terratech

import androidx.lifecycle.ViewModelStore
import com.novatech.terratech.monitoring.application.usecase.CompareVegetationPeriod
import com.novatech.terratech.monitoring.application.usecase.GetFieldWeather
import com.novatech.terratech.monitoring.application.usecase.GetSatelliteImage
import com.novatech.terratech.monitoring.presentation.viewmodel.FieldInsightsViewModel
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FieldInsightsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    private val weather = FakeFieldWeatherRepository()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun teardown() {
        store.clear()
        Dispatchers.resetMain()
    }

    private fun vm() =
        FieldInsightsViewModel(
                GetFieldWeather(weather),
                GetSatelliteImage(FakeSatelliteImageRepository(IOException("Unable to resolve host"))),
                CompareVegetationPeriod(),
            )
            .also { store.put("insights", it) }

    @Test
    fun lateWeatherOfThePreviousFieldIsIgnored() =
        runTest(dispatcher) {
            val vm = vm()
            vm.select(1)
            runCurrent()
            vm.select(2)
            runCurrent()
            weather.complete(2)
            runCurrent()
            weather.complete(1)
            runCurrent()
            assertEquals(2, vm.state.value.weather?.fieldId)
        }

    @Test
    fun switchingFieldClearsThePreviousFieldsData() =
        runTest(dispatcher) {
            val vm = vm()
            vm.select(1)
            weather.complete(1)
            runCurrent()
            vm.select(2)
            assertEquals(2, vm.state.value.fieldId)
            assertNull(vm.state.value.weather)
        }

    @Test
    fun vegetationComparisonErrorIsACodeNotARawMessage() =
        runTest(dispatcher) {
            val vm = vm()
            vm.select(1)
            runCurrent()
            vm.compareVegetation("2026-10-01", "2026-11-01")
            runCurrent()
            assertEquals("OFFLINE", vm.state.value.comparisonError)
        }
}
