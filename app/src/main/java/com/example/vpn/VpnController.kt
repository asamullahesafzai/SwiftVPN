package com.example.vpn

import com.example.model.ConnectionStatus
import com.example.model.VpnSessionStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object VpnController {

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _sessionStats = MutableStateFlow(VpnSessionStats())
    val sessionStats: StateFlow<VpnSessionStats> = _sessionStats.asStateFlow()

    fun updateStatus(status: ConnectionStatus) {
        _connectionStatus.value = status
    }

    fun updateStats(stats: VpnSessionStats) {
        _sessionStats.value = stats
    }
}
