package com.murajaa.platform.db

import com.murajaa.data.db.MurajaaDatabase
// TODO: Re-enable when SQLDelight dependencies are resolved
// import com.squareup.sqldelight.db.SqlDriver
// import com.squareup.sqldelight.sqlite.driver.JdbcSqliteDriver
import java.io.File

// Desktop database driver factory - mock for now
class DesktopDatabaseFactory {

    fun createDatabase(): MurajaaDatabase {
        // TODO: Re-enable when SQLDelight dependencies are resolved
        // val dbFile = File(System.getProperty("user.home"), ".murajaa/murajaa.db")
        // dbFile.parentFile?.mkdirs()
        // val driver: SqlDriver = JdbcSqliteDriver(
        //     MurajaaDatabase.Schema,
        //     "jdbc:sqlite:${dbFile.absolutePath}"
        // )
        // return MurajaaDatabase(driver)
        
        // Mock database for now - will be replaced when SQLDelight is configured
        throw UnsupportedOperationException("SQLDelight not configured for desktop yet. Use Android target or configure SQLDelight JDBC driver.")
    }
}

// For use in Desktop Main
fun provideDatabase(): MurajaaDatabase {
    return DesktopDatabaseFactory().createDatabase()
}