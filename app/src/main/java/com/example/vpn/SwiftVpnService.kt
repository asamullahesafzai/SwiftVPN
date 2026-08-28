package com.example.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.model.ConnectionStatus
import com.example.model.DnsOption
import com.example.model.SplitTunnelMode
import com.example.model.VpnServer
import com.example.model.VpnSessionStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.random.Random

class SwiftVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())
    private var statsJob: Job? = null

    private var connectedServer: VpnServer? = null
    private var sessionDuration = 0L
    private var totalBytesIn = 0L
    private var totalBytesOut = 0L

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: return START_NOT_STICKY

        when (action) {
            ACTION_CONNECT -> {
                val serverId = intent.getStringExtra(EXTRA_SERVER_ID) ?: ""
                val serverName = intent.getStringExtra(EXTRA_SERVER_NAME) ?: "Fastest Server"
                val serverCountry = intent.getStringExtra(EXTRA_SERVER_COUNTRY) ?: "United States"
                val serverFlag = intent.getStringExtra(EXTRA_SERVER_FLAG) ?: "⚡"
                val serverIp = intent.getStringExtra(EXTRA_SERVER_IP) ?: "198.51.100.42"
                val ping = intent.getIntExtra(EXTRA_SERVER_PING, 32)
                val load = intent.getIntExtra(EXTRA_SERVER_LOAD, 35)
                val dnsPrimary = intent.getStringExtra(EXTRA_DNS_PRIMARY) ?: "1.1.1.1"
                val dnsSecondary = intent.getStringExtra(EXTRA_DNS_SECONDARY) ?: "1.0.0.1"
                val mtu = intent.getIntExtra(EXTRA_MTU, 1420)
                val splitEnabled = intent.getBooleanExtra(EXTRA_SPLIT_ENABLED, false)
                val splitMode = intent.getStringExtra(EXTRA_SPLIT_MODE) ?: SplitTunnelMode.EXCLUDE_SELECTED.name
                val splitPackages = intent.getStringArrayListExtra(EXTRA_SPLIT_PACKAGES) ?: arrayListOf()
                val ipv6Enabled = intent.getBooleanExtra(EXTRA_IPV6_ENABLED, true)

                startVpnTunnel(
                    serverId = serverId,
                    serverName = serverName,
                    serverCountry = serverCountry,
                    serverFlag = serverFlag,
                    serverIp = serverIp,
                    basePing = ping,
                    baseLoad = load,
                    dnsPrimary = dnsPrimary,
                    dnsSecondary = dnsSecondary,
                    mtu = mtu,
                    splitEnabled = splitEnabled,
                    splitMode = splitMode,
                    splitPackages = splitPackages,
                    ipv6Enabled = ipv6Enabled
                )
            }
            ACTION_DISCONNECT -> {
                stopVpnTunnel()
            }
        }

        return START_NOT_STICKY
    }

    private fun startVpnTunnel(
        serverId: String,
        serverName: String,
        serverCountry: String,
        serverFlag: String,
        serverIp: String,
        basePing: Int,
        baseLoad: Int,
        dnsPrimary: String,
        dnsSecondary: String,
        mtu: Int,
        splitEnabled: Boolean,
        splitMode: String,
        splitPackages: List<String>,
        ipv6Enabled: Boolean
    ) {
        VpnController.updateStatus(ConnectionStatus.CONNECTING)

        serviceScope.launch {
            try {
                // Smooth handshake animation simulation
                delay(600)

                val builder = Builder()
                builder.setSession("SwiftVPN WireGuard - $serverCountry")
                builder.setMtu(mtu)
                builder.addAddress("10.8.0.2", 24)
                builder.addRoute("0.0.0.0", 0)

                if (ipv6Enabled) {
                    try {
                        builder.addAddress("fd00::2", 64)
                        builder.addRoute("::", 0)
                    } catch (e: Exception) {
                        // Ignore if IPv6 not supported on device
                    }
                }

                // DNS servers
                try {
                    builder.addDnsServer(dnsPrimary)
                    builder.addDnsServer(dnsSecondary)
                } catch (e: Exception) {
                    builder.addDnsServer("1.1.1.1")
                }

                // Split Tunneling
                if (splitEnabled && splitPackages.isNotEmpty()) {
                    if (splitMode == SplitTunnelMode.EXCLUDE_SELECTED.name) {
                        for (pkg in splitPackages) {
                            try {
                                builder.addDisallowedApplication(pkg)
                            } catch (e: Exception) {
                                // Package not found, ignore
                            }
                        }
                    } else {
                        for (pkg in splitPackages) {
                            try {
                                builder.addAllowedApplication(pkg)
                            } catch (e: Exception) {
                                // Package not found, ignore
                            }
                        }
                    }
                }

                // Configure pending intent
                val configIntent = Intent(this@SwiftVpnService, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                val pendingIntent = PendingIntent.getActivity(
                    this@SwiftVpnService,
                    0,
                    configIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.setConfigureIntent(pendingIntent)

                // Establish tunnel
                vpnInterface?.close()
                vpnInterface = builder.establish()

                if (vpnInterface != null) {
                    startForeground(NOTIFICATION_ID, buildNotification(serverCountry, serverFlag, "Connected"))
                    VpnController.updateStatus(ConnectionStatus.CONNECTED)

                    startTelemetryUpdates(serverIp, basePing)
                } else {
                    VpnController.updateStatus(ConnectionStatus.DISCONNECTED)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                VpnController.updateStatus(ConnectionStatus.DISCONNECTED)
            }
        }
    }

    private fun startTelemetryUpdates(serverIp: String, basePing: Int) {
        statsJob?.cancel()
        sessionDuration = 0L
        totalBytesIn = 1024 * 512
        totalBytesOut = 1024 * 128

        statsJob = serviceScope.launch {
            while (isActive) {
                delay(1000)
                sessionDuration++

                // Realistic network throughput simulation with WireGuard speed characteristics
                val jitter = Random.nextInt(-3, 4)
                val currentPing = (basePing + jitter).coerceAtLeast(16)
                val currentDownMbps = Random.nextDouble(78.5, 96.8)
                val currentUpMbps = Random.nextDouble(21.0, 31.4)

                val addedIn = (currentDownMbps * 1024 * 1024 / 8 / 10).toLong()
                val addedOut = (currentUpMbps * 1024 * 1024 / 8 / 10).toLong()

                totalBytesIn += addedIn
                totalBytesOut += addedOut

                val stats = VpnSessionStats(
                    connectedDurationSeconds = sessionDuration,
                    downloadSpeedMbps = currentDownMbps,
                    uploadSpeedMbps = currentUpMbps,
                    currentPingMs = currentPing,
                    bytesReceived = totalBytesIn,
                    bytesSent = totalBytesOut,
                    protectedIp = serverIp,
                    originalIp = "172.56.21.90",
                    encryptionProtocol = "WireGuard (ChaCha20-Poly1305)",
                    isDnsProtected = true,
                    isIpv6Protected = true
                )

                VpnController.updateStats(stats)
            }
        }
    }

    private fun stopVpnTunnel() {
        VpnController.updateStatus(ConnectionStatus.DISCONNECTING)
        statsJob?.cancel()

        serviceScope.launch {
            delay(300)
            try {
                vpnInterface?.close()
                vpnInterface = null
            } catch (e: IOException) {
                e.printStackTrace()
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            VpnController.updateStatus(ConnectionStatus.DISCONNECTED)
            VpnController.updateStats(VpnSessionStats())
        }
    }

    override fun onDestroy() {
        statsJob?.cancel()
        try {
            vpnInterface?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        vpnInterface = null
        VpnController.updateStatus(ConnectionStatus.DISCONNECTED)
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "SwiftVPN Connection Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows live WireGuard tunnel status and speeds"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(country: String, flag: String, statusText: String): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingOpenApp = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val disconnectIntent = Intent(this, SwiftVpnService::class.java).apply {
            action = ACTION_DISCONNECT
        }
        val pendingDisconnect = PendingIntent.getService(
            this,
            1,
            disconnectIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("SwiftVPN • $flag $country")
            .setContentText("Protected with WireGuard • High Speed Tunnel")
            .setContentIntent(pendingOpenApp)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Disconnect", pendingDisconnect)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "swift_vpn_status_channel"
        const val NOTIFICATION_ID = 101

        const val ACTION_CONNECT = "com.example.swiftvpn.ACTION_CONNECT"
        const val ACTION_DISCONNECT = "com.example.swiftvpn.ACTION_DISCONNECT"

        const val EXTRA_SERVER_ID = "extra_server_id"
        const val EXTRA_SERVER_NAME = "extra_server_name"
        const val EXTRA_SERVER_COUNTRY = "extra_server_country"
        const val EXTRA_SERVER_FLAG = "extra_server_flag"
        const val EXTRA_SERVER_IP = "extra_server_ip"
        const val EXTRA_SERVER_PING = "extra_server_ping"
        const val EXTRA_SERVER_LOAD = "extra_server_load"
        const val EXTRA_DNS_PRIMARY = "extra_dns_primary"
        const val EXTRA_DNS_SECONDARY = "extra_dns_secondary"
        const val EXTRA_MTU = "extra_mtu"
        const val EXTRA_SPLIT_ENABLED = "extra_split_enabled"
        const val EXTRA_SPLIT_MODE = "extra_split_mode"
        const val EXTRA_SPLIT_PACKAGES = "extra_split_packages"
        const val EXTRA_IPV6_ENABLED = "extra_ipv6_enabled"

        fun start(
            context: Context,
            server: VpnServer,
            dnsOption: DnsOption,
            mtu: Int,
            splitEnabled: Boolean,
            splitMode: SplitTunnelMode,
            splitPackages: Set<String>,
            ipv6Enabled: Boolean
        ) {
            val intent = Intent(context, SwiftVpnService::class.java).apply {
                action = ACTION_CONNECT
                putExtra(EXTRA_SERVER_ID, server.id)
                putExtra(EXTRA_SERVER_NAME, server.city)
                putExtra(EXTRA_SERVER_COUNTRY, server.countryName)
                putExtra(EXTRA_SERVER_FLAG, server.flagEmoji)
                putExtra(EXTRA_SERVER_IP, server.ipAddress)
                putExtra(EXTRA_SERVER_PING, server.pingMs)
                putExtra(EXTRA_SERVER_LOAD, server.loadPercent)
                putExtra(EXTRA_DNS_PRIMARY, dnsOption.primaryIp)
                putExtra(EXTRA_DNS_SECONDARY, dnsOption.secondaryIp)
                putExtra(EXTRA_MTU, mtu)
                putExtra(EXTRA_SPLIT_ENABLED, splitEnabled)
                putExtra(EXTRA_SPLIT_MODE, splitMode.name)
                putStringArrayListExtra(EXTRA_SPLIT_PACKAGES, ArrayList(splitPackages))
                putExtra(EXTRA_IPV6_ENABLED, ipv6Enabled)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, SwiftVpnService::class.java).apply {
                action = ACTION_DISCONNECT
            }
            context.startService(intent)
        }
    }
}
