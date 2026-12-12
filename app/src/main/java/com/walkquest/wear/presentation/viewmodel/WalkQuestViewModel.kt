package com.walkquest.wear.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.walkquest.wear.data.repository.HealthSensorRepository
import com.walkquest.wear.data.repository.WearHealthSensorRepository
import com.walkquest.wear.domain.model.WalkQuestUiState
import com.walkquest.wear.domain.usecase.QuestProgressEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class WalkQuestViewModel(
    private val sensorRepository: HealthSensorRepository,
    private val progressEngine: QuestProgressEngine = QuestProgressEngine()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WalkQuestUiState())
    val uiState: StateFlow<WalkQuestUiState> = _uiState.asStateFlow()

    private var sensorJob: Job? = null
    private var timerJob: Job? = null

    fun toggleTracking() {
        if (_uiState.value.isTracking) {
            pauseQuest()
        } else {
            startQuest()
        }
    }

    fun startQuest() {
        if (_uiState.value.isTracking) return

        _uiState.update {
            it.copy(
                isTracking = true,
                statusMessage = "Quest active"
            )
        }

        sensorJob = viewModelScope.launch {
            sensorRepository.observeSensorStream().collect { sample ->
                _uiState.update { current ->
                    val updatedSteps = current.totalSteps + sample.stepsDelta.coerceAtLeast(0)
                    val evaluation = progressEngine.evaluate(
                        totalSteps = updatedSteps,
                        currentBpm = sample.heartRateBpm
                    )
                    current.copy(
                        totalSteps = updatedSteps,
                        currentHeartRateBpm = sample.heartRateBpm,
                        heartRateZone = evaluation.heartRateZone,
                        activeQuest = evaluation.activeQuest,
                        questProgress = evaluation.questProgress,
                        xpEarned = evaluation.xpEarned,
                        caloriesBurned = evaluation.caloriesBurned,
                        distanceKm = evaluation.distanceKm,
                        isSimulatedSensor = sample.isSimulated
                    )
                }
            }
        }

        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                _uiState.update { current ->
                    current.copy(elapsedSeconds = current.elapsedSeconds + 1L)
                }
            }
        }
    }

    fun pauseQuest() {
        sensorJob?.cancel()
        timerJob?.cancel()
        sensorJob = null
        timerJob = null

        _uiState.update {
            it.copy(
                isTracking = false,
                statusMessage = "Quest paused"
            )
        }
    }

    fun resetQuest() {
        sensorJob?.cancel()
        timerJob?.cancel()
        sensorJob = null
        timerJob = null
        _uiState.value = WalkQuestUiState()
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repository = WearHealthSensorRepository(context.applicationContext)
                    return WalkQuestViewModel(sensorRepository = repository) as T
                }
            }
    }
}