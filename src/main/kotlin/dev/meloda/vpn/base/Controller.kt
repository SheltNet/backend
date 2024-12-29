package dev.meloda.vpn.base

import dev.meloda.vpn.config.Environment
import dev.meloda.vpn.controller.XUIController
import io.ktor.server.routing.*

abstract class Controller {
    protected abstract fun Route.routes()

    fun createRoutes(route: Route) = with(route) {
        if (Environment.API_ONLY_FOR_SUBS && this@Controller !is XUIController) {
            return@with
        }

        routes()
    }
}