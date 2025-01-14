package dev.meloda.shelt.service

import dev.meloda.shelt.base.DatabaseService
import dev.meloda.shelt.database.Tokens
import dev.meloda.shelt.model.entity.TokenEntity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class TokenService(database: Database) : DatabaseService<TokenEntity, UUID>() {

    init {
        transaction(database) {
            SchemaUtils.create(Tokens)
        }
    }

    suspend fun exists(token: String): Boolean = dbQuery {
        Tokens.selectAll()
            .where { Tokens.token eq token }
            .singleOrNull() != null
    }

    override suspend fun getAll(): List<TokenEntity> = dbQuery {
        Tokens.selectAll().map(::mapResultRow)
    }

    override suspend fun getById(id: UUID): TokenEntity? = dbQuery {
        Tokens.selectAll()
            .where { Tokens.id eq id }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    suspend fun getByValue(value: String): TokenEntity? = dbQuery {
        Tokens.selectAll()
            .where { Tokens.token eq value }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    override suspend fun insert(entity: TokenEntity): UUID = dbQuery {
        Tokens.insert {
            it[id] = entity.id
            it[token] = entity.token
            it[type] = entity.type
        }[Tokens.id].value
    }

    override suspend fun insertAll(entities: List<TokenEntity>): List<UUID> = dbQuery {
        Tokens.batchInsert(entities) { entity ->
            this[Tokens.id] = entity.id
            this[Tokens.token] = entity.token
            this[Tokens.type] = entity.type
        }.map { row -> row[Tokens.id].value }
    }

    override suspend fun update(id: UUID, entity: TokenEntity): Boolean = dbQuery {
        Tokens.update({ Tokens.id eq id }) {
            it[token] = entity.token
            it[type] = entity.type
        } == 1
    }

    override suspend fun delete(id: UUID): Boolean = dbQuery {
        Tokens.deleteWhere { Tokens.id eq id } == 1
    }

    suspend fun delete(token: String): Boolean = dbQuery {
        Tokens.deleteWhere { Tokens.token eq token } == 1
    }

    override suspend fun deleteAll(): Boolean = dbQuery {
        Tokens.deleteAll() > 0
    }

    override fun mapResultRow(row: ResultRow): TokenEntity = TokenEntity(
        id = row[Tokens.id].value,
        token = row[Tokens.token],
        type = row[Tokens.type]
    )
}
