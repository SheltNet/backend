package dev.meloda.shelt.utils

import dev.meloda.shelt.common.Constants
import dev.meloda.shelt.common.EncryptUtils
import dev.meloda.shelt.model.Client
import dev.meloda.shelt.model.NodeRealityCfg
import dev.meloda.shelt.model.entity.NodeEntity
import dev.meloda.shelt.model.entity.UserNodeEntity
import kotlinx.serialization.json.*
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.*
import kotlin.math.abs

object Utils {

    fun isRunningInDocker(): Boolean {
        if (System.getenv("IS_DOCKER") == "true") return true
        if (File("/.dockerenv").exists()) return true
        return try {
            val cgroup = File("/proc/1/cgroup").readText()
            cgroup.contains("docker") ||
                    cgroup.contains("kubepods") ||
                    cgroup.contains("containerd")
        } catch (_: Exception) {
            false
        }
    }

    fun generateInvite(): String {
        val rnd = SecureRandom()
        val bytes = ByteArray(Constants.INVITE_BYTE_SIZE)
        rnd.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    fun String.sha256(): String {
        return hashString(this, "SHA-256")
    }

    fun String.toBase64(): String {
        return Base64.getEncoder().encodeToString(this.toByteArray())
    }

    fun String.fromBase64(): String {
        return Base64.getDecoder().decode(this).toString()
    }

    fun hashString(input: String, algorithm: String): String {
        return MessageDigest
            .getInstance(algorithm)
            .digest(input.toByteArray())
            .fold("") { str, it -> str + "%02x".format(it) }
    }

    fun renderRealityConfig(node: NodeRealityCfg, clients: List<Client>): String {
        val jsonPretty = Json { prettyPrint = true }

        val clientsArr = buildJsonArray {
            clients.forEach { c ->
                add(
                    buildJsonObject {
                        put("id", c.id)
                        put("email", c.email)
                        put("flow", node.flow)
                    }
                )
            }
        }

        val inbound = buildJsonObject {
            put("tag", "vless-reality")
            put("port", node.port)
            put("protocol", "vless")
            put(
                "settings",
                buildJsonObject {
                    put("clients", clientsArr)
                    put("decryption", "none")
                }
            )
            put(
                "sniffing",
                buildJsonObject {
                    put("enabled", true)
                    put(
                        "destOverride",
                        buildJsonArray {
                            add("http")
                            add("tls")
                        }
                    )
                }
            )
            put(
                "streamSettings",
                buildJsonObject {
                    put("network", "tcp")
                    put("security", "reality")
                    put(
                        "realitySettings",
                        buildJsonObject {
                            put("show", false)
                            put("dest", node.dest)
                            put("xver", 0)
                            put("serverNames", JsonArray(node.serverNames.map { JsonPrimitive(it) }))
                            put("privateKey", node.privateKey)
                            put("shortIds", JsonArray(node.shortIds.map { JsonPrimitive(it) }))
                        }
                    )
                }
            )
        }

        val apiInbound = buildJsonObject {
            put("listen", "127.0.0.1")
            put("port", 10085)
            put("protocol", "dokodemo-door")
            put("settings", buildJsonObject { put("address", "127.0.0.1") })
            put("tag", "api-in")
        }

        val cfg = buildJsonObject {
            put(
                "log",
                buildJsonObject {
                    put("loglevel", "warning")
                    put("access", "/var/log/xray/access.log")
                    put("error", "/var/log/xray/error.log")
                }
            )
            put("stats", buildJsonObject {})
            put(
                "policy",
                buildJsonObject {
                    put(
                        "levels",
                        buildJsonObject {
                            put(
                                "0",
                                buildJsonObject {
                                    put("statsUserUplink", true)
                                    put("statsUserDownlink", true)
                                }
                            )
                        }
                    )
                    put(
                        "system",
                        buildJsonObject {
                            put("statsInboundUplink", true)
                            put("statsInboundDownlink", true)
                            put("statsOutboundUplink", true)
                            put("statsOutboundDownlink", true)
                        }
                    )
                }
            )
            put(
                "api",
                buildJsonObject {
                    put(
                        "services",
                        buildJsonArray {
                            add("StatsService")
                            add("HandlerService")
                            add("LoggerService")
                            add("ConfigService")
                        }
                    )
                    put("tag", "api")
                }
            )
            put(
                "inbounds",
                buildJsonArray {
                    add(inbound)
                    add(apiInbound)
                }
            )
            put(
                "outbounds",
                buildJsonArray {
                    add(
                        buildJsonObject {
                            put("protocol", "freedom")
                            put("tag", "direct")
                        }
                    )
                    add(
                        buildJsonObject {
                            put("protocol", "dns")
                            put("tag", "dns")
                        }
                    )
                    add(
                        buildJsonObject {
                            put("protocol", "freedom")
                            put("tag", "api")
                        }
                    )
                }
            )
            put(
                "routing",
                buildJsonObject {
                    put(
                        "rules",
                        buildJsonArray {
                            add(
                                buildJsonObject {
                                    put("type", "field")
                                    put("inboundTag", buildJsonArray { add("api-in") })
                                    put("outboundTag", "api")
                                }
                            )
                        }
                    )
                }
            )
        }

        return jsonPretty.encodeToString(JsonObject.serializer(), cfg)
    }

    fun renderVlessRealityUri(realityUuid: String, node: NodeEntity, isHapp: Boolean = false): String {
        val sni = node.realityServerNames.split(",").first()
        val sid = node.realityShortIds.split(",").first()
        val qp = buildList {
            add("encryption=none")
            add("security=reality")
            add("type=tcp")
            add("flow=${EncryptUtils.urlEncode(node.flow)}")
            if (sni.isNotEmpty()) add("sni=${EncryptUtils.urlEncode(sni)}")
            if (sid.isNotEmpty()) add("sid=${EncryptUtils.urlEncode(sid)}")
            add("pbk=${EncryptUtils.urlEncode(node.realityPublicKey)}")
            add("alpn=h2")
            add("fp=${node.fingerprint ?: "chrome"}")
        }.joinToString("&")

        return "vless://$realityUuid@${node.url}:${node.port}?$qp#${"${node.name} ${node.location.flag}${if (isHapp && !node.description.isNullOrEmpty()) "?serverDescription=${node.description.toBase64()}" else ""}"}"
    }

    fun clashProxyYaml(uuid: UUID, node: NodeEntity): String = buildString {
        val sni = node.realityServerNames.split(",").firstOrNull().orEmpty()
        val sid = node.realityShortIds.split(",").firstOrNull().orEmpty()

        appendLine("- name: ${node.name} ${node.location.flag}")
        appendLine("  type: vless")
        appendLine("  server: ${node.url}")
        appendLine("  port: ${node.port}")
        appendLine("  uuid: $uuid")
        appendLine("  udp: true")
        appendLine("  tls: true")
        appendLine("  servername: $sni")
        appendLine("  packet-encoding: xudp")
        appendLine("  client-fingerprint: ${node.fingerprint ?: "chrome"}")
        appendLine("  reality-opts:")
        appendLine("    public-key: ${node.realityPublicKey}")
        if (sid.isNotEmpty()) appendLine("    short-id: $sid")
        appendLine("  flow: ${node.flow}")
    }

    fun clashSubscriptionYaml(creds: List<UserNodeEntity>, nodes: List<NodeEntity>): String {
        val uuidByNode = creds.associateBy({ it.nodeId }) { it.uuid }
        val proxiesYaml = nodes.joinToString("") { n ->
            val credentials = uuidByNode[n.id]
            if (credentials != null) {
                clashProxyYaml(credentials, n)
            } else ""
        }
        val names = nodes.joinToString(", ") { it.name + " " + it.location.flag }

        return buildString {
            appendLine("port: 7890")
            appendLine("socks-port: 7891")
            appendLine("allow-lan: false")
            appendLine("mode: Rule")
            appendLine("geodata-mode: true")
            appendLine("geox-url:")
            appendLine("    geoip: \"https://github.com/v2fly/geoip/releases/latest/download/geoip.dat\"")
            appendLine("    geosite: \"https://github.com/v2fly/domain-list-community/releases/latest/download/dlc.dat\"")
            appendLine("log-level: info")
            appendLine("")
            appendLine("proxies:")
            append(proxiesYaml)
            appendLine("proxy-groups:")
            appendLine("  - name: Auto")
            appendLine("    type: url-test")
            appendLine("    proxies: [$names]")
            appendLine("    url: http://www.gstatic.com/generate_204")
            appendLine("    interval: 300")
            appendLine("  - name: Select")
            appendLine("    type: select")
            appendLine("    proxies: [Auto, $names, DIRECT]")
            appendLine("")
            appendLine("rules:")

            appendLine("  - GEOSITE,private,DIRECT,no-resolve")
            appendLine("  - GEOIP,private,DIRECT,no-resolve")

            appendLine("  - GEOSITE,category-ru,DIRECT")
            appendLine("  - GEOIP,ru,DIRECT")

            appendLine("  - MATCH,Select")
        }
    }

    fun pluralize(
        n: Long,
        one: String,
        few: String,
        many: String,
    ): String {
        val abs = abs(n)
        val i = abs % 100
        if (i in 11..14) return many

        val last = abs % 10
        if (last == 1L) return one
        if (last in 2..4) return few

        return many
    }
}

val daysPluralizer = { days: Long ->
    Utils.pluralize(days, "день", "дня", "дней")
}
