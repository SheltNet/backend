package dev.meloda.vpn.plugin

import dev.meloda.applicationDb
import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database

fun Application.configureDatabase() {
    applicationDb = connectToPostgres(true)
}

private fun Application.connectToPostgres(embedded: Boolean): Database {
    Class.forName("org.postgresql.Driver")
    if (embedded) {
        log.info("Using embedded H2 database for testing; replace this flag to use postgres")
        return Database.connect(
            url = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
            user = "root",
            password = ""
        )
    } else {
        val url = environment.config.property("postgres.url").getString()
        log.info("Connecting to postgres database at $url")
        val user = environment.config.property("postgres.user").getString()
        val password = environment.config.property("postgres.password").getString()

        return Database.connect(
            url = "jdbc:postgresql://$url",
            driver = "org.postgresql.Driver",
            user = user,
            password = password
        )
    }
}
