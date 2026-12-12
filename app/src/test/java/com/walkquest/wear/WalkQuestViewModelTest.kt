package com.walkquest.wear

import com.walkquest.wear.data.repository.HealthSensorRepository
import com.walkquest.wear.domain.model.HeartRateZone
import com.walkquest.wear.domain.model.QuestStage
import com.walkquest.wear.domain.model.SensorSample
import com.walkquest.wear.domain.usecase.QuestProgressEngine
import com.walkquest.wear.presentation.viewmodel.WalkQuestViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

@OptIn(ExperimentalCoroutinesApi::class)
class WalkQuestViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_startsAtTrailheadWarmupWithZeroSteps() {
        val fakeRepo = FakeHealthSensorRepository()
        val viewModel = WalkQuestViewModel(fakeRepo)

        val state = viewModel.uiState.value
        assertFalse(state.isTracking)
        assertEquals(0, state.totalSteps)
        assertEquals(QuestStage.TRAILHEAD_WARMUP, state.activeQuest)
        assertEquals(HeartRateZone.RESTING, state.heartRateZone)
    }

    @Test
    fun startQuest_accumulatesStepsUpdatesZoneAndAdvancesStage() = runTest(testDispatcher) {
        val fakeRepo = FakeHealthSensorRepository()
        val viewModel = WalkQuestViewModel(fakeRepo)

        viewModel.startQuest()
        runCurrent()
        assertTrue(viewModel.uiState.value.isTracking)

        fakeRepo.emitSample(SensorSample(stepsDelta = 600, heartRateBpm = 128, isSimulated = false))
        runCurrent()

        assertEquals(600, viewModel.uiState.value.totalSteps)
        assertEquals(HeartRateZone.FAT_BURN, viewModel.uiState.value.heartRateZone)
        assertEquals(QuestStage.TRAILHEAD_WARMUP, viewModel.uiState.value.activeQuest)
        assertTrue(abs(0.6f - viewModel.uiState.value.questProgress) < 0.01f)

        fakeRepo.emitSample(SensorSample(stepsDelta = 500, heartRateBpm = 148, isSimulated = false))
        advanceTimeBy(3_000L)
        runCurrent()

        val updated = viewModel.uiState.value
        assertEquals(1_100, updated.totalSteps)
        assertEquals(HeartRateZone.CARDIO, updated.heartRateZone)
        assertEquals(QuestStage.RIDGE_CLIMB, updated.activeQuest)
        assertEquals(3L, updated.elapsedSeconds)
        assertTrue(updated.xpEarned > 200)

        viewModel.pauseQuest()
    }

    @Test
    fun pauseAndResetQuest_restoresDefaultState() = runTest(testDispatcher) {
        val fakeRepo = FakeHealthSensorRepository()
        val viewModel = WalkQuestViewModel(fakeRepo)

        viewModel.startQuest()
        runCurrent()
        fakeRepo.emitSample(SensorSample(stepsDelta = 400, heartRateBpm = 115, isSimulated = true))
        advanceTimeBy(2_000L)
        runCurrent()

        viewModel.pauseQuest()
        assertFalse(viewModel.uiState.value.isTracking)

        viewModel.resetQuest()
        val resetState = viewModel.uiState.value
        assertEquals(0, resetState.totalSteps)
        assertEquals(0L, resetState.elapsedSeconds)
        assertEquals(0, resetState.xpEarned)
    }

    @Test
    fun questProgressEngine_awardsStageBonusesAndCalculatesDistance() {
        val engine = QuestProgressEngine()
        val result = engine.evaluate(totalSteps = 3_000, currentBpm = 150)

        assertEquals(QuestStage.SUMMIT_EXPEDITION, result.activeQuest)
        assertEquals(HeartRateZone.CARDIO, result.heartRateZone)
        assertTrue(abs(0.0f - result.questProgress) < 0.001f)
        // Stage 1 bonus (100) + Stage 2 bonus (250) + step XP (300 * 1.5 = 450) = 800
        assertEquals(800, result.xpEarned)
        assertTrue(abs(2.28 - result.distanceKm) < 0.01)
    }

    private class FakeHealthSensorRepository : HealthSensorRepository {
        private val stream = MutableSharedFlow<SensorSample>()

        override fun observeSensorStream(): Flow<SensorSample> = stream

        suspend fun emitSample(sample: SensorSample) {
            stream.emit(sample)
        }
    }
}