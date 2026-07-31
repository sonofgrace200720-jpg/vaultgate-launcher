package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppInfo
import com.example.model.RoutingMode
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberNeonGreen
import com.example.ui.theme.DirectRouteColor
import com.example.ui.theme.DohRouteColor
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.TorPurple
import com.example.ui.theme.TorRouteColor

@Composable
fun AppGrid(
    apps: List<AppInfo>,
    onLaunchApp: (AppInfo) -> Unit,
    onLongClickApp: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 4
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(apps, key = { it.packageName }) { app ->
            AppTileItem(
                app = app,
                onClick = { onLaunchApp(app) },
                onLongClick = { onLongClickApp(app) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTileItem(
    app: AppInfo,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val routeColor = when (app.routingMode) {
        RoutingMode.DIRECT -> DirectRouteColor
        RoutingMode.PRIVATE_DOH -> DohRouteColor
        RoutingMode.TOR_ORBOT -> TorRouteColor
    }

    val iconVector = getAppCategoryIcon(app)

    Column(
        modifier = modifier
            .testTag("app_tile_${app.packageName.replace('.', '_')}")
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    width = 1.dp,
                    color = routeColor.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = app.label,
                tint = routeColor,
                modifier = Modifier.size(28.dp)
            )

            // Per-app network route badge dot
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(routeColor)
                    .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = app.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            fontSize = 11.sp
        )

        Text(
            text = app.routingMode.shortCode,
            style = MaterialTheme.typography.labelSmall,
            color = routeColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun getAppCategoryIcon(app: AppInfo): ImageVector {
    val pkg = app.packageName.lowercase()
    val name = app.label.lowercase()
    return when {
        pkg.contains("tor") || pkg.contains("orbot") || name.contains("tor") -> Icons.Default.VpnLock
        pkg.contains("browser") || pkg.contains("chrome") || pkg.contains("firefox") || name.contains("browser") -> Icons.Default.Language
        pkg.contains("mail") || name.contains("mail") -> Icons.Default.Mail
        pkg.contains("message") || pkg.contains("signal") || name.contains("signal") -> Icons.Default.Message
        pkg.contains("settings") -> Icons.Default.Settings
        pkg.contains("calc") -> Icons.Default.Calculate
        pkg.contains("camera") -> Icons.Default.CameraAlt
        pkg.contains("vault") || pkg.contains("wallet") || pkg.contains("crypto") -> Icons.Default.Wallet
        app.routingMode == RoutingMode.TOR_ORBOT -> Icons.Default.Security
        app.routingMode == RoutingMode.PRIVATE_DOH -> Icons.Default.Shield
        else -> Icons.Default.Public
    }
}
