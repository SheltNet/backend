package dev.meloda.shelt.service

import dev.meloda.shelt.base.DatabaseService
import dev.meloda.shelt.database.Servers
import dev.meloda.shelt.model.ServerEntity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class ServerService(database: Database) : DatabaseService<ServerEntity, UUID>() {

    init {
        transaction(database) {
            SchemaUtils.create(Servers)
        }
    }

    override suspend fun insert(item: ServerEntity): UUID = dbQuery {
        Servers.insert {
            it[locationIndex] = item.locationIndex
            it[url] = item.url
            it[name] = item.name
            it[port] = item.port
            it[subsPath] = item.subsPath
            it[subsPort] = item.subsPort
        }[Servers.id].value
    }

    override suspend fun getAll(): List<ServerEntity> = dbQuery {
        Servers.selectAll().map(::mapResultRow)
    }

    override suspend fun getById(id: UUID): ServerEntity? = dbQuery {
        Servers.selectAll()
            .where { Servers.id eq id }
            .map(::mapResultRow)
            .singleOrNull()
    }

    override suspend fun update(id: UUID, item: ServerEntity): Boolean = dbQuery {
        Servers.update({ Servers.id eq id }) {
            it[locationIndex] = item.locationIndex
            it[url] = item.url
            it[name] = item.name
            it[port] = item.port
            it[subsPath] = item.subsPath
            it[subsPort] = item.subsPort
        } > 0
    }

    override suspend fun delete(id: UUID): Boolean = dbQuery {
        Servers.deleteWhere { Servers.id eq id } > 0
    }

    override fun mapResultRow(row: ResultRow): ServerEntity = ServerEntity(
        id = row[Servers.id].value,
        locationIndex = row[Servers.locationIndex],
        url = row[Servers.url],
        name = row[Servers.name],
        port = row[Servers.port],
        subsPath = row[Servers.subsPath],
        subsPort = row[Servers.subsPort]
    )
}