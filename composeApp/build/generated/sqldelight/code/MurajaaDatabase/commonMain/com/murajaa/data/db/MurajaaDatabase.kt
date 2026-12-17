package com.murajaa.`data`.db

import app.cash.sqldelight.Transacter
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.murajaa.`data`.db.composeApp.newInstance
import com.murajaa.`data`.db.composeApp.schema
import kotlin.Unit

public interface MurajaaDatabase : Transacter {
  public val murajaaDatabaseQueries: MurajaaDatabaseQueries

  public companion object {
    public val Schema: SqlSchema<QueryResult.Value<Unit>>
      get() = MurajaaDatabase::class.schema

    public operator fun invoke(driver: SqlDriver): MurajaaDatabase =
        MurajaaDatabase::class.newInstance(driver)
  }
}
