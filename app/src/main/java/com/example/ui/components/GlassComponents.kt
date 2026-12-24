package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NavTab
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldDarkPill
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.NavActiveBg
import com.example.ui.theme.NavBarBg
import com.example.ui.theme.TextBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GlassBorder,
    backgroundColor: Color = GlassCardBg,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun GlassIconButton(
    contentDescriptionText: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(GlassCardBg)
            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
            .semantics { contentDescription = contentDescriptionText }
            .testTag(testTag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun BrandHeader(
    onMenuClick: () -> Unit,
    onAlertClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                contentDescriptionText = "Open quick menu",
                testTag = "top_menu_button",
                onClick = onMenuClick
            ) {
                MenuLinesIcon(tint = TextBright, modifier = Modifier.size(20.dp))
            }
            GlassIconButton(
                contentDescriptionText = "View security audit status",
                testTag = "top_alert_button",
                onClick = onAlertClick
            ) {
                BellIcon(tint = TextBright, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "KALADAM",
                style = MaterialTheme.typography.headlineLarge,
                color = TextBright,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            ChinarLeafMark(modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "KASHMIR",
                style = MaterialTheme.typography.headlineLarge,
                color = TextBright,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "SECURE VPN CLIENT",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 3.2.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "DEVELOPED BY MATEEN KHAN",
            style = MaterialTheme.typography.labelSmall,
            color = AmberGold,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.6.sp,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .testTag("developer_name_header")
        )
    }
}

@Composable
fun StatusPillBadge(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    useYellow: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    useYellow -> AmberGold
                    active -> EmeraldPrimary
                    else -> Color(0xFF3A4728)
                }
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active || useYellow) Color(0xFF061409) else AmberGold.copy(alpha = 0.85f),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlowingDot(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(color, color.copy(alpha = 0.35f))
                )
            )
    )
}

@Composable
fun KaladamBottomBar(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = NavBarBg,
        border = BorderStroke(1.dp, GlassBorderSoft)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val tint = if (selected) AmberGold else TextSecondary
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (selected) {
                                Brush.verticalGradient(
                                    colors = listOf(NavActiveBg, EmeraldDarkPill.copy(alpha = 0.95f))
                                )
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            brush = if (selected) {
                                Brush.horizontalGradient(listOf(EmeraldNeon.copy(alpha = 0.7f), AmberGold.copy(alpha = 0.75f)))
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            },
                            shape = RoundedCornerShape(18.dp)
                        )
                        .testTag("nav_tab_${tab.name.lowercase()}")
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when (tab) {
                        NavTab.HOME -> HomeIcon(tint = tint, filled = selected, modifier = Modifier.size(21.dp))
                        NavTab.SERVERS -> GlobeIcon(tint = tint, modifier = Modifier.size(21.dp))
                        NavTab.SECURITY -> ShieldIcon(tint = tint, filled = selected, modifier = Modifier.size(21.dp))
                        NavTab.SETTINGS -> GearIcon(tint = tint, modifier = Modifier.size(21.dp))
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        color = if (selected) EmeraldNeon else TextMuted,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
