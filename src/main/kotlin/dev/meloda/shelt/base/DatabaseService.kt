package dev.meloda.shelt.base

import org.jetbrains.exposed.sql.ResultRow

abstract class DatabaseService<Item, Id> : BaseDatabaseService() {
    abstract suspend fun getAll(): List<Item>
    abstract suspend fun getById(id: Id): Item?
    abstract suspend fun insert(item: Item): Id
    abstract suspend fun update(id: Id, item: Item): Boolean
    abstract suspend fun delete(id: Id): Boolean
    protected abstract fun mapResultRow(row: ResultRow): Item
}