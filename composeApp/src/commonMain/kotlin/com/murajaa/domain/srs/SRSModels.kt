package com.murajaa.domain.srs

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class SRSState(
    val vocabId: String,
    val level: Int = 0,                    // 0=new, 1=10min, 2=1d, 3=3d, 4=7d, 5=14d, 6=30d
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val lapses: Int = 0,
    val nextReview: Instant = Clock.System.now(),
    val lastReviewed: Instant? = null,
    val state: CardState = CardState.NEW,
    val createdAt: Instant = Clock.System.now(),
    val updatedAt: Instant = Clock.System.now(),
) {
    fun toLocalDateTime(instant: Instant): LocalDateTime =
        instant.toLocalDateTime(TimeZone.currentSystemDefault())
}

@Serializable
enum class CardState {
    NEW, LEARNING, REVIEW, RELEARNING, MASTERED
}

@Serializable
data class SRSConfig(
    val newIntervalsMinutes: List<Int> = listOf(10, 1440, 4320, 10080, 20160, 43200), // 10min, 1d, 3j, 7j, 14j, 30j
    val learningStepsMinutes: List<Int> = listOf(1, 10), // étapes d'apprentissage
    val easyBonus: Double = 1.3,
    val hardPenalty: Double = 1.2,
    val lapsePenalty: Double = 0.5,
    val minEaseFactor: Double = 1.3,
    val maxIntervalDays: Int = 365,
) {
    companion object {
        val DEFAULT = SRSConfig()
    }
}

@Serializable
data class ReviewResult(
    val newState: SRSState,
    val wasCorrect: Boolean,
    val responseTimeMs: Long,
)
