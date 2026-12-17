package com.murajaa.`data`.db.composeApp

import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.murajaa.`data`.db.MurajaaDatabase
import com.murajaa.`data`.db.MurajaaDatabaseQueries
import kotlin.Long
import kotlin.Unit
import kotlin.reflect.KClass

internal val KClass<MurajaaDatabase>.schema: SqlSchema<QueryResult.Value<Unit>>
  get() = MurajaaDatabaseImpl.Schema

internal fun KClass<MurajaaDatabase>.newInstance(driver: SqlDriver): MurajaaDatabase =
    MurajaaDatabaseImpl(driver)

private class MurajaaDatabaseImpl(
  driver: SqlDriver,
) : TransacterImpl(driver),
    MurajaaDatabase {
  override val murajaaDatabaseQueries: MurajaaDatabaseQueries = MurajaaDatabaseQueries(driver)

  public object Schema : SqlSchema<QueryResult.Value<Unit>> {
    override val version: Long
      get() = 1

    override fun create(driver: SqlDriver): QueryResult.Value<Unit> {
      driver.execute(null, """
          |CREATE TABLE vocab_items (
          |    id TEXT NOT NULL PRIMARY KEY,
          |    lesson_id INTEGER NOT NULL,
          |    arabic TEXT NOT NULL,
          |    phonetic TEXT,
          |    french TEXT NOT NULL,
          |    category TEXT NOT NULL,
          |    sub_category TEXT,
          |    tags TEXT NOT NULL,
          |    example_ar TEXT,
          |    example_fr TEXT,
          |    sort_order INTEGER NOT NULL,
          |    created_at INTEGER NOT NULL,
          |    updated_at INTEGER NOT NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE srs_cards (
          |    vocab_id TEXT NOT NULL PRIMARY KEY,
          |    level INTEGER NOT NULL DEFAULT 0,
          |    ease_factor REAL NOT NULL DEFAULT 2.5,
          |    interval_days INTEGER NOT NULL DEFAULT 0,
          |    repetitions INTEGER NOT NULL DEFAULT 0,
          |    lapses INTEGER NOT NULL DEFAULT 0,
          |    next_review INTEGER NOT NULL,
          |    last_reviewed INTEGER,
          |    state TEXT NOT NULL DEFAULT 'NEW',
          |    created_at INTEGER NOT NULL,
          |    updated_at INTEGER NOT NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE phrases (
          |    id TEXT NOT NULL PRIMARY KEY,
          |    lesson_id INTEGER NOT NULL,
          |    arabic TEXT NOT NULL,
          |    phonetic TEXT,
          |    french TEXT NOT NULL,
          |    type TEXT NOT NULL,
          |    grammar_note TEXT,
          |    audio_path TEXT,
          |    sort_order INTEGER NOT NULL,
          |    created_at INTEGER NOT NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE lessons (
          |    id INTEGER NOT NULL PRIMARY KEY,
          |    number INTEGER NOT NULL UNIQUE,
          |    title TEXT NOT NULL,
          |    title_ar TEXT,
          |    grammatical_focus TEXT,
          |    is_completed INTEGER NOT NULL DEFAULT 0,
          |    created_at INTEGER NOT NULL,
          |    updated_at INTEGER NOT NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE app_settings (
          |    key TEXT NOT NULL PRIMARY KEY,
          |    value TEXT NOT NULL,
          |    updated_at INTEGER NOT NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE eval_sessions (
          |    id TEXT NOT NULL PRIMARY KEY,
          |    lesson_id INTEGER NOT NULL,
          |    pillar TEXT NOT NULL,
          |    started_at INTEGER NOT NULL,
          |    completed_at INTEGER,
          |    total_items INTEGER NOT NULL,
          |    correct_items INTEGER NOT NULL,
          |    estimated_level TEXT
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE eval_items (
          |    id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
          |    session_id TEXT NOT NULL,
          |    item_id TEXT NOT NULL,
          |    item_type TEXT NOT NULL,
          |    question TEXT NOT NULL,
          |    expected_answer TEXT NOT NULL,
          |    user_answer TEXT,
          |    is_correct INTEGER,
          |    response_time_ms INTEGER
          |)
          """.trimMargin(), 0)
      return QueryResult.Unit
    }

    override fun migrate(
      driver: SqlDriver,
      oldVersion: Long,
      newVersion: Long,
      vararg callbacks: AfterVersion,
    ): QueryResult.Value<Unit> = QueryResult.Unit
  }
}
