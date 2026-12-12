package com.walkquest.wear.domain.usecase

import com.walkquest.wear.domain.model.HeartRateZone
import com.walkquest.wear.domain.model.QuestStage
import kotlin.math.roundToInt

data class QuestCalculationResult(
    val activeQuest: QuestStage,
    val questProgress: Float,
    val heartRateZone: HeartRateZone,
    val xpEarned: Int,
    val caloriesBurned: Int,
    val distanceKm: Double
)

class QuestProgressEngine {

    fun evaluate(totalSteps: Int, currentBpm: Int): QuestCalculationResult {
        val safeSteps = totalSteps.coerceAtLeast(0)
        val safeBpm = currentBpm.coerceIn(40, 220)

        val stage = QuestStage.forSteps(safeSteps)
        val zone = HeartRateZone.fromBpm(safeBpm)

        val stageSpan = (stage.targetSteps - stage.startSteps).coerceAtLeast(1)
        val progressInStage = (safeSteps - stage.startSteps).coerceAtLeast(0)
        val progressFraction = (progressInStage.toFloat() / stageSpan.toFloat()).coerceIn(0f, 1f)

        val completedStageXp = QuestStage.entries
            .filter { safeSteps >= it.targetSteps }
            .sumOf { it.stageBonusXp }

        val stepXp = ((safeSteps / 10.0) * zone.xpMultiplier).roundToInt()
        val totalXp = completedStageXp + stepXp

        val calories = (safeSteps * 0.042 * zone.xpMultiplier).roundToInt()
        val distanceKm = ((safeSteps * 0.00076) * 100).roundToInt() / 100.0

        return QuestCalculationResult(
            activeQuest = stage,
            questProgress = progressFraction,
            heartRateZone = zone,
            xpEarned = totalXp,
            caloriesBurned = calories,
            distanceKm = distanceKm
        )
    }
}