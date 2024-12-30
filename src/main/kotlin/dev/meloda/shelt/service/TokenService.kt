package dev.meloda.shelt.service

import dev.meloda.shelt.base.DatabaseService
import dev.meloda.shelt.database.Tokens
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class TokenService(database: Database) : DatabaseService<String, UUID>() {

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

    override suspend fun getAll(): List<String> = dbQuery {
        Tokens.selectAll().map(::mapResultRow)
    }

    override suspend fun getById(id: UUID): String? = dbQuery {
        Tokens.selectAll()
            .where { Tokens.id eq id }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    override suspend fun insert(item: String): UUID = dbQuery {
        Tokens.insert {
            it[token] = item
        }[Tokens.id].value
    }

    override suspend fun update(id: UUID, item: String): Boolean = dbQuery {
        Tokens.update({ Tokens.id eq id }) {
            it[token] = item
        } > 0
    }

    override suspend fun delete(id: UUID): Boolean = dbQuery {
        Tokens.deleteWhere { Tokens.id eq id } > 0
    }

    suspend fun delete(token: String): Boolean = dbQuery {
        Tokens.deleteWhere { Tokens.token eq token } > 0
    }

    override fun mapResultRow(row: ResultRow): String {
        return row[Tokens.token]
    }
}