package dev.meloda.shelt.database

import org.jetbrains.exposed.dao.id.UUIDTable

object Users : UUIDTable() {
    val telegramId = long("telegram_id").uniqueIndex()
    val token = text("token").references(Tokens.token).uniqueIndex()
    val state = integer("state")
    val paymentDay = integer("payment_day").default(15)
    val notifyDays = text("notify_days").nullable()
    val showQr = bool("show_qr").default(true)
    val price = integer("price").nullable()
    val additionalPaymentInfo = text("additional_payment_info").nullable()
}
