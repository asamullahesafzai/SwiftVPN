package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DnsOption
import com.example.model.InstalledApp
import com.example.model.SplitTunnelMode
import com.example.model.VpnSettings
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberNavy
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun SettingsScreen(
    settings: VpnSettings,
    installedApps: List<InstalledApp>,
    onToggleKillSwitch: (Boolean) -> Unit,
    onToggleAutoReconnect: (Boolean) -> Unit,
    onToggleSplitTunneling: (Boolean) -> Unit,
    onSetSplitTunnelMode: (SplitTunnelMode) -> Unit,
    onToggleAppPackage: (String) -> Unit,
    onSetDnsOption: (DnsOption) -> Unit,
    onToggleIpv6Protection: (Boolean) -> Unit,
    onToggleDnsProtection: (Boolean) -> Unit,
    onSetMtu: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var showDnsPicker by remember { mutableStateOf(false) }
    var showAppPicker by remember { mutableStateOf(false) }
    var appSearchQuery by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberNavy)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = "SECURITY & PROTOCOL",
            color = CyberCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Security Section Card
        SettingsGroupCard {
            // Kill Switch
            SettingsSwitchItem(
                icon = Icons.Default.Security,
                iconTint = StatusAmber,
                title = "Kill Switch",
                description = "Block all internet traffic if the VPN connection disconnects unexpectedly",
                checked = settings.killSwitchEnabled,
                onCheckedChange = onToggleKillSwitch,
                testTag = "setting_kill_switch"
            )

            HorizontalDivider(color = CyberCardBorder, thickness = 0.8.dp)

            // DNS Leak Protection
            SettingsSwitchItem(
                icon = Icons.Default.Lock,
                iconTint = StatusGreen,
                title = "DNS Leak Protection",
                description = "Force all domain name queries through private encrypted tunnel",
                checked = settings.dnsLeakProtection,
                onCheckedChange = onToggleDnsProtection,
                testTag = "setting_dns_leak"
            )

            HorizontalDivider(color = CyberCardBorder, thickness = 0.8.dp)

            // IPv6 / IPv4 Leak Shield
            SettingsSwitchItem(
                icon = Icons.Default.NetworkCheck,
                iconTint = NeonCyan,
                title = "IPv6 / IPv4 Leak Shield",
                description = "Block unroutable IPv6 packets to prevent ISP geolocation leaks",
                checked = settings.ipv6LeakProtection,
                onCheckedChange = onToggleIpv6Protection,
                testTag = "setting_ipv6_leak"
            )

            HorizontalDivider(color = CyberCardBorder, thickness = 0.8.dp)

            // Auto-Reconnect
            SettingsSwitchItem(
                icon = Icons.Default.Sync,
                iconTint = CyberCyan,
                title = "Background Auto-Reconnect",
                description = "Automatically resume tunnel on Wi-Fi or cellular network drops",
                checked = settings.autoReconnect,
                onCheckedChange = onToggleAutoReconnect,
                testTag = "setting_auto_reconnect"
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "SPLIT TUNNELING & APPS",
            color = CyberCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Split Tunneling Section
        SettingsGroupCard {
            SettingsSwitchItem(
                icon = Icons.Default.Apps,
                iconTint = NeonCyan,
                title = "Split Tunneling",
                description = "Choose specific apps to bypass or exclusively route via VPN",
                checked = settings.splitTunnelingEnabled,
                onCheckedChange = onToggleSplitTunneling,
                testTag = "setting_split_tunneling"
            )

            AnimatedVisibility(visible = settings.splitTunnelingEnabled) {
                Column(modifier = Modifier.padding(14.dp)) {
                    HorizontalDivider(color = CyberCardBorder, thickness = 0.8.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Tunnel Mode",
                        color = TextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Split Mode Radios
                    SplitTunnelMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSetSplitTunnelMode(mode) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.splitTunnelMode == mode,
                                onClick = { onSetSplitTunnelMode(mode) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = NeonCyan,
                                    unselectedColor = TextMuted
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = mode.title,
                                    color = TextWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = mode.description,
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Manage Apps Button / Collapsible List
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyberSurfaceElevated)
                            .border(1.dp, CyberCardBorder, RoundedCornerShape(10.dp))
                            .clickable { showAppPicker = !showAppPicker }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Configured Apps (${settings.selectedAppPackages.size} selected)",
                                color = TextWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (showAppPicker) "Tap to hide app list" else "Tap to choose installed apps",
                                color = CyberCyan,
                                fontSize = 11.sp
                            )
                        }
                        Icon(
                            imageVector = if (showAppPicker) Icons.Default.CheckCircle else Icons.Default.Apps,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (showAppPicker) {
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = appSearchQuery,
                            onValueChange = { appSearchQuery = it },
                            placeholder = { Text("Filter apps...", color = TextMuted, fontSize = 12.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CyberSurface,
                                unfocusedContainerColor = CyberSurface,
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = CyberCardBorder,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val filteredApps = installedApps.filter {
                            appSearchQuery.isBlank() || it.appName.contains(appSearchQuery, ignoreCase = true)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CyberSurfaceElevated)
                                .verticalScroll(rememberScrollState())
                                .padding(8.dp)
                        ) {
                            filteredApps.forEach { app ->
                                val isChecked = settings.selectedAppPackages.contains(app.packageName)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleAppPackage(app.packageName) }
                                        .padding(vertical = 4.dp, horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { onToggleAppPackage(app.packageName) },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = NeonCyan,
                                            checkmarkColor = Color(0xFF003912),
                                            uncheckedColor = TextMuted
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.appName,
                                            color = TextWhite,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = app.packageName,
                                            color = TextMuted,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "ENCRYPTED DNS & TUNNEL SETTINGS",
            color = CyberCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // DNS & WireGuard MTU settings
        SettingsGroupCard {
            // DNS Selection Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDnsPicker = !showDnsPicker }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CyberCyan.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Dns,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Custom DNS Provider",
                            color = TextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${settings.selectedDns.title} (${settings.selectedDns.primaryIp})",
                            color = NeonCyan,
                            fontSize = 12.sp
                        )
                    }
                }

                Text(
                    text = if (showDnsPicker) "Done" else "Change",
                    color = CyberCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedVisibility(visible = showDnsPicker) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    DnsOption.entries.forEach { option ->
                        val isSelected = option == settings.selectedDns
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) CyberSurfaceElevated else Color.Transparent)
                                .clickable {
                                    onSetDnsOption(option)
                                    showDnsPicker = false
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isSelected) NeonCyan else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = option.title,
                                    color = if (isSelected) NeonCyan else TextWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${option.primaryIp}, ${option.secondaryIp} • ${option.description}",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = CyberCardBorder, thickness = 0.8.dp)

            // WireGuard MTU Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(StatusAmber.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = StatusAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "WireGuard MTU Size",
                            color = TextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Maximum Transmission Unit size (Packet optimization)",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Row {
                    MtuChip(label = "1420", isSelected = settings.mtuSize == 1420) { onSetMtu(1420) }
                    Spacer(modifier = Modifier.width(6.dp))
                    MtuChip(label = "1280", isSelected = settings.mtuSize == 1280) { onSetMtu(1280) }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Free VPN & Privacy Promise Card
        PrivacyPromiseCard(modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun SettingsGroupCard(
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CyberSurface)
            .border(1.dp, CyberCardBorder, RoundedCornerShape(18.dp))
    ) {
        content()
    }
}

@Composable
private fun SettingsSwitchItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(16.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    color = TextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextWhite,
                checkedTrackColor = NeonCyan,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = CyberSurfaceElevated
            )
        )
    }
}

@Composable
private fun MtuChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) NeonCyan else CyberSurfaceElevated)
            .border(
                1.dp,
                if (isSelected) NeonCyan else CyberCardBorder,
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color(0xFF003912) else TextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PrivacyPromiseCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CyberSurfaceElevated)
            .border(1.dp, CyberCardBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.VpnKey,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SwiftVPN Zero-Log Guarantee",
                color = TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "SwiftVPN is completely free with no account or email required. We do not track, log, or store your browsing activity or traffic. All connections are secured end-to-end via state-of-the-art WireGuard cryptography.",
            color = TextMuted,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}
