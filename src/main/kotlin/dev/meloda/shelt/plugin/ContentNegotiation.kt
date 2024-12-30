package dev.meloda.shelt.plugin

import com.google.gson.ExclusionStrategy
import com.google.gson.FieldAttributes
import dev.meloda.shelt.annotation.Exclude
import io.ktor.serialization.gson.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*

fun Application.configureContentNegotiation() {
    install(ContentNegotiation) {
        gson {
            setPrettyPrinting()
            serializeNulls()

            setExclusionStrategies(
                object : ExclusionStrategy {
                    override fun shouldSkipField(f: FieldAttributes): Boolean {
                        return f.getAnnotation(Exclude::class.java) != null
                    }

                    override fun shouldSkipClass(clazz: Class<*>): Boolean = false
                }
            )
        }
    }
}
