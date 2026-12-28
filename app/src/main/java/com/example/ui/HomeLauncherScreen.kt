package com.example.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HiddenAppEntity
import com.example.data.InstalledAppInfo
import com.example.data.MenuItemEntity
import com.example.data.MenuItemType
import com.example.data.ResizableWidgetEntity
import com.example.data.ThemeProfileEntity
import com.example.data.WorkspaceFileItem
import com.example.viewmodel.FastAiUiState
import com.example.viewmodel.LauncherDestination
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeLauncherScreen(
    menuItems: List<MenuItemEntity>,
    hiddenApps: List<HiddenAppEntity>,
    widgets: List<ResizableWidgetEntity>,
    installedApps: List<InstalledAppInfo>,
    workspaceItems: List<WorkspaceFileItem>,
    activeTheme: ThemeProfileEntity?,
    activeSubMenuId: Long?,
    isResizeModeActive: Boolean,
    searchQuery: String,
    customWallpaper: Bitmap?,
    fastAiState: FastAiUiState,
    defaultHomeStatus: com.example.data.DefaultHomeStatus,
    onOpenDefaultLauncherSetup: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleResizeMode: () -> Unit,
    onOpenHiddenVault: () -> Unit,
    onOpenSubMenu: (Long?) -> Unit,
    onMenuItemClick: (MenuItemEntity) -> Unit,
    onEditMenuInEditor: (Long?) -> Unit,
    onLaunchInstalledApp: (InstalledAppInfo) -> Unit,
    onHideInstalledApp: (InstalledAppInfo) -> Unit,
    onLaunchSystemOption: (String) -> Unit,
    onUpdateWidgetSizing: (ResizableWidgetEntity, Int, Int, Int, Float) -> Unit,
    onReorderWidget: (ResizableWidgetEntity, Boolean) -> Unit,
    onNavigateTab: (LauncherDestination) -> Unit,
    onRunFastAi: (String) -> Unit
) {
    val visibleMenuItems = remember(menuItems) { menuItems.filter { !it.isHidden } }
    val hiddenMenuItemsCount = remember(menuItems) { menuItems.count { it.isHidden } }
    val hiddenPkgSet = remember(hiddenApps) { hiddenApps.map { it.packageName }.toSet() }

    val visibleInstalledApps = remember(installedApps, hiddenPkgSet, searchQuery) {
        installedApps.filter { app ->
            app.packageName !in hiddenPkgSet &&
                (searchQuery.isBlank() ||
                    app.label.contains(searchQuery, ignoreCase = true) ||
                    app.packageName.contains(searchQuery, ignoreCase = true))
        }
    }

    val pinnedDockItems = remember(visibleMenuItems) {
        visibleMenuItems.filter { it.isPinnedToDock }.sortedBy { it.sortOrder }.take(5)
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val backgroundColor = MaterialTheme.colorScheme.background

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Live Procedural Prism Aurora or AI Custom Wallpaper
        if (customWallpaper != null) {
            Image(
                bitmap = customWallpaper.asImageBitmap(),
                contentDescription = "Custom AI Launcher Wallpaper",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor.copy(alpha = 0.52f))
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = backgroundColor)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                    radius = size.width * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(secondaryColor.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.48f),
                        radius = size.width * 0.7f
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.48f),
                    radius = size.width * 0.7f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tertiaryColor.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.75f, size.height * 0.85f),
                        radius = size.width * 0.55f
                    ),
                    center = Offset(size.width * 0.75f, size.height * 0.85f),
                    radius = size.width * 0.55f
                )
            }
        }

        // 2. Main Scrollable Bento Workspace + App Drawer + Pinned Dock
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Launcher Control Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(primaryColor, secondaryColor)
                                )
                            )
                            .clickable { onOpenDefaultLauncherSetup() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Prism System Launcher",
                            tint = Color(0xFF050811),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.clickable { onOpenDefaultLauncherSetup() }
                    ) {
                        Text(
                            text = "PRISM OS",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (defaultHomeStatus.isPrismDefaultHome) {
                                "Default System Home • ${activeTheme?.name ?: "Prism"}"
                            } else {
                                "Tap to Set as Default Home"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryColor
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Default System Home Button
                    AssistChip(
                        onClick = onOpenDefaultLauncherSetup,
                        label = {
                            Text(
                                text = if (defaultHomeStatus.isPrismDefaultHome) "Default Home" else "Set Default",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Default System Launcher",
                                modifier = Modifier.size(15.dp),
                                tint = if (defaultHomeStatus.isPrismDefaultHome) primaryColor else MaterialTheme.colorScheme.secondary
                            )
                        },
                        modifier = Modifier.testTag("home_default_launcher_chip")
                    )

                    // Hidden Apps Vault Stealth Button
                    AssistChip(
                        onClick = onOpenHiddenVault,
                        label = {
                            Text(
                                text = "Vault (${hiddenApps.size + hiddenMenuItemsCount})",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.VisibilityOff,
                                contentDescription = "Hidden Apps Vault",
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        modifier = Modifier.testTag("home_open_vault_button")
                    )

                    // Toggle Resizable Widget Mode
                    FilledTonalIconButton(
                        onClick = onToggleResizeMode,
                        modifier = Modifier.testTag("home_toggle_resize_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AspectRatio,
                            contentDescription = "Toggle Resize Widgets Mode",
                            tint = if (isResizeModeActive) primaryColor else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Jump to Menu Editor
                    FilledTonalIconButton(
                        onClick = { onEditMenuInEditor(activeSubMenuId) },
                        modifier = Modifier.testTag("home_open_menu_editor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Menus"
                        )
                    }
                }
            }

            // Omni Search + Low-Latency AI Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search apps, menus, or ask Fast AI…") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(
                            onClick = { onRunFastAi(searchQuery) },
                            modifier = Modifier.testTag("omni_fast_ai_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Ask Low-Latency AI",
                                tint = primaryColor
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape((activeTheme?.globalCornerRadiusDp ?: 20).dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("launcher_omni_search_input")
            )

            // Low-Latency AI Streaming Response Card (if triggered from search bar)
            AnimatedVisibility(visible = fastAiState !is FastAiUiState.Idle) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = primaryColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "LOW-LATENCY FLASH-LITE AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primaryColor
                                )
                            }
                            if (fastAiState is FastAiUiState.Success) {
                                Text(
                                    text = "${fastAiState.latencyMs} ms",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        when (fastAiState) {
                            is FastAiUiState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text("Streaming low-latency response…", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            is FastAiUiState.Streaming -> {
                                Text(fastAiState.partialText, style = MaterialTheme.typography.bodyMedium)
                            }
                            is FastAiUiState.Success -> {
                                Text(fastAiState.text, style = MaterialTheme.typography.bodyMedium)
                            }
                            is FastAiUiState.Error -> {
                                Text(
                                    text = fastAiState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            FastAiUiState.Idle -> Unit
                        }
                    }
                }
            }

            // Resize Mode Banner
            AnimatedVisibility(visible = isResizeModeActive) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = primaryColor.copy(alpha = 0.18f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Resize Mode Active: Adjust widget span, height, corners & order",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(onClick = onToggleResizeMode) {
                            Text("Done")
                        }
                    }
                }
            }

            // Main Scrollable Workspace Content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Render Resizable Widgets in a flexible 2-column Bento layout
                item {
                    ResizableBentoGrid(
                        widgets = widgets.filter { it.isVisible },
                        menuItems = visibleMenuItems,
                        workspaceItems = workspaceItems,
                        activeSubMenuId = activeSubMenuId,
                        isResizeModeActive = isResizeModeActive,
                        onOpenSubMenu = onOpenSubMenu,
                        onMenuItemClick = onMenuItemClick,
                        onEditMenuInEditor = onEditMenuInEditor,
                        onLaunchSystemOption = onLaunchSystemOption,
                        onNavigateTab = onNavigateTab,
                        onUpdateWidgetSizing = onUpdateWidgetSizing,
                        onReorderWidget = onReorderWidget
                    )
                }

                // Installed Applications Drawer Section
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "INSTALLED APPLICATIONS (${visibleInstalledApps.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = primaryColor
                            )
                            Text(
                                text = "Tap to launch • Tap eye icon to hide app in Vault",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = onOpenDefaultLauncherSetup,
                            modifier = Modifier.testTag("set_default_home_button")
                        ) {
                            Text(if (defaultHomeStatus.isPrismDefaultHome) "Default Active" else "Set Default Home")
                        }
                    }
                }

                item {
                    val cols = (activeTheme?.gridColumns ?: 4).coerceIn(3, 6)
                    val iconScale = (activeTheme?.iconScale ?: 1.0f).coerceIn(0.85f, 1.35f)
                    val chunkedApps = remember(visibleInstalledApps, cols) {
                        visibleInstalledApps.chunked(cols)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        chunkedApps.forEach { rowApps ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowApps.forEach { app ->
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onLaunchInstalledApp(app) }
                                            .testTag("app_drawer_item_${app.packageName}"),
                                        shape = RoundedCornerShape((activeTheme?.globalCornerRadiusDp ?: 20).dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface.copy(
                                                alpha = activeTheme?.cardGlassAlpha ?: 0.84f
                                            )
                                        )
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            IconButton(
                                                onClick = { onHideInstalledApp(app) },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(28.dp)
                                                    .testTag("hide_app_btn_${app.packageName}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.VisibilityOff,
                                                    contentDescription = "Hide ${app.label}",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size((42 * iconScale).dp)
                                                        .clip(RoundedCornerShape((12 * iconScale).dp))
                                                        .background(
                                                            Brush.linearGradient(
                                                                listOf(
                                                                    primaryColor.copy(alpha = 0.28f),
                                                                    secondaryColor.copy(alpha = 0.28f)
                                                                )
                                                            )
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = app.label.take(2).uppercase(Locale.getDefault()),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = primaryColor
                                                    )
                                                }
                                                Text(
                                                    text = app.label,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                                repeat(cols - rowApps.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Pinned Quick-Launch Dock at Bottom of Home Screen
            if (pinnedDockItems.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    tonalElevation = 6.dp
                ) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(pinnedDockItems, key = { it.id }) { dockItem ->
                            val itemColor = Color(dockItem.accentHex)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onMenuItemClick(dockItem) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("dock_item_${dockItem.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(itemColor.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = resolveMenuIcon(dockItem.iconKey),
                                        contentDescription = dockItem.title,
                                        tint = itemColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = dockItem.title.split(" ").firstOrNull() ?: dockItem.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResizableBentoGrid(
    widgets: List<ResizableWidgetEntity>,
    menuItems: List<MenuItemEntity>,
    workspaceItems: List<WorkspaceFileItem>,
    activeSubMenuId: Long?,
    isResizeModeActive: Boolean,
    onOpenSubMenu: (Long?) -> Unit,
    onMenuItemClick: (MenuItemEntity) -> Unit,
    onEditMenuInEditor: (Long?) -> Unit,
    onLaunchSystemOption: (String) -> Unit,
    onNavigateTab: (LauncherDestination) -> Unit,
    onUpdateWidgetSizing: (ResizableWidgetEntity, Int, Int, Int, Float) -> Unit,
    onReorderWidget: (ResizableWidgetEntity, Boolean) -> Unit
) {
    // Group consecutive 1-column widgets into side-by-side pairs, while 2-column widgets take a full row
    val rows = remember(widgets) {
        val list = mutableListOf<List<ResizableWidgetEntity>>()
        var pendingSingle: ResizableWidgetEntity? = null
        for (w in widgets) {
            if (w.colSpan >= 2) {
                if (pendingSingle != null) {
                    list.add(listOf(pendingSingle))
                    pendingSingle = null
                }
                list.add(listOf(w))
            } else {
                if (pendingSingle == null) {
                    pendingSingle = w
                } else {
                    list.add(listOf(pendingSingle, w))
                    pendingSingle = null
                }
            }
        }
        if (pendingSingle != null) {
            list.add(listOf(pendingSingle))
        }
        list
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { rowWidgets ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowWidgets.forEach { widget ->
                    ResizableBentoWidgetCard(
                        widget = widget,
                        menuItems = menuItems,
                        workspaceItems = workspaceItems,
                        activeSubMenuId = activeSubMenuId,
                        isResizeModeActive = isResizeModeActive,
                        onOpenSubMenu = onOpenSubMenu,
                        onMenuItemClick = onMenuItemClick,
                        onEditMenuInEditor = onEditMenuInEditor,
                        onLaunchSystemOption = onLaunchSystemOption,
                        onNavigateTab = onNavigateTab,
                        onUpdateWidgetSizing = onUpdateWidgetSizing,
                        onReorderWidget = onReorderWidget,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ResizableBentoWidgetCard(
    widget: ResizableWidgetEntity,
    menuItems: List<MenuItemEntity>,
    workspaceItems: List<WorkspaceFileItem>,
    activeSubMenuId: Long?,
    isResizeModeActive: Boolean,
    onOpenSubMenu: (Long?) -> Unit,
    onMenuItemClick: (MenuItemEntity) -> Unit,
    onEditMenuInEditor: (Long?) -> Unit,
    onLaunchSystemOption: (String) -> Unit,
    onNavigateTab: (LauncherDestination) -> Unit,
    onUpdateWidgetSizing: (ResizableWidgetEntity, Int, Int, Int, Float) -> Unit,
    onReorderWidget: (ResizableWidgetEntity, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(widget.accentHex)
    val shape = RoundedCornerShape(widget.cornerRadiusDp.dp)

    Card(
        modifier = modifier
            .then(
                if (isResizeModeActive) {
                    Modifier.border(1.5.dp, accent, shape)
                } else {
                    Modifier.border(1.dp, accent.copy(alpha = 0.25f), shape)
                }
            )
            .testTag("bento_widget_${widget.widgetType}"),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = widget.glassAlpha)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Interactive Resize Controls Header when Resize Mode is active
            if (isResizeModeActive) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.72f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${widget.title} (${if (widget.colSpan == 2) "Full Width" else "Half Width"} • ${widget.heightDp}dp)",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                        Row {
                            IconButton(
                                onClick = { onReorderWidget(widget, true) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Widget Up")
                            }
                            IconButton(
                                onClick = { onReorderWidget(widget, false) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Widget Down")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = {
                                val nextSpan = if (widget.colSpan == 2) 1 else 2
                                onUpdateWidgetSizing(widget, nextSpan, widget.heightDp, widget.cornerRadiusDp, widget.glassAlpha)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("toggle_span_${widget.widgetType}")
                        ) {
                            Text(if (widget.colSpan == 2) "Span: 2 Col" else "Span: 1 Col", style = MaterialTheme.typography.labelSmall)
                        }

                        FilledTonalButton(
                            onClick = {
                                onUpdateWidgetSizing(widget, widget.colSpan, (widget.heightDp - 24).coerceAtLeast(110), widget.cornerRadiusDp, widget.glassAlpha)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("-Height", style = MaterialTheme.typography.labelSmall)
                        }

                        FilledTonalButton(
                            onClick = {
                                onUpdateWidgetSizing(widget, widget.colSpan, (widget.heightDp + 24).coerceAtMost(360), widget.cornerRadiusDp, widget.glassAlpha)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("+Height", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Radius ${widget.cornerRadiusDp}dp", style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = widget.cornerRadiusDp.toFloat(),
                            onValueChange = { r ->
                                onUpdateWidgetSizing(widget, widget.colSpan, widget.heightDp, r.toInt(), widget.glassAlpha)
                            },
                            valueRange = 0f..36f,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Widget Content based on widgetType
            when (widget.widgetType) {
                "CLOCK_TELEMETRY" -> {
                    val timeStr = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
                    val dateStr = remember { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date()) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = timeStr,
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = dateStr.uppercase(Locale.getDefault()),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AssistChip(
                                onClick = { onNavigateTab(LauncherDestination.THEMES) },
                                label = { Text("Theme Studio") },
                                leadingIcon = {
                                    Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                            AssistChip(
                                onClick = { onNavigateTab(LauncherDestination.AI_STUDIO) },
                                label = { Text("AI Wallpaper") },
                                leadingIcon = {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                        }
                    }
                }

                "MAIN_MENU_HUB" -> {
                    val activeSubMenu = remember(menuItems, activeSubMenuId) {
                        menuItems.firstOrNull { it.id == activeSubMenuId }
                    }
                    val displayedItems = remember(menuItems, activeSubMenuId) {
                        menuItems.filter { it.parentMenuId == activeSubMenuId }
                            .sortedWith(compareBy({ it.sortOrder }, { it.id }))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (activeSubMenu != null) {
                                IconButton(
                                    onClick = { onOpenSubMenu(null) },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("home_submenu_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back to Main Menu",
                                        tint = accent
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = activeSubMenu?.title?.uppercase(Locale.getDefault()) ?: "SYSTEM MAIN MENU",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                                Text(
                                    text = activeSubMenu?.subtitle
                                        ?: "Tap a Sub-Menu to expand or tap Edit to customize",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = { onEditMenuInEditor(activeSubMenuId) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("widget_edit_menu_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Menu", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (displayedItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Button(onClick = { onEditMenuInEditor(activeSubMenuId) }) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Shortcuts or System Options")
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            displayedItems.forEach { item ->
                                val itemAccent = Color(item.accentHex)
                                val isSubMenu = item.itemType == MenuItemType.SUB_MENU.name
                                val childCount = remember(menuItems, item.id) {
                                    menuItems.count { it.parentMenuId == item.id }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
                                        .clickable { onMenuItemClick(item) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("home_menu_item_${item.id}"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(itemAccent.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = resolveMenuIcon(item.iconKey),
                                                contentDescription = item.title,
                                                tint = itemAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = item.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                if (isSubMenu) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = itemAccent.copy(alpha = 0.22f)
                                                    ) {
                                                        Text(
                                                            text = "$childCount items",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = itemAccent,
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
                                        }
                                    }

                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = if (isSubMenu) itemAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                "QUICK_SYSTEM_TILES" -> {
                    Text(
                        text = "SYSTEM CONTROLS",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickSystemTileButton(
                                label = "Wi-Fi",
                                iconKey = "WIFI",
                                accent = Color(0xFF00E5FF),
                                onClick = { onLaunchSystemOption("WIFI_SETTINGS") },
                                modifier = Modifier.weight(1f)
                            )
                            QuickSystemTileButton(
                                label = "Bluetooth",
                                iconKey = "BLUETOOTH",
                                accent = Color(0xFF7C4DFF),
                                onClick = { onLaunchSystemOption("BLUETOOTH_SETTINGS") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickSystemTileButton(
                                label = "Display",
                                iconKey = "BRIGHTNESS",
                                accent = Color(0xFFFFB300),
                                onClick = { onLaunchSystemOption("DISPLAY_SETTINGS") },
                                modifier = Modifier.weight(1f)
                            )
                            QuickSystemTileButton(
                                label = "Battery",
                                iconKey = "BATTERY",
                                accent = Color(0xFF00E676),
                                onClick = { onLaunchSystemOption("BATTERY_SETTINGS") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                "STORAGE_RENAMER" -> {
                    val folderCount = workspaceItems.count { it.isDirectory }
                    val fileCount = workspaceItems.count { !it.isDirectory }
                    Text(
                        text = "BULK RENAMER",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Text(
                        text = "$folderCount Folders • $fileCount Files Ready",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Simultaneous batch regex, numbering & case transform",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalButton(
                        onClick = { onNavigateTab(LauncherDestination.BULK_RENAME) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("widget_open_bulk_rename_button")
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Batch Rename")
                    }
                }

                "AI_STUDIO_BAR" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PRISM AI CREATIVE SUITE",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                            Text(
                                text = "1K/2K/4K Wallpapers, Photo-to-Video (16:9 & 9:16) & Image Editor",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { onNavigateTab(LauncherDestination.AI_STUDIO) },
                            modifier = Modifier.testTag("widget_open_ai_studio_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Studio")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSystemTileButton(
    label: String,
    iconKey: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.16f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = resolveMenuIcon(iconKey),
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
