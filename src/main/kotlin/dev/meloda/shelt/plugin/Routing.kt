package dev.meloda.shelt.plugin

import dev.meloda.shelt.base.Controller
import dev.meloda.shelt.model.RoutesMountConfig
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.ratelimit.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.transactions.transaction

fun Application.configureRouting(
    controllers: List<Controller>,
    config: RoutesMountConfig = RoutesMountConfig(),
) {
    routing {
        configureWebSockets()

        route(config.apiPrefix) {
            config.versions.forEach { v ->
                route("/$v") {
                    get("health") {
                        val isDatabaseOk = try {
                            transaction { exec("SELECT 1") {} }
                            true
                        } catch (_: Throwable) {
                            false
                        }

                        if (isDatabaseOk) {
                            call.respond(mapOf("ok" to true))
                        } else {
                            call.respond(HttpStatusCode.ServiceUnavailable)
                        }
                    }

                    controllers.forEach { newController ->
                        val register: Route.() -> Unit = lambdaRoute@{
                            this@lambdaRoute.route(newController.basePath) {
                                newController.registerRoutes(this)
                            }
                        }

                        if (newController.requiresAuth) {
                            authenticate {
                                register()
                            }
                        } else {
                            register()
                        }
                    }
                }
            }
        }

        rateLimit {
            get("/") {
                val requestsLeft = call.response.headers["X-RateLimit-Remaining"]
                call.respondText("Welcome to the home page! $requestsLeft requests left.")
            }
        }
    }
}




