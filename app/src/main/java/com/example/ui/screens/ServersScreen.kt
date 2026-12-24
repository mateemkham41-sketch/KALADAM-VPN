package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.VpnUiState
import com.example.ui.components.CopyGlyph
import com.example.ui.components.CountryFlagIcon
import com.example.ui.components.GlassCard
import com.example.ui.components.QrGlyph
import com.example.ui.components.SignalBarsIcon
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.EmeraldDarkPill
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardRaised
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.wireguard.ClientPeer
import com.example.wireguard.ServerNode

@Composable
fun ServersScreen(
    state: VpnUiState,
    onSelectNode: (ServerNode) -> Unit,
    onAddPeerClick: () -> Unit,
    onShowQr: (ClientPeer) -> Unit,
    onCopyPeerConfig: (ClientPeer) -> Unit,
    onDeletePeer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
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
                    text = "SERVERS & CLIENT PEERS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextBright
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose your Ubuntu WireGuard endpoint and manage Curve25519 client configs with instant QR codes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "ENDPOINT PROFILES",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldNeon
                )
            }

            items(state.nodes, key = { it.id }) { node ->
                val isSelected = node.id == state.selectedNodeId
                GlassCard(
                    borderColor = if (isSelected) EmeraldNeon.copy(alpha = 0.65f) else GlassBorder,
                    modifier = Modifier
                        .testTag("server_node_${node.id}")
                        .clickable { onSelectNode(node) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp, 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 44.dp, height = 30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) EmeraldNeon else GlassBorder,
                                        shape = RoundedCornerShape(7.dp)
                                    )
                            ) {
                                CountryFlagIcon(
                                    countryCode = node.countryCode,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldNeon)
                                        .border(1.5.dp, ObsidianVoid, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected endpoint",
                                        tint = ObsidianVoid,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = node.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextBright,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${node.regionLabel} • ${node.hostIp}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            if (node.isRecommended) {
                                StatusPillBadge(label = "BEST", active = true)
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SignalBarsIcon(
                                    tint = if (isSelected) EmeraldNeon else TextSecondary,
                                    strength = if (node.latencyMs < 40) 4 else 3
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${node.latencyMs} ms",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) EmeraldNeon else TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CLIENT PEERS (${state.peers.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldNeon
                        )
                        Text(
                            text = "Bundled into Bash script & QR export",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                    Button(
                        onClick = onAddPeerClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldNeon,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_peer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add peer",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Peer", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (state.peers.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = "No client peers yet. Tap Add Peer to generate Curve25519 keys, a .conf file, and a scannable QR code.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(state.peers, key = { it.id }) { peer ->
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = peer.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextBright,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusPillBadge(label = peer.deviceType.uppercase(), active = true)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tunnel IP: ${peer.ipv4(state.config.ipv4Subnet)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldNeon
                                )
                                Text(
                                    text = "PubKey: ${peer.publicKey.take(22)}...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("peer_qr_${peer.id}")
                                    .clickable { onShowQr(peer) },
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldDarkPill,
                                border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    QrGlyph(tint = EmeraldNeon, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Show QR",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldNeon
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("peer_copy_${peer.id}")
                                    .clickable { onCopyPeerConfig(peer) },
                                shape = RoundedCornerShape(12.dp),
                                color = GlassCardRaised,
                                border = BorderStroke(1.dp, GlassBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CopyGlyph(tint = TextBright, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Copy .conf",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextBright
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onDeletePeer(peer.id) },
                                modifier = Modifier.testTag("peer_delete_${peer.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove peer ${peer.name}",
                                    tint = CrimsonAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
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
