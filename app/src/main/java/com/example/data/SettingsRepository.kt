package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.DnsOption
import com.example.model.SplitTunnelMode
import com.example.model.VpnSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("swift_vpn_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<VpnSettings> = _settings.asStateFlow()

    private fun loadSettings(): VpnSettings {
        val killSwitch = prefs.getBoolean(KEY_KILL_SWITCH, false)
        val autoReconnect = prefs.getBoolean(KEY_AUTO_RECONNECT, true)
        val splitTunneling = prefs.getBoolean(KEY_SPLIT_TUNNELING, false)
        val splitModeStr = prefs.getString(KEY_SPLIT_MODE, SplitTunnelMode.EXCLUDE_SELECTED.name)
        val splitMode = try {
            SplitTunnelMode.valueOf(splitModeStr ?: SplitTunnelMode.EXCLUDE_SELECTED.name)
        } catch (e: Exception) {
            SplitTunnelMode.EXCLUDE_SELECTED
        }
        val packages = prefs.getStringSet(KEY_SELECTED_PACKAGES, emptySet()) ?: emptySet()
        val dnsId = prefs.getString(KEY_SELECTED_DNS, DnsOption.SWIFT_SECURE.id) ?: DnsOption.SWIFT_SECURE.id
        val dnsOption = DnsOption.entries.find { it.id == dnsId } ?: DnsOption.SWIFT_SECURE
        val ipv6Protection = prefs.getBoolean(KEY_IPV6_PROTECTION, true)
        val dnsProtection = prefs.getBoolean(KEY_DNS_PROTECTION, true)
        val mtu = prefs.getInt(KEY_MTU, 1420)
        val autoFastest = prefs.getBoolean(KEY_AUTO_FASTEST, true)

        return VpnSettings(
            killSwitchEnabled = killSwitch,
            autoReconnect = autoReconnect,
            splitTunnelingEnabled = splitTunneling,
            splitTunnelMode = splitMode,
            selectedAppPackages = packages,
            selectedDns = dnsOption,
            ipv6LeakProtection = ipv6Protection,
            dnsLeakProtection = dnsProtection,
            mtuSize = mtu,
            autoSelectFastest = autoFastest
        )
    }

    fun updateKillSwitch(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_KILL_SWITCH, enabled).apply()
        _settings.value = _settings.value.copy(killSwitchEnabled = enabled)
    }

    fun updateAutoReconnect(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_RECONNECT, enabled).apply()
        _settings.value = _settings.value.copy(autoReconnect = enabled)
    }

    fun updateSplitTunneling(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SPLIT_TUNNELING, enabled).apply()
        _settings.value = _settings.value.copy(splitTunnelingEnabled = enabled)
    }

    fun updateSplitTunnelMode(mode: SplitTunnelMode) {
        prefs.edit().putString(KEY_SPLIT_MODE, mode.name).apply()
        _settings.value = _settings.value.copy(splitTunnelMode = mode)
    }

    fun toggleAppPackage(packageName: String) {
        val current = _settings.value.selectedAppPackages.toMutableSet()
        if (current.contains(packageName)) {
            current.remove(packageName)
        } else {
            current.add(packageName)
        }
        prefs.edit().putStringSet(KEY_SELECTED_PACKAGES, current).apply()
        _settings.value = _settings.value.copy(selectedAppPackages = current)
    }

    fun setDnsOption(dnsOption: DnsOption) {
        prefs.edit().putString(KEY_SELECTED_DNS, dnsOption.id).apply()
        _settings.value = _settings.value.copy(selectedDns = dnsOption)
    }

    fun updateIpv6Protection(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IPV6_PROTECTION, enabled).apply()
        _settings.value = _settings.value.copy(ipv6LeakProtection = enabled)
    }

    fun updateDnsProtection(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DNS_PROTECTION, enabled).apply()
        _settings.value = _settings.value.copy(dnsLeakProtection = enabled)
    }

    fun updateAutoFastest(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_FASTEST, enabled).apply()
        _settings.value = _settings.value.copy(autoSelectFastest = enabled)
    }

    fun updateMtu(mtu: Int) {
        prefs.edit().putInt(KEY_MTU, mtu).apply()
        _settings.value = _settings.value.copy(mtuSize = mtu)
    }

    companion object {
        private const val KEY_KILL_SWITCH = "key_kill_switch"
        private const val KEY_AUTO_RECONNECT = "key_auto_reconnect"
        private const val KEY_SPLIT_TUNNELING = "key_split_tunneling"
        private const val KEY_SPLIT_MODE = "key_split_mode"
        private const val KEY_SELECTED_PACKAGES = "key_selected_packages"
        private const val KEY_SELECTED_DNS = "key_selected_dns"
        private const val KEY_IPV6_PROTECTION = "key_ipv6_protection"
        private const val KEY_DNS_PROTECTION = "key_dns_protection"
        private const val KEY_MTU = "key_mtu"
        private const val KEY_AUTO_FASTEST = "key_auto_fastest"
    }
}
