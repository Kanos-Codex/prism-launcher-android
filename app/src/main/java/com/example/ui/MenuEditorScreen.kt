package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.InstalledAppInfo
import com.example.data.MenuItemEntity
import com.example.data.MenuItemType
import com.example.data.SystemOptionPreset
import com.example.ui.theme.AccentSwatchPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MenuEditorScreen(
    allMenuItems: List<MenuItemEntity>,
    selectedParentId: Long?,
    showHiddenItems: Boolean,
    installedApps: List<InstalledAppInfo>,
    systemOptionPresets: List<SystemOptionPreset>,
    onSelectParentMenu: (Long?) -> Unit,
    onToggleShowHidden: () -> Unit,
    onAddMenuItem: (Long?, String, String, MenuItemType, String, String, Long, Boolean) -> Unit,
    onUpdateMenuItem: (MenuItemEntity) -> Unit,
    onDeleteMenuItem: (MenuItemEntity) -> Unit,
    onReorderMenuItem: (MenuItemEntity, Boolean) -> Unit,
    onMoveItemToMenu: (MenuItemEntity, Long?) -> Unit,
    onToggleMenuItemHidden: (MenuItemEntity) -> Unit,
    onResetDefaultMenus: () -> Unit
) {
    val subMenus = remember(allMenuItems) {
        allMenuItems.filter { it.itemType == MenuItemType.SUB_MENU.name }
            .sortedWith(compareBy({ it.sortOrder }, { it.id }))
    }

    val activeSubMenuEntity = remember(allMenuItems, selectedParentId) {
        allMenuItems.firstOrNull { it.id == selectedParentId }
    }

    val currentMenuItems = remember(allMenuItems, selectedParentId, showHiddenItems) {
        allMenuItems.filter { item ->
            item.parentMenuId == selectedParentId && (showHiddenItems || !item.isHidden)
        }.sortedWith(compareBy({ it.sortOrder }, { it.id }))
    }

    var showAddOrEditDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var movingItem by remember { mutableStateOf<MenuItemEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "System Menu & Sub-Menu Editor",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Add, delete, reorder, hide, or move app shortcuts & system options",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onToggleShowHidden,
                    modifier = Modifier.testTag("menu_editor_toggle_hidden_button")
                ) {
                    Icon(
                        imageVector = if (showHiddenItems) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle Show Hidden Menu Items",
                        tint = if (showHiddenItems) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onResetDefaultMenus,
                    modifier = Modifier.testTag("menu_editor_reset_defaults_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset Menu Defaults"
                    )
                }
            }
        }

        // Scope Selector Tabs: Main Menu (Root) + All Sub-Menus
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "SELECT MENU LEVEL TO EDIT:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    val mainCount = allMenuItems.count { it.parentMenuId == null }
                    FilterChip(
                        selected = selectedParentId == null,
                        onClick = { onSelectParentMenu(null) },
                        label = { Text("Main Menu ($mainCount)") },
                        modifier = Modifier.testTag("scope_chip_main_menu")
                    )
                }
                items(subMenus, key = { it.id }) { sub ->
                    val childCount = allMenuItems.count { it.parentMenuId == sub.id }
                    FilterChip(
                        selected = selectedParentId == sub.id,
                        onClick = { onSelectParentMenu(sub.id) },
                        label = { Text("${sub.title} ($childCount)") },
                        leadingIcon = {
                            Icon(
                                imageVector = resolveMenuIcon(sub.iconKey),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color(sub.accentHex)
                            )
                        },
                        modifier = Modifier.testTag("scope_chip_submenu_${sub.id}")
                    )
                }
            }
        }

        // Active Menu Action Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (activeSubMenuEntity == null) {
                            "Editing: Main Menu (Root)"
                        } else {
                            "Editing Sub-Menu: ${activeSubMenuEntity.title}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${currentMenuItems.size} items visible • Use arrows to reorder",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        editingItem = null
                        showAddOrEditDialog = true
                    },
                    modifier = Modifier.testTag("add_menu_item_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (activeSubMenuEntity == null) "Add to Main" else "Add to Sub-Menu")
                }
            }
        }

        // Items List with Reorder Up/Down, Open Sub-Menu, Move, Hide, Edit & Delete
        if (currentMenuItems.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "This menu level has no items yet.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add application shortcuts, system options (Wi-Fi, Bluetooth, Display, Battery), or nested sub-menus.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            editingItem = null
                            showAddOrEditDialog = true
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add First Item")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(currentMenuItems, key = { _, item -> item.id }) { index, item ->
                    val itemColor = Color(item.accentHex)
                    val isSubMenu = item.itemType == MenuItemType.SUB_MENU.name
                    val subItemCount = remember(allMenuItems, item.id) {
                        allMenuItems.count { it.parentMenuId == item.id }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (item.isHidden) {
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                                } else {
                                    itemColor.copy(alpha = 0.35f)
                                },
                                shape = RoundedCornerShape(18.dp)
                            )
                            .testTag("editor_menu_card_${item.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(
                                alpha = if (item.isHidden) 0.5f else 0.9f
                            )
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Position Badge + Icon
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(itemColor.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = resolveMenuIcon(item.iconKey),
                                            contentDescription = item.title,
                                            tint = itemColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "#${index + 1} ${item.title}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (item.isPinnedToDock) {
                                                Icon(
                                                    imageVector = Icons.Default.PushPin,
                                                    contentDescription = "Pinned to Dock",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            if (item.isHidden) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                                                ) {
                                                    Text(
                                                        text = "HIDDEN",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        val typeBadge = MenuItemType.entries.firstOrNull { it.name == item.itemType }?.label ?: item.itemType
                                        Text(
                                            text = if (isSubMenu) "$typeBadge • $subItemCount child items" else "$typeBadge • ${item.targetAction}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = itemColor
                                        )
                                    }
                                }

                                // Reorder Up / Down Controls
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    IconButton(
                                        onClick = { onReorderMenuItem(item, true) },
                                        enabled = index > 0,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .testTag("reorder_up_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowUp,
                                            contentDescription = "Move Up"
                                        )
                                    }
                                    IconButton(
                                        onClick = { onReorderMenuItem(item, false) },
                                        enabled = index < currentMenuItems.lastIndex,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .testTag("reorder_down_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = "Move Down"
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                            // Action Toolbar Row: Open Sub-Menu (if Sub-Menu), Move to Sub-Menu, Pin, Hide, Edit, Delete
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (isSubMenu) {
                                        AssistChip(
                                            onClick = { onSelectParentMenu(item.id) },
                                            label = { Text("Edit Sub-Menu ($subItemCount)") },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.FolderOpen,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            modifier = Modifier.testTag("open_submenu_editor_${item.id}")
                                        )
                                    } else {
                                        AssistChip(
                                            onClick = { movingItem = item },
                                            label = { Text("Move") },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.DriveFileMove,
                                                    contentDescription = "Move to Main or Sub-Menu",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            modifier = Modifier.testTag("move_menu_item_${item.id}")
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    // Hide / Unhide Menu Item
                                    IconButton(
                                        onClick = { onToggleMenuItemHidden(item) },
                                        modifier = Modifier.testTag("hide_menu_item_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (item.isHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = if (item.isHidden) "Unhide Item" else "Hide Item",
                                            tint = if (item.isHidden) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // Edit Menu Item
                                    IconButton(
                                        onClick = {
                                            editingItem = item
                                            showAddOrEditDialog = true
                                        },
                                        modifier = Modifier.testTag("edit_menu_item_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit ${item.title}"
                                        )
                                    }

                                    // Delete Menu Item
                                    IconButton(
                                        onClick = { onDeleteMenuItem(item) },
                                        modifier = Modifier.testTag("delete_menu_item_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete ${item.title}",
                                            tint = MaterialTheme.colorScheme.error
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

    // Dialog to Add or Edit an Application Shortcut, System Option, Sub-Menu, or Quick Action
    if (showAddOrEditDialog) {
        AddOrEditMenuItemDialog(
            initialItem = editingItem,
            parentMenuId = selectedParentId,
            parentMenuTitle = activeSubMenuEntity?.title ?: "Main Menu",
            installedApps = installedApps,
            systemOptionPresets = systemOptionPresets,
            onDismiss = { showAddOrEditDialog = false },
            onSaveNew = { pId, title, subtitle, type, target, icon, accent, pinned ->
                onAddMenuItem(pId, title, subtitle, type, target, icon, accent, pinned)
                showAddOrEditDialog = false
            },
            onSaveUpdate = { updated ->
                onUpdateMenuItem(updated)
                showAddOrEditDialog = false
            }
        )
    }

    // Dialog to Move an item between Main Menu and any Sub-Menu
    movingItem?.let { itemToMove ->
        Dialog(onDismissRequest = { movingItem = null }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Move \"${itemToMove.title}\" To:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedButton(
                        onClick = {
                            onMoveItemToMenu(itemToMove, null)
                            movingItem = null
                        },
                        enabled = itemToMove.parentMenuId != null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Main Menu (Root)")
                    }

                    subMenus.filter { it.id != itemToMove.id }.forEach { sub ->
                        OutlinedButton(
                            onClick = {
                                onMoveItemToMenu(itemToMove, sub.id)
                                movingItem = null
                            },
                            enabled = itemToMove.parentMenuId != sub.id,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Sub-Menu: ${sub.title}")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { movingItem = null }) {
                            Text("Cancel")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddOrEditMenuItemDialog(
    initialItem: MenuItemEntity?,
    parentMenuId: Long?,
    parentMenuTitle: String,
    installedApps: List<InstalledAppInfo>,
    systemOptionPresets: List<SystemOptionPreset>,
    onDismiss: () -> Unit,
    onSaveNew: (Long?, String, String, MenuItemType, String, String, Long, Boolean) -> Unit,
    onSaveUpdate: (MenuItemEntity) -> Unit
) {
    var selectedType by remember {
        mutableStateOf(
            initialItem?.let { item ->
                MenuItemType.entries.firstOrNull { it.name == item.itemType }
            } ?: MenuItemType.APP_SHORTCUT
        )
    }
    var title by remember { mutableStateOf(initialItem?.title ?: "") }
    var subtitle by remember { mutableStateOf(initialItem?.subtitle ?: "") }
    var targetAction by remember { mutableStateOf(initialItem?.targetAction ?: "com.android.settings") }
    var iconKey by remember { mutableStateOf(initialItem?.iconKey ?: "APPS") }
    var accentHex by remember { mutableLongStateOf(initialItem?.accentHex ?: 0xFF00E5FF) }
    var isPinnedToDock by remember { mutableStateOf(initialItem?.isPinnedToDock ?: false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (initialItem == null) "Add Item to $parentMenuTitle" else "Edit \"${initialItem.title}\"",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                // 1. Choose Item Type
                Text(
                    text = "ITEM TYPE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MenuItemType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = {
                                selectedType = type
                                if (initialItem == null) {
                                    when (type) {
                                        MenuItemType.APP_SHORTCUT -> {
                                            val firstApp = installedApps.firstOrNull()
                                            title = firstApp?.label ?: "Settings"
                                            subtitle = "Launch ${firstApp?.label ?: "Settings"}"
                                            targetAction = firstApp?.packageName ?: "com.android.settings"
                                            iconKey = "APPS"
                                        }
                                        MenuItemType.SYSTEM_OPTION -> {
                                            val firstSys = systemOptionPresets.first()
                                            title = firstSys.title
                                            subtitle = firstSys.subtitle
                                            targetAction = firstSys.key
                                            iconKey = firstSys.iconKey
                                            accentHex = firstSys.defaultAccentHex
                                        }
                                        MenuItemType.SUB_MENU -> {
                                            title = "Custom Sub-Menu"
                                            subtitle = "Nested shortcuts & system options"
                                            targetAction = "SUB_MENU_CUSTOM"
                                            iconKey = "FOLDER"
                                        }
                                        MenuItemType.QUICK_ACTION -> {
                                            title = "Bulk Renamer Tool"
                                            subtitle = "Simultaneous folder & file rename"
                                            targetAction = "TAB_BULK_RENAME"
                                            iconKey = "CODE"
                                        }
                                    }
                                }
                            },
                            label = { Text(type.label) },
                            modifier = Modifier.testTag("type_chip_${type.name}")
                        )
                    }
                }

                // 2. Quick Preset Picker based on Type
                when (selectedType) {
                    MenuItemType.APP_SHORTCUT -> {
                        Text(
                            text = "PICK INSTALLED APPLICATION:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(installedApps, key = { it.packageName }) { app ->
                                AssistChip(
                                    onClick = {
                                        title = app.label
                                        subtitle = "Launch ${app.label}"
                                        targetAction = app.packageName
                                        iconKey = "APPS"
                                    },
                                    label = { Text(app.label) },
                                    modifier = Modifier.testTag("preset_app_${app.packageName}")
                                )
                            }
                        }
                    }

                    MenuItemType.SYSTEM_OPTION -> {
                        Text(
                            text = "PICK SYSTEM OPTION:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(systemOptionPresets, key = { it.key }) { preset ->
                                AssistChip(
                                    onClick = {
                                        title = preset.title
                                        subtitle = preset.subtitle
                                        targetAction = preset.key
                                        iconKey = preset.iconKey
                                        accentHex = preset.defaultAccentHex
                                    },
                                    label = { Text(preset.title) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = resolveMenuIcon(preset.iconKey),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("preset_sys_${preset.key}")
                                )
                            }
                        }
                    }

                    MenuItemType.QUICK_ACTION -> {
                        val quickTargets = listOf(
                            Triple("TAB_BULK_RENAME", "Bulk File & Folder Renamer", "CODE"),
                            Triple("TAB_THEMES", "Theme & Color Studio", "PALETTE"),
                            Triple("TAB_AI_STUDIO", "Prism AI Wallpaper & Video Studio", "SPARKLES")
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickTargets, key = { it.first }) { (route, label, ic) ->
                                AssistChip(
                                    onClick = {
                                        title = label
                                        subtitle = "Open $label"
                                        targetAction = route
                                        iconKey = ic
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    MenuItemType.SUB_MENU -> {
                        Text(
                            text = "Creates a nested Sub-Menu folder. Once created, tap \"Edit Sub-Menu\" to add shortcuts and system options inside it.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 3. Title & Subtitle Fields
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Menu Item Title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_dialog_title_input")
                )

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle / Description") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_dialog_subtitle_input")
                )

                // 4. Icon Symbol Picker
                Text(
                    text = "ICON SYMBOL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IconKeyOptions, key = { it.first }) { (key, label) ->
                        val isSelected = iconKey == key
                        FilterChip(
                            selected = isSelected,
                            onClick = { iconKey = key },
                            label = { Text(label) },
                            leadingIcon = {
                                Icon(
                                    imageVector = resolveMenuIcon(key),
                                    contentDescription = label,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }

                // 5. Accent Color Swatches
                Text(
                    text = "ACCENT COLOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AccentSwatchPalette, key = { it.first }) { (_, hex) ->
                        val c = Color(hex)
                        val selected = accentHex == hex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else Color.Black.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                                .clickable { accentHex = hex }
                        )
                    }
                }

                // 6. Pin to Launcher Dock Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pin to Home Bottom Dock",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Switch(
                        checked = isPinnedToDock,
                        onCheckedChange = { isPinnedToDock = it }
                    )
                }

                // 7. Save / Cancel Buttons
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
                            val finalTitle = title.trim().ifEmpty { "Untitled Shortcut" }
                            val finalSubtitle = subtitle.trim().ifEmpty { selectedType.label }
                            if (initialItem == null) {
                                onSaveNew(
                                    parentMenuId,
                                    finalTitle,
                                    finalSubtitle,
                                    selectedType,
                                    targetAction,
                                    iconKey,
                                    accentHex,
                                    isPinnedToDock
                                )
                            } else {
                                onSaveUpdate(
                                    initialItem.copy(
                                        title = finalTitle,
                                        subtitle = finalSubtitle,
                                        itemType = selectedType.name,
                                        targetAction = targetAction,
                                        iconKey = iconKey,
                                        accentHex = accentHex,
                                        isPinnedToDock = isPinnedToDock
                                    )
                                )
                            }
                        },
                        modifier = Modifier.testTag("save_menu_item_dialog_button")
                    ) {
                        Text(if (initialItem == null) "Add Item" else "Save Changes")
                    }
                }
            }
        }
    }
}
