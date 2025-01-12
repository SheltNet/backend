package dev.meloda.shelt.service

import dev.meloda.shelt.base.DatabaseService
import dev.meloda.shelt.database.Subscriptions
import dev.meloda.shelt.model.entity.SubscriptionEntity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class SubscriptionService(database: Database) : DatabaseService<SubscriptionEntity, UUID>() {

    init {
        transaction(database) {
            SchemaUtils.create(Subscriptions)
        }
    }

    override suspend fun getAll(): List<SubscriptionEntity> = dbQuery {
        Subscriptions.selectAll().map(::mapResultRow)
    }

    override suspend fun getById(id: UUID): SubscriptionEntity? = dbQuery {
        Subscriptions.selectAll()
            .where { Subscriptions.id eq id }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    suspend fun getAllByUserId(userId: UUID): List<SubscriptionEntity> = dbQuery {
        Subscriptions.selectAll()
            .where { Subscriptions.userId eq userId }
            .map(::mapResultRow)
    }

    override suspend fun insert(entity: SubscriptionEntity): UUID = dbQuery {
        Subscriptions.insert {
            it[id] = entity.id
            it[userId] = entity.userId
            it[subscription] = entity.subscription
        }[Subscriptions.id].value
    }

    override suspend fun insertAll(entities: List<SubscriptionEntity>): List<UUID> = dbQuery {
        Subscriptions.batchInsert(entities) { entity ->
            this[Subscriptions.id] = entity.id
            this[Subscriptions.userId] = entity.userId
            this[Subscriptions.subscription] = entity.subscription
        }.map { row -> row[Subscriptions.id].value }
    }

    override suspend fun update(id: UUID, entity: SubscriptionEntity): Boolean = dbQuery {
        Subscriptions.update({ Subscriptions.id eq id }) {
            it[userId] = entity.userId
            it[subscription] = entity.subscription
        } == 1
    }

    override suspend fun delete(id: UUID): Boolean = dbQuery {
        Subscriptions.deleteWhere { Subscriptions.id eq id } == 1
    }

    override suspend fun deleteAll(): Boolean = dbQuery {
        Subscriptions.deleteAll() > 0
    }

    override fun mapResultRow(row: ResultRow): SubscriptionEntity = SubscriptionEntity(
        id = row[Subscriptions.id].value,
        userId = row[Subscriptions.userId],
        subscription = row[Subscriptions.subscription]
    )
}