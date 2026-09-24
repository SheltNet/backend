package dev.meloda.shelt.repository

import dev.meloda.shelt.base.Repository
import dev.meloda.shelt.common.EncryptUtils
import dev.meloda.shelt.common.Field
import dev.meloda.shelt.common.setIfExists
import dev.meloda.shelt.common.setIfNotNull
import dev.meloda.shelt.database.InviteNodesTable
import dev.meloda.shelt.database.NodesTable
import dev.meloda.shelt.database.UserNodesTable
import dev.meloda.shelt.model.NodeStatus
import dev.meloda.shelt.model.entity.InsertNodeEntity
import dev.meloda.shelt.model.entity.NodeEntity
import dev.meloda.shelt.model.entity.UpdateNodeEntity
import kotlinx.datetime.Clock
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.statements.UpdateBuilder
import java.util.*

class NodeRepository : Repository<UUID, NodeEntity, InsertNodeEntity, UpdateNodeEntity>() {

    override suspend fun getAll(): List<NodeEntity> = dbQuery {
        NodesTable.selectAll().map(::mapResultRow)
    }

    suspend fun getAllAutoDeployable(): List<NodeEntity> = dbQuery {
        NodesTable.selectAll()
            .where { NodesTable.autoDeploy eq true }
            .map(::mapResultRow)
    }

    suspend fun getAllNotDisabled(): List<NodeEntity> = dbQuery {
        NodesTable.selectAll()
            .where { NodesTable.status neq NodeStatus.DISABLED }
            .map(::mapResultRow)
    }

    override suspend fun getById(id: UUID): NodeEntity? = dbQuery {
        NodesTable.selectAll()
            .where { NodesTable.id eq id }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    suspend fun exists(nodeId: UUID): Boolean = dbQuery {
        NodesTable.select(NodesTable.id)
            .where { NodesTable.id eq nodeId }
            .singleOrNull() != null
    }

    suspend fun existsAll(nodeIds: List<UUID>): List<UUID> = dbQuery {
        NodesTable.select(NodesTable.id)
            .where { NodesTable.id inList nodeIds }
            .map { row -> row[NodesTable.id].value }
            .let { found -> nodeIds - found.toSet() }
    }

    suspend fun getByInviteId(inviteId: UUID): List<NodeEntity> = dbQuery {
        InviteNodesTable
            .join(
                NodesTable,
                JoinType.INNER,
                additionalConstraint = {
                    (InviteNodesTable.nodeId eq NodesTable.id) and (InviteNodesTable.inviteId eq inviteId)
                }
            )
            .selectAll()
            .map(::mapResultRow)
    }

    suspend fun getByUserId(userId: UUID): List<NodeEntity> = dbQuery {
        UserNodesTable
            .join(
                NodesTable,
                JoinType.INNER,
                additionalConstraint = {
                    (UserNodesTable.nodeId eq NodesTable.id) and (UserNodesTable.userId eq userId)
                }
            )
            .selectAll()
            .map(::mapResultRow)
    }

    suspend fun getByUserIds(userIds: List<UUID>): List<NodeEntity> = dbQuery {
        UserNodesTable
            .join(
                NodesTable,
                JoinType.INNER,
                additionalConstraint = {
                    (UserNodesTable.nodeId eq NodesTable.id) and (UserNodesTable.userId inList userIds)
                }
            )
            .selectAll()
            .map(::mapResultRow)
    }

    suspend fun getByIds(ids: List<UUID>): List<NodeEntity> = dbQuery {
        NodesTable.selectAll()
            .where { NodesTable.id inList ids }
            .map(::mapResultRow)
    }

    override suspend fun insert(entity: InsertNodeEntity): UUID = dbQuery {
        NodesTable.insertAndGetId { it.fillInsertStatement(entity) }.value
    }

    override suspend fun insertAll(entities: List<InsertNodeEntity>): List<UUID> = dbQuery {
        NodesTable.batchInsert(entities) { entity ->
            fillInsertStatement(entity)
        }.map { row -> row[NodesTable.id].value }
    }

    override suspend fun insertFull(entities: List<NodeEntity>): List<UUID> = dbQuery {
        NodesTable.batchInsert(entities) { entity ->
            fillInsertFullStatement(entity)
        }.map { row -> row[NodesTable.id].value }
    }

    override suspend fun update(id: UUID, entity: UpdateNodeEntity): Boolean = dbQuery {
        NodesTable.update({ NodesTable.id eq id }) { it.fillUpdateStatement(entity) } == 1
    }

    suspend fun updateStats(
        id: UUID,
        download: Field<Long> = Field.Missing,
        upload: Field<Long> = Field.Missing,
    ): Boolean = dbQuery {
        NodesTable.update({ NodesTable.id eq id }) {
            it.fillUpdateStatement(
                entity = UpdateNodeEntity(
                    download = download,
                    upload = upload
                ),
                updateEditTime = false
            )
        } == 1
    }

    suspend fun updateStatsAll(
        ids: List<UUID>,
        download: Field<Long> = Field.Missing,
        upload: Field<Long> = Field.Missing,
    ): Boolean = dbQuery {
        NodesTable.update({ NodesTable.id inList ids }) {
            it.fillUpdateStatement(
                entity = UpdateNodeEntity(
                    download = download,
                    upload = upload
                ),
                updateEditTime = false
            )
        } == 1
    }

    override suspend fun delete(id: UUID): Boolean = dbQuery {
        NodesTable.deleteWhere { NodesTable.id eq id } == 1
    }

    override suspend fun deleteAll(): Boolean = dbQuery {
        NodesTable.deleteAll() > 0
    }

    override fun UpdateBuilder<Any>.fillInsertStatement(entity: InsertNodeEntity) {
        this[NodesTable.innerName] = entity.innerName
        this[NodesTable.name] = entity.name
        this[NodesTable.description] = entity.description
        this[NodesTable.ip] = entity.ip
        this[NodesTable.port] = entity.port
        this[NodesTable.apiUrl] = entity.apiUrl
        this[NodesTable.apiPort] = entity.apiPort
        this[NodesTable.url] = entity.url
        this.setIfNotNull(NodesTable.autoDeploy, entity.autoDeploy)
        this.setIfNotNull(NodesTable.location, entity.location)
        this.setIfNotNull(NodesTable.status, entity.status)
        this.setIfNotNull(NodesTable.realityDest, entity.realityDest)
        this.setIfNotNull(NodesTable.realityServerNames, entity.realityServerNames)

        this[NodesTable.realityPrivateKey] = entity.realityPrivateKey
        this[NodesTable.realityPublicKey] = entity.realityPublicKey
        if (entity.realityShortIds == null) {
            val shortIds = EncryptUtils.randomShortIds(count = 2, bytes = 8).joinToString(",")
            this[NodesTable.realityShortIds] = shortIds
        } else {
            this[NodesTable.realityShortIds] = entity.realityShortIds
        }
        this.setIfNotNull(NodesTable.flow, entity.flow)
    }

    override fun UpdateBuilder<Any>.fillInsertFullStatement(entity: NodeEntity) {
        this[NodesTable.id] = entity.id
        this[NodesTable.innerName] = entity.innerName
        this[NodesTable.name] = entity.name
        this[NodesTable.description] = entity.description
        this[NodesTable.ip] = entity.ip
        this[NodesTable.port] = entity.port
        this[NodesTable.apiUrl] = entity.apiUrl
        this[NodesTable.apiPort] = entity.apiPort
        this[NodesTable.url] = entity.url
        this[NodesTable.autoDeploy] = entity.autoDeploy
        this[NodesTable.location] = entity.location
        this[NodesTable.status] = entity.status
        this[NodesTable.createdAt] = entity.createdAt
        this[NodesTable.updatedAt] = entity.updatedAt
        this[NodesTable.realityDest] = entity.realityDest
        this[NodesTable.realityServerNames] = entity.realityServerNames
        this[NodesTable.realityPrivateKey] = entity.realityPrivateKey
        this[NodesTable.realityPublicKey] = entity.realityPublicKey
        this[NodesTable.realityShortIds] = entity.realityShortIds
        this[NodesTable.flow] = entity.flow
    }

    override fun UpdateBuilder<Any>.fillUpdateStatement(entity: UpdateNodeEntity, updateEditTime: Boolean) {
        this.setIfExists(NodesTable.innerName, entity.innerName)
        this.setIfExists(NodesTable.name, entity.name)
        this[NodesTable.description] = entity.description.value()
        this.setIfExists(NodesTable.ip, entity.ip)
        this.setIfExists(NodesTable.port, entity.port)
        this.setIfExists(NodesTable.apiUrl, entity.apiUrl)
        this.setIfExists(NodesTable.apiPort, entity.apiPort)
        this.setIfExists(NodesTable.url, entity.url)
        this.setIfExists(NodesTable.autoDeploy, entity.autoDeploy)
        this.setIfExists(NodesTable.location, entity.location)
        this.setIfExists(NodesTable.status, entity.status)
        this.setIfExists(NodesTable.download, entity.download)
        this.setIfExists(NodesTable.upload, entity.upload)
        this.setIfExists(NodesTable.realityDest, entity.realityDest)
        this.setIfExists(NodesTable.realityServerNames, entity.realityServerNames)
        this.setIfExists(NodesTable.realityPrivateKey, entity.realityPrivateKey)
        this.setIfExists(NodesTable.realityPublicKey, entity.realityPublicKey)
        this.setIfExists(NodesTable.realityShortIds, entity.realityShortIds)
        this.setIfExists(NodesTable.flow, entity.flow)

        if (updateEditTime) {
            this[NodesTable.updatedAt] = Clock.System.now()
        }
    }

    override fun mapResultRow(row: ResultRow): NodeEntity = with(NodesTable) {
        NodeEntity(
            id = row[id].value,
            name = row[name],
            innerName = row[innerName],
            description = row[description],
            ip = row[ip],
            apiUrl = row[apiUrl],
            apiPort = row[apiPort],
            port = row[port],
            url = row[url],
            autoDeploy = row[autoDeploy],
            location = row[location],
            status = row[status],
            createdAt = row[createdAt],
            updatedAt = row[updatedAt],
            realityDest = row[realityDest],
            realityServerNames = row[realityServerNames],
            realityPrivateKey = row[realityPrivateKey],
            realityPublicKey = row[realityPublicKey],
            realityShortIds = row[realityShortIds],
            flow = row[flow],
            download = row[download],
            upload = row[upload],
            fingerprint = row[fingerprint],
        )
    }
}
