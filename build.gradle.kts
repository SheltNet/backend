plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlin.plugin.serialization)
    alias(libs.plugins.ksp)
}

group = "dev.meloda.shelt"
version = "0.0.1"

application {
    mainClass.set("dev.meloda.shelt.ApplicationKt")

    val isDevelopment: Boolean = project.ext.has("development")
    applicationDefaultJvmArgs = listOf("-Dio.ktor.development=$isDevelopment")
}

repositories {
    val nexusMavenUrl = providers.gradleProperty("NEXUS_MAVEN_URL")
        .orElse(providers.environmentVariable("NEXUS_MAVEN_URL"))
        .orNull

    if (!nexusMavenUrl.isNullOrBlank()) {
        maven(url = uri(nexusMavenUrl))
    }

    mavenCentral()
    maven { url = uri("https://packages.confluent.io/maven/") }
    maven { url = uri("https://jitpack.io") }
}

kotlin {
    compilerOptions {
        if (System.getProperty("idea.active") == "true") {
            freeCompilerArgs.addAll(listOf("-Xdebug"))
        }

        freeCompilerArgs.addAll(listOf("-Xcontext-parameters"))
    }
}

ktor {
    fatJar {
        archiveFileName.set("app.jar")
    }
}

dependencies {
    implementation(libs.koin.ktor)

    implementation(libs.koin.logger.slf4j)

    implementation(libs.logback.classic)

    implementation(libs.postgresql)
    implementation(libs.h2)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.kotlin.datetime)
    implementation(libs.sqlite.jdbc)

    implementation(libs.khealth)

    implementation(libs.ktor.server.request.validation)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.server.rate.limit)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.websockets)
    implementation(libs.ktor.server.auto.head.response)
    implementation(libs.ktor.server.conditional.headers)
    implementation(libs.ktor.server.caching.headers)
    implementation(libs.ktor.server.cors)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.call.logging)
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.serialization.kotlinx.json)

    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.logging)
    implementation(libs.ktor.client.content.negotiation)

    implementation(libs.org.mindrot.jbcrypt)
    implementation(libs.org.jetbrains.kotlinx.serialization.json)

    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.kotlin.test.junit)
}
