package com.example.wireguard

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Zero-dependency local persistence using SharedPreferences + org.json
 * to keep APK size minimal (< 50 MB target) while preserving server settings
 * and generated WireGuard client peers across restarts.
 */
class VpnPreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences("kaladam_wg_prefs", Context.MODE_PRIVATE)

    fun loadConfig(): WireGuardServerConfig {
        val raw = prefs.getString(KEY_CONFIG, null)
        if (raw.isNullOrBlank()) {
            val pair = WireGuardCrypto.generateKeyPair()
            return WireGuardServerConfig(
                serverPrivateKey = pair.privateKey,
                serverPublicKey = pair.publicKey
            ).also { saveConfig(it) }
        }
        return runCatching {
            val o = JSONObject(raw)
            val dnsName = o.optString("dnsPreset", DnsPreset.CLOUDFLARE.name)
            val dns = DnsPreset.entries.firstOrNull { it.name == dnsName } ?: DnsPreset.CLOUDFLARE
            val priv = o.optString("serverPrivateKey", "")
            val pub = o.optString("serverPublicKey", "")
            val finalPair = if (priv.isBlank() || pub.isBlank()) {
                WireGuardCrypto.generateKeyPair()
            } else {
                WireGuardCrypto.KeyPair(priv, pub)
            }
            WireGuardServerConfig(
                serverName = o.optString("serverName", "kaladam-wg-ubuntu"),
                endpointHost = o.optString("endpointHost", "139.59.42.19").let { host ->
                    if (host == "103.24.128.84" || host.isBlank()) "139.59.42.19" else host
                },
                wgInterface = o.optString("wgInterface", "wg0"),
                listenPort = o.optInt("listenPort", 51820),
                sshPort = o.optInt("sshPort", 22),
                ipv4Subnet = o.optString("ipv4Subnet", "10.66.66"),
                ipv6Subnet = o.optString("ipv6Subnet", "fd42:42:42"),
                enableIpv6 = o.optBoolean("enableIpv6", true),
                dnsPreset = dns,
                customDns = o.optString("customDns", "1.1.1.1, 1.0.0.1"),
                mtu = o.optInt("mtu", 1420),
                persistentKeepalive = o.optInt("persistentKeepalive", 25),
                enablePsk = o.optBoolean("enablePsk", true),
                enableBbr = o.optBoolean("enableBbr", true),
                enableUfwFirewall = o.optBoolean("enableUfwFirewall", true),
                enableKillSwitch = o.optBoolean("enableKillSwitch", true),
                enableUnattendedUpgrades = o.optBoolean("enableUnattendedUpgrades", true),
                enableFail2ban = o.optBoolean("enableFail2ban", true),
                fullTunnelOnly = o.optBoolean("fullTunnelOnly", true),
                serverPrivateKey = finalPair.privateKey,
                serverPublicKey = finalPair.publicKey
            )
        }.getOrElse {
            val pair = WireGuardCrypto.generateKeyPair()
            WireGuardServerConfig(
                serverPrivateKey = pair.privateKey,
                serverPublicKey = pair.publicKey
            )
        }
    }

    fun saveConfig(config: WireGuardServerConfig) {
        val o = JSONObject().apply {
            put("serverName", config.serverName)
            put("endpointHost", config.endpointHost)
            put("wgInterface", config.wgInterface)
            put("listenPort", config.listenPort)
            put("sshPort", config.sshPort)
            put("ipv4Subnet", config.ipv4Subnet)
            put("ipv6Subnet", config.ipv6Subnet)
            put("enableIpv6", config.enableIpv6)
            put("dnsPreset", config.dnsPreset.name)
            put("customDns", config.customDns)
            put("mtu", config.mtu)
            put("persistentKeepalive", config.persistentKeepalive)
            put("enablePsk", config.enablePsk)
            put("enableBbr", config.enableBbr)
            put("enableUfwFirewall", config.enableUfwFirewall)
            put("enableKillSwitch", config.enableKillSwitch)
            put("enableUnattendedUpgrades", config.enableUnattendedUpgrades)
            put("enableFail2ban", config.enableFail2ban)
            put("fullTunnelOnly", config.fullTunnelOnly)
            put("serverPrivateKey", config.serverPrivateKey)
            put("serverPublicKey", config.serverPublicKey)
        }
        prefs.edit().putString(KEY_CONFIG, o.toString()).apply()
    }

    fun loadPeers(): List<ClientPeer> {
        val raw = prefs.getString(KEY_PEERS, null)
        if (raw.isNullOrBlank()) {
            val phoneKeys = WireGuardCrypto.generateKeyPair()
            val laptopKeys = WireGuardCrypto.generateKeyPair()
            return listOf(
                ClientPeer(
                    id = "peer_pixel",
                    name = "Phone-Primary",
                    deviceType = "Android",
                    ipSuffix = 2,
                    privateKey = phoneKeys.privateKey,
                    publicKey = phoneKeys.publicKey,
                    presharedKey = WireGuardCrypto.generatePresharedKey(),
                    createdLabel = "Ready"
                ),
                ClientPeer(
                    id = "peer_laptop",
                    name = "Workstation-Ubuntu",
                    deviceType = "Linux",
                    ipSuffix = 3,
                    privateKey = laptopKeys.privateKey,
                    publicKey = laptopKeys.publicKey,
                    presharedKey = WireGuardCrypto.generatePresharedKey(),
                    createdLabel = "Ready"
                )
            ).also { savePeers(it) }
        }
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        ClientPeer(
                            id = o.getString("id"),
                            name = o.getString("name"),
                            deviceType = o.optString("deviceType", "Android"),
                            ipSuffix = o.getInt("ipSuffix"),
                            privateKey = o.getString("privateKey"),
                            publicKey = o.getString("publicKey"),
                            presharedKey = o.optString("presharedKey", ""),
                            createdLabel = o.optString("createdLabel", "Ready")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun savePeers(peers: List<ClientPeer>) {
        val arr = JSONArray()
        peers.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("deviceType", p.deviceType)
                    put("ipSuffix", p.ipSuffix)
                    put("privateKey", p.privateKey)
                    put("publicKey", p.publicKey)
                    put("presharedKey", p.presharedKey)
                    put("createdLabel", p.createdLabel)
                }
            )
        }
        prefs.edit().putString(KEY_PEERS, arr.toString()).apply()
    }

    fun loadSelectedNodeId(): String {
        val saved = prefs.getString(KEY_SELECTED_NODE, "mumbai_relay") ?: "mumbai_relay"
        return if (DefaultNodes.presetNodes.any { it.id == saved }) saved else "mumbai_relay"
    }

    fun saveSelectedNodeId(id: String) {
        prefs.edit().putString(KEY_SELECTED_NODE, id).apply()
    }

    companion object {
        private const val KEY_CONFIG = "wg_server_config_json"
        private const val KEY_PEERS = "wg_client_peers_json"
        private const val KEY_SELECTED_NODE = "wg_selected_node_id"
    }
}
