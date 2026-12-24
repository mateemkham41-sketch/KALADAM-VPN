package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.VpnUiState
import com.example.ui.components.CopyGlyph
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TerminalGlyph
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
import com.example.wireguard.WireGuardServerConfig

@Composable
fun SecurityScreen(
    state: VpnUiState,
    onUpdateConfig: ((WireGuardServerConfig) -> WireGuardServerConfig) -> Unit,
    onCopyScript: (String) -> Unit,
    onShareScript: (String) -> Unit,
    onSaveScriptFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Steps, 1 = Full Bash Script
    val bashScript = remember(state.config, state.peers) { state.fullBashScript }
    val steps = remember(state.config, state.peers) { state.securitySteps }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "SECURITY & UBUNTU SCRIPT",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextBright
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Step-by-step WireGuard server installer with UFW firewall routing, BBR acceleration, and ChaCha20-Poly1305 encryption.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            // Hardening Score Card
            item {
                GlassCard(borderColor = EmeraldNeon.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "HARDENING SCORE",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "${state.hardeningScore} / 100",
                                style = MaterialTheme.typography.headlineMedium,
                                color = EmeraldNeon,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusPillBadge(
                            label = if (state.hardeningScore >= 90) "FORTRESS" else "HARDENED",
                            active = state.hardeningScore >= 70
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { state.hardeningScore / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EmeraldNeon,
                        trackColor = GlassCardRaised
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Quick run on Ubuntu 22.04 / 24.04:",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianVoid)
                            .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "sudo bash setup-wireguard-ubuntu.sh",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldNeon
                        )
                    }
                }
            }

            // Export Action Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onCopyScript(bashScript) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldNeon,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_bash_script_button")
                    ) {
                        CopyGlyph(tint = ObsidianVoid, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy .sh", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onSaveScriptFile,
                        border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_bash_script_button")
                    ) {
                        TerminalGlyph(tint = EmeraldNeon, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save .sh", color = EmeraldNeon, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onShareScript(bashScript) },
                        border = BorderStroke(1.dp, GlassBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("share_bash_script_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share bash script",
                            tint = TextBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Mode Switcher: Steps vs Full Script
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassCardRaised)
                        .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp)
                ) {
                    listOf("Step-by-Step Guide", "Full Bash Script").forEachIndexed { idx, title ->
                        val active = selectedMode == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) EmeraldDarkPill else Color.Transparent)
                                .border(
                                    if (active) 1.dp else 0.dp,
                                    if (active) EmeraldNeon.copy(alpha = 0.45f) else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                )
                                .testTag("security_mode_$idx")
                                .clickable { selectedMode = idx }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) EmeraldNeon else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (selectedMode == 0) {
                items(steps, key = { it.number }) { step ->
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(EmeraldDarkPill)
                                        .border(1.dp, EmeraldNeon.copy(alpha = 0.5f), RoundedCornerShape(9.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${step.number}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = EmeraldNeon,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            StatusPillBadge(label = step.securityTag, active = true)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = step.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianVoid)
                                .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                                .horizontalScroll(rememberScrollState())
                                .padding(12.dp)
                        ) {
                            Text(
                                text = step.codeSnippet,
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldNeon.copy(alpha = 0.92f)
                            )
                        }
                    }
                }

                // Firewall & Encryption Toggles
                item {
                    GlassCard {
                        Text(
                            text = "SECURITY & ROUTING MODULES",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        SecurityToggleRow(
                            title = "UFW Firewall & NAT Masquerading",
                            subtitle = "Deny inbound, rate-limit SSH, route wg0 traffic",
                            checked = state.config.enableUfwFirewall,
                            tag = "toggle_ufw"
                        ) { checked -> onUpdateConfig { it.copy(enableUfwFirewall = checked) } }
                        SecurityToggleRow(
                            title = "256-bit Pre-Shared Key (PSK)",
                            subtitle = "Post-quantum symmetric defense per peer",
                            checked = state.config.enablePsk,
                            tag = "toggle_psk"
                        ) { checked -> onUpdateConfig { it.copy(enablePsk = checked) } }
                        SecurityToggleRow(
                            title = "Google BBR Congestion Control",
                            subtitle = "Faster VPN throughput & lower latency",
                            checked = state.config.enableBbr,
                            tag = "toggle_bbr"
                        ) { checked -> onUpdateConfig { it.copy(enableBbr = checked) } }
                        SecurityToggleRow(
                            title = "Strict Kill Switch Forwarding",
                            subtitle = "Drop invalid non-tunnel packets via conntrack",
                            checked = state.config.enableKillSwitch,
                            tag = "toggle_killswitch"
                        ) { checked -> onUpdateConfig { it.copy(enableKillSwitch = checked) } }
                        SecurityToggleRow(
                            title = "Fail2ban SSH Protection",
                            subtitle = "Auto-ban brute-force login attempts",
                            checked = state.config.enableFail2ban,
                            tag = "toggle_fail2ban"
                        ) { checked -> onUpdateConfig { it.copy(enableFail2ban = checked) } }
                        SecurityToggleRow(
                            title = "Unattended Security Upgrades",
                            subtitle = "Keep Ubuntu kernel & WireGuard patched",
                            checked = state.config.enableUnattendedUpgrades,
                            tag = "toggle_upgrades"
                        ) { checked -> onUpdateConfig { it.copy(enableUnattendedUpgrades = checked) } }
                    }
                }
            } else {
                item {
                    GlassCard(borderColor = EmeraldNeon.copy(alpha = 0.4f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "setup-wireguard-ubuntu.sh",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldNeon
                            )
                            Text(
                                text = "${bashScript.lines().size} lines",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianVoid)
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                                .horizontalScroll(rememberScrollState())
                                .padding(14.dp)
                        ) {
                            Text(
                                text = bashScript,
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextBright.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(104.dp))
            }
        }
    }
}

@Composable
private fun SecurityToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = TextBright,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = EmeraldNeon,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = GlassCardRaised
            )
        )
    }
}
