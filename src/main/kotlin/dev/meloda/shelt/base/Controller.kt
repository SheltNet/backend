package dev.meloda.shelt.base

import io.ktor.server.plugins.requestvalidation.*
import io.ktor.server.routing.*

interface Controller {

    val basePath: String
    val requiresAuth: Boolean get() = true

    val validation: RouteValidation? get() = null

    fun Route.installValidation() {
        validation?.let {
            install(RequestValidation) {
                it.invoke(this)
            }
        }
    }

    fun Route.applyRoutes()

    fun registerRoutes(route: Route) = with(route) {
        applyRoutes()
    }
}
