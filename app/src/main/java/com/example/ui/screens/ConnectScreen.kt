package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkPing
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConnectionStatus
import com.example.model.VpnServer
import com.example.model.VpnSessionStats
import com.example.model.VpnSettings
import com.example.ui.components.TelemetryHud
import com.example.ui.components.VpnConnectButton
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.CyberCardBorderGlow
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberNavy
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun ConnectScreen(
    selectedServer: VpnServer,
    isFastestAutoMode: Boolean,
    connectionStatus: ConnectionStatus,
    sessionStats: VpnSessionStats,
    settings: VpnSettings,
    onConnectClick: () -> Unit,
    onNavigateToServers: () -> Unit,
    onToggleFastestAuto: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberNavy)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // "âš¡ Fastest Server" Quick Option Card
        FastestServerToggleBar(
            isFastestAutoMode = isFastestAutoMode,
            onToggle = onToggleFastestAuto,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Server Card (Clickable to open country list)
        SelectedServerCard(
            server = selectedServer,
            isFastestMode = isFastestAutoMode,
            onClick = onNavigateToServers,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Big Connect Button with animated rings
        VpnConnectButton(
            status = connectionStatus,
            onClick = onConnectClick
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Live Telemetry HUD: Ping, Download, Upload, Time
        TelemetryHud(
            stats = sessionStats,
            status = connectionStatus,
            basePing = selectedServer.pingMs,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Security Features Pills Row
        SecurityBadgesRow(
            settings = settings,
            status = connectionStatus,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Free VPN & No Account banner
        FreeVpnBanner(modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun FastestServerToggleBar(
    isFastestAutoMode: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isFastestAutoMode) Color(0xFF0C2436) else CyberSurface)
            .border(
                1.dp,
                if (isFastestAutoMode) NeonCyan.copy(alpha = 0.6f) else CyberCardBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(StatusAmber.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = StatusAmber,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "âš¡ Fastest Server",
                    color = TextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Auto-connect to lowest latency node",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }

        Switch(
            checked = isFastestAutoMode,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextWhite,
                checkedTrackColor = NeonCyan,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = CyberSurfaceElevated
            ),
            modifier = Modifier.testTag("fastest_server_switch")
        )
    }
}

@Composable
private fun SelectedServerCard(
    server: VpnServer,
    isFastestMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CyberSurfaceElevated)
            .border(1.dp, CyberCardBorder, RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = NeonCyan),
                onClick = onClick
            )
            .padding(14.dp)
            .testTag("selected_server_card"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Flag
        Text(
            text = server.flagEmoji,
            fontSize = 32.sp,
            modifier = Modifier.padding(end = 12.dp)
        )

        // Server details
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "SELECTED SERVER",
                color = CyberCyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${server.countryName} (${server.city})",
                color = TextWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "VPN Tunnel (Demo)",
                    color = TextMuted,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "â€¢", color = TextMuted, fontSize = 11.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${server.pingMs} ms",
                    color = StatusGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "â€¢", color = TextMuted, fontSize = 11.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${server.loadPercent}% Load",
                    color = if (server.loadPercent < 50) StatusGreen else StatusAmber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Change button icon
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(CyberSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Change Server",
                tint = NeonCyan,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SecurityBadgesRow(
    settings: VpnSettings,
    status: ConnectionStatus,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Tunnel info (demo)
        SecurityPill(
            icon = Icons.Default.Lock,
            label = "Demo tunnel (no real WireGuard backend)",
            isActive = true,
            activeColor = NeonCyan,
            modifier = Modifier.weight(1f)
        )

        // Kill Switch
        SecurityPill(
            icon = Icons.Default.Shield,
            label = if (settings.killSwitchEnabled) "Kill Switch ON" else "Kill Switch",
            isActive = settings.killSwitchEnabled,
            activeColor = StatusAmber,
            modifier = Modifier.weight(1f)
        )

        // DNS Leak Protection
        SecurityPill(
            icon = Icons.Default.Speed,
            label = "DNS Leak Proof",
            isActive = settings.dnsLeakProtection,
            activeColor = StatusGreen,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SecurityPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isActive) activeColor.copy(alpha = 0.12f) else CyberSurface)
            .border(
                1.dp,
                if (isActive) activeColor.copy(alpha = 0.35f) else CyberCardBorder,
                RoundedCornerShape(10.dp)
            )
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isActive) activeColor else TextMuted,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = if (isActive) TextWhite else TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FreeVpnBanner(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        CyberSurface,
                        CyberSurfaceElevated,
                        CyberSurface
                    )
                )
            )
            .border(1.dp, CyberCardBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "ðŸ’°", fontSize = 18.sp)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "100% Free Forever â€¢ No Account Required",
                color = TextWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Unlimited high-speed bandwidth with zero registration",
                color = TextMuted,
                fontSize = 11.sp
            )
        }
    }
}

