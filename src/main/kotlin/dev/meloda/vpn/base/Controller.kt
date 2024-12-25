package dev.meloda.vpn.base

import io.ktor.server.routing.*

abstract class Controller {
    protected abstract fun Route.routes()
    fun createRoutes(route: Route) = with(route) { routes() }
}