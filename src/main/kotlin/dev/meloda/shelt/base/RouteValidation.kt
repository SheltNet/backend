package dev.meloda.shelt.base

import io.ktor.server.plugins.requestvalidation.RequestValidationConfig

typealias RouteValidation = RequestValidationConfig.() -> Unit
