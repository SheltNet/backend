package dev.meloda.shelt.config

import dev.meloda.shelt.common.getEnvOrNull
import dev.meloda.shelt.common.toUUID
import dev.meloda.shelt.utils.Utils
import io.ktor.server.application.*
import java.io.File
import java.util.*

object Environment {

    val isInDocker = Utils.isRunningInDocker()
    val projectFolder: String = if (isInDocker) "" else System.getProperty("user.dir")
    val configFolder: String = "$projectFolder/config"
    val dataFolder: String = "$projectFolder/data"

    private val properties: Properties? by lazy {
        val configPropertiesFile = File("$configFolder/config.properties")
        if (configPropertiesFile.exists()) {
            Properties().apply { load(configPropertiesFile.inputStream()) }
        } else {
            null
        }
    }

    val host: String by lazy {
        get("HOST", "0.0.0.0")
    }

    val port: Int by lazy {
        get("PORT", 8080)
    }

    val enableStats: Boolean by lazy {
        get("ENABLE_STATS", false)
    }

    val enableAutoDeploy: Boolean by lazy {
        get("ENABLE_AUTO_DEPLOY", false)
    }

    val enableEvents: Boolean by lazy {
        get("ENABLE_EVENTS", false)
    }

    val enablePaymentNotifier: Boolean by lazy {
        get("ENABLE_EXPIRATION_NOTIFIER", false)
    }

    val enableUserStatusManager: Boolean by lazy {
        get("ENABLE_USER_STATUS_MANAGER", false)
    }

    val enableNodeStatusManager: Boolean by lazy {
        get("ENABLE_NODE_STATUS_MANAGER", false)
    }

    val panelLogin: String by lazy {
        require("PANEL_LOGIN")
    }

    val panelPassword: String by lazy {
        require("PANEL_PASSWORD")
    }

    val supportUrl: String? by lazy {
        get("SUPPORT_URL", "").trim().ifEmpty { null }
    }

    val announcement: String? by lazy {
        get("ANNOUNCEMENT", "").trim().ifEmpty { null }
    }

    val happProviderId: String? by lazy {
        get("HAPP_PROVIDER_ID", "").trim().ifEmpty { null }
    }

    val happRoutingBase64: String? by lazy {
        get("HAPP_ROUTING_BASE64", "").trim().ifEmpty { null }
    }

    val adminIds: List<UUID> by lazy {
        get("ADMIN_IDS", "").trim().ifEmpty { null }?.split(",")?.map(String::toUUID) ?: emptyList()
    }

    val databaseType: DatabaseType by lazy {
        DatabaseType.valueOf(get("DATABASE_TYPE", DatabaseType.MEMORY.name))
    }

    val postgresDb: String by lazy {
        get("POSTGRES_DB", "postgres")
    }

    val postgresUrl: String by lazy {
        get("POSTGRES_URL", "postgres:5432")
    }

    val postgresUser: String by lazy {
        get("POSTGRES_USER", "postgres")
    }

    val postgresPassword: String by lazy {
        requireNonBlank("POSTGRES_PASSWORD")
    }

    val profileTitle: String? by lazy {
        get("PROFILE_TITLE")
    }

    val profileUpdateInterval: Int? by lazy {
        get("PROFILE_UPDATE_INTERVAL")
    }

    val apiKey: String by lazy {
        requireNonBlank("API_KEY")
    }

    val mainBotUsername: String by lazy {
        require("MAIN_BOT_USERNAME")
    }

    val nodeBearer: String by lazy {
        requireNonBlank("NODE_BEARER")
    }

    val nodeDeployTimeout: Long by lazy {
        get("NODE_DEPLOY_TIMEOUT", 5000)
    }

    fun Application.initEnvironment() {
        apiKey
        nodeBearer

        if (databaseType == DatabaseType.POSTGRES) {
            postgresPassword
        }

        log.info("Docker: $isInDocker")
        log.info("Database type: $databaseType")
    }

    private inline fun <reified T> require(key: String): T {
        return requireNotNull(get(key)) {
            "No $key was defined in environment"
        }
    }

    private fun requireNonBlank(key: String): String {
        return require<String>(key).also {
            require(it.isNotBlank()) {
                "$key must not be blank"
            }
        }
    }

    private inline fun <reified T> get(key: String, defaultValue: T): T {
        return get(key) ?: defaultValue
    }

    private inline fun <reified T> get(key: String): T? {
        return when (val clazz = T::class) {
            String::class -> {
                properties?.getProperty(key) ?: getEnvOrNull(key)
            }

            Boolean::class -> {
                properties?.getProperty(key)?.toBooleanStrictOrNull() ?: getEnvOrNull(key)?.toBooleanStrictOrNull()
            }

            Int::class -> {
                properties?.getProperty(key)?.toIntOrNull() ?: getEnvOrNull(key)?.toIntOrNull()
            }

            Long::class -> {
                properties?.getProperty(key)?.toLongOrNull() ?: getEnvOrNull(key)?.toLongOrNull()
            }

            else -> throw IllegalArgumentException("Unsupported class $clazz")
        } as? T?
    }
}
