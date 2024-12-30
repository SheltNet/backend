package dev.meloda.shelt.controller

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.common.respondSuccess
import dev.meloda.shelt.service.TokenService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import java.util.*

class TokenController(private val service: TokenService) : Controller() {

    override fun Route.routes() {
        route("/tokens") {
            get {
                val tokens = service.getAll()
                respondSuccess { tokens }
            }
            post {
                val body = call.receive<CreateToken>()
                val id = service.insert(body.token)
                respondSuccess(HttpStatusCode.Created) { id }
            }
            delete("{id}") {
                val id = call.parameters["id"]!!.let(UUID::fromString)
                if (service.delete(id = id)) {
                    respondSuccess { 1 }
                }
            }
            patch("{id}") {
                val id = call.parameters["id"]!!.let(UUID::fromString)
                val current = service.getById(id)!!
                val body = call.receive<UpdateToken>()
                val new = body.token ?: current
                if (service.update(id = id, item = new)) {
                    respondSuccess { new }
                }
            }
            get("{token}/exists") {
                val token = call.parameters["token"]!!
                val exists = service.exists(token)
                respondSuccess { exists }
            }
        }
    }
}

private data class CreateToken(
    val token: String
)

private data class UpdateToken(
    val token: String?
)