package com.walkquest.wear.domain.model

enum class HeartRateZone(
    val label: String,
    val minBpm: Int,
    val maxBpm: Int,
    val xpMultiplier: Double
) {
    RESTING("Resting", 0, 99, 1.0),
    WARM_UP("Warm-Up", 100, 119, 1.15),
    FAT_BURN("Fat Burn", 120, 139, 1.3),
    CARDIO("Cardio", 140, 159, 1.5),
    PEAK("Peak", 160, 240, 1.75);

    companion object {
        fun fromBpm(bpm: Int): HeartRateZone {
            return when {
                bpm < 100 -> RESTING
                bpm in 100..119 -> WARM_UP
                bpm in 120..139 -> FAT_BURN
                bpm in 140..159 -> CARDIO
                else -> PEAK
            }
        }
    }
}

enum class QuestStage(
    val level: Int,
    val title: String,
    val startSteps: Int,
    val targetSteps: Int,
    val stageBonusXp: Int
) {
    TRAILHEAD_WARMUP(1, "Trailhead Warm-Up", 0, 1_000, 100),
    RIDGE_CLIMB(2, "Ridge Climb", 1_000, 3_000, 250),
    SUMMIT_EXPEDITION(3, "Summit Expedition", 3_000, 6_000, 500),
    ALPINE_LEGEND(4, "Alpine Legend", 6_000, 10_000, 1_000);

    companion object {
        fun forSteps(steps: Int): QuestStage {
            return when {
                steps < 1_000 -> TRAILHEAD_WARMUP
                steps < 3_000 -> RIDGE_CLIMB
                steps < 6_000 -> SUMMIT_EXPEDITION
                else -> ALPINE_LEGEND
            }
        }
    }
}

data class SensorSample(
    val stepsDelta: Int,
    val heartRateBpm: Int,
    val isSimulated: Boolean = false
)

data class WalkQuestUiState(
    val isTracking: Boolean = false,
    val totalSteps: Int = 0,
    val currentHeartRateBpm: Int = 72,
    val heartRateZone: HeartRateZone = HeartRateZone.RESTING,
    val activeQuest: QuestStage = QuestStage.TRAILHEAD_WARMUP,
    val questProgress: Float = 0f,
    val xpEarned: Int = 0,
    val caloriesBurned: Int = 0,
    val distanceKm: Double = 0.0,
    val elapsedSeconds: Long = 0L,
    val isSimulatedSensor: Boolean = false,
    val statusMessage: String = "Ready to start quest"
)