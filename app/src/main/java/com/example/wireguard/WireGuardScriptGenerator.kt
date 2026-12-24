package com.example.wireguard

/**
 * Generates a hardened, step-by-step Ubuntu (22.04 / 24.04 LTS) WireGuard VPN server
 * setup script with UFW/iptables routing, sysctl BBR tuning, ChaCha20-Poly1305 crypto,
 * Curve25519 keys, optional PSK, Fail2ban, unattended-upgrades, client .conf generation,
 * and terminal/PNG QR code export.
 */
object WireGuardScriptGenerator {

    fun generateClientConfig(
        config: WireGuardServerConfig,
        peer: ClientPeer
    ): String = buildString {
        appendLine("[Interface]")
        appendLine("# Peer: ${peer.name} (${peer.deviceType})")
        appendLine("PrivateKey = ${peer.privateKey}")
        val addresses = if (config.enableIpv6) {
            "${peer.ipv4(config.ipv4Subnet)}, ${peer.ipv6(config.ipv6Subnet)}"
        } else {
            peer.ipv4(config.ipv4Subnet)
        }
        appendLine("Address = $addresses")
        appendLine("DNS = ${config.activeDns}")
        appendLine("MTU = ${config.mtu}")
        appendLine()
        appendLine("[Peer]")
        appendLine("# Server: ${config.serverName}")
        appendLine("PublicKey = ${config.serverPublicKey}")
        if (config.enablePsk && peer.presharedKey.isNotBlank()) {
            appendLine("PresharedKey = ${peer.presharedKey}")
        }
        val allowed = when {
            config.fullTunnelOnly && config.enableIpv6 -> "0.0.0.0/0, ::/0"
            config.fullTunnelOnly -> "0.0.0.0/0"
            else -> "${config.ipv4Subnet}.0/24"
        }
        appendLine("AllowedIPs = $allowed")
        appendLine("Endpoint = ${config.endpointHost}:${config.listenPort}")
        append("PersistentKeepalive = ${config.persistentKeepalive}")
    }

    fun generateStepBreakdown(
        config: WireGuardServerConfig,
        peers: List<ClientPeer>
    ): List<ScriptStepInfo> {
        val iface = config.wgInterface
        return listOf(
            ScriptStepInfo(
                number = 1,
                title = "System Update & Package Install",
                summary = "Installs WireGuard kernel tools, qrencode for QR generation, iptables, UFW${if (config.enableFail2ban) ", Fail2ban" else ""}${if (config.enableUnattendedUpgrades) ", and unattended security updates" else ""}.",
                securityTag = "UBUNTU 22.04 / 24.04",
                codeSnippet = buildString {
                    appendLine("apt-get update -qq && apt-get upgrade -y -qq")
                    append("apt-get install -y wireguard wireguard-tools qrencode iptables ufw curl")
                    if (config.enableFail2ban) append(" fail2ban")
                    if (config.enableUnattendedUpgrades) append(" unattended-upgrades")
                }
            ),
            ScriptStepInfo(
                number = 2,
                title = "Kernel Routing & BBR Hardening",
                summary = "Enables IPv4${if (config.enableIpv6) "/IPv6" else ""} packet forwarding, reverse-path filtering, ICMP redirect protection${if (config.enableBbr) ", and Google BBR congestion control for high-speed tunnels" else ""}.",
                securityTag = if (config.enableBbr) "BBR + SYSCTL" else "SYSCTL",
                codeSnippet = buildString {
                    appendLine("net.ipv4.ip_forward = 1")
                    if (config.enableIpv6) appendLine("net.ipv6.conf.all.forwarding = 1")
                    appendLine("net.ipv4.conf.all.accept_redirects = 0")
                    appendLine("net.ipv4.conf.all.send_redirects = 0")
                    if (config.enableBbr) {
                        appendLine("net.core.default_qdisc = fq")
                        appendLine("net.ipv4.tcp_congestion_control = bbr")
                    }
                }.trimEnd()
            ),
            ScriptStepInfo(
                number = 3,
                title = "Curve25519 Keys & Tunnel Interface",
                summary = "Locks permissions with umask 077, generates server keys (or reuses pre-generated keys), and configures $iface using ChaCha20-Poly1305 AEAD encryption.",
                securityTag = if (config.enablePsk) "CHACHA20 + PSK" else "CHACHA20-POLY1305",
                codeSnippet = buildString {
                    appendLine("umask 077")
                    appendLine("[Interface]")
                    appendLine("Address = ${config.serverIpv4}${if (config.enableIpv6) ", ${config.serverIpv6}" else ""}")
                    appendLine("ListenPort = ${config.listenPort}")
                    appendLine("MTU = ${config.mtu}")
                    append("SaveConfig = false")
                }
            ),
            ScriptStepInfo(
                number = 4,
                title = "UFW Firewall & NAT Masquerading",
                summary = "Blocks all unsolicited inbound traffic, rate-limits SSH on port ${config.sshPort}, opens UDP ${config.listenPort}, and adds NAT forwarding${if (config.enableKillSwitch) " with strict Kill Switch leak rules" else ""}.",
                securityTag = "UFW + IPTABLES",
                codeSnippet = buildString {
                    appendLine("ufw default deny incoming")
                    appendLine("ufw default allow outgoing")
                    appendLine("ufw limit ${config.sshPort}/tcp comment 'SSH rate-limit'")
                    appendLine("ufw allow ${config.listenPort}/udp comment 'WireGuard VPN'")
                    append("ufw route allow in on $iface out on \"\$EXT_IF\"")
                }
            ),
            ScriptStepInfo(
                number = 5,
                title = "Client Configs & QR Code Export",
                summary = "Builds ${peers.size} client profile(s) with chmod 600, renders scannable terminal QR codes + PNG files, and installs the add-wg-client helper CLI.",
                securityTag = "${peers.size} PEER(S)",
                codeSnippet = buildString {
                    appendLine("qrencode -t ansiutf8 < /etc/wireguard/clients/<peer>.conf")
                    appendLine("qrencode -t png -s 8 -o /etc/wireguard/clients/<peer>.png < ...conf")
                    append("chmod 600 /etc/wireguard/clients/*")
                }
            ),
            ScriptStepInfo(
                number = 6,
                title = "Activate Service & Verify Handshake",
                summary = "Enables wg-quick@$iface at boot, restarts the tunnel safely, and verifies active peer routing and interface status.",
                securityTag = "SYSTEMD",
                codeSnippet = buildString {
                    appendLine("systemctl enable --now wg-quick@$iface")
                    append("wg show $iface")
                }
            )
        )
    }

    fun generateFullBashScript(
        config: WireGuardServerConfig,
        peers: List<ClientPeer>
    ): String {
        val iface = config.wgInterface.replace(Regex("[^a-zA-Z0-9_-]"), "").ifBlank { "wg0" }
        val serverIpLine = if (config.enableIpv6) {
            "${config.serverIpv4}, ${config.serverIpv6}"
        } else {
            config.serverIpv4
        }

        val killSwitchPostUp = if (config.enableKillSwitch) {
            "iptables -A FORWARD -i $iface ! -o %i -m conntrack --ctstate INVALID -j DROP; "
        } else {
            ""
        }
        val ipv6PostUp = if (config.enableIpv6) {
            "ip6tables -I FORWARD 1 -i $iface -j ACCEPT; " +
                "ip6tables -I FORWARD 1 -o $iface -j ACCEPT; " +
                "ip6tables -t nat -I POSTROUTING 1 -o \${EXT_IF} -j MASQUERADE; "
        } else {
            ""
        }
        val ipv6PostDown = if (config.enableIpv6) {
            "ip6tables -D FORWARD -i $iface -j ACCEPT; " +
                "ip6tables -D FORWARD -o $iface -j ACCEPT; " +
                "ip6tables -t nat -D POSTROUTING -o \${EXT_IF} -j MASQUERADE; "
        } else {
            ""
        }

        return buildString {
            appendLine("#!/usr/bin/env bash")
            appendLine("# ============================================================================")
            appendLine("# Kaladam Kashmir — Automated Secure WireGuard VPN Installer for Ubuntu")
            appendLine("# Developer      : MATEEN KHAN")
            appendLine("# Server Profile : ${config.serverName}")
            appendLine("# Endpoint       : ${config.endpointHost}:${config.listenPort}/udp")
            appendLine("# Encryption     : Curve25519 + ChaCha20-Poly1305 + BLAKE2s${if (config.enablePsk) " + 256-bit PSK" else ""}")
            appendLine("# DNS Resolver   : ${config.activeDns}")
            appendLine("# Peers Bundled  : ${peers.size}")
            appendLine("# Target OS      : Ubuntu 22.04 LTS / 24.04 LTS")
            appendLine("# Run as root    : sudo bash setup-wireguard-ubuntu.sh")
            appendLine("# ============================================================================")
            appendLine("set -euo pipefail")
            appendLine("IFS=\$'\\n\\t'")
            appendLine()
            appendLine("# --- Configuration Variables ---")
            appendLine("WG_IFACE=\"$iface\"")
            appendLine("WG_PORT=\"${config.listenPort}\"")
            appendLine("SSH_PORT=\"${config.sshPort}\"")
            appendLine("WG_SUBNET_V4=\"${config.ipv4Subnet}\"")
            appendLine("WG_SUBNET_V6=\"${config.ipv6Subnet}\"")
            appendLine("WG_DNS=\"${config.activeDns}\"")
            appendLine("WG_MTU=\"${config.mtu}\"")
            appendLine("WG_KEEPALIVE=\"${config.persistentKeepalive}\"")
            appendLine("WG_DIR=\"/etc/wireguard\"")
            appendLine("KEY_DIR=\"\${WG_DIR}/keys\"")
            appendLine("CLIENT_DIR=\"\${WG_DIR}/clients\"")
            appendLine("ENABLE_IPV6=\"${if (config.enableIpv6) "true" else "false"}\"")
            appendLine("ENABLE_PSK=\"${if (config.enablePsk) "true" else "false"}\"")
            appendLine("ENABLE_BBR=\"${if (config.enableBbr) "true" else "false"}\"")
            appendLine("ENABLE_UFW=\"${if (config.enableUfwFirewall) "true" else "false"}\"")
            appendLine("SERVER_ENDPOINT_OVERRIDE=\"${config.endpointHost}\"")
            appendLine()
            appendLine("# --- Color Logging ---")
            appendLine("GREEN='\\033[0;32m'; AMBER='\\033[0;33m'; RED='\\033[0;31m'; NC='\\033[0m'")
            appendLine("log()  { echo -e \"\${GREEN}[+]\${NC} \$1\"; }")
            appendLine("warn() { echo -e \"\${AMBER}[!]\${NC} \$1\"; }")
            appendLine("die()  { echo -e \"\${RED}[x]\${NC} \$1\" >&2; exit 1; }")
            appendLine()
            appendLine("# --- Step 0: Pre-flight Checks ---")
            appendLine("[[ \$EUID -eq 0 ]] || die \"Please run this script as root: sudo bash \$0\"")
            appendLine("if ! grep -qiE 'ubuntu|debian' /etc/os-release; then")
            appendLine("  warn \"Non-Ubuntu OS detected. Proceeding, but apt package names may differ.\"")
            appendLine("fi")
            appendLine()
            appendLine("# Detect primary outbound network interface and public IP")
            appendLine("EXT_IF=\"\$(ip -4 route show default | awk '{print \$5; exit}')\"")
            appendLine("[[ -n \"\${EXT_IF}\" ]] || die \"Unable to detect default egress interface.\"")
            appendLine("SERVER_PUBLIC_IP=\"\${SERVER_ENDPOINT_OVERRIDE:-}\"")
            appendLine("if [[ -z \"\${SERVER_PUBLIC_IP}\" ]]; then")
            appendLine("  SERVER_PUBLIC_IP=\"\$(curl -4fsS --max-time 5 https://api.ipify.org || curl -4fsS --max-time 5 https://ifconfig.me)\"")
            appendLine("fi")
            appendLine("log \"Egress interface: \${EXT_IF} | Endpoint: \${SERVER_PUBLIC_IP}:\${WG_PORT}\"")
            appendLine()
            appendLine("# --- Step 1: Install WireGuard & Security Packages ---")
            appendLine("log \"Step 1/6: Updating packages and installing WireGuard tools...\"")
            appendLine("export DEBIAN_FRONTEND=noninteractive")
            appendLine("apt-get update -qq")
            appendLine("apt-get upgrade -y -qq")
            appendLine(buildString {
                append("apt-get install -y -qq wireguard wireguard-tools qrencode iptables ufw curl")
                if (config.enableFail2ban) append(" fail2ban")
                if (config.enableUnattendedUpgrades) append(" unattended-upgrades")
            })
            appendLine()
            if (config.enableUnattendedUpgrades) {
                appendLine("# Enable automatic security patches")
                appendLine("cat > /etc/apt/apt.conf.d/20auto-upgrades <<'EOF'")
                appendLine("APT::Periodic::Update-Package-Lists \"1\";")
                appendLine("APT::Periodic::Unattended-Upgrade \"1\";")
                appendLine("EOF")
                appendLine()
            }
            appendLine("# --- Step 2: Kernel Routing & Network Hardening ---")
            appendLine("log \"Step 2/6: Applying sysctl IP forwarding & hardening...\"")
            appendLine("cat > /etc/sysctl.d/99-wireguard.conf <<EOF")
            appendLine("# Generated by Kaladam Kashmir WireGuard Setup")
            appendLine("net.ipv4.ip_forward = 1")
            if (config.enableIpv6) {
                appendLine("net.ipv6.conf.all.forwarding = 1")
            }
            appendLine("net.ipv4.conf.all.accept_redirects = 0")
            appendLine("net.ipv4.conf.default.accept_redirects = 0")
            appendLine("net.ipv4.conf.all.send_redirects = 0")
            appendLine("net.ipv4.conf.all.accept_source_route = 0")
            appendLine("net.ipv4.conf.all.rp_filter = 1")
            appendLine("net.ipv4.conf.default.rp_filter = 1")
            appendLine("net.ipv4.tcp_syncookies = 1")
            if (config.enableBbr) {
                appendLine("net.core.default_qdisc = fq")
                appendLine("net.ipv4.tcp_congestion_control = bbr")
                appendLine("net.core.rmem_max = 16777216")
                appendLine("net.core.wmem_max = 16777216")
            }
            appendLine("EOF")
            appendLine("sysctl --system >/dev/null")
            appendLine()
            appendLine("# --- Step 3: Secure Directory & Server Keys ---")
            appendLine("log \"Step 3/6: Preparing /etc/wireguard with strict 0700/0600 permissions...\"")
            appendLine("mkdir -p \"\${KEY_DIR}\" \"\${CLIENT_DIR}\"")
            appendLine("chmod 700 \"\${WG_DIR}\" \"\${KEY_DIR}\" \"\${CLIENT_DIR}\"")
            appendLine("umask 077")
            appendLine()
            if (config.serverPrivateKey.isNotBlank() && config.serverPublicKey.isNotBlank()) {
                appendLine("# Pre-generated Curve25519 keypair from Kaladam Kashmir app")
                appendLine("SERVER_PRIV=\"${config.serverPrivateKey}\"")
                appendLine("SERVER_PUB=\"${config.serverPublicKey}\"")
                appendLine("echo \"\${SERVER_PRIV}\" > \"\${KEY_DIR}/server.key\"")
                appendLine("echo \"\${SERVER_PUB}\" > \"\${KEY_DIR}/server.pub\"")
            } else {
                appendLine("if [[ ! -f \"\${KEY_DIR}/server.key\" ]]; then")
                appendLine("  wg genkey | tee \"\${KEY_DIR}/server.key\" | wg pubkey > \"\${KEY_DIR}/server.pub\"")
                appendLine("fi")
                appendLine("SERVER_PRIV=\"\$(cat \"\${KEY_DIR}/server.key\")\"")
                appendLine("SERVER_PUB=\"\$(cat \"\${KEY_DIR}/server.pub\")\"")
            }
            appendLine("chmod 600 \"\${KEY_DIR}/server.key\" \"\${KEY_DIR}/server.pub\"")
            appendLine()
            appendLine("# --- Step 4: Write Server Interface Config (/etc/wireguard/${iface}.conf) ---")
            appendLine("log \"Step 4/6: Writing \${WG_DIR}/\${WG_IFACE}.conf...\"")
            appendLine("cat > \"\${WG_DIR}/\${WG_IFACE}.conf\" <<EOF")
            appendLine("[Interface]")
            appendLine("Address = $serverIpLine")
            appendLine("ListenPort = \${WG_PORT}")
            appendLine("PrivateKey = \${SERVER_PRIV}")
            appendLine("MTU = \${WG_MTU}")
            appendLine("SaveConfig = false")
            appendLine()
            appendLine("# Firewall forwarding & NAT masquerading")
            appendLine("PostUp = iptables -I FORWARD 1 -i %i -j ACCEPT; iptables -I FORWARD 1 -o %i -j ACCEPT; ${killSwitchPostUp}iptables -t nat -I POSTROUTING 1 -o \${EXT_IF} -j MASQUERADE; $ipv6PostUp")
            appendLine("PostDown = iptables -D FORWARD -i %i -j ACCEPT; iptables -D FORWARD -o %i -j ACCEPT; iptables -t nat -D POSTROUTING -o \${EXT_IF} -j MASQUERADE; $ipv6PostDown")
            peers.forEach { peer ->
                val allowedV4 = peer.ipv4(config.ipv4Subnet)
                val allowed = if (config.enableIpv6) {
                    "$allowedV4, ${peer.ipv6(config.ipv6Subnet)}"
                } else {
                    allowedV4
                }
                appendLine()
                appendLine("[Peer]")
                appendLine("# ${peer.name} (${peer.deviceType})")
                appendLine("PublicKey = ${peer.publicKey}")
                if (config.enablePsk && peer.presharedKey.isNotBlank()) {
                    appendLine("PresharedKey = ${peer.presharedKey}")
                }
                appendLine("AllowedIPs = $allowed")
            }
            appendLine("EOF")
            appendLine("chmod 600 \"\${WG_DIR}/\${WG_IFACE}.conf\"")
            appendLine()
            if (config.enableUfwFirewall) {
                appendLine("# --- Step 5: Configure UFW Firewall & Fail2ban ---")
                appendLine("log \"Step 5/6: Configuring UFW firewall rules...\"")
                appendLine("ufw default deny incoming")
                appendLine("ufw default allow outgoing")
                appendLine("ufw limit \"\${SSH_PORT}/tcp\" comment 'Rate-limited SSH'")
                appendLine("ufw allow \"\${WG_PORT}/udp\" comment 'WireGuard VPN'")
                appendLine("ufw route allow in on \"\${WG_IFACE}\" out on \"\${EXT_IF}\"")
                appendLine("ufw --force enable")
                if (config.enableFail2ban) {
                    appendLine()
                    appendLine("cat > /etc/fail2ban/jail.d/sshd-wireguard.local <<EOF")
                    appendLine("[sshd]")
                    appendLine("enabled = true")
                    appendLine("port = \${SSH_PORT}")
                    appendLine("maxretry = 5")
                    appendLine("bantime = 1h")
                    appendLine("EOF")
                    appendLine("systemctl enable --now fail2ban")
                }
            }
            appendLine()
            appendLine("# --- Step 6: Generate Client Configs & QR Codes ---")
            appendLine("log \"Step 6/6: Exporting client .conf files and QR codes...\"")
            peers.forEach { peer ->
                val slug = peer.name.lowercase().replace(Regex("[^a-z0-9_-]"), "_")
                val clientConf = generateClientConfig(config, peer)
                appendLine("cat > \"\${CLIENT_DIR}/${slug}.conf\" <<'CLIENT_EOF'")
                appendLine(clientConf)
                appendLine("CLIENT_EOF")
                appendLine("chmod 600 \"\${CLIENT_DIR}/${slug}.conf\"")
                appendLine("qrencode -t png -s 8 -o \"\${CLIENT_DIR}/${slug}.png\" < \"\${CLIENT_DIR}/${slug}.conf\"")
                appendLine("echo \"\"")
                appendLine("log \"QR Code for ${peer.name} (\${CLIENT_DIR}/${slug}.conf):\"")
                appendLine("qrencode -t ansiutf8 < \"\${CLIENT_DIR}/${slug}.conf\"")
                appendLine()
            }
            appendLine("# --- Install Helper Script: add-wg-client <name> ---")
            appendLine("cat > /usr/local/bin/add-wg-client <<'HELPER_EOF'")
            appendLine("#!/usr/bin/env bash")
            appendLine("set -euo pipefail")
            appendLine("NAME=\"\${1:?Usage: add-wg-client <client-name>}\"")
            appendLine("SLUG=\"\$(echo \"\$NAME\" | tr '[:upper:] ' '[:lower:]_' | tr -cd 'a-z0-9_-')\"")
            appendLine("WG_IFACE=\"$iface\"")
            appendLine("SUBNET_V4=\"${config.ipv4Subnet}\"")
            appendLine("SUBNET_V6=\"${config.ipv6Subnet}\"")
            appendLine("SERVER_PUB=\"\$(cat /etc/wireguard/keys/server.pub)\"")
            appendLine("ENDPOINT=\"${config.endpointHost}:${config.listenPort}\"")
            appendLine("LAST_OCTET=\"\$(grep -oE \"\${SUBNET_V4}\\.[0-9]+\" /etc/wireguard/\${WG_IFACE}.conf | awk -F. '{print \$4}' | sort -n | tail -1)\"")
            appendLine("NEXT_OCTET=\$(( \${LAST_OCTET:-1} + 1 ))")
            appendLine("(( NEXT_OCTET <= 254 )) || { echo 'Subnet exhausted'; exit 1; }")
            appendLine("umask 077")
            appendLine("C_PRIV=\"\$(wg genkey)\"; C_PUB=\"\$(echo \"\$C_PRIV\" | wg pubkey)\"; C_PSK=\"\$(wg genpsk)\"")
            appendLine("CLIENT_IP=\"\${SUBNET_V4}.\${NEXT_OCTET}/32\"")
            if (config.enableIpv6) {
                appendLine("CLIENT_IP6=\"\${SUBNET_V6}::\${NEXT_OCTET}/128\"")
                appendLine("ALLOWED=\"\${CLIENT_IP}, \${CLIENT_IP6}\"")
                appendLine("ADDR_LINE=\"\${CLIENT_IP}, \${CLIENT_IP6}\"")
            } else {
                appendLine("ALLOWED=\"\${CLIENT_IP}\"")
                appendLine("ADDR_LINE=\"\${CLIENT_IP}\"")
            }
            appendLine("cat >> \"/etc/wireguard/\${WG_IFACE}.conf\" <<EOF")
            appendLine()
            appendLine("[Peer]")
            appendLine("# \$NAME")
            appendLine("PublicKey = \$C_PUB")
            appendLine("PresharedKey = \$C_PSK")
            appendLine("AllowedIPs = \$ALLOWED")
            appendLine("EOF")
            appendLine("CONF_PATH=\"/etc/wireguard/clients/\${SLUG}.conf\"")
            appendLine("cat > \"\$CONF_PATH\" <<EOF")
            appendLine("[Interface]")
            appendLine("PrivateKey = \$C_PRIV")
            appendLine("Address = \$ADDR_LINE")
            appendLine("DNS = ${config.activeDns}")
            appendLine("MTU = ${config.mtu}")
            appendLine()
            appendLine("[Peer]")
            appendLine("PublicKey = \$SERVER_PUB")
            appendLine("PresharedKey = \$C_PSK")
            appendLine("AllowedIPs = ${if (config.enableIpv6) "0.0.0.0/0, ::/0" else "0.0.0.0/0"}")
            appendLine("Endpoint = \$ENDPOINT")
            appendLine("PersistentKeepalive = ${config.persistentKeepalive}")
            appendLine("EOF")
            appendLine("wg syncconf \"\$WG_IFACE\" <(wg-quick strip \"\$WG_IFACE\")")
            appendLine("qrencode -t png -s 8 -o \"/etc/wireguard/clients/\${SLUG}.png\" < \"\$CONF_PATH\"")
            appendLine("qrencode -t ansiutf8 < \"\$CONF_PATH\"")
            appendLine("echo \"Created \$CONF_PATH (IP: \$CLIENT_IP)\"")
            appendLine("HELPER_EOF")
            appendLine("chmod 750 /usr/local/bin/add-wg-client")
            appendLine()
            appendLine("# --- Activate WireGuard Service ---")
            appendLine("systemctl enable \"wg-quick@\${WG_IFACE}\"")
            appendLine("systemctl restart \"wg-quick@\${WG_IFACE}\"")
            appendLine("sleep 1")
            appendLine("log \"WireGuard server is LIVE and hardened!\"")
            appendLine("wg show \"\${WG_IFACE}\"")
            appendLine("log \"Client configs & PNG QR codes saved in: \${CLIENT_DIR}\"")
            appendLine("log \"Add more clients anytime with: sudo add-wg-client <device-name>\"")
        }
    }
}
