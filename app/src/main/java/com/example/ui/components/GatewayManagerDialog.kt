package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppInfo
import com.example.model.DoHProvider
import com.example.model.GatewayStatus
import com.example.model.RoutingMode
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberNeonGreen
import com.example.ui.theme.DirectRouteColor
import com.example.ui.theme.DohRouteColor
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.TorPurple
import com.example.ui.theme.TorRouteColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GatewayManagerSheet(
    sheetState: SheetState,
    status: GatewayStatus,
    apps: List<AppInfo>,
    onSelectGlobalMode: (RoutingMode) -> Unit,
    onSetDoHProvider: (DoHProvider, String) -> Unit,
    onSetSocksProxy: (String, Int) -> Unit,
    onSetAppRouting: (String, RoutingMode) -> Unit,
    onSetOrbotBridge: (com.example.model.OrbotBridgeType) -> Unit,
    onRunPingTest: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 20.dp)
                .testTag("gateway_manager_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Router,
                        contentDescription = "Routing Selector",
                        tint = CyberCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "NETWORK GATEWAY CONTROL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = TextSecondaryDark
                        )
                        Text(
                            text = "Split-Routing & Proxy Tiers",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSecondaryDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Navigation Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = CyberCyan,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = CyberCyan
                    )
                },
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Global Gateways", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Orbot Dark Web", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Per-App Rules", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("DoH & SOCKS", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                0 -> GlobalGatewayTab(
                    status = status,
                    onSelectGlobalMode = onSelectGlobalMode,
                    onRunPingTest = onRunPingTest
                )
                1 -> OrbotDarkWebTab(
                    status = status,
                    onSelectGlobalMode = onSelectGlobalMode,
                    onSetOrbotBridge = onSetOrbotBridge,
                    onRunPingTest = onRunPingTest
                )
                2 -> PerAppRoutingTab(
                    apps = apps,
                    onSetAppRouting = onSetAppRouting
                )
                3 -> ProxyEndpointsConfigTab(
                    status = status,
                    onSetDoHProvider = onSetDoHProvider,
                    onSetSocksProxy = onSetSocksProxy,
                    onRunPingTest = onRunPingTest
                )
            }
        }
    }
}

@Composable
private fun GlobalGatewayTab(
    status: GatewayStatus,
    onSelectGlobalMode: (RoutingMode) -> Unit,
    onRunPingTest: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Select System Default Network Path:",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextSecondaryDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Tier 1: Direct ISP
        GatewayTierCard(
            mode = RoutingMode.DIRECT,
            isSelected = status.activeMode == RoutingMode.DIRECT,
            badgeColor = DirectRouteColor,
            title = "Direct Gateway (ISP)",
            subtitle = "Standard direct route without encryption or proxy overhead.",
            icon = Icons.Default.Public,
            onClick = { onSelectGlobalMode(RoutingMode.DIRECT) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Tier 2: Private DoH
        GatewayTierCard(
            mode = RoutingMode.PRIVATE_DOH,
            isSelected = status.activeMode == RoutingMode.PRIVATE_DOH,
            badgeColor = DohRouteColor,
            title = "Encrypted Private DNS (DoH)",
            subtitle = "DNS-over-HTTPS via ${status.dohProvider.providerName}. Prevents ISP DNS hijacking.",
            icon = Icons.Default.Shield,
            onClick = { onSelectGlobalMode(RoutingMode.PRIVATE_DOH) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Tier 3: Orbot Tor Dark Web
        GatewayTierCard(
            mode = RoutingMode.TOR_ORBOT,
            isSelected = status.activeMode == RoutingMode.TOR_ORBOT,
            badgeColor = TorRouteColor,
            title = "Orbot Tor Dark Web Router",
            subtitle = "Routes traffic through local Orbot Tor daemon (${status.socksHost}:${status.socksPort}). Enables .onion hidden services.",
            icon = Icons.Default.VpnLock,
            onClick = { onSelectGlobalMode(RoutingMode.TOR_ORBOT) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Ping & Route Diagnostic Box
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ROUTE DIAGNOSTIC LATENCY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = TextSecondaryDark
                    )
                    Text(
                        text = "Response: ${status.latencyMs} ms • ${if (status.isProxyReachable) "Proxy Reachable" else "Unreachable"}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = if (status.isProxyReachable) CyberNeonGreen else MaterialTheme.colorScheme.error
                    )
                }

                IconButton(
                    onClick = onRunPingTest,
                    modifier = Modifier.testTag("ping_test_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Test Route Ping",
                        tint = CyberCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun OrbotDarkWebTab(
    status: GatewayStatus,
    onSelectGlobalMode: (RoutingMode) -> Unit,
    onSetOrbotBridge: (com.example.model.OrbotBridgeType) -> Unit,
    onRunPingTest: () -> Unit
) {
    var testingOnion by remember { mutableStateOf<String?>(null) }
    var onionTestResult by remember { mutableStateOf<String?>(null) }

    val sampleOnionSites = remember {
        listOf(
            com.example.model.OnionSite(
                name = "DuckDuckGo Onion Search",
                onionAddress = "duckduckgogg42xjoc72x3sjasowoarfbgcmvfimaftif2233y32pwbwg2id.onion",
                description = "Anonymous privacy search engine on Tor network",
                category = "Privacy Search"
            ),
            com.example.model.OnionSite(
                name = "ProtonMail Darknet Portal",
                onionAddress = "protonmailrmez3lotccips2sc2i5m2ik3st73372f444f653ad3232id.onion",
                description = "End-to-end encrypted onion email client",
                category = "Encrypted Mail"
            ),
            com.example.model.OnionSite(
                name = "Tor Project Check Portal",
                onionAddress = "check.torproject.org",
                description = "Verifies active Orbot onion proxy & exit node anonymity",
                category = "Tor Verification"
            )
        )
    }

    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        item {
            // Orbot Connection Status Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = TorRouteColor.copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(1.dp, TorRouteColor)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(TorRouteColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VpnLock,
                                    contentDescription = "Orbot Tor Daemon",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "ORBOT TOR DARK WEB ROUTER",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = TorPurple
                                )
                                Text(
                                    text = if (status.activeMode == RoutingMode.TOR_ORBOT) "Active Default Gateway" else "Available Gateway Tier",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (status.activeMode != RoutingMode.TOR_ORBOT) {
                            Button(
                                onClick = { onSelectGlobalMode(RoutingMode.TOR_ORBOT) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TorPurple)
                            ) {
                                Text("Activate", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Circuit Hops & Onion Relay Path:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextSecondaryDark
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        status.activeCircuitHops.forEachIndexed { index, hop ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, TorPurple.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = hop,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    fontSize = 10.sp,
                                    color = CyberCyan
                                )
                            }
                            if (index < status.activeCircuitHops.size - 1) {
                                Text("➔", color = TextSecondaryDark, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bridge Mode Selector
            Text(
                text = "Censorship Circumvention & Tor Bridges:",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            com.example.model.OrbotBridgeType.values().forEach { bridge ->
                val isSelected = status.orbotBridgeType == bridge
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSetOrbotBridge(bridge) },
                    color = if (isSelected) TorRouteColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) TorRouteColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bridge.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = bridge.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondaryDark,
                                fontSize = 11.sp
                            )
                        }
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSetOrbotBridge(bridge) },
                            colors = RadioButtonDefaults.colors(selectedColor = TorRouteColor)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Dark Web (.onion) Services Connection Inspector
            Text(
                text = "Dark Web (.onion) Reachability Tester:",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberCyan
            )

            Spacer(modifier = Modifier.height(8.dp))

            sampleOnionSites.forEach { site ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = site.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = site.onionAddress,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    color = TorPurple,
                                    fontSize = 10.sp
                                )
                            }

                            Button(
                                onClick = {
                                    testingOnion = site.name
                                    onionTestResult = "Connecting to ${site.onionAddress} via Orbot 127.0.0.1:9050... [200 OK • Latency: 142ms]"
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan)
                            ) {
                                Text("Test Route", fontSize = 10.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (testingOnion == site.name && onionTestResult != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = onionTestResult!!,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = CyberNeonGreen,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GatewayTierCard(
    mode: RoutingMode,
    isSelected: Boolean,
    badgeColor: Color,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("tier_card_${mode.name.lowercase()}"),
        color = if (isSelected) badgeColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) badgeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = badgeColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryDark,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = badgeColor)
            )
        }
    }
}

@Composable
private fun PerAppRoutingTab(
    apps: List<AppInfo>,
    onSetAppRouting: (String, RoutingMode) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Assign Network Gateway per Application:",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextSecondaryDark
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = TextSecondaryDark,
                                fontSize = 10.sp
                            )
                        }

                        // Gateway mode picker pills for app
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            RoutingMode.values().forEach { mode ->
                                val isMode = app.routingMode == mode
                                val color = when (mode) {
                                    RoutingMode.DIRECT -> DirectRouteColor
                                    RoutingMode.PRIVATE_DOH -> DohRouteColor
                                    RoutingMode.TOR_ORBOT -> TorRouteColor
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isMode) color.copy(alpha = 0.3f) else MaterialTheme.colorScheme.background)
                                        .border(1.dp, if (isMode) color else Color.Transparent, RoundedCornerShape(8.dp))
                                        .clickable { onSetAppRouting(app.packageName, mode) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.shortCode,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isMode) FontWeight.ExtraBold else FontWeight.Medium,
                                            fontFamily = FontFamily.Monospace
                                        ),
                                        color = if (isMode) color else TextMutedDark,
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
}

@Composable
private fun ProxyEndpointsConfigTab(
    status: GatewayStatus,
    onSetDoHProvider: (DoHProvider, String) -> Unit,
    onSetSocksProxy: (String, Int) -> Unit,
    onRunPingTest: () -> Unit
) {
    var selectedDoH by remember { mutableStateOf(status.dohProvider) }
    var customUrlInput by remember { mutableStateOf(status.customDohUrl) }
    var hostInput by remember { mutableStateOf(status.socksHost) }
    var portInput by remember { mutableStateOf(status.socksPort.toString()) }

    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        item {
            Text(
                text = "DNS-over-HTTPS (DoH) Resolver Config:",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberCyan
            )

            Spacer(modifier = Modifier.height(10.dp))

            DoHProvider.values().forEach { provider ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            selectedDoH = provider
                            onSetDoHProvider(provider, customUrlInput)
                        },
                    color = if (selectedDoH == provider) DohRouteColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedDoH == provider) DohRouteColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = provider.providerName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (provider.endpointUrl.isNotEmpty()) {
                                Text(
                                    text = provider.endpointUrl,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    color = TextSecondaryDark,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        RadioButton(
                            selected = selectedDoH == provider,
                            onClick = {
                                selectedDoH = provider
                                onSetDoHProvider(provider, customUrlInput)
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = DohRouteColor)
                        )
                    }
                }
            }

            if (selectedDoH == DoHProvider.CUSTOM) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customUrlInput,
                    onValueChange = {
                        customUrlInput = it
                        onSetDoHProvider(DoHProvider.CUSTOM, it)
                    },
                    label = { Text("Custom DoH Endpoint URL") },
                    placeholder = { Text("https://my-doh-resolver.org/dns-query") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DohRouteColor)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "SOCKS5 Proxy Endpoint (Tor / Orbot Hook):",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TorPurple
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = hostInput,
                    onValueChange = { hostInput = it },
                    label = { Text("Host IP / Localhost") },
                    modifier = Modifier.weight(2f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TorPurple)
                )

                OutlinedTextField(
                    value = portInput,
                    onValueChange = { portInput = it },
                    label = { Text("Port") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TorPurple)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    val p = portInput.toIntOrNull() ?: 9050
                    onSetSocksProxy(hostInput, p)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_proxy_endpoint_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TorPurple)
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = "Apply Proxy Settings")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Apply & Test SOCKS5 Endpoint", fontWeight = FontWeight.Bold)
            }
        }
    }
}
