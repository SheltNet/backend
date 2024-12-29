package dev.meloda.vpn.service

import dev.meloda.vpn.base.DatabaseService
import dev.meloda.vpn.database.Users
import dev.meloda.vpn.model.UserEntity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

class UserService(database: Database) : DatabaseService<UserEntity, Int>() {

    init {
        transaction(database) {
            SchemaUtils.create(Users)
        }
    }

    override suspend fun insert(item: UserEntity): Int = dbQuery {
        Users.insert {
            it[id] = item.id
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

    override suspend fun getById(id: Int): UserEntity? = dbQuery {
        Users.selectAll()
            .where { Users.id eq id }
            .map(::mapResultRow)
            .singleOrNull()
    }

    override suspend fun update(id: Int, item: UserEntity): Boolean = dbQuery {
        Users.update({ Users.id eq id }) {
            it[secret] = item.secret
        } > 0
    }

    override suspend fun delete(id: Int): Boolean = dbQuery {
        Users.deleteWhere { Users.id eq id } > 0
    }

    override fun mapResultRow(row: ResultRow): UserEntity = UserEntity(
        id = row[Users.id].value,
        secret = row[Users.secret]
    )
}

