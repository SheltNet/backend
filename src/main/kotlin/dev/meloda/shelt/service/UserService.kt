package dev.meloda.shelt.service

import dev.meloda.shelt.base.DatabaseService
import dev.meloda.shelt.database.Users
import dev.meloda.shelt.model.entity.UserEntity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class UserService(database: Database) : DatabaseService<UserEntity, UUID>() {

    init {
        transaction(database) {
            SchemaUtils.create(Users)
        }
    }

    override suspend fun getAll(): List<UserEntity> = dbQuery {
        Users.selectAll().map(::mapResultRow)
    }

    suspend fun getAllByPaymentDay(paymentDay: Int): List<UserEntity> = dbQuery {
        Users.selectAll()
            .where { Users.paymentDay eq paymentDay }
            .map(::mapResultRow)
    }

    override suspend fun getById(id: UUID): UserEntity? = dbQuery {
        Users.selectAll()
            .where { Users.id eq id }
            .map(::mapResultRow)
            .singleOrNull()
    }

    suspend fun getByToken(token: String): UserEntity? = dbQuery {
        Users.selectAll()
            .where { Users.token eq token }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    suspend fun getByTelegramId(telegramId: Long): UserEntity? = dbQuery {
        Users.selectAll()
            .where { Users.telegramId eq telegramId }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    override suspend fun insert(entity: UserEntity): UUID = dbQuery {
        Users.insertAndGetId {
            it[id] = entity.id
            it[telegramId] = entity.telegramId
            it[token] = entity.token
            it[state] = entity.state
            it[paymentDay] = entity.paymentDay
            it[notifyDays] = entity.notifyDays
            it[price] = entity.price
            it[additionalPaymentInfo] = entity.additionalPaymentInfo
        }.value
    }

    override suspend fun insertAll(entities: List<UserEntity>): List<UUID> = dbQuery {
        Users.batchInsert(data = entities) { entity ->
            this[Users.id] = entity.id
            this[Users.telegramId] = entity.telegramId
            this[Users.token] = entity.token
            this[Users.state] = entity.state
            this[Users.paymentDay] = entity.paymentDay
            this[Users.notifyDays] = entity.notifyDays
            this[Users.price] = entity.price
            this[Users.additionalPaymentInfo] = entity.additionalPaymentInfo
        }.map { row -> row[Users.id].value }
    }

    override suspend fun update(id: UUID, entity: UserEntity): Boolean = dbQuery {
        Users.update({ Users.id eq id }) {
            it[telegramId] = entity.telegramId
            it[token] = entity.token
            it[state] = entity.state
            it[paymentDay] = entity.paymentDay
            it[notifyDays] = entity.notifyDays
            it[showQr] = entity.showQrCode
            it[price] = entity.price
            it[additionalPaymentInfo] = entity.additionalPaymentInfo
        } == 1
    }

    override suspend fun delete(id: UUID): Boolean = dbQuery {
        Users.deleteWhere { Users.id eq id } == 1
    }

    override suspend fun deleteAll(): Boolean = dbQuery {
        Users.deleteAll() > 0
    }

    override fun mapResultRow(row: ResultRow): UserEntity = UserEntity(
        id = row[Users.id].value,
        telegramId = row[Users.telegramId],
        token = row[Users.token],
        state = row[Users.state],
        paymentDay = row[Users.paymentDay],
        notifyDays = row[Users.notifyDays],
        showQrCode = row[Users.showQr],
        price = row[Users.price],
        additionalPaymentInfo = row[Users.additionalPaymentInfo]
    )
}

