package com.murajaa.`data`.db

import kotlin.Long
import kotlin.String

public data class Phrases(
  public val id: String,
  public val lesson_id: Long,
  public val arabic: String,
  public val phonetic: String?,
  public val french: String,
  public val type: String,
  public val grammar_note: String?,
  public val audio_path: String?,
  public val sort_order: Long,
  public val created_at: Long,
)
