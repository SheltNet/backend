package dev.meloda.shelt.plugin

import dev.meloda.shelt.config.DatabaseType
import dev.meloda.shelt.config.Environment
import dev.meloda.shelt.database.*
import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import java.io.File

fun Application.configureDatabase() {
    Class.forName("org.postgresql.Driver")
    when (Environment.databaseType) {
        DatabaseType.MEMORY -> {
            log.info("Using test db in memory")
            Database.connect(
                url = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
                user = "root",
                password = ""
            )
        }

        DatabaseType.SQLITE -> {
            val folderPath = "${Environment.dataFolder}/db"
            val filePath = "$folderPath/database.db"

            log.info("Connecting to sqlite at $filePath")

            File(folderPath).apply {
                if (!exists()) mkdirs()
            }

            val jdbcURL = "jdbc:sqlite:$filePath"
            Database.connect(jdbcURL, "org.sqlite.JDBC")
        }

        DatabaseType.POSTGRES -> {
            log.info("Connecting to postgres database at ${Environment.postgresUrl}/${Environment.postgresDb}")
            Database.connect(
                url = "jdbc:postgresql://${Environment.postgresUrl}/${Environment.postgresDb}",
                driver = "org.postgresql.Driver",
                user = Environment.postgresUser,
                password = Environment.postgresPassword
            )
        }
    }

    transaction {
        val tables =
            arrayOf(
                InvitesTable,
                NodesTable,
                UsersTable,
                InviteNodesTable,
                SubscriptionsTable,
                UserNodesTable
            )

        SchemaUtils.create(tables = tables)
    }
}
