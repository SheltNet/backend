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
            val user = call.receive<CreateUser>()
            val id = service.insert(
                UserEntity(
                    id = user.telegramUserId,
                    secret = user.secret
                )
            )
            respondSuccess(HttpStatusCode.Created) { id }
        }
        delete("/users/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()!!
            if (service.delete(id)) {
                respondSuccess { 1 }
            }
        }
        patch("/users/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()!!
            val current = service.getById(id)!!
            val user = call.receive<UpdateUser>()
            val new = current.copy(
                secret = user.secret ?: current.secret
            )

            if (service.update(id, new)) {
                respondSuccess { 1 }
            }
        }
    }
}

private data class CreateUser(
    val telegramUserId: Int,
    val secret: String
)

private data class UpdateUser(
    val secret: String?
)