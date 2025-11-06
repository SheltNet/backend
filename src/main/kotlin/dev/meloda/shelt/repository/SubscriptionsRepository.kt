package dev.meloda.shelt.repository

import dev.meloda.shelt.base.Repository
import dev.meloda.shelt.database.SubscriptionsTable
import dev.meloda.shelt.model.entity.InsertSubscriptionEntity
import dev.meloda.shelt.model.entity.SubscriptionEntity
import dev.meloda.shelt.model.entity.UpdateSubscriptionEntity
import kotlinx.datetime.Clock
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.inList
import org.jetbrains.exposed.sql.statements.UpdateBuilder
import java.util.*

class SubscriptionsRepository :
    Repository<UUID, SubscriptionEntity, InsertSubscriptionEntity, UpdateSubscriptionEntity>() {

    override suspend fun getAll(): List<SubscriptionEntity> = dbQuery {
        SubscriptionsTable.selectAll().map(::mapResultRow)
    }

    suspend fun getAllByUser(userId: UUID): List<SubscriptionEntity> = dbQuery {
        SubscriptionsTable.selectAll()
            .where { SubscriptionsTable.userId eq userId }
            .map(::mapResultRow)
    }

    suspend fun getAllByUsers(userIds: List<UUID>): List<SubscriptionEntity> = dbQuery {
        SubscriptionsTable.selectAll()
            .where { SubscriptionsTable.userId inList userIds }
            .map(::mapResultRow)
    }

    suspend fun getByUserAndNode(userId: UUID, nodeId: UUID): SubscriptionEntity? = dbQuery {
        SubscriptionsTable.selectAll()
            .where {
                (SubscriptionsTable.userId eq userId) and (SubscriptionsTable.nodeId eq nodeId)
            }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    override suspend fun insert(entity: InsertSubscriptionEntity): UUID = dbQuery {
        SubscriptionsTable.insertAndGetId { it.fillInsertStatement(entity) }.value
    }

    override suspend fun insertAll(entities: List<InsertSubscriptionEntity>): List<UUID> = dbQuery {
        SubscriptionsTable.batchInsert(entities) { entity ->
            fillInsertStatement(entity)
        }.map { row -> row[SubscriptionsTable.id].value }
    }

    override suspend fun insertFull(entities: List<SubscriptionEntity>): List<UUID> = dbQuery {
        SubscriptionsTable.batchInsert(entities) { entity ->
            fillInsertFullStatement(entity)
        }.map { row -> row[SubscriptionsTable.id].value }
    }

    suspend fun deleteByUserAndNode(userId: UUID, nodeId: UUID): Boolean = dbQuery {
        SubscriptionsTable.deleteWhere {
            (SubscriptionsTable.userId eq userId) and (SubscriptionsTable.nodeId eq nodeId)
        } > 0
    }

    suspend fun deleteAllByUser(userId: UUID): Boolean = dbQuery {
        SubscriptionsTable.deleteWhere { SubscriptionsTable.userId eq userId } > 0
    }

    suspend fun deleteAllByUsers(userIds: List<UUID>): Boolean = dbQuery {
        SubscriptionsTable.deleteWhere { SubscriptionsTable.userId inList userIds } > 0
    }

    suspend fun deleteAllByUsersNodes(userIds: List<UUID>, nodeIds: List<UUID>): Boolean = dbQuery {
        SubscriptionsTable.deleteWhere {
            (SubscriptionsTable.userId inList userIds) and (SubscriptionsTable.nodeId inList nodeIds)
        } > 0
    }

    override suspend fun deleteAll(): Boolean = dbQuery {
        SubscriptionsTable.deleteAll() > 0
    }

    override fun UpdateBuilder<Any>.fillInsertStatement(entity: InsertSubscriptionEntity) {
        this[SubscriptionsTable.userId] = entity.userId
        this[SubscriptionsTable.nodeId] = entity.nodeId
        this[SubscriptionsTable.createdAt] = Clock.System.now()
    }

    override fun UpdateBuilder<Any>.fillInsertFullStatement(entity: SubscriptionEntity) {
        this[SubscriptionsTable.userId] = entity.userId
        this[SubscriptionsTable.nodeId] = entity.nodeId
        this[SubscriptionsTable.createdAt] = entity.createdAt
    }

    override fun mapResultRow(row: ResultRow): SubscriptionEntity = with(SubscriptionsTable) {
        SubscriptionEntity(
            id = row[id].value,
            userId = row[userId].value,
            nodeId = row[nodeId].value,
            createdAt = row[createdAt]
        )
    }
}
