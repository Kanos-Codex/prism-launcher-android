package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.HiddenAppEntity
import com.example.data.InstalledAppInfo
import com.example.data.MenuItemEntity

val IconKeyOptions: List<Pair<String, String>> = listOf(
    "SETTINGS" to "Settings",
    "WIFI" to "Wi-Fi",
    "BLUETOOTH" to "Bluetooth",
    "FOLDER" to "Folder",
    "SPARKLES" to "AI Spark",
    "PALETTE" to "Theme",
    "BRIGHTNESS" to "Display",
    "BATTERY" to "Battery",
    "STORAGE" to "Storage",
    "MUSIC" to "Audio",
    "CAMERA" to "Camera",
    "CODE" to "Renamer",
    "HOME" to "Home",
    "APPS" to "Apps",
    "CLOCK" to "Clock",
    "SHIELD" to "Security",
    "TERMINAL" to "Terminal"
)

fun resolveMenuIcon(iconKey: String): ImageVector {
    return when (iconKey.uppercase()) {
        "WIFI" -> Icons.Default.Wifi
        "BLUETOOTH" -> Icons.Default.Bluetooth
        "FOLDER" -> Icons.Default.Folder
        "SPARKLES" -> Icons.Default.AutoAwesome
        "PALETTE" -> Icons.Default.Palette
        "BRIGHTNESS" -> Icons.Default.Brightness6
        "BATTERY" -> Icons.Default.BatteryChargingFull
        "STORAGE" -> Icons.Default.Storage
        "MUSIC" -> Icons.Default.MusicNote
        "CAMERA" -> Icons.Default.CameraAlt
        "CODE" -> Icons.Default.Code
        "HOME" -> Icons.Default.Home
        "APPS" -> Icons.Default.Apps
        "CLOCK" -> Icons.Default.AccessTime
        "SHIELD" -> Icons.Default.Security
        "TERMINAL" -> Icons.Default.Terminal
        else -> Icons.Default.Settings
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HiddenAppsVaultDialog(
    hiddenApps: List<HiddenAppEntity>,
    hiddenMenuItems: List<MenuItemEntity>,
    allInstalledApps: List<InstalledAppInfo>,
    isPinEnabled: Boolean,
    isUnlocked: Boolean,
    onUnlockWithPin: (String) -> Boolean,
    onConfigurePin: (Boolean, String) -> Unit,
    onHideApp: (InstalledAppInfo) -> Unit,
    onUnhideApp: (String, String) -> Unit,
    onLaunchApp: (InstalledAppInfo) -> Unit,
    onUnhideMenuItem: (MenuItemEntity) -> Unit,
    onUnhideAll: () -> Unit,
    onDismiss: () -> Unit
) {
    var enteredPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var showAddAppsPicker by remember { mutableStateOf(false) }
    var customPinDraft by remember { mutableStateOf("1234") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hidden_apps_vault_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isUnlocked) Icons.Default.VisibilityOff else Icons.Default.Lock,
                                contentDescription = "Hidden Apps Vault",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = "Hidden Apps & Menu Vault",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${hiddenApps.size} hidden apps • ${hiddenMenuItems.size} hidden menu items",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (!isUnlocked) {
                    Text(
                        text = "Enter your 4-digit Vault PIN (default: 1234) to reveal hidden applications and menu shortcuts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = enteredPin,
                        onValueChange = {
                            if (it.length <= 4) {
                                enteredPin = it
                                pinError = false
                            }
                        },
                        label = { Text("4-Digit PIN") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_pin_input")
                    )
                    if (pinError) {
                        Text(
                            text = "Incorrect PIN. Default PIN is 1234.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (!onUnlockWithPin(enteredPin)) {
                                    pinError = true
                                }
                            },
                            modifier = Modifier.testTag("unlock_vault_button")
                        ) {
                            Icon(Icons.Default.LockOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Unlock Vault")
                        }
                    }
                } else {
                    // PIN Lock Toggle Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Require PIN to Open Vault",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isPinEnabled) "PIN Lock Active ($customPinDraft)" else "Instant access enabled",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isPinEnabled,
                            onCheckedChange = { enabled ->
                                onConfigurePin(enabled, customPinDraft)
                            },
                            modifier = Modifier.testTag("vault_pin_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddAppsPicker = !showAddAppsPicker },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vault_pick_apps_to_hide_button")
                        ) {
                            Icon(
                                imageVector = if (showAddAppsPicker) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showAddAppsPicker) "View Hidden List" else "Hide More Apps")
                        }

                        if (hiddenApps.isNotEmpty() || hiddenMenuItems.isNotEmpty()) {
                            TextButton(
                                onClick = onUnhideAll,
                                modifier = Modifier.testTag("vault_unhide_all_button")
                            ) {
                                Text("Unhide All")
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    if (showAddAppsPicker) {
                        val hiddenPkgSet = remember(hiddenApps) { hiddenApps.map { it.packageName }.toSet() }
                        val visibleApps = remember(allInstalledApps, hiddenPkgSet) {
                            allInstalledApps.filter { it.packageName !in hiddenPkgSet }
                        }
                        Text(
                            text = "Tap any installed app below to hide it from the App Drawer:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(visibleApps, key = { it.packageName }) { app ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.6f))
                                        .clickable { onHideApp(app) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("hide_app_candidate_${app.packageName}"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = app.packageName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.VisibilityOff,
                                        contentDescription = "Hide ${app.label}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    } else {
                        if (hiddenApps.isEmpty() && hiddenMenuItems.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No hidden apps or menu shortcuts yet.\nTap \"Hide More Apps\" above or the eye icon on any app/menu item.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 280.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (hiddenApps.isNotEmpty()) {
                                    item {
                                        Text(
                                            text = "HIDDEN APPLICATIONS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    items(hiddenApps, key = { it.packageName }) { hidden ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.65f))
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = hidden.label,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = hidden.packageName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    onLaunchApp(
                                                        InstalledAppInfo(
                                                            label = hidden.label,
                                                            packageName = hidden.packageName,
                                                            isSystemApp = false
                                                        )
                                                    )
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Launch,
                                                    contentDescription = "Launch ${hidden.label}",
                                                    tint = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                            IconButton(
                                                onClick = { onUnhideApp(hidden.packageName, hidden.label) },
                                                modifier = Modifier.testTag("unhide_app_${hidden.packageName}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Visibility,
                                                    contentDescription = "Unhide ${hidden.label}",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }

                                if (hiddenMenuItems.isNotEmpty()) {
                                    item {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "HIDDEN MENU SHORTCUTS & SUB-MENUS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                    items(hiddenMenuItems, key = { it.id }) { menuItem ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.65f))
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = menuItem.title,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = menuItem.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(
                                                onClick = { onUnhideMenuItem(menuItem) },
                                                modifier = Modifier.testTag("unhide_menu_${menuItem.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Visibility,
                                                    contentDescription = "Unhide ${menuItem.title}",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_vault_dialog_button")
                        ) {
                            Text("Done")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DefaultLauncherSetupDialog(
    status: com.example.data.DefaultHomeStatus,
    onRequestRolePrompt: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onTriggerHomeChooser: () -> Unit,
    onRefreshStatus: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("default_launcher_setup_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (status.isPrismDefaultHome) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                } else {
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Default System Launcher",
                            tint = if (status.isPrismDefaultHome) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.secondary
                            }
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Default System Launcher",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (status.isPrismDefaultHome) {
                                "Active: Prism Launcher is your Default Home"
                            } else {
                                "Current Home: ${status.currentHomeLabel}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (status.isPrismDefaultHome) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Text(
                    text = if (status.isPrismDefaultHome) {
                        "Prism Launcher is currently registered as your Android Default Home screen. Pressing the system Home button will always bring you here."
                    } else {
                        "Set Prism Launcher as your Android Default Home app so pressing the system Home button or swiping home launches your custom menus, themes, and widgets."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Primary Action: Native Android RoleManager.ROLE_HOME Prompt
                Button(
                    onClick = onRequestRolePrompt,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_request_home_role_button")
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (status.isPrismDefaultHome) {
                            "Change / Verify Default Home Role"
                        } else {
                            "Set Prism as Default Launcher Now"
                        }
                    )
                }

                // Secondary Action: Direct Android Default Home App Settings
                OutlinedButton(
                    onClick = onOpenHomeSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_open_system_home_settings_button")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Android Default Home Settings")
                }

                // Tertiary Action: Trigger Home Intent Chooser
                OutlinedButton(
                    onClick = onTriggerHomeChooser,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_trigger_home_chooser_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Launch, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Launch System Home App Selector")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onRefreshStatus) {
                        Text("Refresh Status")
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Close")
                    }
                }
            }
        }
    }
}
