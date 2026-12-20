package com.example.model

enum class Region(val displayName: String) {
    ALL("All Regions"),
    AMERICAS("Americas"),
    EUROPE("Europe"),
    ASIA_PACIFIC("Asia Pacific"),
    FAVORITES("Favorites"),
    FASTEST("âš¡ Fastest")
}

enum class ServerLoadLevel {
    OPTIMAL, // 0 - 45% (Green)
    MODERATE, // 46 - 75% (Amber)
    HEAVY // 76 - 100% (Red)
}

data class VpnServer(
    val id: String,
    val countryName: String,
    val countryCode: String,
    val flagEmoji: String,
    val city: String,
    val ipAddress: String,
    val pingMs: Int,
    val loadPercent: Int,
    val protocol: String = "Demo (local tunnel)",
    val region: Region,
    val downloadSpeedMbps: Double = 87.0,
    val uploadSpeedMbps: Double = 24.0,
    val isFastest: Boolean = false,
    val isFavorite: Boolean = false,
    val premium: Boolean = false // Always free in SwiftVPN
) {
    val loadLevel: ServerLoadLevel
        get() = when {
            loadPercent <= 45 -> ServerLoadLevel.OPTIMAL
            loadPercent <= 75 -> ServerLoadLevel.MODERATE
            else -> ServerLoadLevel.HEAVY
        }
}

