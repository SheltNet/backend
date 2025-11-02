package dev.meloda.shelt.model.validation

sealed class NodeValidationModel {
    data class Base(
        val id: String?,
        val name: String?,
        val ip: String?,
        val port: Int?,
        val apiPort: Int?,
        val url: String?,
        val location: String?,
        val status: String?,
    ) : NodeValidationModel()
}
