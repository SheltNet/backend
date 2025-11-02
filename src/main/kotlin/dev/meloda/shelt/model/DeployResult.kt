package dev.meloda.shelt.model

import java.util.*

data class DeployResult(
    val nodeId: UUID,
    val applyResult: ApplyResult?,
    val error: String?,
)
