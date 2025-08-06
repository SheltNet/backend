package dev.meloda.shelt.validator

import dev.meloda.shelt.base.Validator
import dev.meloda.shelt.common.addIf
import dev.meloda.shelt.model.ServerLocation
import dev.meloda.shelt.model.validation.ServerValidationModel
import io.ktor.server.plugins.requestvalidation.*
import java.util.UUID

class ServerValidator : Validator<ServerValidationModel>() {

    override fun validate(item: ServerValidationModel): ValidationResult {
        val reasons = mutableListOf<String>()

        with(item) {
            reasons.addIf("id is not proper UUID ($id)") {
                id != null && kotlin.runCatching { UUID.fromString(id) }.getOrNull() == null
            }

            reasons.addIf("locationIndex's value is illegal ($locationIndex)") {
                locationIndex != null && locationIndex !in ServerLocation.entries.map(ServerLocation::ordinal)
            }

            reasons.addIf("url is bad ($url)") {
                url != null && url.trim().isEmpty() // TODO: 12.01.2025, Danil Nikolaev: properly validate
            }

            reasons.addIf("name is empty") {
                name != null && name.trim().isEmpty()
            }

            reasons.addIf("port is bad ($port)") {
                port != null && port <= 0 // TODO: 12.01.2025, Danil Nikolaev: properly validate
            }

            reasons.addIf("path is empty") {
                path != null && path.trim().isEmpty()
            }

            reasons.addIf("subsPath is empty") {
                subsPath != null && subsPath.trim().isEmpty()
            }

            reasons.addIf("subsPort is bad ($subsPort)") {
                subsPort != null && subsPort <= 0 // TODO: 12.01.2025, Danil Nikolaev: properly validate
            }

            reasons.addIf("cookie must be null or have some value") {
                cookie != null && cookie.trim().isEmpty()
            }

//            reasons.addIf("port and subsPort must not be the same ($port)") {
//                port != null && subsPort != null && port == subsPort
//            }
        }

        if (reasons.isEmpty()) {
            return ValidationResult.Valid
        }

        return ValidationResult.Invalid(reasons)
    }
}
