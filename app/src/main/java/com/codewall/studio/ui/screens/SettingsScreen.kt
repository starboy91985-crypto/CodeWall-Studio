package com.codewall.studio.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codewall.studio.R
import com.codewall.studio.data.preferences.AppSettingsState
import com.codewall.studio.ui.theme.ElectricCyan
import com.codewall.studio.ui.theme.ElectricViolet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettingsState,
    integrityTrusted: Boolean,
    onBack: () -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onDefaultFpsChange: (Int) -> Unit,
    onDefaultTouchChange: (Boolean) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    onAutoDailyChange: (Boolean) -> Unit,
    onDailyCategoryChange: (String) -> Unit,
    onRotateNow: () -> Unit,
    onAllowNetworkChange: (Boolean) -> Unit,
    onClearCache: () -> Unit
) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val instagramUrl = stringResource(R.string.developer_instagram)
    var showPrivacyDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Studio Settings & API", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Appearance & 120Hz Performance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                    SettingSwitchRow(
                        title = "Obsidian Dark Studio Theme",
                        subtitle = "Disable for Clean Light theme",
                        checked = settings.darkTheme,
                        onCheckedChange = onDarkThemeChange
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Default Frame Rate", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "30 FPS battery saver • 60 FPS standard • 120 FPS ultra smooth",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(30, 60, 120).forEach { fps ->
                                FilterChip(
                                    selected = settings.defaultTargetFps == fps,
                                    onClick = { onDefaultFpsChange(fps) },
                                    label = { Text("$fps FPS") }
                                )
                            }
                        }
                    }

                    SettingSwitchRow(
                        title = "Touch Pass-Through Default",
                        subtitle = "Forward home screen touches to live wallpapers",
                        checked = settings.defaultTouchEnabled,
                        onCheckedChange = onDefaultTouchChange
                    )

                    SettingSwitchRow(
                        title = "Update & Wallpaper Notifications",
                        subtitle = "Alert when new wallpapers or app updates arrive",
                        checked = settings.notificationsEnabled,
                        onCheckedChange = onNotificationsChange
                    )

                    SettingSwitchRow(
                        title = "Auto-Sync Daily Wallpapers",
                        subtitle = "Automatically fetch new daily wallpapers on launch",
                        checked = settings.autoSyncEnabled,
                        onCheckedChange = onAutoSyncChange
                    )

                    SettingSwitchRow(
                        title = "Allow External Network Requests",
                        subtitle = "Off by default for strict offline sandbox security",
                        checked = settings.allowExternalNetwork,
                        onCheckedChange = onAllowNetworkChange
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClearCache,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Clear Cache")
                        }
                        OutlinedButton(
                            onClick = { showPrivacyDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Privacy Policy")
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Auto Daily Wallpaper Changer",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ElectricCyan
                    )

                    SettingSwitchRow(
                        title = "Auto-Change Live Wallpaper Daily",
                        subtitle = "Automatically rotate active live wallpaper every 24 hours",
                        checked = settings.autoDailyChangeEnabled,
                        onCheckedChange = onAutoDailyChange
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Rotation Tag / Category", style = MaterialTheme.typography.bodyLarge)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "All",
                                "8K Only",
                                "Daily",
                                "Neon & Cyber",
                                "Space",
                                "Nature & Weather",
                                "Interactive",
                                "Shaders",
                                "Python Art"
                            ).forEach { cat ->
                                FilterChip(
                                    selected = settings.dailyChangeCategory == cat,
                                    onClick = { onDailyCategoryChange(cat) },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onRotateNow,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Switch Daily Wallpaper Now", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Offline Python & Device Bridge API", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = ElectricCyan)
                    Text(
                        text = """
Python Graphics API (100% Offline):
• clear(color)
• circle(x, y, r, color, fill=True)
• rect(x, y, w, h, color, fill=True, radius=0)
• line(x1, y1, x2, y2, color, width=2)
• polygon(points, color, fill=True)
• text(s, x, y, color, size=20, align='left')
• hsv_to_rgb(h, s, v) / rgb(r, g, b, a=1.0)
• def animate(t):  # up to 120fps loop
• Globals: width, height, battery, charging, time_str, touch_x, touch_y

JS / HTML Device Bridge:
• window.CODEWALL_BATTERY / CHARGING / TIME
• window.CODEWALL_WEATHER ({ condition, tempC, isDay })
• window.CODEWALL_TOUCH ({ x, y, px, py, active })
                        """.trimIndent(),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("App Security & Anti-Tamper", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = ElectricCyan)
                    Text(
                        text = if (integrityTrusted) {
                            "• Signature & Package Integrity: Verified\n• ADB Backup: Disabled (allowBackup=false)\n• Cleartext HTTP: Blocked\n• R8 Obfuscation & WebView Sandbox: Active"
                        } else {
                            "• Integrity warning: unofficial signature or debugger detected"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Developer & Credits", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                        Text(
                            text = "Developer: ${stringResource(R.string.developer_name)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Instagram: @starboyzind",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { uriHandler.openUri(instagramUrl) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Instagram", color = ElectricCyan)
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Offline-First Privacy Policy", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "• 100% Local Execution: Your HTML, CSS, JS, Python, and GLSL code runs locally on your device.\n\n" +
                        "• Zero Personal Tracking: CodeWall Studio collects no analytics, no personal data, and no usage logs.\n\n" +
                        "• Location & Weather: Location permission is used solely to fetch local weather for weather wallpapers.\n\n" +
                        "• Notifications: Used only to alert you when new wallpapers or app updates arrive.\n\n" +
                        "• Sandboxed WebView: File-system URI access is disabled and external network requests are blocked by default.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
