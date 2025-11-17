package dev.meloda.shelt.model

enum class NodeLocation(val flag: String) {
    UNKNOWN("\uD83C\uDFC1"),
    GERMANY("\uD83C\uDDE9\uD83C\uDDEA"),
    FINLAND("\uD83C\uDDEB\uD83C\uDDEE"),
    NETHERLANDS("\uD83C\uDDF3\uD83C\uDDF1"),
    ESTONIA("\uD83C\uDDEA\uD83C\uDDEA"),
    AUSTRIA("\uD83C\uDDE6\uD83C\uDDF9"),
    FRANCE("\uD83C\uDDEB\uD83C\uDDF7"),
    SWEDEN("\uD83C\uDDF8\uD83C\uDDEA"),
    UNITED_STATES("\uD83C\uDDFA\uD83C\uDDF8"),
    UNITED_KINGDOM("\uD83C\uDDEC\uD83C\uDDE7"),
    EUROPEAN_UNION("\uD83C\uDDEA\uD83C\uDDFA"),
    WHITE("\uD83C\uDFF3\uFE0F"),
    BLACK("\uD83C\uDFF4"),
    PIRATE("\uD83C\uDFF4\u200D☠\uFE0F")
}
