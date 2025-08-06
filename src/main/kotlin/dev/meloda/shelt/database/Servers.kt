package dev.meloda.shelt.database

import org.jetbrains.exposed.dao.id.UUIDTable

object Servers : UUIDTable() {
    val locationIndex = integer("location_index")
    val url = text("url")
    val name = text("name")
    val port = integer("port")
    val path = text("path")
    val subsPath = text("subsPath")
    val subsPort = integer("subs_port")
    val cookie = text("cookie").nullable()
    val ip = text("ip")
}
