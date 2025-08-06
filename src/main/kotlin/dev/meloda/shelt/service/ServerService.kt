package dev.meloda.shelt.service

import dev.meloda.shelt.base.DatabaseService
import dev.meloda.shelt.database.Servers
import dev.meloda.shelt.model.entity.ServerEntity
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

    override suspend fun getAll(): List<ServerEntity> = dbQuery {
        Servers.selectAll().map(::mapResultRow)
    }

    override suspend fun getById(id: UUID): ServerEntity? = dbQuery {
        Servers.selectAll()
            .where { Servers.id eq id }
            .singleOrNull()
            ?.let(::mapResultRow)
    }

    override suspend fun insert(entity: ServerEntity): UUID = dbQuery {
        Servers.insert {
            it[id] = entity.id
            it[locationIndex] = entity.locationIndex
            it[url] = entity.url
            it[name] = entity.name
            it[port] = entity.port
            it[path] = entity.path
            it[subsPath] = entity.subsPath
            it[subsPort] = entity.subsPort
            it[cookie] = entity.cookie
            it[ip] = entity.ip
        }[Servers.id].value
    }

    override suspend fun insertAll(entities: List<ServerEntity>): List<UUID> = dbQuery {
        Servers.batchInsert(entities) { entity ->
            this[Servers.id] = entity.id
            this[Servers.locationIndex] = entity.locationIndex
            this[Servers.url] = entity.url
            this[Servers.name] = entity.name
            this[Servers.port] = entity.port
            this[Servers.path] = entity.path
            this[Servers.subsPath] = entity.subsPath
            this[Servers.subsPort] = entity.subsPort
            this[Servers.cookie] = entity.cookie
            this[Servers.ip] = entity.ip
        }.map { row -> row[Servers.id].value }
    }

    override suspend fun update(id: UUID, entity: ServerEntity): Boolean = dbQuery {
        Servers.update({ Servers.id eq id }) {
            it[locationIndex] = entity.locationIndex
            it[url] = entity.url
            it[name] = entity.name
            it[port] = entity.port
            it[path] = entity.path
            it[subsPath] = entity.subsPath
            it[subsPort] = entity.subsPort
            it[cookie] = entity.cookie
            it[ip] = entity.ip
        } == 1
    }

    override suspend fun delete(id: UUID): Boolean = dbQuery {
        Servers.deleteWhere { Servers.id eq id } == 1
    }

    override suspend fun deleteAll(): Boolean = dbQuery {
        Servers.deleteAll() > 0
    }

    override fun mapResultRow(row: ResultRow): ServerEntity = ServerEntity(
        id = row[Servers.id].value,
        locationIndex = row[Servers.locationIndex],
        url = row[Servers.url],
        name = row[Servers.name],
        port = row[Servers.port],
        path = row[Servers.path],
        subsPath = row[Servers.subsPath],
        subsPort = row[Servers.subsPort],
        cookie = row[Servers.cookie],
        ip = row[Servers.ip]
    )
}
