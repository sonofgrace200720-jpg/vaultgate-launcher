package com.example.model

enum class RoutingMode(
    val displayName: String,
    val shortCode: String,
    val description: String,
    val protocol: String
) {
    DIRECT(
        displayName = "Direct ISP Gateway",
        shortCode = "DIR",
        description = "Standard unencrypted ISP route. Bypasses dark web onion proxies and encrypted resolvers.",
        protocol = "Standard Network Stack"
    ),
    PRIVATE_DOH(
        displayName = "Encrypted DoH Resolver",
        shortCode = "DoH",
        description = "DNS-over-HTTPS encrypted resolver (Cloudflare, Quad9, AdGuard, or Custom DoH TLS).",
        protocol = "DoH TLS 1.3 / HTTPS"
    ),
    TOR_ORBOT(
        displayName = "Orbot Tor Dark Web",
        shortCode = "ORBOT",
        description = "Orbot Onion Router daemon. Enables access to .onion dark web services & 3-hop Tor relay encryption.",
        protocol = "Orbot Tor Daemon (SOCKS 9050 / Control 9051)"
    )
}

enum class DoHProvider(val providerName: String, val endpointUrl: String, val primaryIp: String) {
    CLOUDFLARE("Cloudflare (1.1.1.1)", "https://cloudflare-dns.com/dns-query", "1.1.1.1"),
    QUAD9("Quad9 Privacy (9.9.9.9)", "https://dns.quad9.net/dns-query", "9.9.9.9"),
    ADGUARD("AdGuard Anti-Tracker", "https://dns.adguard-dns.com/dns-query", "94.140.14.14"),
    CUSTOM("Custom TLS Resolver", "", "")
}

enum class OrbotBridgeType(
    val title: String,
    val description: String,
    val iconName: String
) {
    DIRECT_TOR("Direct Tor Network", "Direct 3-hop connection to Tor relay guards", "tor_guard"),
    SNOWFLAKE("Snowflake Bridge", "Bypasses strict network censorship using WebRTC ephemeral proxies", "snowflake"),
    OBFS4("obfs4 Obfuscation", "Disguises Tor connection traffic to look like random noise", "obfs4"),
    MEEK_AZURE("Meek-Azure CDN", "Domain fronts traffic via Microsoft Azure CDN infrastructure", "meek")
}

data class OnionSite(
    val name: String,
    val onionAddress: String,
    val description: String,
    val category: String = "Hidden Service"
)

data class AppInfo(
    val label: String,
    val packageName: String,
    val activityName: String = "",
    val isPinned: Boolean = false,
    val routingMode: RoutingMode = RoutingMode.DIRECT,
    val isSystemApp: Boolean = false,
    val category: String = "General"
)

data class GatewayStatus(
    val activeMode: RoutingMode = RoutingMode.PRIVATE_DOH,
    val dohProvider: DoHProvider = DoHProvider.CLOUDFLARE,
    val customDohUrl: String = "",
    val socksHost: String = "127.0.0.1",
    val socksPort: Int = 9050,
    val isProxyReachable: Boolean = true,
    val latencyMs: Int = 28,
    val activeAppCount: Int = 0,
    val orbotBridgeType: OrbotBridgeType = OrbotBridgeType.DIRECT_TOR,
    val isOrbotConnected: Boolean = true,
    val isOrbotAppInstalled: Boolean = true,
    val activeCircuitHops: List<String> = listOf("Guard: De-112", "Relay: Fr-889", "Exit: Nl-042 (.onion)")
)

enum class PinPurpose {
    UNLOCK_SETTINGS,
    TRIGGER_PANIC,
    EXIT_DURESS,
    SET_PINS
}

sealed class SheetType {
    object None : SheetType()
    object AppDrawer : SheetType()
    object GatewayManager : SheetType()
    object SecuritySettings : SheetType()
    data class PinPad(val purpose: PinPurpose) : SheetType()
    data class AppRoutingPicker(val app: AppInfo) : SheetType()
}

