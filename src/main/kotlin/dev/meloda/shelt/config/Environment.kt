package dev.meloda.shelt.config

import dev.meloda.shelt.common.getEnvOrElse
import dev.meloda.shelt.common.getEnvOrNull
import io.ktor.server.application.*
import java.io.File
import java.util.*

object Environment {

    // TODO: 26.12.2024, Danil Nikolaev: improve
    val IS_IN_DOCKER = getEnvOrElse("IS_DOCKER") { "false" }.toBooleanStrict()
    val PROJECT_FOLDER: String = if (IS_IN_DOCKER) "" else System.getProperty("user.dir")
    val CONFIG_FOLDER: String = "$PROJECT_FOLDER/config"
    val DATA_FOLDER: String = "$PROJECT_FOLDER/data"

    private val properties: Properties? by lazy {
        val configPropertiesFile = File("$CONFIG_FOLDER/config.properties")
        if (configPropertiesFile.exists()) {
            Properties().apply { load(configPropertiesFile.inputStream()) }
        } else {
            null
        }
    }

    val HOST: String by lazy {
        val key = "HOST"
        val defaultValue = "0.0.0.0"

        properties?.getProperty(key) ?: getEnvOrNull(key) ?: defaultValue
    }

    val PORT: Int by lazy {
        val key = "PORT"
        val defaultValue = 8080

        properties?.getProperty(key)?.toIntOrNull() ?: getEnvOrNull(key)?.toIntOrNull() ?: defaultValue
    }

    val DATABASE_TYPE: DatabaseType by lazy {
        val key = "DATABASE_TYPE"
        val defaultValue = DatabaseType.MEMORY.name

        val value = properties
            ?.getProperty(key)
            ?: getEnvOrNull(key)
            ?: defaultValue

        DatabaseType.valueOf(value)
    }

    val POSTGRES_DB: String by lazy {
        val key = "POSTGRES_DB"
        val defaultValue = "postgres"

        properties?.getProperty(key) ?: getEnvOrNull(key) ?: defaultValue
    }

    val POSTGRES_URL: String by lazy {
        val key = "POSTGRES_URL"
        val defaultValue = "postgres:5432"

        properties?.getProperty(key) ?: getEnvOrNull(key) ?: defaultValue
    }

    val POSTGRES_USER: String by lazy {
        val key = "POSTGRES_USER"
        val defaultValue = "postgres"

        properties?.getProperty(key) ?: getEnvOrNull(key) ?: defaultValue
    }

    val POSTGRES_PASSWORD: String by lazy {
        val key = "POSTGRES_PASSWORD"
        val defaultValue = "postgres"

        properties?.getProperty(key) ?: getEnvOrNull(key) ?: defaultValue
    }

    val PROFILE_TITLE: String? by lazy {
        val key = "PROFILE_TITLE"

        properties?.getProperty(key) ?: getEnvOrNull(key)
    }

    val PROFILE_UPDATE_INTERVAL: Int? by lazy {
        val key = "PROFILE_UPDATE_INTERVAL"

        properties?.getProperty(key)?.toIntOrNull() ?: getEnvOrNull(key)?.toIntOrNull()
    }

    val API_KEY: String by lazy {
        val key = "API_KEY"
        val defaultValue = "xapikey"

        properties?.getProperty(key) ?: getEnvOrNull(key) ?: defaultValue
    }

    fun Application.initEnvironment() {
        log.info("Database type: $DATABASE_TYPE")
    }
}
