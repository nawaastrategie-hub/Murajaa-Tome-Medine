package com.murajaa.domain.srs

import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlin.time.Duration.Companion.seconds

class SM2Algorithm(private val config: SRSConfig = SRSConfig.DEFAULT) {

    fun review(card: SRSState, quality: Quality, responseTimeMs: Long): ReviewResult {
        return when (card.state) {
            CardState.NEW -> reviewNewCard(card, quality, responseTimeMs)
            CardState.LEARNING -> reviewLearningCard(card, quality, responseTimeMs)
            CardState.REVIEW -> reviewReviewCard(card, quality, responseTimeMs)
            CardState.RELEARNING -> reviewRelearningCard(card, quality, responseTimeMs)
            CardState.MASTERED -> reviewMasteredCard(card, quality, responseTimeMs)
        }
    }

    private fun reviewNewCard(card: SRSState, quality: Quality, responseTimeMs: Long): ReviewResult {
        return when (quality) {
            Quality.AGAIN -> ReviewResult(
                newState = card.copy(
                    state = CardState.LEARNING,
                    level = 0,
                    repetitions = 0,
                    lapses = card.lapses + 1,
                    nextReview = Clock.System.now().plusSeconds(config.learningStepsMinutes[0] * 60),
                    updatedAt = Clock.System.now()
                ),
                wasCorrect = false,
                responseTimeMs = responseTimeMs
            )
            Quality.HARD -> ReviewResult(
                newState = card.copy(
                    state = CardState.LEARNING,
                    level = 0,
                    repetitions = 0,
                    nextReview = Clock.System.now().plusSeconds(config.learningStepsMinutes[0] * 60),
                    updatedAt = Clock.System.now()
                ),
                wasCorrect = true,
                responseTimeMs = responseTimeMs
            )
            Quality.GOOD -> ReviewResult(
                newState = card.copy(
                    state = CardState.LEARNING,
                    level = 1,
                    repetitions = 1,
                    intervalDays = 0,
                    nextReview = Clock.System.now().plusSeconds(config.learningStepsMinutes[1] * 60),
                    updatedAt = Clock.System.now()
                ),
                wasCorrect = true,
                responseTimeMs = responseTimeMs
            )
            Quality.EASY -> ReviewResult(
                newState = card.copy(
                    state = CardState.REVIEW,
                    level = 2,
                    repetitions = 1,
                    intervalDays = config.newIntervalsMinutes[1] / 1440, // 1 jour
                    easeFactor = (card.easeFactor * config.easyBonus).coerceAtMost(3.0),
                    nextReview = Clock.System.now().plusSeconds(config.newIntervalsMinutes[1].toLong() * 60),
                    updatedAt = Clock.System.now()
                ),
                wasCorrect = true,
                responseTimeMs = responseTimeMs
            )
        }
    }

    private fun reviewLearningCard(card: SRSState, quality: Quality, responseTimeMs: Long): ReviewResult {
        return when (quality) {
            Quality.AGAIN -> ReviewResult(
                newState = card.copy(
                    state = CardState.LEARNING,
                    level = 0,
                    repetitions = 0,
                    lapses = card.lapses + 1,
                    nextReview = Clock.System.now().plusSeconds(config.learningStepsMinutes[0] * 60),
                    updatedAt = Clock.System.now()
                ),
                wasCorrect = false,
                responseTimeMs = responseTimeMs
            )
            Quality.HARD -> ReviewResult(
                newState = card.copy(
                    state = CardState.LEARNING,
                    level = card.level,
                    nextReview = Clock.System.now().plusSeconds(config.learningStepsMinutes[card.level] * 60),
                    updatedAt = Clock.System.now()
                ),
                wasCorrect = true,
                responseTimeMs = responseTimeMs
            )
            Quality.GOOD -> {
                val nextLevel = card.level + 1
                if (nextLevel >= config.learningStepsMinutes.size) {
                    // Gradué vers REVIEW
                    ReviewResult(
                        newState = card.copy(
                            state = CardState.REVIEW,
                            level = 2,
                            repetitions = card.repetitions + 1,
                            intervalDays = config.newIntervalsMinutes[1] / 1440,
                            nextReview = Clock.System.now().plusSeconds(config.newIntervalsMinutes[1].toLong() * 60),
                            updatedAt = Clock.System.now()
                        ),
                        wasCorrect = true,
                        responseTimeMs = responseTimeMs
                    )
                } else {
                    ReviewResult(
                        newState = card.copy(
                            state = CardState.LEARNING,
                            level = nextLevel,
                            nextReview = Clock.System.now().plusSeconds(config.learningStepsMinutes[nextLevel] * 60),
                            updatedAt = Clock.System.now()
                        ),
                        wasCorrect = true,
                        responseTimeMs = responseTimeMs
                    )
                }
            }
            Quality.EASY -> {
                // Saute directement en REVIEW avec intervalle jour 1
                ReviewResult(
                    newState = card.copy(
                        state = CardState.REVIEW,
                        level = 2,
                        repetitions = card.repetitions + 1,
                        intervalDays = config.newIntervalsMinutes[1] / 1440,
                        easeFactor = (card.easeFactor * config.easyBonus).coerceAtMost(3.0),
                        nextReview = Clock.System.now().plusSeconds(config.newIntervalsMinutes[1].toLong() * 60),
                        updatedAt = Clock.System.now()
                    ),
                    wasCorrect = true,
                    responseTimeMs = responseTimeMs
                )
            }
        }
    }

    private fun reviewReviewCard(card: SRSState, quality: Quality, responseTimeMs: Long): ReviewResult {
        return when (quality) {
            Quality.AGAIN -> {
                // Lapse : retour en RELEARNING
                val newEase = (card.easeFactor * config.lapsePenalty).coerceAtLeast(config.minEaseFactor)
                ReviewResult(
                    newState = card.copy(
                        state = CardState.RELEARNING,
                        level = 0,
                        lapses = card.lapses + 1,
                        easeFactor = newEase,
                        intervalDays = 0,
                        nextReview = Clock.System.now().plusSeconds(config.learningStepsMinutes[0] * 60),
                        updatedAt = Clock.System.now()
                    ),
                    wasCorrect = false,
                    responseTimeMs = responseTimeMs
                )
            }
            Quality.HARD -> {
                val newInterval = (card.intervalDays * 1.2).toInt().coerceAtLeast(1)
                val newEase = (card.easeFactor / config.hardPenalty).coerceAtLeast(config.minEaseFactor)
                ReviewResult(
                    newState = card.copy(
                        state = CardState.REVIEW,
                        level = card.level + 1,
                        repetitions = card.repetitions + 1,
                        intervalDays = newInterval.coerceAtMost(config.maxIntervalDays),
                        easeFactor = newEase,
                        nextReview = calculateNextReview(Clock.System.now(), newInterval),
                        updatedAt = Clock.System.now()
                    ),
                    wasCorrect = true,
                    responseTimeMs = responseTimeMs
                )
            }
            Quality.GOOD -> {
                val newInterval = calculateNextInterval(card)
                val newLevel = (card.level + 1).coerceAtMost(config.newIntervalsMinutes.size - 1)
                ReviewResult(
                    newState = card.copy(
                        state = CardState.REVIEW,
                        level = newLevel,
                        repetitions = card.repetitions + 1,
                        intervalDays = newInterval.coerceAtMost(config.maxIntervalDays),
                        nextReview = calculateNextReview(Clock.System.now(), newInterval),
                        updatedAt = Clock.System.now()
                    ),
                    wasCorrect = true,
                    responseTimeMs = responseTimeMs
                )
            }
            Quality.EASY -> {
                val newInterval = (calculateNextInterval(card) * config.easyBonus).toInt()
                val newEase = (card.easeFactor * config.easyBonus).coerceAtMost(3.0)
                val newLevel = (card.level + 2).coerceAtMost(config.newIntervalsMinutes.size - 1)
                ReviewResult(
                    newState = card.copy(
                        state = CardState.REVIEW,
                        level = newLevel,
                        repetitions = card.repetitions + 1,
                        intervalDays = newInterval.coerceAtMost(config.maxIntervalDays),
                        easeFactor = newEase,
                        nextReview = calculateNextReview(Clock.System.now(), newInterval),
                        updatedAt = Clock.System.now()
                    ),
                    wasCorrect = true,
                    responseTimeMs = responseTimeMs
                )
            }
        }
    }

    private fun reviewRelearningCard(card: SRSState, quality: Quality, responseTimeMs: Long): ReviewResult {
        return when (quality) {
            Quality.AGAIN -> ReviewResult(
                newState = card.copy(
                    state = CardState.RELEARNING,
                    level = 0,
                    lapses = card.lapses + 1,
                    nextReview = Clock.System.now().plusSeconds(config.learningStepsMinutes[0] * 60),
                    updatedAt = Clock.System.now()
                ),
                wasCorrect = false,
                responseTimeMs = responseTimeMs
            )
            Quality.HARD, Quality.GOOD -> {
                val nextLevel = card.level + 1
                if (nextLevel >= config.learningStepsMinutes.size) {
                    // Retour en REVIEW avec intervalle court
                    ReviewResult(
                        newState = card.copy(
                            state = CardState.REVIEW,
                            level = 2,
                            repetitions = card.repetitions + 1,
                            intervalDays = 1,
                            nextReview = Clock.System.now().plusSeconds(1440 * 60), // 1 jour
                            updatedAt = Clock.System.now()
                        ),
                        wasCorrect = true,
                        responseTimeMs = responseTimeMs
                    )
                } else {
                    ReviewResult(
                        newState = card.copy(
                            state = CardState.RELEARNING,
                            level = nextLevel,
                            nextReview = Clock.System.now().plusSeconds(config.learningStepsMinutes[nextLevel] * 60),
                            updatedAt = Clock.System.now()
                        ),
                        wasCorrect = true,
                        responseTimeMs = responseTimeMs
                    )
                }
            }
            Quality.EASY -> ReviewResult(
                newState = card.copy(
                    state = CardState.REVIEW,
                    level = 2,
                    repetitions = card.repetitions + 1,
                    intervalDays = 1,
                    easeFactor = (card.easeFactor * config.easyBonus).coerceAtMost(3.0),
                    nextReview = Clock.System.now().plusSeconds(1440 * 60),
                    updatedAt = Clock.System.now()
                ),
                wasCorrect = true,
                responseTimeMs = responseTimeMs
            )
        }
    }

    private fun reviewMasteredCard(card: SRSState, quality: Quality, responseTimeMs: Long): ReviewResult {
        // Carte maîtrisée : revoit rarement, ou reste MASTERED
        return when (quality) {
            Quality.AGAIN -> ReviewResult(
                newState = card.copy(
                    state = CardState.RELEARNING,
                    level = 0,
                    lapses = card.lapses + 1,
                    intervalDays = 0,
                    nextReview = Clock.System.now().plusSeconds(config.learningStepsMinutes[0] * 60),
                    updatedAt = Clock.System.now()
                ),
                wasCorrect = false,
                responseTimeMs = responseTimeMs
            )
            else -> ReviewResult(
                newState = card.copy(
                    lastReviewed = Clock.System.now(),
                    updatedAt = Clock.System.now()
                ),
                wasCorrect = true,
                responseTimeMs = responseTimeMs
            )
        }
    }

    private fun calculateNextInterval(card: SRSState): Int {
        if (card.repetitions == 0) return config.newIntervalsMinutes[1] / 1440
        if (card.repetitions == 1) return config.newIntervalsMinutes[2] / 1440
        val baseInterval = config.newIntervalsMinutes.getOrElse(card.level) { config.newIntervalsMinutes.last() } / 1440
        return (baseInterval * card.easeFactor).toInt().coerceAtLeast(card.intervalDays + 1)
    }

    private fun calculateNextReview(now: Instant, intervalDays: Int): Instant =
        now.plus(DatePeriod(days = intervalDays), TimeZone.currentSystemDefault())

    fun initializeNewCard(vocabId: String): SRSState {
        val now = Clock.System.now()
        return SRSState(
            vocabId = vocabId,
            level = 0,
            nextReview = now.plusSeconds(config.learningStepsMinutes[0] * 60),
            state = CardState.NEW,
            createdAt = now,
            updatedAt = now
        )
    }

    enum class Quality {
        AGAIN,    // 0 - oublié complètement
        HARD,     // 1 - difficile, mais rappelé avec effort
        GOOD,     // 2 - correct, rappel normal
        EASY      // 3 - facile, rappel instantané
    }
}

private fun Instant.plusSeconds(seconds: Long): Instant = this + seconds.seconds

private fun Instant.plusSeconds(seconds: Int): Instant = this + seconds.seconds