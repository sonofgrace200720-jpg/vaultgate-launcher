package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GatewayStatus
import com.example.model.RoutingMode
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberNeonGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.DirectRouteColor
import com.example.ui.theme.DohRouteColor
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.TorPurple
import com.example.ui.theme.TorRouteColor

@Composable
fun RouteControlPanelWidget(
    status: GatewayStatus,
    onSelectMode: (RoutingMode) -> Unit,
    onOpenGatewayManager: () -> Unit,
    onPingTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("route_control_panel_widget"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                when (status.activeMode) {
                                    RoutingMode.DIRECT -> DirectRouteColor.copy(alpha = 0.2f)
                                    RoutingMode.PRIVATE_DOH -> DohRouteColor.copy(alpha = 0.2f)
                                    RoutingMode.TOR_ORBOT -> TorRouteColor.copy(alpha = 0.2f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (status.activeMode) {
                                RoutingMode.DIRECT -> Icons.Default.Public
                                RoutingMode.PRIVATE_DOH -> Icons.Default.Shield
                                RoutingMode.TOR_ORBOT -> Icons.Default.VpnLock
                            },
                            contentDescription = "Active Route Protocol",
                            tint = when (status.activeMode) {
                                RoutingMode.DIRECT -> DirectRouteColor
                                RoutingMode.PRIVATE_DOH -> DohRouteColor
                                RoutingMode.TOR_ORBOT -> TorRouteColor
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "SPLIT-ROUTING GATEWAY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = TextSecondaryDark
                        )
                        Text(
                            text = status.activeMode.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Gateway Manager Config Trigger
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        .clickable { onOpenGatewayManager() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("manage_routes_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lan,
                            contentDescription = "Manage Gateway Routes",
                            tint = CyberCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Configure",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Routing Mode Selector Switcher Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RoutingModePill(
                    mode = RoutingMode.DIRECT,
                    isSelected = status.activeMode == RoutingMode.DIRECT,
                    accentColor = DirectRouteColor,
                    onClick = { onSelectMode(RoutingMode.DIRECT) },
                    modifier = Modifier.weight(1f)
                )
                RoutingModePill(
                    mode = RoutingMode.PRIVATE_DOH,
                    isSelected = status.activeMode == RoutingMode.PRIVATE_DOH,
                    accentColor = DohRouteColor,
                    onClick = { onSelectMode(RoutingMode.PRIVATE_DOH) },
                    modifier = Modifier.weight(1f)
                )
                RoutingModePill(
                    mode = RoutingMode.TOR_ORBOT,
                    isSelected = status.activeMode == RoutingMode.TOR_ORBOT,
                    accentColor = TorRouteColor,
                    onClick = { onSelectMode(RoutingMode.TOR_ORBOT) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Status bar details & Ping
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onPingTest() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (status.isProxyReachable) CyberNeonGreen else MaterialTheme.colorScheme.error)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (status.activeMode) {
                            RoutingMode.DIRECT -> "Direct ISP Connection"
                            RoutingMode.PRIVATE_DOH -> "${status.dohProvider.providerName}"
                            RoutingMode.TOR_ORBOT -> "Orbot Daemon ${status.socksHost}:${status.socksPort}"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = TextSecondaryDark,
                        fontSize = 11.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${status.latencyMs} ms",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = if (status.latencyMs < 60) CyberNeonGreen else WarningAmber,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Zero Telemetry",
                        tint = CyberNeonGreen,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutingModePill(
    mode: RoutingMode,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) accentColor.copy(alpha = 0.25f) else MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
        animationSpec = tween(200),
        label = "pill_bg"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
        animationSpec = tween(200),
        label = "pill_border"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = mode.shortCode,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                ),
                color = if (isSelected) accentColor else TextSecondaryDark
            )
            Text(
                text = when (mode) {
                    RoutingMode.DIRECT -> "Standard"
                    RoutingMode.PRIVATE_DOH -> "DoH TLS"
                    RoutingMode.TOR_ORBOT -> "Orbot Tor"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) MaterialTheme.colorScheme.onSurface else TextMutedDark,
                fontSize = 9.sp
            )
        }
    }
}
