package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppInfo
import com.example.model.PinPurpose
import com.example.model.SheetType
import com.example.ui.components.AppDrawerSheet
import com.example.ui.components.AppGrid
import com.example.ui.components.DecoyHomeScreen
import com.example.ui.components.GatewayManagerSheet
import com.example.ui.components.PinPadSheet
import com.example.ui.components.RouteControlPanelWidget
import com.example.ui.components.SecuritySettingsSheet
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberNeonGreen
import com.example.ui.theme.PrivacyLauncherTheme
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.LauncherViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyLauncherApp(
    viewModel: LauncherViewModel
) {
    val context = LocalContext.current
    val isDuressActive by viewModel.isDuressActive.collectAsState()
    val isOledPureBlack by viewModel.isOledPureBlack.collectAsState()
    val gatewayStatus by viewModel.gatewayStatus.collectAsState()
    val allApps by viewModel.allApps.collectAsState()
    val filteredApps by viewModel.filteredApps.collectAsState()
    val pinnedApps by viewModel.pinnedApps.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeSheet by viewModel.activeSheet.collectAsState()
    val zeroTelemetryCount by viewModel.zeroTelemetryCount.collectAsState()

    var currentTimeString by remember { mutableStateOf("") }
    var currentDateString by remember { mutableStateOf("") }
    var pinErrorTick by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            val now = Date()
            currentTimeString = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            currentDateString = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now)
            kotlinx.coroutines.delay(1000)
        }
    }

    PrivacyLauncherTheme(isPureBlackOled = isOledPureBlack) {
        if (isDuressActive) {
            DecoyHomeScreen(
                onExitDuress = { pin, onResult ->
                    viewModel.exitDuressMode(pin, onResult)
                }
            )
        } else {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("privacy_launcher_home_screen"),
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    LauncherBottomActionBar(
                        onOpenAppDrawer = { viewModel.openSheet(SheetType.AppDrawer) },
                        onOpenGatewayManager = { viewModel.openSheet(SheetType.GatewayManager) },
                        onOpenSecuritySettings = { viewModel.openSheet(SheetType.PinPad(PinPurpose.UNLOCK_SETTINGS)) },
                        onTriggerPanic = { viewModel.openSheet(SheetType.PinPad(PinPurpose.TRIGGER_PANIC)) }
                    )
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Top Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = currentTimeString,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentDateString,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryDark
                            )
                        }

                        // Zero Telemetry Audit Pill & OLED theme toggle
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CyberNeonGreen.copy(alpha = 0.15f))
                                    .border(1.dp, CyberNeonGreen.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("zero_telemetry_badge"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = "Zero Telemetry Active",
                                        tint = CyberNeonGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ZERO TELEMETRY",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.sp
                                        ),
                                        color = CyberNeonGreen,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = { viewModel.toggleOledTheme() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DarkMode,
                                    contentDescription = "Toggle OLED Pure Black Theme",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Persistent Route Control Panel Widget
                    RouteControlPanelWidget(
                        status = gatewayStatus,
                        onSelectMode = { mode -> viewModel.setGlobalRoutingMode(mode) },
                        onOpenGatewayManager = { viewModel.openSheet(SheetType.GatewayManager) },
                        onPingTest = { viewModel.runNetworkPingTest() }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Desktop Search Input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChange(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("desktop_app_search_bar"),
                        placeholder = { Text("Search installed applications...", color = TextMutedDark) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Search Apps", tint = CyberCyan)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Section Title: Pinned App Shortcuts
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (searchQuery.isNotEmpty()) "SEARCH RESULTS" else "PINNED SHORTCUTS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = TextSecondaryDark
                        )

                        Text(
                            text = "${if (searchQuery.isNotEmpty()) filteredApps.size else pinnedApps.size} apps",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedDark
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Main App Grid
                    val displayList = if (searchQuery.isNotEmpty()) filteredApps else pinnedApps

                    AppGrid(
                        apps = displayList,
                        onLaunchApp = { app ->
                            viewModel.panicManager
                            val repo = com.example.data.AppRepository(context, com.example.data.EncryptedPrefsManager(context))
                            repo.launchApp(context, app)
                        },
                        onLongClickApp = { app ->
                            viewModel.openSheet(SheetType.AppRoutingPicker(app))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Modal Bottom Sheets
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

                when (val sheet = activeSheet) {
                    is SheetType.AppDrawer -> {
                        AppDrawerSheet(
                            sheetState = sheetState,
                            apps = filteredApps,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                            onLaunchApp = { app ->
                                val repo = com.example.data.AppRepository(context, com.example.data.EncryptedPrefsManager(context))
                                repo.launchApp(context, app)
                            },
                            onTogglePin = { pkg -> viewModel.togglePinApp(pkg) },
                            onOpenAppRouting = { app -> viewModel.openSheet(SheetType.AppRoutingPicker(app)) },
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                    is SheetType.GatewayManager -> {
                        GatewayManagerSheet(
                            sheetState = sheetState,
                            status = gatewayStatus,
                            apps = allApps,
                            onSelectGlobalMode = { mode -> viewModel.setGlobalRoutingMode(mode) },
                            onSetDoHProvider = { provider, customUrl -> viewModel.setDoHProvider(provider, customUrl) },
                            onSetSocksProxy = { host, port -> viewModel.setSocksProxy(host, port) },
                            onSetAppRouting = { pkg, mode -> viewModel.setAppRoutingMode(pkg, mode) },
                            onSetOrbotBridge = { bridge -> viewModel.setOrbotBridge(bridge) },
                            onRunPingTest = { viewModel.runNetworkPingTest() },
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                    is SheetType.SecuritySettings -> {
                        SecuritySettingsSheet(
                            sheetState = sheetState,
                            isOledPureBlack = isOledPureBlack,
                            onToggleOledTheme = { viewModel.toggleOledTheme() },
                            onUpdatePins = { std, distress -> viewModel.updatePins(std, distress) },
                            onTriggerManualPanic = { viewModel.triggerManualPanic() },
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                    is SheetType.PinPad -> {
                        PinPadSheet(
                            sheetState = sheetState,
                            purpose = sheet.purpose,
                            onVerifyPin = { pin ->
                                viewModel.verifyPinInput(
                                    inputPin = pin,
                                    purpose = sheet.purpose,
                                    onSuccess = {
                                        if (sheet.purpose == PinPurpose.TRIGGER_PANIC) {
                                            viewModel.triggerManualPanic()
                                        }
                                    },
                                    onError = { pinErrorTick++ }
                                )
                            },
                            onDismiss = { viewModel.closeSheet() },
                            pinErrorTick = pinErrorTick
                        )
                    }
                    is SheetType.AppRoutingPicker -> {
                        // Quick Per-app routing assignment dialog sheet
                        AppRoutingPickerDialog(
                            sheetState = sheetState,
                            app = sheet.app,
                            onSelectMode = { mode ->
                                viewModel.setAppRoutingMode(sheet.app.packageName, mode)
                                viewModel.closeSheet()
                            },
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                    SheetType.None -> {}
                }
            }
        }
    }
}

@Composable
private fun LauncherBottomActionBar(
    onOpenAppDrawer: () -> Unit,
    onOpenGatewayManager: () -> Unit,
    onOpenSecuritySettings: () -> Unit,
    onTriggerPanic: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .testTag("launcher_bottom_action_bar"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App Drawer Button
            BottomNavActionItem(
                label = "Drawer",
                icon = Icons.Default.Apps,
                tint = CyberCyan,
                onClick = onOpenAppDrawer,
                testTag = "open_app_drawer_btn"
            )

            // Split Routing Button
            BottomNavActionItem(
                label = "Gateways",
                icon = Icons.Default.Lan,
                tint = CyberNeonGreen,
                onClick = onOpenGatewayManager,
                testTag = "open_gateway_manager_btn"
            )

            // Security & Privacy Settings Button
            BottomNavActionItem(
                label = "Security",
                icon = Icons.Default.Security,
                tint = WarningAmber,
                onClick = onOpenSecuritySettings,
                testTag = "open_security_settings_btn"
            )

            // Emergency Panic Button
            BottomNavActionItem(
                label = "PANIC",
                icon = Icons.Default.Warning,
                tint = AlertCrimson,
                onClick = onTriggerPanic,
                testTag = "trigger_panic_btn"
            )
        }
    }
}

@Composable
private fun BottomNavActionItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = tint,
            fontSize = 10.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppRoutingPickerDialog(
    sheetState: SheetState,
    app: AppInfo,
    onSelectMode: (com.example.model.RoutingMode) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .testTag("app_routing_picker_sheet")
        ) {
            Text(
                text = "ASSIGN GATEWAY ROUTE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = TextSecondaryDark
            )
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = TextMutedDark
            )

            Spacer(modifier = Modifier.height(16.dp))

            com.example.model.RoutingMode.values().forEach { mode ->
                val isCurrent = app.routingMode == mode
                val badgeColor = when (mode) {
                    com.example.model.RoutingMode.DIRECT -> com.example.ui.theme.DirectRouteColor
                    com.example.model.RoutingMode.PRIVATE_DOH -> com.example.ui.theme.DohRouteColor
                    com.example.model.RoutingMode.TOR_ORBOT -> com.example.ui.theme.TorRouteColor
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectMode(mode) },
                    color = if (isCurrent) badgeColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isCurrent) badgeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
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
                                text = mode.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = mode.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondaryDark,
                                fontSize = 11.sp
                            )
                        }

                        if (isCurrent) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Active Route",
                                tint = badgeColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
