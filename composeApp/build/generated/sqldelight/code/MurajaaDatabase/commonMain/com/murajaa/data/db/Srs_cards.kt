package com.murajaa.`data`.db

import kotlin.Double
import kotlin.Long
import kotlin.String

public data class Srs_cards(
  public val vocab_id: String,
  public val level: Long,
  public val ease_factor: Double,
  public val interval_days: Long,
  public val repetitions: Long,
  public val lapses: Long,
  public val next_review: Long,
  public val last_reviewed: Long?,
  public val state: String,
  public val created_at: Long,
  public val updated_at: Long,
)
