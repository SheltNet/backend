package dev.meloda.shelt.validator

import dev.meloda.shelt.base.Validator
import dev.meloda.shelt.common.addIf
import dev.meloda.shelt.model.NodeLocation
import dev.meloda.shelt.model.NodeStatus
import dev.meloda.shelt.model.dto.node.CreateNodeDto
import dev.meloda.shelt.model.validation.NodeValidationModel
import io.ktor.server.plugins.requestvalidation.*
import java.util.*

class NodeValidator : Validator<NodeValidationModel>() {

    override fun validate(item: NodeValidationModel): ValidationResult {
        val reasons = mutableListOf<String>()

        when (item) {
            is NodeValidationModel.Base -> {
                with(item) {
                    reasons.addIf("id is not proper UUID ($id)") {
                        id != null && kotlin.runCatching { UUID.fromString(id) }.getOrNull() == null
                    }

                    reasons.addIf("name is empty") {
                        name != null && name.trim().isEmpty()
                    }

                    reasons.addIf("name must be at least 3 symbols long") {
                        name != null && name.trim().length < 3
                    }

                    reasons.addIf("ip is empty") {
                        ip != null && ip.trim().isEmpty()
                    }

                    reasons.addIf("ip is bad") {
                        ip != null && run {
                            val parts = ip.orEmpty().split(".")
                            when {
                                parts.size != 4 -> true
                                parts.any { it.toIntOrNull() == null } -> true
                                parts.any { it.toInt() !in 0..255 } -> true
                                parts.any { it.length > 1 && it.startsWith("0") } -> true

                                else -> false
                            }
                        }
                    }

                    reasons.addIf("port must be in range of 1..65535") {
                        port != null && port !in 1..65535
                    }

                    reasons.addIf("apiPort must be in range of 1..65535") {
                        apiPort != null && apiPort !in 1..65535
                    }

                    reasons.addIf("url is empty") {
                        url != null && url.trim().isEmpty()
                    }

                    reasons.addIf("illegal location value $location") {
                        location != null && location !in NodeLocation.entries.map(NodeLocation::name)
                    }

                    reasons.addIf("status is empty") {
                        status != null && status.trim().isEmpty()
                    }

                    reasons.addIf("status's value must be one of the [${NodeStatus.entries.joinToString(", ")}]") {
                        status != null && status !in NodeStatus.entries.map(NodeStatus::name)
                    }
                }
            }
        }

        if (reasons.isEmpty()) {
            return ValidationResult.Valid
        }

        return ValidationResult.Invalid(reasons)
    }

    override fun setup(): RequestValidationConfig.() -> Unit = {
        validate<CreateNodeDto> {
            validate(
                with(it) {
                    NodeValidationModel.Base(
                        id = id,
                        name = name,
                        ip = ip,
                        port = port,
                        apiPort = apiPort,
                        url = url,
                        location = location,
                        status = status
                    )
                }
            )
        }

        validate<List<CreateNodeDto>> { bodies ->
            validateAll(
                bodies.map {
                    with(it) {
                        NodeValidationModel.Base(
                            id = id,
                            name = name,
                            ip = ip,
                            port = port,
                            apiPort = apiPort,
                            url = url,
                            location = location,
                            status = status
                        )
                    }
                }
            )
        }

        // TODO: 21.11.2025, Danil Nikolaev: properly validate
        /*validate<UpdateNodeDto> {
            validate(
                with(it) {
                    NodeValidationModel.Base(
                        id = null,
                        name = name,
                        ip = ip,
                        port = port,
                        apiPort = apiPort,
                        url = url,
                        location = location,
                        status = status
                    )
                }
            )
        }*/
    }
}
