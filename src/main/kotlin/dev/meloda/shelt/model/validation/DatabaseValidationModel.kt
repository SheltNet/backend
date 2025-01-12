package dev.meloda.shelt.model.validation

data class DatabaseValidationModel(
    val servers: List<ServerValidationModel>?,
    val tokens: List<TokenValidationModel>?,
    val users: List<UserValidationModel>?,
    val subscriptions: List<SubscriptionValidationModel>?,
)