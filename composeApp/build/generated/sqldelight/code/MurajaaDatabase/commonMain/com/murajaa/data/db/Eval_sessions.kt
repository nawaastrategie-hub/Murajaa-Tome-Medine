package com.murajaa.`data`.db

import kotlin.Long
import kotlin.String

public data class Eval_sessions(
  public val id: String,
  public val lesson_id: Long,
  public val pillar: String,
  public val started_at: Long,
  public val completed_at: Long?,
  public val total_items: Long,
  public val correct_items: Long,
  public val estimated_level: String?,
)
