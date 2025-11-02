package dev.meloda.shelt.repository

import dev.meloda.shelt.base.Repository
import dev.meloda.shelt.database.InviteNodesTable
import dev.meloda.shelt.model.entity.InsertInviteNodeEntity
import dev.meloda.shelt.model.entity.InviteNodeEntity
import dev.meloda.shelt.model.entity.UpdateInviteNodeEntity
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.batchInsert
import org.jetbrains.exposed.sql.deleteAll
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.statements.UpdateBuilder
import java.util.*

class InviteNodeRepository : Repository<UUID, InviteNodeEntity, InsertInviteNodeEntity, UpdateInviteNodeEntity>() {

    override suspend fun getAll(): List<InviteNodeEntity> = dbQuery {
        InviteNodesTable.selectAll().map(::mapResultRow)
    }

    override suspend fun insertAll(entities: List<InsertInviteNodeEntity>): List<UUID> = dbQuery {
        InviteNodesTable.batchInsert(entities) { entity ->
            fillInsertStatement(entity)
        }.map { row -> row[InviteNodesTable.id].value }
    }

    override suspend fun insertFull(entities: List<InviteNodeEntity>): List<UUID> = dbQuery {
        InviteNodesTable.batchInsert(entities) { entity ->
            fillInsertFullStatement(entity)
        }.map { row -> row[InviteNodesTable.id].value }
    }

    override suspend fun deleteAll(): Boolean = dbQuery {
        InviteNodesTable.deleteAll() > 0
    }

    override fun UpdateBuilder<Any>.fillInsertStatement(entity: InsertInviteNodeEntity) {
        this[InviteNodesTable.inviteId] = entity.inviteId
        this[InviteNodesTable.nodeId] = entity.nodeId
        this[InviteNodesTable.createdAt] = entity.createdAt
    }

    override fun UpdateBuilder<Any>.fillInsertFullStatement(entity: InviteNodeEntity) {
        this[InviteNodesTable.inviteId] = entity.inviteId
        this[InviteNodesTable.nodeId] = entity.nodeId
        this[InviteNodesTable.createdAt] = entity.createdAt
    }

    override fun mapResultRow(row: ResultRow): InviteNodeEntity {
        return with(InviteNodesTable) {
            InviteNodeEntity(
                id = row[id].value,
                inviteId = row[inviteId].value,
                nodeId = row[nodeId].value,
                createdAt = row[createdAt]
            )
        }
    }
}
