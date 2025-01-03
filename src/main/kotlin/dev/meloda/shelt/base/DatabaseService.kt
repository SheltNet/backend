package dev.meloda.shelt.base

import org.jetbrains.exposed.sql.ResultRow

abstract class DatabaseService<Entity, Id> : BaseDatabaseService() {
    abstract suspend fun getAll(): List<Entity>
    abstract suspend fun getById(id: Id): Entity?
    abstract suspend fun insert(entity: Entity): Id
    abstract suspend fun insertAll(entities: List<Entity>): List<Id>
    abstract suspend fun update(id: Id, entity: Entity): Boolean
    abstract suspend fun delete(id: Id): Boolean
    abstract suspend fun deleteAll(): Boolean
    protected abstract fun mapResultRow(row: ResultRow): Entity
}