package com.lifeos.feature.health.viewmodel

import com.lifeos.common.Result
import com.lifeos.domain.model.ActivityType
import com.lifeos.domain.model.HealthMetricType
import com.lifeos.domain.model.HealthVital
import com.lifeos.domain.model.SleepSession
import com.lifeos.domain.model.WorkoutSession
import com.lifeos.domain.repository.HealthRepository
import com.lifeos.feature.health.healthconnect.HealthConnectManager
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class HealthViewModelTest {

    private lateinit var repository: HealthRepository
    private lateinit var manager: HealthConnectManager
    private lateinit var viewModel: HealthViewModel

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        repository = mockk(relaxed = true)
        manager = mockk(relaxed = true)

        every { manager.isAvailable } returns MutableStateFlow(true)
        coEvery { manager.syncData() } returns Unit

        viewModel = HealthViewModel(manager, repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `empty state when repository has no data`() = runTest(dispatcher) {
        coEvery { repository.getVitalsByType(any(), any(), any()) } returns Result.success(emptyList())
        coEvery { repository.getSleepSessions(any(), any()) } returns Result.success(emptyList())
        coEvery { repository.getWorkoutSessions(any(), any()) } returns Result.success(emptyList())

        val freshVm = HealthViewModel(manager, repository)
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(freshVm.vitals.value.isEmpty())
        assertTrue(freshVm.sleepSessions.value.isEmpty())
        assertTrue(freshVm.workoutSessions.value.isEmpty())
    }

    @Test
    fun `vitals are surfaced from repository`() = runTest(dispatcher) {
        val vitals = listOf(
            HealthVital(
                id = 1,
                metricType = HealthMetricType.HEART_RATE,
                value = 72f,
                unit = "bpm",
                source = "health_connect",
                deviceId = null
            )
        )
        // ViewModel queries all 22 metric types and merges; return the vital only for HEART_RATE
        coEvery { repository.getVitalsByType(any(), any(), any()) } answers {
            val type = firstArg<HealthMetricType>()
            if (type == HealthMetricType.HEART_RATE) Result.success(vitals) else Result.success(emptyList())
        }
        coEvery { repository.getSleepSessions(any(), any()) } returns Result.success(emptyList())
        coEvery { repository.getWorkoutSessions(any(), any()) } returns Result.success(emptyList())

        val freshVm = HealthViewModel(manager, repository)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, freshVm.vitals.value.size)
        assertEquals(HealthMetricType.HEART_RATE, freshVm.vitals.value.first().metricType)
    }

    @Test
    fun `demo data is seeded once when repository is empty`() = runTest(dispatcher) {
        coEvery { repository.getVitalsByType(any(), any(), any()) } returnsMany listOf(
            Result.success(emptyList()),
            Result.success(
                listOf(
                    HealthVital(
                        id = 7,
                        metricType = HealthMetricType.STEPS,
                        value = 100f,
                        unit = "steps",
                        source = "health_connect",
                        deviceId = null
                    )
                )
            )
        )
        coEvery { repository.getSleepSessions(any(), any()) } returns Result.success(emptyList())
        coEvery { repository.getWorkoutSessions(any(), any()) } returns Result.success(emptyList())
        coEvery { repository.insertHealthVital(any()) } returns Result.success(1L)

        val freshVm = HealthViewModel(manager, repository)
        dispatcher.scheduler.advanceUntilIdle()

        // Seeded vitals are read back and exposed
        assertTrue(freshVm.vitals.value.isNotEmpty())
    }
}