package dev.meloda.shelt.plugin

import dev.meloda.shelt.applicationDb
import dev.meloda.shelt.config.DatabaseType
import dev.meloda.shelt.config.Environment
import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database
import java.io.File

fun Application.configureDatabase() {
    applicationDb = connectToPostgres()
}

private fun Application.connectToPostgres(): Database {
    Class.forName("org.postgresql.Driver")
    when (Environment.DATABASE_TYPE) {
        DatabaseType.MEMORY -> {
            log.info("Using test db in memory")
            return Database.connect(
                url = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
                user = "root",
                password = ""
            )
        }

        DatabaseType.SQLITE -> {
            val folderPath = "${Environment.DATA_FOLDER}/db"
            val filePath = "$folderPath/database.db"

            log.info("Connecting to sqlite at $filePath")

            File(folderPath).apply {
                if (!exists()) mkdirs()
            }

            val jdbcURL = "jdbc:sqlite:$filePath"
            return Database.connect(jdbcURL, "org.sqlite.JDBC")
        }

        DatabaseType.POSTGRES -> {
            log.info("Connecting to postgres database at ${Environment.POSTGRES_URL}/${Environment.POSTGRES_DB}")
            return Database.connect(
                url = "jdbc:postgresql://${Environment.POSTGRES_URL}/${Environment.POSTGRES_DB}",
                driver = "org.postgresql.Driver",
                user = Environment.POSTGRES_USER,
                password = Environment.POSTGRES_PASSWORD
            )
        }
    }
}