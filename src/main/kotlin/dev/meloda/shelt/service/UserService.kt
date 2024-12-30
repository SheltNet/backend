package dev.meloda.shelt.service

import dev.meloda.shelt.base.DatabaseService
import dev.meloda.shelt.database.Users
import dev.meloda.shelt.model.UserEntity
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
            it[id] = item.telegramId
            it[token] = item.token
        }[Users.id].value
    }

    override suspend fun getAll(): List<UserEntity> = dbQuery {
        Users.selectAll().map(::mapResultRow)
    }

    suspend fun getByToken(token: String): UserEntity? = dbQuery {
        Users.selectAll()
            .where { Users.token eq token }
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
            it[token] = item.token
        } > 0
    }

    override suspend fun delete(id: Int): Boolean = dbQuery {
        Users.deleteWhere { Users.id eq id } > 0
    }

    override fun mapResultRow(row: ResultRow): UserEntity = UserEntity(
        telegramId = row[Users.id].value,
        token = row[Users.token]
    )
}

