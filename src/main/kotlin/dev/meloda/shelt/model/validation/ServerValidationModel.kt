package dev.meloda.shelt.model.validation

data class ServerValidationModel(
    val id: String?,
    val locationIndex: Int?,
    val url: String?,
    val name: String?,
    val port: Int?,
    val path: String?,
    val subsPath: String?,
    val subsPort: Int?,
    val cookie: String?
)