package dev.meloda.shelt.repository

import dev.meloda.shelt.base.Repository
import dev.meloda.shelt.common.setIfNotNull
import dev.meloda.shelt.database.InvitesTable
import dev.meloda.shelt.model.entity.InsertInviteEntity
import dev.meloda.shelt.model.entity.InviteEntity
import dev.meloda.shelt.model.entity.UpdateInviteEntity
import kotlinx.datetime.Clock
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.statements.UpdateBuilder
import java.util.*

class InviteRepository : Repository<UUID, InviteEntity, InsertInviteEntity, UpdateInviteEntity>() {

    override suspend fun getAll(): List<InviteEntity> = dbQuery {
        InvitesTable.selectAll().map(::mapResultRow)
    }

    suspend fun getAllUnused(): List<InviteEntity> = dbQuery {
        InvitesTable.selectAll()
            .where { InvitesTable.usedAt eq null }
            .map(::mapResultRow)
    }

    suspend fun getBySha256(sha256: String): InviteEntity? = dbQuery {
        InvitesTable.selectAll()
            .where { InvitesTable.tokenSha256 eq sha256 }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    override suspend fun insert(entity: InsertInviteEntity): UUID = dbQuery {
        InvitesTable.insertAndGetId { it.fillInsertStatement(entity) }.value
    }

    override suspend fun insertAll(entities: List<InsertInviteEntity>): List<UUID> = dbQuery {
        InvitesTable.batchInsert(entities) { entity ->
            fillInsertStatement(entity)
        }.map { row -> row[InvitesTable.id].value }
    }

    override suspend fun insertFull(entities: List<InviteEntity>): List<UUID> = dbQuery {
        InvitesTable.batchInsert(entities) { entity ->
            fillInsertFullStatement(entity)
        }.map { row -> row[InvitesTable.id].value }
    }

    override suspend fun update(id: UUID, entity: UpdateInviteEntity): Boolean = dbQuery {
        InvitesTable.update({ InvitesTable.id eq id }) { it.fillUpdateStatement(entity) } == 1
    }

    override suspend fun delete(id: UUID): Boolean = dbQuery {
        InvitesTable.deleteWhere { InvitesTable.id eq id } == 1
    }

    override suspend fun deleteAll(): Boolean = dbQuery {
        InvitesTable.deleteAll() > 0
    }

    override fun UpdateBuilder<Any>.fillInsertStatement(entity: InsertInviteEntity) {
        this[InvitesTable.tokenSha256] = entity.tokenSha256
        this[InvitesTable.expiredAt] = entity.expiredAt
        this[InvitesTable.totalTraffic] = entity.totalTraffic
        this[InvitesTable.configDurationDays] = entity.configDurationDays
        this[InvitesTable.title] = entity.title
    }

    override fun UpdateBuilder<Any>.fillInsertFullStatement(entity: InviteEntity) {
        this[InvitesTable.id] = entity.id
        this[InvitesTable.tokenSha256] = entity.tokenSha256
        this[InvitesTable.usedAt] = entity.usedAt
        this[InvitesTable.createdAt] = entity.createdAt
        this[InvitesTable.updatedAt] = entity.updatedAt
        this[InvitesTable.expiredAt] = entity.expiredAt
        this[InvitesTable.attempts] = entity.attempts
        this[InvitesTable.totalTraffic] = entity.totalTraffic
        this[InvitesTable.configDurationDays] = entity.configDurationDays
        this[InvitesTable.title] = entity.title
    }

    override fun UpdateBuilder<Any>.fillUpdateStatement(entity: UpdateInviteEntity, updateEditTime: Boolean) {
        if (entity.used != null) {
            this[InvitesTable.usedAt] = if (entity.used) Clock.System.now() else null
        }
        this.setIfNotNull(InvitesTable.attempts, entity.attempts)

        if (updateEditTime) {
            this[InvitesTable.updatedAt] = Clock.System.now()
        }
    }

    override fun mapResultRow(row: ResultRow): InviteEntity = InviteEntity(
        id = row[InvitesTable.id].value,
        tokenSha256 = row[InvitesTable.tokenSha256],
        usedAt = row[InvitesTable.usedAt],
        createdAt = row[InvitesTable.createdAt],
        updatedAt = row[InvitesTable.updatedAt],
        expiredAt = row[InvitesTable.expiredAt],
        attempts = row[InvitesTable.attempts],
        totalTraffic = row[InvitesTable.totalTraffic],
        configDurationDays = row[InvitesTable.configDurationDays],
        title = row[InvitesTable.title]
    )
}
