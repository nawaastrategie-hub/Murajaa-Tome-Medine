package com.murajaa.`data`.db

import kotlin.Long
import kotlin.String

public data class Eval_items(
  public val id: Long,
  public val session_id: String,
  public val item_id: String,
  public val item_type: String,
  public val question: String,
  public val expected_answer: String,
  public val user_answer: String?,
  public val is_correct: Long?,
  public val response_time_ms: Long?,
)
