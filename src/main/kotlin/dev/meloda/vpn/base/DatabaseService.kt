package dev.meloda.vpn.base

import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

abstract class DatabaseService<Item, Id> {
    abstract suspend fun insert(item: Item): Id
    abstract suspend fun getById(id: Id): Item?
    abstract suspend fun update(id: Id, item: Item): Boolean
    abstract suspend fun delete(id: Id): Boolean

    protected abstract fun mapResultRow(row: ResultRow): Item
    protected suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction(Dispatchers.IO) { block() }
}