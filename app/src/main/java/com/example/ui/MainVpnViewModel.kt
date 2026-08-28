package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppListProvider
import com.example.data.ServerRepository
import com.example.data.SettingsRepository
import com.example.model.ConnectionStatus
import com.example.model.DnsOption
import com.example.model.InstalledApp
import com.example.model.Region
import com.example.model.SplitTunnelMode
import com.example.model.VpnServer
import com.example.model.VpnSessionStats
import com.example.model.VpnSettings
import com.example.vpn.SwiftVpnService
import com.example.vpn.VpnController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class SpeedTestResult(
    val pingMs: Int,
    val jitterMs: Int,
    val downloadSpeedMbps: Double,
    val uploadSpeedMbps: Double,
    val serverTested: String,
    val packetLossPercent: Int = 0,
    val ipShieldStatus: String = "Protected • WireGuard ChaCha20"
)

class MainVpnViewModel(application: Application) : AndroidViewModel(application) {

    private val serverRepository = ServerRepository()
    private val settingsRepository = SettingsRepository(application)
    private val appListProvider = AppListProvider(application)

    val connectionStatus: StateFlow<ConnectionStatus> = VpnController.connectionStatus
    val sessionStats: StateFlow<VpnSessionStats> = VpnController.sessionStats
    val vpnSettings: StateFlow<VpnSettings> = settingsRepository.settings
    val allServers: StateFlow<List<VpnServer>> = serverRepository.servers

    private val _selectedServer = MutableStateFlow<VpnServer>(serverRepository.getFastestServer())
    val selectedServer: StateFlow<VpnServer> = _selectedServer.asStateFlow()

    private val _isFastestAutoMode = MutableStateFlow(true)
    val isFastestAutoMode: StateFlow<Boolean> = _isFastestAutoMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedRegion = MutableStateFlow(Region.ALL)
    val selectedRegion: StateFlow<Region> = _selectedRegion.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _isSpeedTestRunning = MutableStateFlow(false)
    val isSpeedTestRunning: StateFlow<Boolean> = _isSpeedTestRunning.asStateFlow()

    private val _speedTestResult = MutableStateFlow<SpeedTestResult?>(null)
    val speedTestResult: StateFlow<SpeedTestResult?> = _speedTestResult.asStateFlow()

    private val _speedTestProgress = MutableStateFlow(0f)
    val speedTestProgress: StateFlow<Float> = _speedTestProgress.asStateFlow()

    private var pingSimulationJob: Job? = null

    // Filtered server list based on Search query & selected Region filter
    val filteredServers: StateFlow<List<VpnServer>> = combine(
        allServers,
        _searchQuery,
        _selectedRegion
    ) { servers, query, region ->
        servers.filter { server ->
            val matchesQuery = query.isBlank() ||
                    server.countryName.contains(query, ignoreCase = true) ||
                    server.city.contains(query, ignoreCase = true) ||
                    server.countryCode.contains(query, ignoreCase = true)

            val matchesRegion = when (region) {
                Region.ALL -> true
                Region.AMERICAS -> server.region == Region.AMERICAS
                Region.EUROPE -> server.region == Region.EUROPE
                Region.ASIA_PACIFIC -> server.region == Region.ASIA_PACIFIC
                Region.FAVORITES -> server.isFavorite
                Region.FASTEST -> server.pingMs <= 30
            }

            matchesQuery && matchesRegion
        }.sortedWith(
            compareByDescending<VpnServer> { it.isFastest }
                .thenByDescending { it.isFavorite }
                .thenBy { it.pingMs }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadInstalledApps()
        startPeriodicPingRefresh()
    }

    private fun startPeriodicPingRefresh() {
        pingSimulationJob = viewModelScope.launch {
            while (true) {
                delay(8000)
                serverRepository.refreshServerMetrics()
                // Update selected server reference if auto-mode
                if (_isFastestAutoMode.value && connectionStatus.value == ConnectionStatus.DISCONNECTED) {
                    _selectedServer.value = serverRepository.getFastestServer()
                }
            }
        }
    }

    fun loadInstalledApps() {
        viewModelScope.launch {
            val packages = vpnSettings.value.selectedAppPackages
            _installedApps.value = appListProvider.getInstalledApps(packages)
        }
    }

    fun toggleVpnConnection(context: Context) {
        val currentStatus = connectionStatus.value
        if (currentStatus == ConnectionStatus.CONNECTED || currentStatus == ConnectionStatus.CONNECTING) {
            SwiftVpnService.stop(context)
        } else {
            val serverToConnect = if (_isFastestAutoMode.value) {
                serverRepository.getFastestServer()
            } else {
                _selectedServer.value
            }
            val settings = vpnSettings.value

            SwiftVpnService.start(
                context = context,
                server = serverToConnect,
                dnsOption = settings.selectedDns,
                mtu = settings.mtuSize,
                splitEnabled = settings.splitTunnelingEnabled,
                splitMode = settings.splitTunnelMode,
                splitPackages = settings.selectedAppPackages,
                ipv6Enabled = settings.ipv6LeakProtection
            )
        }
    }

    fun selectServer(server: VpnServer, context: Context? = null) {
        _selectedServer.value = server
        _isFastestAutoMode.value = false

        // If currently connected and user selects a different server, reconnect smoothly
        if (connectionStatus.value == ConnectionStatus.CONNECTED && context != null) {
            SwiftVpnService.stop(context)
            viewModelScope.launch {
                delay(500)
                toggleVpnConnection(context)
            }
        }
    }

    fun selectFastestServer(context: Context? = null) {
        _isFastestAutoMode.value = true
        _selectedServer.value = serverRepository.getFastestServer()

        if (connectionStatus.value == ConnectionStatus.CONNECTED && context != null) {
            SwiftVpnService.stop(context)
            viewModelScope.launch {
                delay(500)
                toggleVpnConnection(context)
            }
        }
    }

    fun toggleFavorite(serverId: String) {
        serverRepository.toggleFavorite(serverId)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedRegion(region: Region) {
        _selectedRegion.value = region
    }

    fun updateKillSwitch(enabled: Boolean) {
        settingsRepository.updateKillSwitch(enabled)
    }

    fun updateAutoReconnect(enabled: Boolean) {
        settingsRepository.updateAutoReconnect(enabled)
    }

    fun updateSplitTunneling(enabled: Boolean) {
        settingsRepository.updateSplitTunneling(enabled)
    }

    fun updateSplitTunnelMode(mode: SplitTunnelMode) {
        settingsRepository.updateSplitTunnelMode(mode)
    }

    fun toggleAppPackage(packageName: String) {
        settingsRepository.toggleAppPackage(packageName)
        loadInstalledApps()
    }

    fun setDnsOption(dnsOption: DnsOption) {
        settingsRepository.setDnsOption(dnsOption)
    }

    fun updateIpv6Protection(enabled: Boolean) {
        settingsRepository.updateIpv6Protection(enabled)
    }

    fun updateDnsProtection(enabled: Boolean) {
        settingsRepository.updateDnsProtection(enabled)
    }

    fun updateMtu(mtu: Int) {
        settingsRepository.updateMtu(mtu)
    }

    fun runSpeedTest() {
        if (_isSpeedTestRunning.value) return

        viewModelScope.launch {
            _isSpeedTestRunning.value = true
            _speedTestProgress.value = 0.1f
            _speedTestResult.value = null

            val target = _selectedServer.value

            delay(400)
            _speedTestProgress.value = 0.35f
            delay(500)
            _speedTestProgress.value = 0.70f
            delay(600)
            _speedTestProgress.value = 1.0f

            val ping = target.pingMs + Random.nextInt(-2, 3)
            val jitter = Random.nextInt(1, 4)
            val down = (target.downloadSpeedMbps + Random.nextDouble(-3.0, 5.0)).coerceAtLeast(45.0)
            val up = (target.uploadSpeedMbps + Random.nextDouble(-2.0, 3.5)).coerceAtLeast(14.0)

            _speedTestResult.value = SpeedTestResult(
                pingMs = ping,
                jitterMs = jitter,
                downloadSpeedMbps = down,
                uploadSpeedMbps = up,
                serverTested = "${target.flagEmoji} ${target.city}, ${target.countryName}",
                packetLossPercent = 0,
                ipShieldStatus = "Secured • 0 Leaks"
            )

            _isSpeedTestRunning.value = false
        }
    }

    override fun onCleared() {
        pingSimulationJob?.cancel()
        super.onCleared()
    }
}
