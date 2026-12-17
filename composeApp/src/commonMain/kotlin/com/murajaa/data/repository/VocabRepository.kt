package com.murajaa.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrDefault
import com.murajaa.data.db.Lessons
import com.murajaa.data.db.MurajaaDatabase
import com.murajaa.data.db.Phrases
import com.murajaa.data.db.Srs_cards
import com.murajaa.data.db.Vocab_items
import com.murajaa.domain.srs.CardState
import com.murajaa.domain.srs.SRSConfig
import com.murajaa.domain.srs.SRSState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

open class VocabRepository(private val db: MurajaaDatabase) {

    private val queries get() = db.murajaaDatabaseQueries
    private val json = Json { ignoreUnknownKeys = true }

    // ============ VOCAB ============

    suspend fun getVocabByLesson(lessonId: Int): List<VocabItem> =
        withContext(Dispatchers.IO) {
            queries.selectVocabByLesson(lessonId.toLong()).executeAsList()
                .map { it.toDomain(json) }
        }

    open suspend fun getVocabById(id: String): VocabItem? =
        withContext(Dispatchers.IO) {
            queries.selectVocabById(id).executeAsOneOrNull()?.toDomain(json)
        }

    open fun observeDueCards(lessonId: Int): kotlinx.coroutines.flow.Flow<List<SRSState>> {
        return kotlinx.coroutines.flow.flow {
            val now = Clock.System.now().epochSeconds
            val cards = queries.selectDueCards(now, 50).executeAsList().map { it.toDomain() }
            emit(cards)
        }
    }

    suspend fun insertVocab(items: List<VocabItem>) =
        withContext(Dispatchers.IO) {
            val now = Clock.System.now().epochSeconds
            queries.transaction {
                items.forEach { item ->
                    queries.upsertVocabItem(
                        id = item.id,
                        lesson_id = item.lessonId.toLong(),
                        arabic = item.arabic,
                        phonetic = item.phonetic,
                        french = item.french,
                        category = item.category,
                        sub_category = item.subCategory,
                        tags = json.encodeToString(item.tags),
                        example_ar = item.exampleAr,
                        example_fr = item.exampleFr,
                        sort_order = item.sortOrder.toLong(),
                        created_at = now,
                        updated_at = now,
                    )
                }
            }
        }

    // ============ SRS ============

    suspend fun getSRSState(vocabId: String): SRSState? =
        withContext(Dispatchers.IO) {
            queries.selectSrsByVocabId(vocabId).executeAsOneOrNull()?.toDomain()
        }

    suspend fun getAllSRSStates(): List<SRSState> =
        withContext(Dispatchers.IO) {
            queries.selectAllSrsCards().executeAsList().map { it.toDomain() }
        }

    suspend fun getDueCards(lessonId: Int? = null, limit: Int = 50): List<SRSState> =
        withContext(Dispatchers.IO) {
            val now = Clock.System.now().epochSeconds
            val query = if (lessonId != null) {
                queries.selectDueCardsWithLesson(lessonId.toLong(), now, limit.toLong())
            } else {
                queries.selectDueCards(now, limit.toLong())
            }
            query.executeAsList().map { it.toDomain() }
        }

    suspend fun upsertSRSState(state: SRSState) =
        withContext(Dispatchers.IO) {
            upsertSrsInternal(state)
        }

    suspend fun upsertSRSStates(states: List<SRSState>) =
        withContext(Dispatchers.IO) {
            queries.transaction {
                states.forEach { upsertSrsInternal(it) }
            }
        }

    private fun upsertSrsInternal(state: SRSState) {
        queries.upsertSrsCard(
            vocab_id = state.vocabId,
            level = state.level.toLong(),
            ease_factor = state.easeFactor,
            interval_days = state.intervalDays.toLong(),
            repetitions = state.repetitions.toLong(),
            lapses = state.lapses.toLong(),
            next_review = state.nextReview.epochSeconds,
            last_reviewed = state.lastReviewed?.epochSeconds,
            state = state.state.name,
            created_at = state.createdAt.epochSeconds,
            updated_at = Clock.System.now().epochSeconds,
        )
    }

    suspend fun resetSRS(vocabId: String) =
        withContext(Dispatchers.IO) {
            queries.deleteSrsByVocabId(vocabId)
        }

    suspend fun resetAllSRS() =
        withContext(Dispatchers.IO) {
            queries.deleteAllSrsCards()
        }

    // ============ PHRASES ============

    suspend fun getPhrasesByLesson(lessonId: Int): List<Phrase> =
        withContext(Dispatchers.IO) {
            queries.selectPhrasesByLesson(lessonId.toLong()).executeAsList().map { it.toDomain() }
        }

    suspend fun insertPhrases(items: List<Phrase>) =
        withContext(Dispatchers.IO) {
            val now = Clock.System.now().epochSeconds
            queries.transaction {
                items.forEach { item ->
                    queries.upsertPhrase(
                        id = item.id,
                        lesson_id = item.lessonId.toLong(),
                        arabic = item.arabic,
                        phonetic = item.phonetic,
                        french = item.french,
                        type = item.type,
                        grammar_note = item.grammarNote,
                        audio_path = item.audioPath,
                        sort_order = item.sortOrder.toLong(),
                        created_at = now,
                    )
                }
            }
        }

    // ============ LESSONS ============

    suspend fun getAllLessons(): List<Lesson> =
        withContext(Dispatchers.IO) {
            queries.selectAllLessons().executeAsList().map { it.toDomain() }
        }

    suspend fun getCurrentLesson(): Lesson? =
        withContext(Dispatchers.IO) {
            getSetting("current_lesson")?.toIntOrNull()?.let { number ->
                queries.selectLessonByNumber(number.toLong()).executeAsOneOrNull()?.toDomain()
            } ?: queries.selectAllLessons().executeAsList().firstOrNull()?.toDomain()
        }

    suspend fun setCurrentLesson(lessonNumber: Int) =
        withContext(Dispatchers.IO) {
            setSetting("current_lesson", lessonNumber.toString())
        }

    // ============ SETTINGS ============

    suspend fun getSetting(key: String): String? =
        withContext(Dispatchers.IO) {
            queries.selectSettingByKey(key).executeAsOneOrNull()?.value_
        }

    suspend fun setSetting(key: String, value: String) =
        withContext(Dispatchers.IO) {
            queries.upsertSetting(key, value, Clock.System.now().epochSeconds)
        }

    suspend fun getSRSConfig(): SRSConfig =
        withContext(Dispatchers.IO) {
            getSetting("srs_new_intervals_minutes")
                ?.let { json.decodeFromString<SRSConfig>(it) }
                ?: SRSConfig.DEFAULT
        }

    suspend fun setSRSConfig(config: SRSConfig) =
        withContext(Dispatchers.IO) {
            setSetting("srs_new_intervals_minutes", json.encodeToString(config))
        }

    // ============ EVALUATION ============

    suspend fun insertEvalSession(session: EvalSession) =
        withContext(Dispatchers.IO) {
            queries.insertEvalSession(
                id = session.id,
                lesson_id = session.lessonId.toLong(),
                pillar = session.pillar,
                started_at = session.startedAt.epochSeconds,
                completed_at = session.completedAt?.epochSeconds,
                total_items = session.totalItems.toLong(),
                correct_items = session.correctItems.toLong(),
                estimated_level = session.estimatedLevel,
            )
        }

    suspend fun insertEvalItems(items: List<EvalItem>) =
        withContext(Dispatchers.IO) {
            queries.transaction {
                items.forEach { item ->
                    queries.insertEvalItem(
                        session_id = item.sessionId,
                        item_id = item.itemId,
                        item_type = item.itemType,
                        question = item.question,
                        expected_answer = item.expectedAnswer,
                        user_answer = item.userAnswer,
                        is_correct = item.isCorrect?.let { if (it) 1L else 0L },
                        response_time_ms = item.responseTimeMs,
                    )
                }
            }
        }

    suspend fun updateEvalSession(session: EvalSession) =
        withContext(Dispatchers.IO) {
            queries.updateEvalSession(
                completed_at = session.completedAt?.epochSeconds,
                total_items = session.totalItems.toLong(),
                correct_items = session.correctItems.toLong(),
                estimated_level = session.estimatedLevel,
                id = session.id,
            )
        }

    // ============ FLOWS (Reactive UI) ============

    fun observeDueCount(lessonId: Int? = null): Flow<Int> {
        val query = if (lessonId != null) {
            queries.observeDueCountWithLesson(lessonId.toLong())
        } else {
            queries.observeDueCount()
        }
        return query.asFlow()
            .mapToOneOrDefault(0L, Dispatchers.IO)
            .map { it.toInt() }
            .distinctUntilChanged()
    }

    fun observeCurrentLesson(): Flow<Lesson?> =
        queries.observeAllLessons()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list ->
                val currentNum = getSetting("current_lesson")?.toIntOrNull()
                val entity = currentNum?.let { num -> list.find { it.number.toInt() == num } }
                    ?: list.firstOrNull()
                entity?.toDomain()
            }
            .distinctUntilChanged()
}

// ============ DOMAIN MODELS ============

@Serializable
data class VocabItem(
    val id: String,
    val lessonId: Int,
    val arabic: String,
    val phonetic: String?,
    val french: String,
    val category: String,
    val subCategory: String?,
    val tags: List<String>,
    val exampleAr: String?,
    val exampleFr: String?,
    val sortOrder: Int,
)

private fun Vocab_items.toDomain(json: Json) = VocabItem(
    id = id,
    lessonId = lesson_id.toInt(),
    arabic = arabic,
    phonetic = phonetic,
    french = french,
    category = category,
    subCategory = sub_category,
    tags = json.decodeFromString<List<String>>(tags),
    exampleAr = example_ar,
    exampleFr = example_fr,
    sortOrder = sort_order.toInt(),
)

@Serializable
data class Phrase(
    val id: String,
    val lessonId: Int,
    val arabic: String,
    val phonetic: String?,
    val french: String,
    val type: String,
    val grammarNote: String?,
    val audioPath: String?,
    val sortOrder: Int,
)

private fun Phrases.toDomain() = Phrase(
    id = id,
    lessonId = lesson_id.toInt(),
    arabic = arabic,
    phonetic = phonetic,
    french = french,
    type = type,
    grammarNote = grammar_note,
    audioPath = audio_path,
    sortOrder = sort_order.toInt(),
)

@Serializable
data class Lesson(
    val id: Int,
    val number: Int,
    val title: String,
    val titleAr: String?,
    val grammaticalFocus: String?,
    val isCompleted: Boolean,
)

private fun Lessons.toDomain() = Lesson(
    id = id.toInt(),
    number = number.toInt(),
    title = title,
    titleAr = title_ar,
    grammaticalFocus = grammatical_focus,
    isCompleted = is_completed == 1L,
)

@Serializable
data class EvalSession(
    val id: String,
    val lessonId: Int,
    val pillar: String,
    val startedAt: Instant,
    val completedAt: Instant?,
    val totalItems: Int,
    val correctItems: Int,
    val estimatedLevel: String?,
)

@Serializable
data class EvalItem(
    val sessionId: String,
    val itemId: String,
    val itemType: String,
    val question: String,
    val expectedAnswer: String,
    val userAnswer: String?,
    val isCorrect: Boolean?,
    val responseTimeMs: Long?,
)

// ============ EXTENSIONS ============

private fun Srs_cards.toDomain(): SRSState = SRSState(
    vocabId = vocab_id,
    level = level.toInt(),
    easeFactor = ease_factor,
    intervalDays = interval_days.toInt(),
    repetitions = repetitions.toInt(),
    lapses = lapses.toInt(),
    nextReview = Instant.fromEpochSeconds(next_review),
    lastReviewed = last_reviewed?.let { Instant.fromEpochSeconds(it) },
    state = CardState.valueOf(state),
    createdAt = Instant.fromEpochSeconds(created_at),
    updatedAt = Instant.fromEpochSeconds(updated_at),
)
