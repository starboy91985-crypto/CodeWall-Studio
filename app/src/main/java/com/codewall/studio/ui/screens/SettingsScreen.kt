package com.codewall.studio.ui.screens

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codewall.studio.R
import com.codewall.studio.data.preferences.AppSettingsState
import com.codewall.studio.ui.theme.ElectricCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettingsState,
    integrityTrusted: Boolean,
    onBack: () -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onDefaultFpsChange: (Int) -> Unit,
    onDefaultTouchChange: (Boolean) -> Unit,
    onAllowNetworkChange: (Boolean) -> Unit,
    onSaveAdmobIds: (String, String) -> Unit
) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val instagramUrl = stringResource(R.string.developer_instagram)
    var bannerIdInput by androidx.compose.runtime.remember(settings.customBannerUnitId) {
        androidx.compose.runtime.mutableStateOf(settings.customBannerUnitId)
    }
    var rewardedIdInput by androidx.compose.runtime.remember(settings.customRewardedUnitId) {
        androidx.compose.runtime.mutableStateOf(settings.customRewardedUnitId)
    }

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
                    Text("Appearance & Performance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                    SettingSwitchRow(
                        title = "Obsidian Dark Studio Theme",
                        subtitle = "Disable for Clean Light theme",
                        checked = settings.darkTheme,
                        onCheckedChange = onDarkThemeChange
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Default Frame Rate", style = MaterialTheme.typography.bodyLarge)
                            Text("30 FPS saves battery • 60 FPS ultra smooth", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = settings.defaultTargetFps == 30,
                                onClick = { onDefaultFpsChange(30) },
                                label = { Text("30") }
                            )
                            FilterChip(
                                selected = settings.defaultTargetFps == 60,
                                onClick = { onDefaultFpsChange(60) },
                                label = { Text("60") }
                            )
                        }
                    }

                    SettingSwitchRow(
                        title = "Touch Pass-Through Default",
                        subtitle = "Forward home screen touches to live wallpapers",
                        checked = settings.defaultTouchEnabled,
                        onCheckedChange = onDefaultTouchChange
                    )

                    SettingSwitchRow(
                        title = "Allow External Network Requests",
                        subtitle = "Off by default for strict offline sandbox security",
                        checked = settings.allowExternalNetwork,
                        onCheckedChange = onAllowNetworkChange
                    )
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
• def animate(t):  # 30/60fps loop
• Globals: width, height, battery, charging, time_str, touch_x, touch_y

JS / HTML Device Bridge:
• window.CODEWALL_BATTERY (0..100)
• window.CODEWALL_CHARGING (boolean)
• window.CODEWALL_TIME ("HH:mm:ss")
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AdMob Live Ads Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = ElectricCyan)
                    Text(
                        text = "Leave blank to use remote sync.dat or built-in defaults. Paste your live ca-app-pub-.../... IDs to switch from test ads anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = bannerIdInput,
                        onValueChange = { bannerIdInput = it },
                        label = { Text("Banner Ad Unit ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = rewardedIdInput,
                        onValueChange = { rewardedIdInput = it },
                        label = { Text("Rewarded Ad Unit ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    androidx.compose.material3.Button(
                        onClick = { onSaveAdmobIds(bannerIdInput, rewardedIdInput) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save AdMob Unit IDs")
                    }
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
                    androidx.compose.material3.OutlinedButton(
                        onClick = { uriHandler.openUri(instagramUrl) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Instagram", color = ElectricCyan)
                    }
                }
            }
        }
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
