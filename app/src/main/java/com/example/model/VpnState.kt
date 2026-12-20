package com.example.model

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING,
    RECONNECTING
}

enum class SplitTunnelMode(val title: String, val description: String) {
    EXCLUDE_SELECTED("Bypass VPN (Selected Apps)", "Only selected apps will connect directly without VPN"),
    INCLUDE_SELECTED("Only Route Selected Apps", "Only selected apps will use the secure VPN tunnel")
}

enum class DnsOption(
    val id: String,
    val title: String,
    val primaryIp: String,
    val secondaryIp: String,
    val description: String
) {
    SWIFT_SECURE("swift", "Swift Shield DNS", "1.1.1.1", "1.0.0.1", "Fast encrypted DNS with malware & tracker blocking"),
    CLOUDFLARE("cloudflare", "Cloudflare DNS (1.1.1.1)", "1.1.1.1", "1.0.0.1", "Ultra-fast public DNS with zero logging"),
    GOOGLE("google", "Google Public DNS", "8.8.8.8", "8.8.4.4", "Reliable worldwide DNS network"),
    QUAD9("quad9", "Quad9 Secure DNS", "9.9.9.9", "149.112.112.112", "Blocks known malicious domains"),
    ADGUARD("adguard", "AdGuard DNS", "94.140.14.14", "94.140.15.15", "Filters ads and intrusive popups")
}

data class VpnSessionStats(
    val connectedDurationSeconds: Long = 0L,
    val downloadSpeedMbps: Double = 0.0,
    val uploadSpeedMbps: Double = 0.0,
    val currentPingMs: Int = 32,
    val bytesReceived: Long = 0L,
    val bytesSent: Long = 0L,
    val protectedIp: String = "198.51.100.42",
    val originalIp: String = "172.56.21.90",
    val encryptionProtocol: String = "Demo tunnel (no real crypto backend)",
    val isDnsProtected: Boolean = true,
    val isIpv6Protected: Boolean = true
) {
    val formattedDuration: String
        get() {
            val hours = connectedDurationSeconds / 3600
            val minutes = (connectedDurationSeconds % 3600) / 60
            val seconds = connectedDurationSeconds % 60
            return if (hours > 0) {
                String.format("%02d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format("%02d:%02d", minutes, seconds)
            }
        }

    val formattedDownloadTotal: String
        get() = formatBytes(bytesReceived)

    val formattedUploadTotal: String
        get() = formatBytes(bytesSent)

    private fun formatBytes(bytes: Long): String {
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1000.0) {
            String.format("%.2f GB", mb / 1024.0)
        } else {
            String.format("%.1f MB", mb)
        }
    }
}

data class VpnSettings(
    val killSwitchEnabled: Boolean = false,
    val autoReconnect: Boolean = true,
    val splitTunnelingEnabled: Boolean = false,
    val splitTunnelMode: SplitTunnelMode = SplitTunnelMode.EXCLUDE_SELECTED,
    val selectedAppPackages: Set<String> = emptySet(),
    val selectedDns: DnsOption = DnsOption.SWIFT_SECURE,
    val ipv6LeakProtection: Boolean = true,
    val dnsLeakProtection: Boolean = true,
    val mtuSize: Int = 1420,
    val autoSelectFastest: Boolean = true,
    val keepAliveSeconds: Int = 25
)

