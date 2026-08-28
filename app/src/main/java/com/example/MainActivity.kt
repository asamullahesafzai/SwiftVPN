package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ConnectionStatus
import com.example.ui.MainVpnViewModel
import com.example.ui.components.CyberTopAppBar
import com.example.ui.components.NavDestination
import com.example.ui.components.SpeedTestBottomSheet
import com.example.ui.components.SwiftBottomNavBar
import com.example.ui.screens.ConnectScreen
import com.example.ui.screens.CountryListScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CyberNavy
import com.example.ui.theme.SwiftVpnTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainVpnViewModel by viewModels()

    private val vpnPrepareLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            viewModel.toggleVpnConnection(this)
        } else {
            Toast.makeText(this, "VPN permission required to secure tunnel", Toast.LENGTH_SHORT).show()
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Proceed with connection attempt
        requestVpnAndConnect()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SwiftVpnTheme {
                MainAppScreen(
                    viewModel = viewModel,
                    onRequestConnect = { handleConnectClick() }
                )
            }
        }
    }

    private fun handleConnectClick() {
        if (viewModel.connectionStatus.value == ConnectionStatus.CONNECTED ||
            viewModel.connectionStatus.value == ConnectionStatus.CONNECTING
        ) {
            viewModel.toggleVpnConnection(this)
            return
        }

        // Check POST_NOTIFICATIONS permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }

        requestVpnAndConnect()
    }

    private fun requestVpnAndConnect() {
        val vpnIntent = VpnService.prepare(this)
        if (vpnIntent != null) {
            vpnPrepareLauncher.launch(vpnIntent)
        } else {
            viewModel.toggleVpnConnection(this)
        }
    }
}

@Composable
fun MainAppScreen(
    viewModel: MainVpnViewModel,
    onRequestConnect: () -> Unit
) {
    val connectionStatus by viewModel.connectionStatus.collectAsStateWithLifecycle()
    val sessionStats by viewModel.sessionStats.collectAsStateWithLifecycle()
    val vpnSettings by viewModel.vpnSettings.collectAsStateWithLifecycle()
    val selectedServer by viewModel.selectedServer.collectAsStateWithLifecycle()
    val isFastestAutoMode by viewModel.isFastestAutoMode.collectAsStateWithLifecycle()
    val filteredServers by viewModel.filteredServers.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedRegion by viewModel.selectedRegion.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val isSpeedTestRunning by viewModel.isSpeedTestRunning.collectAsStateWithLifecycle()
    val speedTestProgress by viewModel.speedTestProgress.collectAsStateWithLifecycle()
    val speedTestResult by viewModel.speedTestResult.collectAsStateWithLifecycle()

    var currentDestination by remember { mutableStateOf(NavDestination.CONNECT) }
    var showSpeedTestSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberNavy),
        topBar = {
            CyberTopAppBar(
                status = connectionStatus,
                onOpenSpeedTest = {
                    showSpeedTestSheet = true
                    viewModel.runSpeedTest()
                }
            )
        },
        bottomBar = {
            SwiftBottomNavBar(
                selectedDestination = currentDestination,
                onSelectDestination = { currentDestination = it }
            )
        },
        containerColor = CyberNavy
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CyberNavy)
        ) {
            Crossfade(
                targetState = currentDestination,
                label = "screen_crossfade"
            ) { destination ->
                when (destination) {
                    NavDestination.CONNECT -> {
                        ConnectScreen(
                            selectedServer = selectedServer,
                            isFastestAutoMode = isFastestAutoMode,
                            connectionStatus = connectionStatus,
                            sessionStats = sessionStats,
                            settings = vpnSettings,
                            onConnectClick = onRequestConnect,
                            onNavigateToServers = { currentDestination = NavDestination.SERVERS },
                            onToggleFastestAuto = { enabled ->
                                if (enabled) {
                                    viewModel.selectFastestServer()
                                } else {
                                    viewModel.selectServer(selectedServer)
                                }
                            }
                        )
                    }
                    NavDestination.SERVERS -> {
                        CountryListScreen(
                            servers = filteredServers,
                            selectedServer = selectedServer,
                            isFastestAutoMode = isFastestAutoMode,
                            searchQuery = searchQuery,
                            selectedRegion = selectedRegion,
                            onSearchChange = { viewModel.setSearchQuery(it) },
                            onRegionSelect = { viewModel.setSelectedRegion(it) },
                            onServerSelect = { server ->
                                viewModel.selectServer(server)
                                currentDestination = NavDestination.CONNECT
                            },
                            onSelectFastestAuto = {
                                viewModel.selectFastestServer()
                                currentDestination = NavDestination.CONNECT
                            },
                            onToggleFavorite = { serverId ->
                                viewModel.toggleFavorite(serverId)
                            }
                        )
                    }
                    NavDestination.SETTINGS -> {
                        SettingsScreen(
                            settings = vpnSettings,
                            installedApps = installedApps,
                            onToggleKillSwitch = { viewModel.updateKillSwitch(it) },
                            onToggleAutoReconnect = { viewModel.updateAutoReconnect(it) },
                            onToggleSplitTunneling = { viewModel.updateSplitTunneling(it) },
                            onSetSplitTunnelMode = { viewModel.updateSplitTunnelMode(it) },
                            onToggleAppPackage = { viewModel.toggleAppPackage(it) },
                            onSetDnsOption = { viewModel.setDnsOption(it) },
                            onToggleIpv6Protection = { viewModel.updateIpv6Protection(it) },
                            onToggleDnsProtection = { viewModel.updateDnsProtection(it) },
                            onSetMtu = { viewModel.updateMtu(it) }
                        )
                    }
                }
            }
        }
    }

    if (showSpeedTestSheet) {
        SpeedTestBottomSheet(
            isRunning = isSpeedTestRunning,
            progress = speedTestProgress,
            result = speedTestResult,
            onRunTest = { viewModel.runSpeedTest() },
            onDismiss = { showSpeedTestSheet = false }
        )
    }
}

