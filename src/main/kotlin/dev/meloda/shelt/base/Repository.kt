package dev.meloda.shelt.base

import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.statements.UpdateBuilder

abstract class Repository<
        ID : Any,
        Entity : Any,
        InsertEntity : Any,
        UpdateEntity : Any,
        > : BaseRepository() {

    open suspend fun getAll(): List<Entity> {
        throw NotImplementedError()
    }

    open suspend fun getById(id: ID): Entity? {
        throw NotImplementedError()
    }

    open suspend fun insert(entity: InsertEntity): ID {
        throw NotImplementedError()
    }

    open suspend fun insertAll(entities: List<InsertEntity>): List<ID> {
        throw NotImplementedError()
    }

    open suspend fun insertFull(entities: List<Entity>): List<ID> {
        throw NotImplementedError()
    }

    open suspend fun update(id: ID, entity: UpdateEntity): Boolean {
        throw NotImplementedError()
    }

    open suspend fun updateAll(ids: List<ID>, entity: UpdateEntity): Boolean {
        throw NotImplementedError()
    }

    open suspend fun delete(id: ID): Boolean {
        throw NotImplementedError()
    }

    open suspend fun deleteAll(): Boolean {
        throw NotImplementedError()
    }

    protected open fun UpdateBuilder<Any>.fillInsertStatement(entity: InsertEntity) {
        throw NotImplementedError()
    }

    protected open fun UpdateBuilder<Any>.fillInsertFullStatement(entity: Entity) {
        throw NotImplementedError()
    }

    protected open fun UpdateBuilder<Any>.fillUpdateStatement(entity: UpdateEntity, updateEditTime: Boolean = true) {
        throw NotImplementedError()
    }

    protected open fun mapResultRow(row: ResultRow): Entity {
        throw NotImplementedError()
    }
}
