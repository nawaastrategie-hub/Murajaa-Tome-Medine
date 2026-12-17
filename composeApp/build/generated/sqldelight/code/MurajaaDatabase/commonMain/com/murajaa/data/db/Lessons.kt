package com.murajaa.`data`.db

import kotlin.Long
import kotlin.String

public data class Lessons(
  public val id: Long,
  public val number: Long,
  public val title: String,
  public val title_ar: String?,
  public val grammatical_focus: String?,
  public val is_completed: Long,
  public val created_at: Long,
  public val updated_at: Long,
)
