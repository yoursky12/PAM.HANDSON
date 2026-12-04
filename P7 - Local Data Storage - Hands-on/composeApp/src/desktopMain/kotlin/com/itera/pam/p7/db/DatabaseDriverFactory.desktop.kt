package com.itera.pam.p7.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        // Simpan database ke berkas lokal agar data tetap bertahan lintas restart.
        val dbFile = File("catatan.db")
        val isNewDatabase = !dbFile.exists() || dbFile.length() == 0L
        val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
        if (isNewDatabase) {
            AppDatabase.Schema.create(driver)
        }
        return driver
    }
}
