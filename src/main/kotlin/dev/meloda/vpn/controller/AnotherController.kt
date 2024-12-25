package dev.meloda.vpn.controller

import dev.meloda.vpn.base.Controller
import io.ktor.server.response.*
import io.ktor.server.routing.*

class AnotherController : Controller() {

    override fun Route.routes() {
        get("/another") {
            call.respondText { "Another, wow!" }
        }

        get("/crash") {
            val a = 1 / 0
            call.respondText { "Divide by zero" }
        }
    }
}