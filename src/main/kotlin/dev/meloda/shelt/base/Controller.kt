package dev.meloda.shelt.base

import io.ktor.server.plugins.requestvalidation.*
import io.ktor.server.routing.*

typealias RouteValidation = RequestValidationConfig.() -> Unit

abstract class Controller {

    protected open var validation: RouteValidation? = null
    protected abstract fun Route.routes()

    protected fun Route.installValidation() {
        validation?.let {
            install(RequestValidation) {
                it.invoke(this)
            }
        }
    }

    fun createRoutes(route: Route) = with(route) {
        routes()
    }
}
