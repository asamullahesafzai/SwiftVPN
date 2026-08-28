package com.example.data

import com.example.model.Region
import com.example.model.VpnServer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

class ServerRepository {

    private val initialServers = listOf(
        // United States
        VpnServer("us_ny", "United States", "US", "🇺🇸", "New York", "198.51.100.12", 28, 38, region = Region.AMERICAS, downloadSpeedMbps = 94.2, uploadSpeedMbps = 32.5),
        VpnServer("us_la", "United States", "US", "🇺🇸", "Los Angeles", "198.51.100.44", 35, 42, region = Region.AMERICAS, downloadSpeedMbps = 89.0, uploadSpeedMbps = 28.0),
        VpnServer("us_ch", "United States", "US", "🇺🇸", "Chicago", "198.51.100.58", 32, 29, region = Region.AMERICAS, downloadSpeedMbps = 92.5, uploadSpeedMbps = 30.1),
        VpnServer("us_mi", "United States", "US", "🇺🇸", "Miami", "198.51.100.91", 41, 55, region = Region.AMERICAS, downloadSpeedMbps = 82.0, uploadSpeedMbps = 22.4),
        VpnServer("us_se", "United States", "US", "🇺🇸", "Seattle", "198.51.100.103", 38, 34, region = Region.AMERICAS, downloadSpeedMbps = 88.3, uploadSpeedMbps = 26.8),

        // United Kingdom
        VpnServer("uk_lon", "United Kingdom", "GB", "🇬🇧", "London", "185.190.140.22", 24, 31, region = Region.EUROPE, downloadSpeedMbps = 98.4, uploadSpeedMbps = 36.2),
        VpnServer("uk_man", "United Kingdom", "GB", "🇬🇧", "Manchester", "185.190.140.85", 29, 45, region = Region.EUROPE, downloadSpeedMbps = 86.0, uploadSpeedMbps = 25.0),

        // Germany
        VpnServer("de_fra", "Germany", "DE", "🇩🇪", "Frankfurt", "194.180.174.10", 22, 26, region = Region.EUROPE, downloadSpeedMbps = 104.8, uploadSpeedMbps = 41.0),
        VpnServer("de_ber", "Germany", "DE", "🇩🇪", "Berlin", "194.180.174.65", 27, 39, region = Region.EUROPE, downloadSpeedMbps = 91.2, uploadSpeedMbps = 29.5),

        // Singapore
        VpnServer("sg_sin", "Singapore", "SG", "🇸🇬", "Singapore Central", "139.180.200.5", 31, 28, region = Region.ASIA_PACIFIC, downloadSpeedMbps = 96.5, uploadSpeedMbps = 34.0),

        // Japan
        VpnServer("jp_tyo", "Japan", "JP", "🇯🇵", "Tokyo", "160.251.12.88", 45, 48, region = Region.ASIA_PACIFIC, downloadSpeedMbps = 85.0, uploadSpeedMbps = 27.5),
        VpnServer("jp_osa", "Japan", "JP", "🇯🇵", "Osaka", "160.251.12.140", 52, 54, region = Region.ASIA_PACIFIC, downloadSpeedMbps = 79.5, uploadSpeedMbps = 21.0),

        // Canada
        VpnServer("ca_tor", "Canada", "CA", "🇨🇦", "Toronto", "192.99.14.33", 34, 35, region = Region.AMERICAS, downloadSpeedMbps = 90.0, uploadSpeedMbps = 29.0),
        VpnServer("ca_van", "Canada", "CA", "🇨🇦", "Vancouver", "192.99.14.78", 42, 40, region = Region.AMERICAS, downloadSpeedMbps = 84.5, uploadSpeedMbps = 23.5),

        // France
        VpnServer("fr_par", "France", "FR", "🇫🇷", "Paris", "51.15.22.40", 26, 33, region = Region.EUROPE, downloadSpeedMbps = 95.0, uploadSpeedMbps = 33.0),
        VpnServer("fr_mar", "France", "FR", "🇫🇷", "Marseille", "51.15.22.95", 31, 44, region = Region.EUROPE, downloadSpeedMbps = 87.2, uploadSpeedMbps = 25.4),

        // Netherlands
        VpnServer("nl_ams", "Netherlands", "NL", "🇳🇱", "Amsterdam", "185.107.56.12", 21, 24, region = Region.EUROPE, downloadSpeedMbps = 108.0, uploadSpeedMbps = 44.0),

        // Australia
        VpnServer("au_syd", "Australia", "AU", "🇦🇺", "Sydney", "139.99.180.20", 68, 49, region = Region.ASIA_PACIFIC, downloadSpeedMbps = 74.0, uploadSpeedMbps = 19.5),
        VpnServer("au_mel", "Australia", "AU", "🇦🇺", "Melbourne", "139.99.180.60", 72, 52, region = Region.ASIA_PACIFIC, downloadSpeedMbps = 71.0, uploadSpeedMbps = 18.0),

        // Switzerland
        VpnServer("ch_zur", "Switzerland", "CH", "🇨🇭", "Zurich", "194.230.77.10", 23, 22, region = Region.EUROPE, downloadSpeedMbps = 102.0, uploadSpeedMbps = 39.0),

        // Sweden
        VpnServer("se_sto", "Sweden", "SE", "🇸🇪", "Stockholm", "193.187.91.45", 29, 31, region = Region.EUROPE, downloadSpeedMbps = 93.0, uploadSpeedMbps = 31.0),

        // South Korea
        VpnServer("kr_seo", "South Korea", "KR", "🇰🇷", "Seoul", "211.234.118.50", 49, 43, region = Region.ASIA_PACIFIC, downloadSpeedMbps = 88.0, uploadSpeedMbps = 30.0),

        // India
        VpnServer("in_mum", "India", "IN", "🇮🇳", "Mumbai", "103.14.120.8", 58, 62, region = Region.ASIA_PACIFIC, downloadSpeedMbps = 68.0, uploadSpeedMbps = 16.5),

        // Brazil
        VpnServer("br_sao", "Brazil", "BR", "🇧🇷", "São Paulo", "177.154.20.100", 79, 58, region = Region.AMERICAS, downloadSpeedMbps = 62.0, uploadSpeedMbps = 14.0),

        // Ireland
        VpnServer("ie_dub", "Ireland", "IE", "🇮🇪", "Dublin", "185.122.90.15", 27, 30, region = Region.EUROPE, downloadSpeedMbps = 94.0, uploadSpeedMbps = 32.0),

        // Spain
        VpnServer("es_mad", "Spain", "ES", "🇪🇸", "Madrid", "195.55.80.30", 33, 37, region = Region.EUROPE, downloadSpeedMbps = 89.0, uploadSpeedMbps = 27.0),

        // Italy
        VpnServer("it_mil", "Italy", "IT", "🇮🇹", "Milan", "185.220.101.4", 30, 36, region = Region.EUROPE, downloadSpeedMbps = 90.5, uploadSpeedMbps = 28.5),

        // Hong Kong
        VpnServer("hk_hkg", "Hong Kong", "HK", "🇭🇰", "Hong Kong", "203.186.99.12", 39, 41, region = Region.ASIA_PACIFIC, downloadSpeedMbps = 86.0, uploadSpeedMbps = 29.0)
    )

    private val _favoriteServerIds = MutableStateFlow<Set<String>>(setOf("us_ny", "de_fra", "sg_sin"))
    val favoriteServerIds: StateFlow<Set<String>> = _favoriteServerIds.asStateFlow()

    private val _servers = MutableStateFlow<List<VpnServer>>(emptyList())
    val servers: StateFlow<List<VpnServer>> = _servers.asStateFlow()

    init {
        refreshServerMetrics()
    }

    fun refreshServerMetrics() {
        val fastestId = calculateFastestServerId(initialServers)
        val favorites = _favoriteServerIds.value
        
        _servers.value = initialServers.map { server ->
            // Add subtle realistic latency fluctuation
            val jitter = Random.nextInt(-2, 3)
            val updatedPing = (server.pingMs + jitter).coerceAtLeast(18)
            val loadJitter = Random.nextInt(-3, 4)
            val updatedLoad = (server.loadPercent + loadJitter).coerceIn(12, 95)
            
            server.copy(
                pingMs = updatedPing,
                loadPercent = updatedLoad,
                isFastest = server.id == fastestId,
                isFavorite = favorites.contains(server.id)
            )
        }
    }

    fun toggleFavorite(serverId: String) {
        val current = _favoriteServerIds.value.toMutableSet()
        if (current.contains(serverId)) {
            current.remove(serverId)
        } else {
            current.add(serverId)
        }
        _favoriteServerIds.value = current
        _servers.value = _servers.value.map { server ->
            server.copy(isFavorite = current.contains(server.id))
        }
    }

    fun getFastestServer(): VpnServer {
        val currentList = _servers.value.ifEmpty { initialServers }
        return currentList.minByOrNull { calculateScore(it) } ?: currentList.first()
    }

    fun getServerById(id: String): VpnServer? {
        return _servers.value.find { it.id == id } ?: initialServers.find { it.id == id }
    }

    private fun calculateScore(server: VpnServer): Double {
        // Lower score is better: 70% ping weight, 30% server load weight
        return (server.pingMs * 0.7) + (server.loadPercent * 0.3)
    }

    private fun calculateFastestServerId(list: List<VpnServer>): String {
        return list.minByOrNull { calculateScore(it) }?.id ?: list.first().id
    }
}
