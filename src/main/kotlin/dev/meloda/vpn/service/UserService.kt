package dev.meloda.vpn.service

import dev.meloda.vpn.base.DatabaseService
import dev.meloda.vpn.database.Users
import dev.meloda.vpn.model.UserEntity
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

    override suspend fun insert(item: UserEntity): UUID = dbQuery {
        Users.insert {
            it[telegramUserName] = item.telegramUserName
            it[secret] = item.secret
        }[Users.id].value
    }

    suspend fun getAll(): List<UserEntity> = dbQuery {
        Users.selectAll().map(::mapResultRow)
    }

    suspend fun getBySecret(secret: String): UserEntity? = dbQuery {
        Users.selectAll()
            .where { Users.secret eq secret }
            .map(::mapResultRow)
            .singleOrNull()
    }

    override suspend fun getById(id: UUID): UserEntity? = dbQuery {
        Users.selectAll()
            .where { Users.id eq id }
            .map(::mapResultRow)
            .singleOrNull()
    }

    override suspend fun update(id: UUID, item: UserEntity): Boolean = dbQuery {
        Users.update({ Users.id eq id }) {
            it[telegramUserName] = item.telegramUserName
            it[secret] = item.secret
        } > 0
    }

    override suspend fun delete(id: UUID): Boolean = dbQuery {
        Users.deleteWhere { Users.id eq id } > 0
    }

    override fun mapResultRow(row: ResultRow): UserEntity = UserEntity(
        id = row[Users.id].value,
        telegramUserName = row[Users.telegramUserName],
        secret = row[Users.secret]
    )
}

