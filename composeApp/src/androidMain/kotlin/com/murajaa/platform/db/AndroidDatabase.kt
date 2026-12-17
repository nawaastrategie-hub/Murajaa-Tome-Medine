package com.murajaa.platform.db

import android.content.Context
import com.murajaa.data.db.MurajaaDatabase
import com.squareup.sqldelight.android.AndroidSqliteDriver
import com.squareup.sqldelight.db.SqlDriver

// Android database driver factory
class AndroidDatabaseFactory(private val context: Context) {

    fun createDatabase(): MurajaaDatabase {
        val driver: SqlDriver = AndroidSqliteDriver(
            MurajaaDatabase.Schema,
            context,
            "murajaa.db"
        )
        return MurajaaDatabase(driver)
    }
}

// For use in Android MainActivity
fun provideDatabase(context: Context): MurajaaDatabase {
    return AndroidDatabaseFactory(context).createDatabase()
}