package dev.meloda.shelt.repository

import dev.meloda.shelt.base.Repository
import dev.meloda.shelt.database.UserNodesTable
import dev.meloda.shelt.model.entity.InsertUserNodeEntity
import dev.meloda.shelt.model.entity.UpdateUserNodeEntity
import dev.meloda.shelt.model.entity.UserNodeEntity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.inList
import org.jetbrains.exposed.sql.statements.UpdateBuilder
import java.util.*

class UserNodesRepository : Repository<UUID, UserNodeEntity, InsertUserNodeEntity, UpdateUserNodeEntity>() {

    override suspend fun getAll(): List<UserNodeEntity> = dbQuery {
        UserNodesTable.selectAll().map(::mapResultRow)
    }

    suspend fun getAllByUsers(userIds: List<UUID>): List<UserNodeEntity> = dbQuery {
        UserNodesTable.selectAll()
            .where { UserNodesTable.userId inList userIds }
            .map(::mapResultRow)
    }

    suspend fun getAllByUser(userId: UUID): List<UserNodeEntity> = dbQuery {
        UserNodesTable.selectAll()
            .where { UserNodesTable.userId eq userId }
            .map(::mapResultRow)
    }

    suspend fun getByUserAndNodes(userId: UUID, nodeIds: List<UUID>): List<UserNodeEntity> = dbQuery {
        UserNodesTable.selectAll()
            .where {
                (UserNodesTable.userId eq userId) and (UserNodesTable.nodeId inList nodeIds)
            }
            .map(::mapResultRow)
    }

    suspend fun getByUserAndNode(userId: UUID, nodeId: UUID): UserNodeEntity? = dbQuery {
        UserNodesTable.selectAll()
            .where {
                (UserNodesTable.userId eq userId) and (UserNodesTable.nodeId eq nodeId)
            }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    suspend fun getByUUIDAndNode(uuid: UUID, nodeId: UUID): UserNodeEntity? = dbQuery {
        UserNodesTable.selectAll()
            .where {
                (UserNodesTable.uuid eq uuid) and (UserNodesTable.nodeId eq nodeId)
            }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    override suspend fun insert(entity: InsertUserNodeEntity): UUID = dbQuery {
        UserNodesTable.insertAndGetId { it.fillInsertStatement(entity) }.value
    }

    override suspend fun insertAll(entities: List<InsertUserNodeEntity>): List<UUID> = dbQuery {
        UserNodesTable.batchInsert(entities) { entity ->
            fillInsertStatement(entity)
        }.map { row -> row[UserNodesTable.id].value }
    }

    override suspend fun insertFull(entities: List<UserNodeEntity>): List<UUID> = dbQuery {
        UserNodesTable.batchInsert(entities) { entity ->
            fillInsertFullStatement(entity)
        }.map { row -> row[UserNodesTable.id].value }
    }

    suspend fun deleteByUserAndNode(userId: UUID, nodeId: UUID): Boolean = dbQuery {
        UserNodesTable.deleteWhere {
            (UserNodesTable.userId eq userId) and (UserNodesTable.nodeId eq nodeId)
        } > 0
    }

    suspend fun deleteAllByUser(userId: UUID): Boolean = dbQuery {
        UserNodesTable.deleteWhere { UserNodesTable.userId eq userId } > 0
    }

    suspend fun deleteAllByUsers(userIds: List<UUID>): Boolean = dbQuery {
        UserNodesTable.deleteWhere { UserNodesTable.userId inList userIds } > 0
    }

    suspend fun deleteAllByUsersNodes(userIds: List<UUID>, nodeIds: List<UUID>): Boolean = dbQuery {
        UserNodesTable.deleteWhere {
            (UserNodesTable.userId inList userIds) and (UserNodesTable.nodeId inList nodeIds)
        } > 0
    }

    override suspend fun deleteAll(): Boolean = dbQuery {
        UserNodesTable.deleteAll() > 0
    }

    override fun UpdateBuilder<Any>.fillInsertStatement(entity: InsertUserNodeEntity) {
        this[UserNodesTable.userId] = entity.userId
        this[UserNodesTable.nodeId] = entity.nodeId
        this[UserNodesTable.uuid] = UUID.randomUUID()
        this[UserNodesTable.email] = "${entity.userId}@${entity.nodeId}"
    }

    override fun UpdateBuilder<Any>.fillInsertFullStatement(entity: UserNodeEntity) {
        this[UserNodesTable.id] = entity.id
        this[UserNodesTable.userId] = entity.userId
        this[UserNodesTable.nodeId] = entity.nodeId
        this[UserNodesTable.uuid] = entity.uuid
        this[UserNodesTable.email] = entity.email
    }

    override fun mapResultRow(row: ResultRow): UserNodeEntity {
        return with(UserNodesTable) {
            UserNodeEntity(
                id = row[id].value,
                userId = row[userId].value,
                nodeId = row[nodeId].value,
                uuid = row[uuid],
                email = row[email]
            )
        }
    }
}




