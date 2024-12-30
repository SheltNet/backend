package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.model.UserEntity
import dev.meloda.shelt.service.UserService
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
                    telegramId = user.telegramUserId,
                    token = user.token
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
            val body = call.receive<UpdateUser>()
            val new = current.copy(
                token = body.token ?: current.token
            )

            if (service.update(id, new)) {
                respondSuccess { new }
            }
        }
    }
}

private data class CreateUser(
    val telegramUserId: Int,
    val token: String
)

private data class UpdateUser(
    val token: String?
)