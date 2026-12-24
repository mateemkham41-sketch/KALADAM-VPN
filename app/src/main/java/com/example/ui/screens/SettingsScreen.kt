package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.VpnUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldDarkPill
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardRaised
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.wireguard.DnsPreset
import com.example.wireguard.WireGuardServerConfig
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: VpnUiState,
    onUpdateConfig: ((WireGuardServerConfig) -> WireGuardServerConfig) -> Unit,
    onSelectDnsPreset: (DnsPreset) -> Unit,
    onRegenerateKeys: () -> Unit,
    onCopyPubKey: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = state.config
    val textColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EmeraldNeon,
        unfocusedBorderColor = GlassBorder,
        focusedTextColor = TextBright,
        unfocusedTextColor = TextBright,
        focusedLabelColor = EmeraldNeon,
        unfocusedLabelColor = TextSecondary,
        cursorColor = EmeraldNeon,
        focusedContainerColor = ObsidianVoid.copy(alpha = 0.6f),
        unfocusedContainerColor = ObsidianVoid.copy(alpha = 0.4f)
    )

    val apkMb = state.actualApkSizeMb
    val budgetRatio = if (apkMb > 0.0) (apkMb / 50.0).coerceIn(0.0, 1.0).toFloat() else 0.20f

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "TUNNEL & APP SETTINGS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextBright
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Fine-tune your Ubuntu WireGuard interface, DNS leak resolver, keys, and verify the lightweight APK size.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            // Real Installed APK Size Budget Card (< 50 MB target)
            item {
                GlassCard(borderColor = AmberGold.copy(alpha = 0.55f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "APP SIZE BUDGET (< 50 MB)",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberGold
                            )
                            Text(
                                text = if (apkMb > 0.0) {
                                    String.format(Locale.US, "%.2f MB installed", apkMb)
                                } else {
                                    "Under 50 MB build"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = EmeraldNeon,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusPillBadge(
                            label = if (apkMb in 0.1..50.0 || apkMb == 0.0) "UNDER 50MB" else "CHECK SIZE",
                            active = apkMb <= 50.0,
                            useYellow = apkMb <= 50.0
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { budgetRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (apkMb <= 50.0) EmeraldNeon else AmberGold,
                        trackColor = GlassCardRaised
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Built with zero heavy SDK bloat (no Firebase/Room/Retrofit/Icon-Extended). Pure Kotlin Curve25519 + lightweight ZXing QR.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }

            // Server Endpoint & Ports
            item {
                GlassCard {
                    Text(
                        text = "UBUNTU SERVER INTERFACE",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldNeon
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = cfg.serverName,
                        onValueChange = { v -> onUpdateConfig { it.copy(serverName = v) } },
                        label = { Text("Server Profile Name") },
                        singleLine = true,
                        colors = textColors,
                        modifier = Modifier.fillMaxWidth().testTag("input_server_name")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = cfg.endpointHost,
                        onValueChange = { v -> onUpdateConfig { it.copy(endpointHost = v.trim()) } },
                        label = { Text("Public Server IP or Domain") },
                        singleLine = true,
                        colors = textColors,
                        modifier = Modifier.fillMaxWidth().testTag("input_endpoint_host")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = cfg.listenPort.toString(),
                            onValueChange = { v ->
                                val num = v.filter { it.isDigit() }.toIntOrNull()
                                if (num != null && num in 1..65535) {
                                    onUpdateConfig { it.copy(listenPort = num) }
                                }
                            },
                            label = { Text("UDP Port") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = textColors,
                            modifier = Modifier.weight(1f).testTag("input_wg_port")
                        )
                        OutlinedTextField(
                            value = cfg.sshPort.toString(),
                            onValueChange = { v ->
                                val num = v.filter { it.isDigit() }.toIntOrNull()
                                if (num != null && num in 1..65535) {
                                    onUpdateConfig { it.copy(sshPort = num) }
                                }
                            },
                            label = { Text("SSH Port") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = textColors,
                            modifier = Modifier.weight(1f).testTag("input_ssh_port")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = cfg.mtu.toString(),
                            onValueChange = { v ->
                                val num = v.filter { it.isDigit() }.toIntOrNull()
                                if (num != null && num in 1280..1500) {
                                    onUpdateConfig { it.copy(mtu = num) }
                                }
                            },
                            label = { Text("MTU") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = textColors,
                            modifier = Modifier.weight(1f).testTag("input_mtu")
                        )
                        OutlinedTextField(
                            value = cfg.persistentKeepalive.toString(),
                            onValueChange = { v ->
                                val num = v.filter { it.isDigit() }.toIntOrNull()
                                if (num != null && num in 0..120) {
                                    onUpdateConfig { it.copy(persistentKeepalive = num) }
                                }
                            },
                            label = { Text("Keepalive (s)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = textColors,
                            modifier = Modifier.weight(1f).testTag("input_keepalive")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable Dual-Stack IPv6", color = TextBright, fontWeight = FontWeight.Medium)
                            Text("Adds ${cfg.ipv6Subnet}::/64 routing", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                        }
                        Switch(
                            checked = cfg.enableIpv6,
                            onCheckedChange = { c -> onUpdateConfig { it.copy(enableIpv6 = c) } },
                            modifier = Modifier.testTag("toggle_ipv6"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = EmeraldNeon
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Full Tunnel (0.0.0.0/0)", color = TextBright, fontWeight = FontWeight.Medium)
                            Text("Route all device internet through VPN", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                        }
                        Switch(
                            checked = cfg.fullTunnelOnly,
                            onCheckedChange = { c -> onUpdateConfig { it.copy(fullTunnelOnly = c) } },
                            modifier = Modifier.testTag("toggle_full_tunnel"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = EmeraldNeon
                            )
                        )
                    }
                }
            }

            // DNS Resolver Presets
            item {
                GlassCard {
                    Text(
                        text = "PRIVACY DNS RESOLVER",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldNeon
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DnsPreset.entries.forEach { preset ->
                            val active = cfg.dnsPreset == preset
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dns_preset_${preset.name.lowercase()}")
                                    .clickable { onSelectDnsPreset(preset) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) EmeraldDarkPill else GlassCardRaised,
                                border = BorderStroke(
                                    1.dp,
                                    if (active) EmeraldNeon else GlassBorder
                                )
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) EmeraldNeon else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = cfg.dnsPreset.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                    if (cfg.dnsPreset == DnsPreset.CUSTOM) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = cfg.customDns,
                            onValueChange = { v -> onUpdateConfig { it.copy(customDns = v) } },
                            label = { Text("Custom DNS (comma-separated)") },
                            singleLine = true,
                            colors = textColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Server Curve25519 Keypair Card
            item {
                GlassCard {
                    Text(
                        text = "SERVER CURVE25519 KEYPAIR",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Public Key (shared with peers):", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianVoid)
                            .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = cfg.serverPublicKey,
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldNeon
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onCopyPubKey(cfg.serverPublicKey) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldNeon,
                                contentColor = ObsidianVoid
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("copy_server_pubkey_button")
                        ) {
                            Text("Copy PubKey", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onRegenerateKeys,
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("regen_server_keys_button")
                        ) {
                            Text("Rotate Keys", color = AmberGold)
                        }
                    }
                }
            }

            // About & Developer Attribution Card
            item {
                GlassCard(borderColor = EmeraldNeon.copy(alpha = 0.35f)) {
                    Text(
                        text = "ABOUT & DEVELOPER",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldNeon
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Developer",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "MATEEN KHAN",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextBright,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("developer_name_settings")
                            )
                        }
                        StatusPillBadge(label = "CREATOR", active = true, useYellow = true)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Kaladam Kashmir • WireGuard Curve25519 Toolkit for Ubuntu",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(104.dp))
            }
        }
    }
}
