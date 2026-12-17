package com.murajaa.`data`.db

import app.cash.sqldelight.Query
import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import kotlin.Any
import kotlin.Double
import kotlin.Long
import kotlin.String

public class MurajaaDatabaseQueries(
  driver: SqlDriver,
) : TransacterImpl(driver) {
  public fun <T : Any> selectAllSrsCards(mapper: (
    vocab_id: String,
    level: Long,
    ease_factor: Double,
    interval_days: Long,
    repetitions: Long,
    lapses: Long,
    next_review: Long,
    last_reviewed: Long?,
    state: String,
    created_at: Long,
    updated_at: Long,
  ) -> T): Query<T> = Query(-1_710_027_976, arrayOf("srs_cards"), driver, "MurajaaDatabase.sq",
      "selectAllSrsCards",
      "SELECT srs_cards.vocab_id, srs_cards.level, srs_cards.ease_factor, srs_cards.interval_days, srs_cards.repetitions, srs_cards.lapses, srs_cards.next_review, srs_cards.last_reviewed, srs_cards.state, srs_cards.created_at, srs_cards.updated_at FROM srs_cards") {
      cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getLong(1)!!,
      cursor.getDouble(2)!!,
      cursor.getLong(3)!!,
      cursor.getLong(4)!!,
      cursor.getLong(5)!!,
      cursor.getLong(6)!!,
      cursor.getLong(7),
      cursor.getString(8)!!,
      cursor.getLong(9)!!,
      cursor.getLong(10)!!
    )
  }

  public fun selectAllSrsCards(): Query<Srs_cards> = selectAllSrsCards { vocab_id, level,
      ease_factor, interval_days, repetitions, lapses, next_review, last_reviewed, state,
      created_at, updated_at ->
    Srs_cards(
      vocab_id,
      level,
      ease_factor,
      interval_days,
      repetitions,
      lapses,
      next_review,
      last_reviewed,
      state,
      created_at,
      updated_at
    )
  }

  public fun <T : Any> selectSrsByVocabId(vocab_id: String, mapper: (
    vocab_id: String,
    level: Long,
    ease_factor: Double,
    interval_days: Long,
    repetitions: Long,
    lapses: Long,
    next_review: Long,
    last_reviewed: Long?,
    state: String,
    created_at: Long,
    updated_at: Long,
  ) -> T): Query<T> = SelectSrsByVocabIdQuery(vocab_id) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getLong(1)!!,
      cursor.getDouble(2)!!,
      cursor.getLong(3)!!,
      cursor.getLong(4)!!,
      cursor.getLong(5)!!,
      cursor.getLong(6)!!,
      cursor.getLong(7),
      cursor.getString(8)!!,
      cursor.getLong(9)!!,
      cursor.getLong(10)!!
    )
  }

  public fun selectSrsByVocabId(vocab_id: String): Query<Srs_cards> = selectSrsByVocabId(vocab_id) {
      vocab_id_, level, ease_factor, interval_days, repetitions, lapses, next_review, last_reviewed,
      state, created_at, updated_at ->
    Srs_cards(
      vocab_id_,
      level,
      ease_factor,
      interval_days,
      repetitions,
      lapses,
      next_review,
      last_reviewed,
      state,
      created_at,
      updated_at
    )
  }

  public fun <T : Any> selectDueCards(
    next_review: Long,
    `value`: Long,
    mapper: (
      vocab_id: String,
      level: Long,
      ease_factor: Double,
      interval_days: Long,
      repetitions: Long,
      lapses: Long,
      next_review: Long,
      last_reviewed: Long?,
      state: String,
      created_at: Long,
      updated_at: Long,
    ) -> T,
  ): Query<T> = SelectDueCardsQuery(next_review, value) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getLong(1)!!,
      cursor.getDouble(2)!!,
      cursor.getLong(3)!!,
      cursor.getLong(4)!!,
      cursor.getLong(5)!!,
      cursor.getLong(6)!!,
      cursor.getLong(7),
      cursor.getString(8)!!,
      cursor.getLong(9)!!,
      cursor.getLong(10)!!
    )
  }

  public fun selectDueCards(next_review: Long, value_: Long): Query<Srs_cards> =
      selectDueCards(next_review, value_) { vocab_id, level, ease_factor, interval_days,
      repetitions, lapses, next_review_, last_reviewed, state, created_at, updated_at ->
    Srs_cards(
      vocab_id,
      level,
      ease_factor,
      interval_days,
      repetitions,
      lapses,
      next_review_,
      last_reviewed,
      state,
      created_at,
      updated_at
    )
  }

  public fun <T : Any> selectDueCardsWithLesson(
    lesson_id: Long,
    next_review: Long,
    `value`: Long,
    mapper: (
      vocab_id: String,
      level: Long,
      ease_factor: Double,
      interval_days: Long,
      repetitions: Long,
      lapses: Long,
      next_review: Long,
      last_reviewed: Long?,
      state: String,
      created_at: Long,
      updated_at: Long,
    ) -> T,
  ): Query<T> = SelectDueCardsWithLessonQuery(lesson_id, next_review, value) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getLong(1)!!,
      cursor.getDouble(2)!!,
      cursor.getLong(3)!!,
      cursor.getLong(4)!!,
      cursor.getLong(5)!!,
      cursor.getLong(6)!!,
      cursor.getLong(7),
      cursor.getString(8)!!,
      cursor.getLong(9)!!,
      cursor.getLong(10)!!
    )
  }

  public fun selectDueCardsWithLesson(
    lesson_id: Long,
    next_review: Long,
    value_: Long,
  ): Query<Srs_cards> = selectDueCardsWithLesson(lesson_id, next_review, value_) { vocab_id, level,
      ease_factor, interval_days, repetitions, lapses, next_review_, last_reviewed, state,
      created_at, updated_at ->
    Srs_cards(
      vocab_id,
      level,
      ease_factor,
      interval_days,
      repetitions,
      lapses,
      next_review_,
      last_reviewed,
      state,
      created_at,
      updated_at
    )
  }

  public fun observeDueCount(): Query<Long> = Query(-233_530_117, arrayOf("srs_cards"), driver,
      "MurajaaDatabase.sq", "observeDueCount",
      "SELECT COUNT(*) AS value FROM srs_cards WHERE next_review <= (strftime('%s', 'now')) AND state != 'MASTERED'") {
      cursor ->
    cursor.getLong(0)!!
  }

  public fun observeDueCountWithLesson(lesson_id: Long): Query<Long> =
      ObserveDueCountWithLessonQuery(lesson_id) { cursor ->
    cursor.getLong(0)!!
  }

  public fun <T : Any> selectVocabByLesson(lesson_id: Long, mapper: (
    id: String,
    lesson_id: Long,
    arabic: String,
    phonetic: String?,
    french: String,
    category: String,
    sub_category: String?,
    tags: String,
    example_ar: String?,
    example_fr: String?,
    sort_order: Long,
    created_at: Long,
    updated_at: Long,
  ) -> T): Query<T> = SelectVocabByLessonQuery(lesson_id) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getLong(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3),
      cursor.getString(4)!!,
      cursor.getString(5)!!,
      cursor.getString(6),
      cursor.getString(7)!!,
      cursor.getString(8),
      cursor.getString(9),
      cursor.getLong(10)!!,
      cursor.getLong(11)!!,
      cursor.getLong(12)!!
    )
  }

  public fun selectVocabByLesson(lesson_id: Long): Query<Vocab_items> =
      selectVocabByLesson(lesson_id) { id, lesson_id_, arabic, phonetic, french, category,
      sub_category, tags, example_ar, example_fr, sort_order, created_at, updated_at ->
    Vocab_items(
      id,
      lesson_id_,
      arabic,
      phonetic,
      french,
      category,
      sub_category,
      tags,
      example_ar,
      example_fr,
      sort_order,
      created_at,
      updated_at
    )
  }

  public fun <T : Any> selectVocabById(id: String, mapper: (
    id: String,
    lesson_id: Long,
    arabic: String,
    phonetic: String?,
    french: String,
    category: String,
    sub_category: String?,
    tags: String,
    example_ar: String?,
    example_fr: String?,
    sort_order: Long,
    created_at: Long,
    updated_at: Long,
  ) -> T): Query<T> = SelectVocabByIdQuery(id) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getLong(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3),
      cursor.getString(4)!!,
      cursor.getString(5)!!,
      cursor.getString(6),
      cursor.getString(7)!!,
      cursor.getString(8),
      cursor.getString(9),
      cursor.getLong(10)!!,
      cursor.getLong(11)!!,
      cursor.getLong(12)!!
    )
  }

  public fun selectVocabById(id: String): Query<Vocab_items> = selectVocabById(id) { id_, lesson_id,
      arabic, phonetic, french, category, sub_category, tags, example_ar, example_fr, sort_order,
      created_at, updated_at ->
    Vocab_items(
      id_,
      lesson_id,
      arabic,
      phonetic,
      french,
      category,
      sub_category,
      tags,
      example_ar,
      example_fr,
      sort_order,
      created_at,
      updated_at
    )
  }

  public fun <T : Any> selectPhrasesByLesson(lesson_id: Long, mapper: (
    id: String,
    lesson_id: Long,
    arabic: String,
    phonetic: String?,
    french: String,
    type: String,
    grammar_note: String?,
    audio_path: String?,
    sort_order: Long,
    created_at: Long,
  ) -> T): Query<T> = SelectPhrasesByLessonQuery(lesson_id) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getLong(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3),
      cursor.getString(4)!!,
      cursor.getString(5)!!,
      cursor.getString(6),
      cursor.getString(7),
      cursor.getLong(8)!!,
      cursor.getLong(9)!!
    )
  }

  public fun selectPhrasesByLesson(lesson_id: Long): Query<Phrases> =
      selectPhrasesByLesson(lesson_id) { id, lesson_id_, arabic, phonetic, french, type,
      grammar_note, audio_path, sort_order, created_at ->
    Phrases(
      id,
      lesson_id_,
      arabic,
      phonetic,
      french,
      type,
      grammar_note,
      audio_path,
      sort_order,
      created_at
    )
  }

  public fun <T : Any> selectAllLessons(mapper: (
    id: Long,
    number: Long,
    title: String,
    title_ar: String?,
    grammatical_focus: String?,
    is_completed: Long,
    created_at: Long,
    updated_at: Long,
  ) -> T): Query<T> = Query(1_397_321_650, arrayOf("lessons"), driver, "MurajaaDatabase.sq",
      "selectAllLessons",
      "SELECT lessons.id, lessons.number, lessons.title, lessons.title_ar, lessons.grammatical_focus, lessons.is_completed, lessons.created_at, lessons.updated_at FROM lessons ORDER BY number") {
      cursor ->
    mapper(
      cursor.getLong(0)!!,
      cursor.getLong(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3),
      cursor.getString(4),
      cursor.getLong(5)!!,
      cursor.getLong(6)!!,
      cursor.getLong(7)!!
    )
  }

  public fun selectAllLessons(): Query<Lessons> = selectAllLessons { id, number, title, title_ar,
      grammatical_focus, is_completed, created_at, updated_at ->
    Lessons(
      id,
      number,
      title,
      title_ar,
      grammatical_focus,
      is_completed,
      created_at,
      updated_at
    )
  }

  public fun <T : Any> selectLessonByNumber(number: Long, mapper: (
    id: Long,
    number: Long,
    title: String,
    title_ar: String?,
    grammatical_focus: String?,
    is_completed: Long,
    created_at: Long,
    updated_at: Long,
  ) -> T): Query<T> = SelectLessonByNumberQuery(number) { cursor ->
    mapper(
      cursor.getLong(0)!!,
      cursor.getLong(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3),
      cursor.getString(4),
      cursor.getLong(5)!!,
      cursor.getLong(6)!!,
      cursor.getLong(7)!!
    )
  }

  public fun selectLessonByNumber(number: Long): Query<Lessons> = selectLessonByNumber(number) { id,
      number_, title, title_ar, grammatical_focus, is_completed, created_at, updated_at ->
    Lessons(
      id,
      number_,
      title,
      title_ar,
      grammatical_focus,
      is_completed,
      created_at,
      updated_at
    )
  }

  public fun <T : Any> observeAllLessons(mapper: (
    id: Long,
    number: Long,
    title: String,
    title_ar: String?,
    grammatical_focus: String?,
    is_completed: Long,
    created_at: Long,
    updated_at: Long,
  ) -> T): Query<T> = Query(1_311_963_866, arrayOf("lessons"), driver, "MurajaaDatabase.sq",
      "observeAllLessons",
      "SELECT lessons.id, lessons.number, lessons.title, lessons.title_ar, lessons.grammatical_focus, lessons.is_completed, lessons.created_at, lessons.updated_at FROM lessons ORDER BY number") {
      cursor ->
    mapper(
      cursor.getLong(0)!!,
      cursor.getLong(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3),
      cursor.getString(4),
      cursor.getLong(5)!!,
      cursor.getLong(6)!!,
      cursor.getLong(7)!!
    )
  }

  public fun observeAllLessons(): Query<Lessons> = observeAllLessons { id, number, title, title_ar,
      grammatical_focus, is_completed, created_at, updated_at ->
    Lessons(
      id,
      number,
      title,
      title_ar,
      grammatical_focus,
      is_completed,
      created_at,
      updated_at
    )
  }

  public fun <T : Any> selectSettingByKey(key: String, mapper: (
    key: String,
    value_: String,
    updated_at: Long,
  ) -> T): Query<T> = SelectSettingByKeyQuery(key) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getLong(2)!!
    )
  }

  public fun selectSettingByKey(key: String): Query<App_settings> = selectSettingByKey(key) { key_,
      value_, updated_at ->
    App_settings(
      key_,
      value_,
      updated_at
    )
  }

  /**
   * @return The number of rows updated.
   */
  public fun upsertSrsCard(
    vocab_id: String,
    level: Long,
    ease_factor: Double,
    interval_days: Long,
    repetitions: Long,
    lapses: Long,
    next_review: Long,
    last_reviewed: Long?,
    state: String,
    created_at: Long,
    updated_at: Long,
  ): QueryResult<Long> {
    val result = driver.execute(1_376_993_337, """
        |INSERT OR REPLACE INTO srs_cards (
        |    vocab_id, level, ease_factor, interval_days, repetitions, lapses,
        |    next_review, last_reviewed, state, created_at, updated_at
        |) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """.trimMargin(), 11) {
          bindString(0, vocab_id)
          bindLong(1, level)
          bindDouble(2, ease_factor)
          bindLong(3, interval_days)
          bindLong(4, repetitions)
          bindLong(5, lapses)
          bindLong(6, next_review)
          bindLong(7, last_reviewed)
          bindString(8, state)
          bindLong(9, created_at)
          bindLong(10, updated_at)
        }
    notifyQueries(1_376_993_337) { emit ->
      emit("srs_cards")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun deleteSrsByVocabId(vocab_id: String): QueryResult<Long> {
    val result = driver.execute(727_502_722, """DELETE FROM srs_cards WHERE vocab_id = ?""", 1) {
          bindString(0, vocab_id)
        }
    notifyQueries(727_502_722) { emit ->
      emit("srs_cards")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun deleteAllSrsCards(): QueryResult<Long> {
    val result = driver.execute(1_131_005_737, """DELETE FROM srs_cards""", 0)
    notifyQueries(1_131_005_737) { emit ->
      emit("srs_cards")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun upsertVocabItem(
    id: String,
    lesson_id: Long,
    arabic: String,
    phonetic: String?,
    french: String,
    category: String,
    sub_category: String?,
    tags: String,
    example_ar: String?,
    example_fr: String?,
    sort_order: Long,
    created_at: Long,
    updated_at: Long,
  ): QueryResult<Long> {
    val result = driver.execute(-2_076_751_885, """
        |INSERT OR REPLACE INTO vocab_items (
        |    id, lesson_id, arabic, phonetic, french, category, sub_category,
        |    tags, example_ar, example_fr, sort_order, created_at, updated_at
        |) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """.trimMargin(), 13) {
          bindString(0, id)
          bindLong(1, lesson_id)
          bindString(2, arabic)
          bindString(3, phonetic)
          bindString(4, french)
          bindString(5, category)
          bindString(6, sub_category)
          bindString(7, tags)
          bindString(8, example_ar)
          bindString(9, example_fr)
          bindLong(10, sort_order)
          bindLong(11, created_at)
          bindLong(12, updated_at)
        }
    notifyQueries(-2_076_751_885) { emit ->
      emit("vocab_items")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun upsertPhrase(
    id: String,
    lesson_id: Long,
    arabic: String,
    phonetic: String?,
    french: String,
    type: String,
    grammar_note: String?,
    audio_path: String?,
    sort_order: Long,
    created_at: Long,
  ): QueryResult<Long> {
    val result = driver.execute(-1_851_819_260, """
        |INSERT OR REPLACE INTO phrases (
        |    id, lesson_id, arabic, phonetic, french, type, grammar_note, audio_path, sort_order, created_at
        |) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """.trimMargin(), 10) {
          bindString(0, id)
          bindLong(1, lesson_id)
          bindString(2, arabic)
          bindString(3, phonetic)
          bindString(4, french)
          bindString(5, type)
          bindString(6, grammar_note)
          bindString(7, audio_path)
          bindLong(8, sort_order)
          bindLong(9, created_at)
        }
    notifyQueries(-1_851_819_260) { emit ->
      emit("phrases")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun upsertSetting(
    key: String,
    value_: String,
    updated_at: Long,
  ): QueryResult<Long> {
    val result = driver.execute(1_007_205_221,
        """INSERT OR REPLACE INTO app_settings (key, value, updated_at) VALUES (?, ?, ?)""", 3) {
          bindString(0, key)
          bindString(1, value_)
          bindLong(2, updated_at)
        }
    notifyQueries(1_007_205_221) { emit ->
      emit("app_settings")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertEvalSession(
    id: String,
    lesson_id: Long,
    pillar: String,
    started_at: Long,
    completed_at: Long?,
    total_items: Long,
    correct_items: Long,
    estimated_level: String?,
  ): QueryResult<Long> {
    val result = driver.execute(-140_265_179, """
        |INSERT INTO eval_sessions (id, lesson_id, pillar, started_at, completed_at, total_items, correct_items, estimated_level)
        |VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """.trimMargin(), 8) {
          bindString(0, id)
          bindLong(1, lesson_id)
          bindString(2, pillar)
          bindLong(3, started_at)
          bindLong(4, completed_at)
          bindLong(5, total_items)
          bindLong(6, correct_items)
          bindString(7, estimated_level)
        }
    notifyQueries(-140_265_179) { emit ->
      emit("eval_sessions")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertEvalItem(
    session_id: String,
    item_id: String,
    item_type: String,
    question: String,
    expected_answer: String,
    user_answer: String?,
    is_correct: Long?,
    response_time_ms: Long?,
  ): QueryResult<Long> {
    val result = driver.execute(-2_051_971_356, """
        |INSERT INTO eval_items (session_id, item_id, item_type, question, expected_answer, user_answer, is_correct, response_time_ms)
        |VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """.trimMargin(), 8) {
          bindString(0, session_id)
          bindString(1, item_id)
          bindString(2, item_type)
          bindString(3, question)
          bindString(4, expected_answer)
          bindString(5, user_answer)
          bindLong(6, is_correct)
          bindLong(7, response_time_ms)
        }
    notifyQueries(-2_051_971_356) { emit ->
      emit("eval_items")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun updateEvalSession(
    completed_at: Long?,
    total_items: Long,
    correct_items: Long,
    estimated_level: String?,
    id: String,
  ): QueryResult<Long> {
    val result = driver.execute(554_227_989,
        """UPDATE eval_sessions SET completed_at = ?, total_items = ?, correct_items = ?, estimated_level = ? WHERE id = ?""",
        5) {
          bindLong(0, completed_at)
          bindLong(1, total_items)
          bindLong(2, correct_items)
          bindString(3, estimated_level)
          bindString(4, id)
        }
    notifyQueries(554_227_989) { emit ->
      emit("eval_sessions")
    }
    return result
  }

  private inner class SelectSrsByVocabIdQuery<out T : Any>(
    public val vocab_id: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("srs_cards", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("srs_cards", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-1_445_196_461,
        """SELECT srs_cards.vocab_id, srs_cards.level, srs_cards.ease_factor, srs_cards.interval_days, srs_cards.repetitions, srs_cards.lapses, srs_cards.next_review, srs_cards.last_reviewed, srs_cards.state, srs_cards.created_at, srs_cards.updated_at FROM srs_cards WHERE vocab_id = ?""",
        mapper, 1) {
      bindString(0, vocab_id)
    }

    override fun toString(): String = "MurajaaDatabase.sq:selectSrsByVocabId"
  }

  private inner class SelectDueCardsQuery<out T : Any>(
    public val next_review: Long,
    public val `value`: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("srs_cards", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("srs_cards", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-680_788_441, """
    |SELECT srs_cards.vocab_id, srs_cards.level, srs_cards.ease_factor, srs_cards.interval_days, srs_cards.repetitions, srs_cards.lapses, srs_cards.next_review, srs_cards.last_reviewed, srs_cards.state, srs_cards.created_at, srs_cards.updated_at FROM srs_cards
    |WHERE next_review <= ? AND state != 'MASTERED'
    |ORDER BY next_review ASC, level ASC
    |LIMIT ?
    """.trimMargin(), mapper, 2) {
      bindLong(0, next_review)
      bindLong(1, value)
    }

    override fun toString(): String = "MurajaaDatabase.sq:selectDueCards"
  }

  private inner class SelectDueCardsWithLessonQuery<out T : Any>(
    public val lesson_id: Long,
    public val next_review: Long,
    public val `value`: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("srs_cards", "vocab_items", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("srs_cards", "vocab_items", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(1_374_335_781, """
    |SELECT s.vocab_id, s.level, s.ease_factor, s.interval_days, s.repetitions, s.lapses, s.next_review, s.last_reviewed, s.state, s.created_at, s.updated_at FROM srs_cards s
    |JOIN vocab_items v ON s.vocab_id = v.id
    |WHERE v.lesson_id = ? AND s.next_review <= ? AND s.state != 'MASTERED'
    |ORDER BY s.next_review ASC, s.level ASC
    |LIMIT ?
    """.trimMargin(), mapper, 3) {
      bindLong(0, lesson_id)
      bindLong(1, next_review)
      bindLong(2, value)
    }

    override fun toString(): String = "MurajaaDatabase.sq:selectDueCardsWithLesson"
  }

  private inner class ObserveDueCountWithLessonQuery<out T : Any>(
    public val lesson_id: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("srs_cards", "vocab_items", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("srs_cards", "vocab_items", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-1_370_892_039, """
    |SELECT COUNT(*) AS value FROM srs_cards s
    |JOIN vocab_items v ON s.vocab_id = v.id
    |WHERE v.lesson_id = ? AND s.next_review <= (strftime('%s', 'now')) AND s.state != 'MASTERED'
    """.trimMargin(), mapper, 1) {
      bindLong(0, lesson_id)
    }

    override fun toString(): String = "MurajaaDatabase.sq:observeDueCountWithLesson"
  }

  private inner class SelectVocabByLessonQuery<out T : Any>(
    public val lesson_id: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("vocab_items", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("vocab_items", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(116_743_842,
        """SELECT vocab_items.id, vocab_items.lesson_id, vocab_items.arabic, vocab_items.phonetic, vocab_items.french, vocab_items.category, vocab_items.sub_category, vocab_items.tags, vocab_items.example_ar, vocab_items.example_fr, vocab_items.sort_order, vocab_items.created_at, vocab_items.updated_at FROM vocab_items WHERE lesson_id = ? ORDER BY sort_order, id""",
        mapper, 1) {
      bindLong(0, lesson_id)
    }

    override fun toString(): String = "MurajaaDatabase.sq:selectVocabByLesson"
  }

  private inner class SelectVocabByIdQuery<out T : Any>(
    public val id: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("vocab_items", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("vocab_items", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-587_594_875,
        """SELECT vocab_items.id, vocab_items.lesson_id, vocab_items.arabic, vocab_items.phonetic, vocab_items.french, vocab_items.category, vocab_items.sub_category, vocab_items.tags, vocab_items.example_ar, vocab_items.example_fr, vocab_items.sort_order, vocab_items.created_at, vocab_items.updated_at FROM vocab_items WHERE id = ?""",
        mapper, 1) {
      bindString(0, id)
    }

    override fun toString(): String = "MurajaaDatabase.sq:selectVocabById"
  }

  private inner class SelectPhrasesByLessonQuery<out T : Any>(
    public val lesson_id: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("phrases", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("phrases", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(1_880_155_153,
        """SELECT phrases.id, phrases.lesson_id, phrases.arabic, phrases.phonetic, phrases.french, phrases.type, phrases.grammar_note, phrases.audio_path, phrases.sort_order, phrases.created_at FROM phrases WHERE lesson_id = ? ORDER BY sort_order, id""",
        mapper, 1) {
      bindLong(0, lesson_id)
    }

    override fun toString(): String = "MurajaaDatabase.sq:selectPhrasesByLesson"
  }

  private inner class SelectLessonByNumberQuery<out T : Any>(
    public val number: Long,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("lessons", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("lessons", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(1_586_274_864,
        """SELECT lessons.id, lessons.number, lessons.title, lessons.title_ar, lessons.grammatical_focus, lessons.is_completed, lessons.created_at, lessons.updated_at FROM lessons WHERE number = ?""",
        mapper, 1) {
      bindLong(0, number)
    }

    override fun toString(): String = "MurajaaDatabase.sq:selectLessonByNumber"
  }

  private inner class SelectSettingByKeyQuery<out T : Any>(
    public val key: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("app_settings", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("app_settings", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(1_811_653_232,
        """SELECT app_settings.key, app_settings.value, app_settings.updated_at FROM app_settings WHERE key = ?""",
        mapper, 1) {
      bindString(0, key)
    }

    override fun toString(): String = "MurajaaDatabase.sq:selectSettingByKey"
  }
}
