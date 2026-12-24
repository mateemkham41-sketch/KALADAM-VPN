package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.VpnUiState
import com.example.ui.components.BrandHeader
import com.example.ui.components.CountryFlagIcon
import com.example.ui.components.DownloadGlyph
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingDot
import com.example.ui.components.GlowingPowerOrb
import com.example.ui.components.SignalBarsIcon
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.UploadGlyph
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardRaised
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TextBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    state: VpnUiState,
    onToggleArmed: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenAudit: () -> Unit,
    onChangeLocation: () -> Unit,
    onOpenScript: () -> Unit,
    modifier: Modifier = Modifier
) {
    val node = state.selectedNode
    val statusColor by animateColorAsState(
        targetValue = if (state.isArmed) EmeraldNeon else AmberGold,
        label = "status_color"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BrandHeader(
                onMenuClick = onOpenMenu,
                onAlertClick = onOpenAudit
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = if (state.isArmed) "TAP TO STANDBY" else "TAP TO ARM PROFILE",
                style = MaterialTheme.typography.titleSmall,
                color = if (state.isArmed) EmeraldNeon else AmberGold,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            GlowingPowerOrb(
                isArmed = state.isArmed,
                onToggle = onToggleArmed
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier
                    .testTag("tap_to_view_script")
                    .clickable(onClick = onOpenScript),
                shape = RoundedCornerShape(12.dp),
                color = AmberGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "TAP TO VIEW SCRIPT",
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberGold,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                GlowingDot(color = statusColor)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.isArmed) "ARMED / PROTECTED" else "STANDBY / UNARMED",
                    style = MaterialTheme.typography.labelLarge,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Primary Server Node Card in Yellow & Green
            GlassCard(
                borderColor = if (state.isArmed) EmeraldNeon.copy(alpha = 0.65f) else AmberGold.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 46.dp, height = 32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.5.dp, AmberGold.copy(alpha = 0.7f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        CountryFlagIcon(
                            countryCode = node.countryCode,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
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
                            text = if (node.isRecommended) {
                                "Auto-Select (Recommended)"
                            } else {
                                "${state.config.wgInterface} • UDP ${state.config.listenPort}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmberGold.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        StatusPillBadge(
                            label = if (state.isArmed) "PROTECTED" else "STANDBY",
                            active = state.isArmed,
                            useYellow = !state.isArmed
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SignalBarsIcon(
                                tint = if (state.isArmed) EmeraldNeon else AmberGold,
                                strength = if (node.latencyMs < 40) 4 else 3
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${node.latencyMs} ms",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (state.isArmed) EmeraldNeon else AmberGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = GlassBorder.copy(alpha = 0.7f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(14.dp))

                // Throughput row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmeraldNeon.copy(alpha = 0.14f))
                                .border(1.dp, EmeraldNeon.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            DownloadGlyph(tint = EmeraldNeon)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "DOWNLOAD:",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                maxLines = 1
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${node.downloadMbps}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextBright,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Mbps",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(GlassBorder)
                    )
                    Spacer(modifier = Modifier.width(14.dp))

                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(TealGlow.copy(alpha = 0.14f))
                                .border(1.dp, TealGlow.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            UploadGlyph(tint = TealGlow)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "UPLOAD:",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                maxLines = 1
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${node.uploadMbps}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextBright,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Mbps",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("change_location_button")
                        .clickable(onClick = onChangeLocation),
                    shape = RoundedCornerShape(12.dp),
                    color = AmberGold,
                    border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "Change Location  ⌄",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF07160B),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dual bottom IP / Location Card with yellow border accent
            GlassCard(borderColor = AmberGold.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Endpoint IP:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = state.config.endpointHost,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextBright,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(GlassBorder)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Location:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(width = 22.dp, height = 15.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .border(0.5.dp, GlassBorder, RoundedCornerShape(3.dp))
                            ) {
                                CountryFlagIcon(
                                    countryCode = node.countryCode,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = node.regionLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextBright,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Benchmarks reflect typical BBR WireGuard profile speeds • ${state.peers.size} peer(s) ready",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(104.dp))
        }
    }
}
