package dev.meloda.shelt.model.validation

data class DatabaseValidationModel(
    val invites: List<InviteValidationModel>?,
    val nodes: List<NodeValidationModel>?,
    val users: List<UserValidationModel>?,
)
