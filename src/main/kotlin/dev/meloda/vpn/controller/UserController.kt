package dev.meloda.vpn.controller

import dev.meloda.vpn.base.Controller
import dev.meloda.vpn.common.respondSuccess
import dev.meloda.vpn.model.UserEntity
import dev.meloda.vpn.service.UserService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.routing.*

class UserController(private val service: UserService) : Controller() {

    override fun Route.routes() {
        get("/users") {
            val users = service.getAll()
            respondSuccess { users }
        }
        post("/users") {
            val user = call.receive<UserEntity>()
            val id = service.insert(user)
            respondSuccess(HttpStatusCode.Created) { id }
        }
    }
}