package dev.meloda.shelt.repository

import dev.meloda.shelt.base.Repository
import dev.meloda.shelt.common.Field
import dev.meloda.shelt.common.setIfExists
import dev.meloda.shelt.common.setIfNotNull
import dev.meloda.shelt.database.SubscriptionsTable
import dev.meloda.shelt.database.UsersTable
import dev.meloda.shelt.model.UserStatus
import dev.meloda.shelt.model.entity.InsertUserEntity
import dev.meloda.shelt.model.entity.UpdateUserEntity
import dev.meloda.shelt.model.entity.UserEntity
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.statements.UpdateBuilder
import java.util.*

class UserRepository : Repository<UUID, UserEntity, InsertUserEntity, UpdateUserEntity>() {

    override suspend fun getAll(): List<UserEntity> = dbQuery {
        UsersTable.selectAll().map(::mapResultRow)
    }

    suspend fun getAllByIds(ids: List<UUID>): List<UserEntity> = dbQuery {
        UsersTable.selectAll()
            .where { UsersTable.id inList ids }
            .map(::mapResultRow)
    }

    suspend fun getAllTelegramIds(): List<Long> = dbQuery {
        UsersTable.selectAll().map { row -> row[UsersTable.telegramId] }
    }

    suspend fun exists(userId: UUID): Boolean = dbQuery {
        UsersTable.select(UsersTable.id)
            .where { UsersTable.id eq userId }
            .singleOrNull() != null
    }

    suspend fun existsAll(userIds: List<UUID>): List<UUID> = dbQuery {
        UsersTable.select(UsersTable.id)
            .where { UsersTable.id inList userIds }
            .map { row -> row[UsersTable.id].value }
            .let { found -> userIds - found.toSet() }
    }

    suspend fun getAllActivePayingNotifying(): List<UserEntity> = dbQuery {
        UsersTable.selectAll()
            .where {
                (UsersTable.status eq UserStatus.ACTIVE) and
                        (UsersTable.expiredAt neq null) and
                        (UsersTable.paying eq true) and
                        (UsersTable.notifyDays neq null)
            }
            .map(::mapResultRow)
    }

    suspend fun getAllActiveExpirableExhaustable(): List<UserEntity> = dbQuery {
        UsersTable.selectAll()
            .where { (UsersTable.status eq UserStatus.ACTIVE) and ((UsersTable.expiredAt neq null) or (UsersTable.totalTraffic neq null)) }
            .map(::mapResultRow)
    }

    suspend fun getAllIllegallyNotActive(): List<UserEntity> = dbQuery {
        UsersTable.selectAll()
            .where {
                ((UsersTable.status eq UserStatus.EXPIRED) and
                        ((UsersTable.expiredAt eq null) or (UsersTable.expiredAt greaterEq Clock.System.now()))) or
                        ((UsersTable.status eq UserStatus.EXHAUSTED) and ((UsersTable.totalTraffic eq null) or (UsersTable.totalTraffic greater (UsersTable.download plus UsersTable.upload))))
            }
            .map(::mapResultRow)
    }

    suspend fun getAllActiveUsersForNode(nodeId: UUID): List<UserEntity> = dbQuery {
        val now = Clock.System.now()

        UsersTable
            .join(
                SubscriptionsTable,
                JoinType.INNER,
                additionalConstraint = { UsersTable.id eq SubscriptionsTable.userId })
            .selectAll()
            .where {
                (SubscriptionsTable.nodeId eq nodeId) and
                        (UsersTable.status eq UserStatus.ACTIVE) and
                        (UsersTable.expiredAt.isNull() or (UsersTable.expiredAt greater now))
            }
            .map(::mapResultRow)
    }

    override suspend fun getById(id: UUID): UserEntity? = dbQuery {
        UsersTable.selectAll()
            .where { UsersTable.id eq id }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    suspend fun getTelegramIds(userIds: List<UUID>): List<Long> = dbQuery {
        UsersTable.selectAll()
            .where { UsersTable.id inList userIds }
            .map { row -> row[UsersTable.telegramId] }
    }

    suspend fun getPayingTelegramIds(): List<Long> = dbQuery {
        UsersTable.selectAll()
            .where { UsersTable.paying eq true }
            .map { row -> row[UsersTable.telegramId] }
    }

    suspend fun getByTelegramId(telegramId: Long): UserEntity? = dbQuery {
        UsersTable.selectAll()
            .where { UsersTable.telegramId eq telegramId }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    override suspend fun insert(entity: InsertUserEntity): UUID = dbQuery {
        UsersTable.insertAndGetId { it.fillInsertStatement(entity) }.value
    }

    override suspend fun insertAll(entities: List<InsertUserEntity>): List<UUID> = dbQuery {
        UsersTable.batchInsert(entities) { entity ->
            fillInsertStatement(entity)
        }.map { row -> row[UsersTable.id].value }
    }

    override suspend fun insertFull(entities: List<UserEntity>): List<UUID> = dbQuery {
        UsersTable.batchInsert(data = entities) { entity ->
            fillInsertFullStatement(entity)
        }.map { row -> row[UsersTable.id].value }
    }

    override suspend fun update(id: UUID, entity: UpdateUserEntity): Boolean = dbQuery {
        UsersTable.update({ UsersTable.id eq id }) { it.fillUpdateStatement(entity) } == 1
    }

    override suspend fun updateAll(ids: List<UUID>, entity: UpdateUserEntity): Boolean = dbQuery {
        UsersTable.update({ UsersTable.id inList ids }) { it.fillUpdateStatement(entity) } > 0
    }

    suspend fun updateStats(
        id: UUID,
        download: Field<Long> = Field.Missing,
        upload: Field<Long> = Field.Missing,
    ): Boolean = dbQuery {
        UsersTable.update({ UsersTable.id eq id }) {
            it.fillUpdateStatement(
                entity = UpdateUserEntity(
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
        UsersTable.update({ UsersTable.id inList ids }) {
            it.fillUpdateStatement(
                entity = UpdateUserEntity(
                    download = download,
                    upload = upload
                ),
                updateEditTime = false
            )
        } == 1
    }

    override suspend fun delete(id: UUID): Boolean = dbQuery {
        UsersTable.deleteWhere { UsersTable.id eq id } == 1
    }

    override suspend fun deleteAll(): Boolean = dbQuery {
        UsersTable.deleteAll() > 0
    }

    override fun UpdateBuilder<Any>.fillInsertStatement(entity: InsertUserEntity) {
        this[UsersTable.telegramId] = entity.telegramId
        this[UsersTable.title] = entity.title
        this.setIfNotNull(UsersTable.paying, entity.paying)
        this.setIfNotNull(UsersTable.notifyDays, entity.notifyDays)
        this.setIfNotNull(UsersTable.expiredAt, entity.expiredAt?.let(Instant::parse))
        this.setIfNotNull(UsersTable.totalTraffic, entity.totalTraffic)
    }

    override fun UpdateBuilder<Any>.fillInsertFullStatement(entity: UserEntity) {
        this[UsersTable.id] = entity.id
        this[UsersTable.telegramId] = entity.telegramId
        this[UsersTable.title] = entity.title
        this[UsersTable.status] = entity.status
        this[UsersTable.createdAt] = entity.createdAt
        this[UsersTable.registeredAt] = entity.registeredAt ?: Clock.System.now()
        this[UsersTable.updatedAt] = entity.updatedAt
        this[UsersTable.expiredAt] = entity.expiredAt
        this[UsersTable.totalTraffic] = entity.totalTraffic
        this[UsersTable.download] = entity.download
        this[UsersTable.upload] = entity.upload
        this[UsersTable.paying] = entity.paying
        this[UsersTable.notifyDays] = entity.notifyDays ?: "0"
        this[UsersTable.showQr] = entity.showQrCode
        this[UsersTable.hwIds] = entity.hwIds
    }

    override fun UpdateBuilder<Any>.fillUpdateStatement(entity: UpdateUserEntity, updateEditTime: Boolean) {
        this.setIfExists(UsersTable.title, entity.title)
        this.setIfExists(UsersTable.status, entity.status)
        this.setIfExists(UsersTable.expiredAt, entity.expiredAt)
        this.setIfExists(UsersTable.totalTraffic, entity.totalTraffic)
        this.setIfExists(UsersTable.download, entity.download)
        this.setIfExists(UsersTable.upload, entity.upload)
        this.setIfExists(UsersTable.paying, entity.paying)
        this.setIfExists(UsersTable.notifyDays, entity.notifyDays)
        this.setIfExists(UsersTable.showQr, entity.showQrCode)
        this.setIfExists(UsersTable.hwIds, entity.hwIds)

        if (updateEditTime) {
            this[UsersTable.updatedAt] = Clock.System.now()
        }
    }

    override fun mapResultRow(row: ResultRow): UserEntity = UserEntity(
        id = row[UsersTable.id].value,
        telegramId = row[UsersTable.telegramId],
        title = row[UsersTable.title],
        status = row[UsersTable.status],
        createdAt = row[UsersTable.createdAt],
        registeredAt = row[UsersTable.registeredAt],
        updatedAt = row[UsersTable.updatedAt],
        expiredAt = row[UsersTable.expiredAt],
        totalTraffic = row[UsersTable.totalTraffic],
        download = row[UsersTable.download],
        upload = row[UsersTable.upload],
        paying = row[UsersTable.paying],
        notifyDays = row[UsersTable.notifyDays],
        showQrCode = row[UsersTable.showQr],
        hwIds = row[UsersTable.hwIds]
    )
}
