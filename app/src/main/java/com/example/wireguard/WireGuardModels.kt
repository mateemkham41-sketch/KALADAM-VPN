package com.example.wireguard

enum class DnsPreset(val label: String, val servers: String, val detail: String) {
    CLOUDFLARE("Cloudflare", "1.1.1.1, 1.0.0.1", "Fastest global DoH-ready resolver"),
    QUAD9("Quad9", "9.9.9.9, 149.112.112.112", "Blocks malware & phishing domains"),
    MULLVAD("Mullvad", "194.242.2.2", "Zero-log privacy-first DNS"),
    ADGUARD("AdGuard", "94.140.14.14, 94.140.15.15", "DNS-level ad & tracker blocker"),
    CUSTOM("Custom", "1.1.1.1", "Specify your own resolver IPs")
}

data class ServerNode(
    val id: String,
    val name: String,
    val regionLabel: String,
    val hostIp: String,
    val latencyMs: Int,
    val downloadMbps: Double,
    val uploadMbps: Double,
    val isRecommended: Boolean = false,
    val countryCode: String = "IN"
)

data class WireGuardServerConfig(
    val serverName: String = "kaladam-wg-ubuntu",
    val endpointHost: String = "139.59.42.19",
    val wgInterface: String = "wg0",
    val listenPort: Int = 51820,
    val sshPort: Int = 22,
    val ipv4Subnet: String = "10.66.66",
    val ipv6Subnet: String = "fd42:42:42",
    val enableIpv6: Boolean = true,
    val dnsPreset: DnsPreset = DnsPreset.CLOUDFLARE,
    val customDns: String = "1.1.1.1, 1.0.0.1",
    val mtu: Int = 1420,
    val persistentKeepalive: Int = 25,
    val enablePsk: Boolean = true,
    val enableBbr: Boolean = true,
    val enableUfwFirewall: Boolean = true,
    val enableKillSwitch: Boolean = true,
    val enableUnattendedUpgrades: Boolean = true,
    val enableFail2ban: Boolean = true,
    val fullTunnelOnly: Boolean = true,
    val serverPrivateKey: String = "",
    val serverPublicKey: String = ""
) {
    val activeDns: String
        get() = if (dnsPreset == DnsPreset.CUSTOM) {
            customDns.ifBlank { "1.1.1.1" }
        } else {
            dnsPreset.servers
        }

    val serverIpv4: String get() = "$ipv4Subnet.1/24"
    val serverIpv6: String get() = "$ipv6Subnet::1/64"
}

data class ClientPeer(
    val id: String,
    val name: String,
    val deviceType: String,
    val ipSuffix: Int,
    val privateKey: String,
    val publicKey: String,
    val presharedKey: String,
    val createdLabel: String = "Active"
) {
    fun ipv4(subnet: String): String = "$subnet.$ipSuffix/32"
    fun ipv6(subnet: String): String = "$subnet::$ipSuffix/128"
}

data class ScriptStepInfo(
    val number: Int,
    val title: String,
    val summary: String,
    val securityTag: String,
    val codeSnippet: String
)

object DefaultNodes {
    val presetNodes = listOf(
        ServerNode(
            id = "mumbai_relay",
            name = "MUMBAI RELAY",
            regionLabel = "Mumbai, IN (VPS)",
            hostIp = "139.59.42.19",
            latencyMs = 31,
            downloadMbps = 210.2,
            uploadMbps = 95.6,
            isRecommended = true,
            countryCode = "IN"
        ),
        ServerNode(
            id = "singapore_sg",
            name = "SINGAPORE NODE",
            regionLabel = "Singapore, SG (VPS)",
            hostIp = "128.199.118.44",
            latencyMs = 58,
            downloadMbps = 285.5,
            uploadMbps = 132.1,
            countryCode = "SG"
        ),
        ServerNode(
            id = "frankfurt_eu",
            name = "FRANKFURT CORE",
            regionLabel = "Frankfurt, DE (VPS)",
            hostIp = "116.203.74.210",
            latencyMs = 112,
            downloadMbps = 320.0,
            uploadMbps = 148.9,
            countryCode = "DE"
        )
    )
}
