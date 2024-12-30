package dev.meloda.shelt.service

import dev.meloda.shelt.base.DatabaseService
import dev.meloda.shelt.database.Subscriptions
import dev.meloda.shelt.model.SubscriptionEntity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class SubscriptionService(database: Database) : DatabaseService<SubscriptionEntity, UUID>() {

    init {
        transaction(database) {
            SchemaUtils.create(Subscriptions)
        }
    }

    override suspend fun insert(item: SubscriptionEntity): UUID = dbQuery {
        Subscriptions.insert {
            it[userId] = item.userId
            it[subscription] = item.subscription
        }[Subscriptions.id].value
    }

    override suspend fun getAll(): List<SubscriptionEntity> = dbQuery {
        Subscriptions.selectAll().map(::mapResultRow)
    }

    suspend fun getAllByUserId(userId: Int): List<SubscriptionEntity> = dbQuery {
        Subscriptions.selectAll()
            .where { Subscriptions.userId eq userId }
            .map(::mapResultRow)
    }

    override suspend fun getById(id: UUID): SubscriptionEntity? {
        return null
    }

    override suspend fun update(id: UUID, item: SubscriptionEntity): Boolean {
        return false
    }

    override suspend fun delete(id: UUID): Boolean {
        return false
    }

    override fun mapResultRow(row: ResultRow): SubscriptionEntity = SubscriptionEntity(
        id = row[Subscriptions.id].value,
        userId = row[Subscriptions.userId],
        subscription = row[Subscriptions.subscription]
    )
}