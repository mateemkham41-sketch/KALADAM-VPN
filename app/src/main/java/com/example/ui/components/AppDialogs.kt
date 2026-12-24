package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.VpnUiState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldDarkPill
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardRaised
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.wireguard.ClientPeer
import com.example.wireguard.QrCodeGenerator
import java.util.Locale

@Composable
fun PeerQrCodeDialog(
    peer: ClientPeer,
    clientConfig: String,
    subnet: String,
    onDismiss: () -> Unit,
    onCopyConfig: () -> Unit,
    onShareConfig: () -> Unit
) {
    var qrBitmap by remember(clientConfig) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(clientConfig) {
        qrBitmap = QrCodeGenerator.generate(clientConfig, sizePx = 640)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmeraldSurface,
            border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = peer.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${peer.deviceType} • ${peer.ipv4(subnet)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldNeon
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close QR dialog",
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = qrBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "Scannable WireGuard QR code for ${peer.name}",
                            modifier = Modifier.size(200.dp)
                        )
                    } else {
                        CircularProgressIndicator(color = EmeraldSurface)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Scan in the official WireGuard app",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianVoid)
                        .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                        .horizontalScroll(rememberScrollState())
                        .padding(10.dp)
                ) {
                    Text(
                        text = clientConfig,
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextBright.copy(alpha = 0.85f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onCopyConfig,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldNeon,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("qr_copy_conf_button")
                    ) {
                        CopyGlyph(tint = ObsidianVoid, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy .conf", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onShareConfig,
                        border = BorderStroke(1.dp, GlassBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("qr_share_conf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share client config",
                            tint = TextBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddPeerDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, deviceType: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var deviceType by remember { mutableStateOf("Android") }
    val types = listOf("Android", "iOS", "Linux", "Windows", "macOS")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmeraldSurface,
            border = BorderStroke(1.dp, GlassBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Add WireGuard Client",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextBright,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Generates real Curve25519 keys & a 256-bit PSK on device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Client Name (e.g. Pixel-9)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldNeon,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextBright,
                        unfocusedTextColor = TextBright,
                        focusedLabelColor = EmeraldNeon,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = EmeraldNeon
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("new_peer_name_input")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Device Platform",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    types.forEach { t ->
                        val active = deviceType == t
                        Surface(
                            modifier = Modifier.clickable { deviceType = t },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) EmeraldDarkPill else GlassCardRaised,
                            border = BorderStroke(1.dp, if (active) EmeraldNeon else GlassBorder)
                        ) {
                            Text(
                                text = t,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) EmeraldNeon else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, GlassBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = { onCreate(name, deviceType) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldNeon,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("create_peer_confirm_button")
                    ) {
                        Text("Create & QR", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickMenuDialog(
    state: VpnUiState,
    onDismiss: () -> Unit,
    onCopyScript: () -> Unit,
    onSaveScript: () -> Unit,
    onAddPeer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmeraldSurface,
            border = BorderStroke(1.dp, GlassBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChinarLeafMark(modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Quick Actions",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusPillBadge(
                        label = if (state.actualApkSizeMb > 0) {
                            String.format(Locale.US, "%.1f MB", state.actualApkSizeMb)
                        } else {
                            "<50 MB"
                        },
                        active = true,
                        useYellow = true
                    )
                }

                MenuActionTile("Copy Ubuntu Bash Script", "Ready to paste in SSH terminal") {
                    onDismiss()
                    onCopyScript()
                }
                MenuActionTile("Save setup-wireguard-ubuntu.sh", "Export script file to device storage") {
                    onDismiss()
                    onSaveScript()
                }
                MenuActionTile("Generate New Client Peer + QR", "Curve25519 keypair + 256-bit PSK") {
                    onDismiss()
                    onAddPeer()
                }
                MenuActionTile("Interface & DNS Settings", "Ports, MTU, IPv6, and key rotation") {
                    onDismiss()
                    onOpenSettings()
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Developed by MATEEN KHAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldNeon.copy(alpha = 0.8f),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun MenuActionTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = GlassCardRaised,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextBright,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }
    }
}

@Composable
fun SecurityAuditDialog(
    state: VpnUiState,
    onDismiss: () -> Unit
) {
    val cfg = state.config
    val checks = listOf(
        "Curve25519 + ChaCha20-Poly1305" to true,
        "256-bit Pre-Shared Key (PSK)" to cfg.enablePsk,
        "UFW Default-Deny & NAT Routing" to cfg.enableUfwFirewall,
        "Kill Switch Conntrack Guard" to cfg.enableKillSwitch,
        "Google BBR High-Speed Tunnel" to cfg.enableBbr,
        "Fail2ban SSH Brute-Force Shield" to cfg.enableFail2ban,
        "Unattended Security Upgrades" to cfg.enableUnattendedUpgrades,
        "Dual-Stack IPv6 Tunnel" to cfg.enableIpv6
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmeraldSurface,
            border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Security Audit",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextBright,
                        fontWeight = FontWeight.Bold
                    )
                    StatusPillBadge(label = "${state.hardeningScore}/100", active = true)
                }
                Spacer(modifier = Modifier.height(12.dp))
                checks.forEach { (label, enabled) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (enabled) Icons.Default.Check else Icons.Default.Close,
                            contentDescription = null,
                            tint = if (enabled) EmeraldNeon else AmberGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (enabled) TextBright else TextMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldNeon,
                        contentColor = ObsidianVoid
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
