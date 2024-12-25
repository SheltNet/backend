package dev.meloda.vpn.controller

import dev.meloda.ExposedUser
import dev.meloda.vpn.base.Controller
import io.ktor.server.response.*
import io.ktor.server.routing.*

class TestController : Controller() {

    override fun Route.routes() {
        route("/test") {
            get {
                call.respondText { "TEST" }
            }

            get("cn") {
                call.respond(ExposedUser("Danil", 22))

            }
        }
    }
}