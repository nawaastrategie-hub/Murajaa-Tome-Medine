package com.murajaa.`data`.db

import kotlin.Long
import kotlin.String

public data class Vocab_items(
  public val id: String,
  public val lesson_id: Long,
  public val arabic: String,
  public val phonetic: String?,
  public val french: String,
  public val category: String,
  public val sub_category: String?,
  public val tags: String,
  public val example_ar: String?,
  public val example_fr: String?,
  public val sort_order: Long,
  public val created_at: Long,
  public val updated_at: Long,
)
