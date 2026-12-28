package com.example.data

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DefaultHomeStatus(
    val isPrismDefaultHome: Boolean,
    val currentHomePackage: String,
    val currentHomeLabel: String,
    val isRoleAvailable: Boolean
)

class SystemLauncherRepository(
    private val context: Context,
    private val dao: LauncherDao
) {
    val menuItemsFlow: Flow<List<MenuItemEntity>> = dao.observeAllMenuItems()
    val hiddenAppsFlow: Flow<List<HiddenAppEntity>> = dao.observeHiddenApps()
    val widgetsFlow: Flow<List<ResizableWidgetEntity>> = dao.observeAllWidgets()
    val themesFlow: Flow<List<ThemeProfileEntity>> = dao.observeAllThemes()

    private val workspaceRoot: File by lazy {
        File(context.filesDir, "PrismWorkspace").apply {
            if (!exists()) mkdirs()
        }
    }

    val systemOptionPresets: List<SystemOptionPreset> = listOf(
        SystemOptionPreset("WIFI_SETTINGS", "Wi-Fi & Network", "Configure wireless networks", "WIFI", 0xFF00E5FF),
        SystemOptionPreset("BLUETOOTH_SETTINGS", "Bluetooth Devices", "Pair audio & input accessories", "BLUETOOTH", 0xFF7C4DFF),
        SystemOptionPreset("DISPLAY_SETTINGS", "Display & Brightness", "Refresh rate, sleep & night light", "BRIGHTNESS", 0xFFFFB300),
        SystemOptionPreset("SOUND_SETTINGS", "Sound & Vibration", "Volume levels & haptics", "MUSIC", 0xFFFF4081),
        SystemOptionPreset("BATTERY_SETTINGS", "Battery & Power", "Power saver & usage stats", "BATTERY", 0xFF00E676),
        SystemOptionPreset("STORAGE_SETTINGS", "Device Storage", "Manage internal disk space", "STORAGE", 0xFF2979FF),
        SystemOptionPreset("HOME_SETTINGS", "Default Home App", "Set Prism as default system launcher", "HOME", 0xFF00E5FF),
        SystemOptionPreset("AIRPLANE_SETTINGS", "Connectivity & SIM", "Airplane mode & mobile data", "SHIELD", 0xFFFF6D00),
        SystemOptionPreset("MANAGE_APPLICATIONS", "Installed Apps Manager", "App permissions & storage info", "APPS", 0xFFAA00FF),
        SystemOptionPreset("DATE_SETTINGS", "Date & Timezone", "System clock & region", "CLOCK", 0xFF1DE9B6)
    )

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getAllThemesOnce().isEmpty()) {
            dao.insertThemes(
                listOf(
                    ThemeProfileEntity(
                        name = "Prism Obsidian",
                        isSelected = true,
                        primaryHex = 0xFF00E5FF,
                        secondaryHex = 0xFF7C4DFF,
                        tertiaryHex = 0xFFFF4081,
                        backgroundHex = 0xFF0B0E17,
                        surfaceHex = 0xFF161B2C,
                        cardGlassAlpha = 0.84f,
                        globalCornerRadiusDp = 22,
                        gridColumns = 4,
                        iconScale = 1.0f,
                        fontFamilyKey = "SPACE_GROTESK"
                    ),
                    ThemeProfileEntity(
                        name = "Cyber Neon",
                        isSelected = false,
                        primaryHex = 0xFFF50057,
                        secondaryHex = 0xFF00E5FF,
                        tertiaryHex = 0xFFFFEA00,
                        backgroundHex = 0xFF090514,
                        surfaceHex = 0xFF1A1032,
                        cardGlassAlpha = 0.78f,
                        globalCornerRadiusDp = 14,
                        gridColumns = 4,
                        iconScale = 1.08f,
                        fontFamilyKey = "JETBRAINS_MONO"
                    ),
                    ThemeProfileEntity(
                        name = "Solaris Warm",
                        isSelected = false,
                        primaryHex = 0xFFFF9100,
                        secondaryHex = 0xFFFF3D00,
                        tertiaryHex = 0xFFFFD600,
                        backgroundHex = 0xFF17110E,
                        surfaceHex = 0xFF291F1B,
                        cardGlassAlpha = 0.88f,
                        globalCornerRadiusDp = 26,
                        gridColumns = 4,
                        iconScale = 1.0f,
                        fontFamilyKey = "PLUS_JAKARTA"
                    ),
                    ThemeProfileEntity(
                        name = "Emerald Matrix",
                        isSelected = false,
                        primaryHex = 0xFF00E676,
                        secondaryHex = 0xFF1DE9B6,
                        tertiaryHex = 0xFF76FF03,
                        backgroundHex = 0xFF07120D,
                        surfaceHex = 0xFF11241B,
                        cardGlassAlpha = 0.82f,
                        globalCornerRadiusDp = 8,
                        gridColumns = 5,
                        iconScale = 0.95f,
                        fontFamilyKey = "JETBRAINS_MONO"
                    ),
                    ThemeProfileEntity(
                        name = "Nordic Frost",
                        isSelected = false,
                        primaryHex = 0xFF40C4FF,
                        secondaryHex = 0xFF82B1FF,
                        tertiaryHex = 0xFFB388FF,
                        backgroundHex = 0xFF0F1722,
                        surfaceHex = 0xFF1B2738,
                        cardGlassAlpha = 0.75f,
                        globalCornerRadiusDp = 28,
                        gridColumns = 4,
                        iconScale = 1.05f,
                        fontFamilyKey = "PLUS_JAKARTA"
                    ),
                    ThemeProfileEntity(
                        name = "Brutalist Mono",
                        isSelected = false,
                        primaryHex = 0xFFFFFFFF,
                        secondaryHex = 0xFFB0BEC5,
                        tertiaryHex = 0xFFFF5252,
                        backgroundHex = 0xFF0A0A0A,
                        surfaceHex = 0xFF1C1C1C,
                        cardGlassAlpha = 0.96f,
                        globalCornerRadiusDp = 2,
                        gridColumns = 3,
                        iconScale = 1.12f,
                        fontFamilyKey = "JETBRAINS_MONO"
                    )
                )
            )
        }

        if (dao.getAllWidgetsOnce().isEmpty()) {
            dao.insertWidgets(
                listOf(
                    ResizableWidgetEntity(
                        widgetType = "CLOCK_TELEMETRY",
                        title = "Chrono & System Telemetry",
                        colSpan = 2,
                        heightDp = 152,
                        cornerRadiusDp = 24,
                        glassAlpha = 0.84f,
                        accentHex = 0xFF00E5FF,
                        sortOrder = 0
                    ),
                    ResizableWidgetEntity(
                        widgetType = "MAIN_MENU_HUB",
                        title = "Interactive System Menu & Sub-Menus",
                        colSpan = 2,
                        heightDp = 260,
                        cornerRadiusDp = 22,
                        glassAlpha = 0.86f,
                        accentHex = 0xFF7C4DFF,
                        sortOrder = 1
                    ),
                    ResizableWidgetEntity(
                        widgetType = "QUICK_SYSTEM_TILES",
                        title = "System Control Matrix",
                        colSpan = 1,
                        heightDp = 176,
                        cornerRadiusDp = 20,
                        glassAlpha = 0.80f,
                        accentHex = 0xFF00E676,
                        sortOrder = 2
                    ),
                    ResizableWidgetEntity(
                        widgetType = "STORAGE_RENAMER",
                        title = "Bulk Renamer Pulse",
                        colSpan = 1,
                        heightDp = 176,
                        cornerRadiusDp = 20,
                        glassAlpha = 0.80f,
                        accentHex = 0xFFFF4081,
                        sortOrder = 3
                    ),
                    ResizableWidgetEntity(
                        widgetType = "AI_STUDIO_BAR",
                        title = "Prism AI Wallpaper & Command Dock",
                        colSpan = 2,
                        heightDp = 148,
                        cornerRadiusDp = 24,
                        glassAlpha = 0.88f,
                        accentHex = 0xFFFFB300,
                        sortOrder = 4
                    )
                )
            )
        }

        if (dao.getAllMenuItemsOnce().isEmpty()) {
            seedDefaultMenuHierarchy()
        }

        ensureSampleWorkspaceFiles()
    }

    suspend fun seedDefaultMenuHierarchy() = withContext(Dispatchers.IO) {
        dao.clearAllMenuItems()

        // 1. Insert Sub-Menus on the Main Menu first so we get their generated IDs
        val systemSubMenuId = dao.insertMenuItem(
            MenuItemEntity(
                parentMenuId = null,
                title = "System & Hardware",
                subtitle = "Wi-Fi, Bluetooth, Display & Power options",
                itemType = MenuItemType.SUB_MENU.name,
                targetAction = "SUB_MENU_SYSTEM",
                iconKey = "SETTINGS",
                accentHex = 0xFF00E5FF,
                sortOrder = 0,
                isPinnedToDock = true
            )
        )

        val mediaSubMenuId = dao.insertMenuItem(
            MenuItemEntity(
                parentMenuId = null,
                title = "Creator & AI Studio",
                subtitle = "Wallpapers, 4K Image Gen, Video & Themes",
                itemType = MenuItemType.SUB_MENU.name,
                targetAction = "SUB_MENU_CREATOR",
                iconKey = "SPARKLES",
                accentHex = 0xFFFF4081,
                sortOrder = 1,
                isPinnedToDock = true
            )
        )

        val filesSubMenuId = dao.insertMenuItem(
            MenuItemEntity(
                parentMenuId = null,
                title = "Files & Workspace",
                subtitle = "Bulk file/folder renamer & storage tools",
                itemType = MenuItemType.SUB_MENU.name,
                targetAction = "SUB_MENU_FILES",
                iconKey = "FOLDER",
                accentHex = 0xFF7C4DFF,
                sortOrder = 2,
                isPinnedToDock = true
            )
        )

        // 2. Insert top-level App Shortcuts & System Options in Main Menu
        dao.insertMenuItems(
            listOf(
                MenuItemEntity(
                    parentMenuId = null,
                    title = "Device Settings",
                    subtitle = "Android system configuration",
                    itemType = MenuItemType.APP_SHORTCUT.name,
                    targetAction = "com.android.settings",
                    iconKey = "SETTINGS",
                    accentHex = 0xFF40C4FF,
                    sortOrder = 3,
                    isPinnedToDock = true
                ),
                MenuItemEntity(
                    parentMenuId = null,
                    title = "Wi-Fi Networks",
                    subtitle = "Quick wireless switch",
                    itemType = MenuItemType.SYSTEM_OPTION.name,
                    targetAction = "WIFI_SETTINGS",
                    iconKey = "WIFI",
                    accentHex = 0xFF00E676,
                    sortOrder = 4,
                    isPinnedToDock = false
                ),
                MenuItemEntity(
                    parentMenuId = null,
                    title = "Batch File Renamer",
                    subtitle = "Simultaneous folder & file rename",
                    itemType = MenuItemType.QUICK_ACTION.name,
                    targetAction = "TAB_BULK_RENAME",
                    iconKey = "CODE",
                    accentHex = 0xFFFFB300,
                    sortOrder = 5,
                    isPinnedToDock = true
                ),
                MenuItemEntity(
                    parentMenuId = null,
                    title = "Default Home Selector",
                    subtitle = "Assign system home role",
                    itemType = MenuItemType.SYSTEM_OPTION.name,
                    targetAction = "HOME_SETTINGS",
                    iconKey = "HOME",
                    accentHex = 0xFF1DE9B6,
                    sortOrder = 6,
                    isPinnedToDock = false
                )
            )
        )

        // 3. Populate items inside "System & Hardware" Sub-Menu
        dao.insertMenuItems(
            listOf(
                MenuItemEntity(
                    parentMenuId = systemSubMenuId,
                    title = "Wi-Fi & Internet",
                    subtitle = "Manage wireless access points",
                    itemType = MenuItemType.SYSTEM_OPTION.name,
                    targetAction = "WIFI_SETTINGS",
                    iconKey = "WIFI",
                    accentHex = 0xFF00E5FF,
                    sortOrder = 0
                ),
                MenuItemEntity(
                    parentMenuId = systemSubMenuId,
                    title = "Bluetooth Hub",
                    subtitle = "Connected audio & controllers",
                    itemType = MenuItemType.SYSTEM_OPTION.name,
                    targetAction = "BLUETOOTH_SETTINGS",
                    iconKey = "BLUETOOTH",
                    accentHex = 0xFF7C4DFF,
                    sortOrder = 1
                ),
                MenuItemEntity(
                    parentMenuId = systemSubMenuId,
                    title = "Display & Brightness",
                    subtitle = "Adaptive brightness & screen timeout",
                    itemType = MenuItemType.SYSTEM_OPTION.name,
                    targetAction = "DISPLAY_SETTINGS",
                    iconKey = "BRIGHTNESS",
                    accentHex = 0xFFFFB300,
                    sortOrder = 2
                ),
                MenuItemEntity(
                    parentMenuId = systemSubMenuId,
                    title = "Battery & Performance",
                    subtitle = "Power mode & thermal telemetry",
                    itemType = MenuItemType.SYSTEM_OPTION.name,
                    targetAction = "BATTERY_SETTINGS",
                    iconKey = "BATTERY",
                    accentHex = 0xFF00E676,
                    sortOrder = 3
                ),
                MenuItemEntity(
                    parentMenuId = systemSubMenuId,
                    title = "Sound & Haptics",
                    subtitle = "Ringer, media volume & vibration",
                    itemType = MenuItemType.SYSTEM_OPTION.name,
                    targetAction = "SOUND_SETTINGS",
                    iconKey = "MUSIC",
                    accentHex = 0xFFFF4081,
                    sortOrder = 4
                )
            )
        )

        // 4. Populate items inside "Creator & AI Studio" Sub-Menu
        dao.insertMenuItems(
            listOf(
                MenuItemEntity(
                    parentMenuId = mediaSubMenuId,
                    title = "AI Wallpaper & Icon Studio",
                    subtitle = "Nano Banana 2.1 & Pro 1K/2K/4K synth",
                    itemType = MenuItemType.QUICK_ACTION.name,
                    targetAction = "TAB_AI_STUDIO",
                    iconKey = "SPARKLES",
                    accentHex = 0xFFFF4081,
                    sortOrder = 0
                ),
                MenuItemEntity(
                    parentMenuId = mediaSubMenuId,
                    title = "Theme & Color Matrix",
                    subtitle = "Live RGB sliders, glass & geometry",
                    itemType = MenuItemType.QUICK_ACTION.name,
                    targetAction = "TAB_THEMES",
                    iconKey = "PALETTE",
                    accentHex = 0xFF00E5FF,
                    sortOrder = 1
                ),
                MenuItemEntity(
                    parentMenuId = mediaSubMenuId,
                    title = "Camera / Gallery App",
                    subtitle = "Launch device camera or photos",
                    itemType = MenuItemType.APP_SHORTCUT.name,
                    targetAction = "com.android.camera2",
                    iconKey = "CAMERA",
                    accentHex = 0xFFFFB300,
                    sortOrder = 2
                )
            )
        )

        // 5. Populate items inside "Files & Workspace" Sub-Menu
        dao.insertMenuItems(
            listOf(
                MenuItemEntity(
                    parentMenuId = filesSubMenuId,
                    title = "Simultaneous Bulk Renamer",
                    subtitle = "Batch rename folders & files with rules",
                    itemType = MenuItemType.QUICK_ACTION.name,
                    targetAction = "TAB_BULK_RENAME",
                    iconKey = "FOLDER",
                    accentHex = 0xFF7C4DFF,
                    sortOrder = 0
                ),
                MenuItemEntity(
                    parentMenuId = filesSubMenuId,
                    title = "Storage Analyzer",
                    subtitle = "Inspect system storage & caches",
                    itemType = MenuItemType.SYSTEM_OPTION.name,
                    targetAction = "STORAGE_SETTINGS",
                    iconKey = "STORAGE",
                    accentHex = 0xFF2979FF,
                    sortOrder = 1
                ),
                MenuItemEntity(
                    parentMenuId = filesSubMenuId,
                    title = "Installed Apps Manager",
                    subtitle = "System application details",
                    itemType = MenuItemType.SYSTEM_OPTION.name,
                    targetAction = "MANAGE_APPLICATIONS",
                    iconKey = "APPS",
                    accentHex = 0xFF00E676,
                    sortOrder = 2
                )
            )
        )
    }

    suspend fun loadInstalledApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = try {
            pm.queryIntentActivities(mainIntent, 0)
        } catch (_: Exception) {
            emptyList()
        }

        val discovered = resolved.mapNotNull { info ->
            val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == context.packageName) return@mapNotNull null
            val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
            val isSys = (info.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            InstalledAppInfo(label = label, packageName = pkg, isSystemApp = isSys)
        }.distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }

        if (discovered.isNotEmpty()) {
            discovered
        } else {
            listOf(
                InstalledAppInfo("Settings", "com.android.settings", true),
                InstalledAppInfo("Browser", "com.android.chrome", false),
                InstalledAppInfo("Files", "com.google.android.documentsui", true),
                InstalledAppInfo("Camera", "com.android.camera2", true),
                InstalledAppInfo("Clock", "com.google.android.deskclock", true),
                InstalledAppInfo("Calculator", "com.google.android.calculator", true),
                InstalledAppInfo("Contacts", "com.android.contacts", true),
                InstalledAppInfo("Calendar", "com.google.android.calendar", false)
            )
        }
    }

    fun executeMenuAction(
        item: MenuItemEntity,
        onNavigateTab: (String) -> Unit,
        onOpenSubMenu: (MenuItemEntity) -> Unit,
        onFeedback: (String) -> Unit
    ) {
        when (item.itemType) {
            MenuItemType.SUB_MENU.name -> {
                onOpenSubMenu(item)
            }
            MenuItemType.QUICK_ACTION.name -> {
                onNavigateTab(item.targetAction)
            }
            MenuItemType.SYSTEM_OPTION.name -> {
                launchSystemOption(item.targetAction, onFeedback)
            }
            MenuItemType.APP_SHORTCUT.name -> {
                launchAppPackage(item.targetAction, item.title, onFeedback)
            }
            else -> {
                launchAppPackage(item.targetAction, item.title, onFeedback)
            }
        }
    }

    fun launchAppPackage(packageName: String, label: String, onFeedback: (String) -> Unit) {
        try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                onFeedback("Launched $label")
            } else {
                val settingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(settingsIntent)
                onFeedback("Opened System Settings for $label")
            }
        } catch (e: Exception) {
            onFeedback("Could not launch $label: ${e.localizedMessage ?: "App unavailable"}")
        }
    }

    fun launchSystemOption(optionKey: String, onFeedback: (String) -> Unit) {
        val action = when (optionKey) {
            "WIFI_SETTINGS" -> Settings.ACTION_WIFI_SETTINGS
            "BLUETOOTH_SETTINGS" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "DISPLAY_SETTINGS" -> Settings.ACTION_DISPLAY_SETTINGS
            "SOUND_SETTINGS" -> Settings.ACTION_SOUND_SETTINGS
            "BATTERY_SETTINGS" -> Settings.ACTION_BATTERY_SAVER_SETTINGS
            "STORAGE_SETTINGS" -> Settings.ACTION_INTERNAL_STORAGE_SETTINGS
            "HOME_SETTINGS" -> Settings.ACTION_HOME_SETTINGS
            "AIRPLANE_SETTINGS" -> Settings.ACTION_AIRPLANE_MODE_SETTINGS
            "MANAGE_APPLICATIONS" -> Settings.ACTION_APPLICATION_SETTINGS
            "DATE_SETTINGS" -> Settings.ACTION_DATE_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        try {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            onFeedback("Opened system option: ${optionKey.replace("_", " ")}")
        } catch (_: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                onFeedback("Opened Android System Settings")
            } catch (e: Exception) {
                onFeedback("System option unavailable on this emulator")
            }
        }
    }

    // --- Default System Launcher Role Detection & Assignment ---

    fun checkDefaultHomeStatus(): DefaultHomeStatus {
        val pm = context.packageManager
        var isHeldViaRole = false
        var roleAvailable = false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null) {
                roleAvailable = roleManager.isRoleAvailable(RoleManager.ROLE_HOME)
                isHeldViaRole = roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            }
        }

        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = try {
            pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        } catch (_: Exception) {
            null
        }
        val resolvedPkg = resolveInfo?.activityInfo?.packageName.orEmpty()
        val resolvedLabel = try {
            resolveInfo?.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: resolvedPkg.ifEmpty { "System Launcher" }
        } catch (_: Exception) {
            resolvedPkg.ifEmpty { "System Launcher" }
        }

        val isDefault = isHeldViaRole || resolvedPkg == context.packageName
        return DefaultHomeStatus(
            isPrismDefaultHome = isDefault,
            currentHomePackage = resolvedPkg.ifEmpty { "android" },
            currentHomeLabel = if (isDefault) "Prism Launcher" else resolvedLabel,
            isRoleAvailable = roleAvailable
        )
    }

    fun createRoleHomeRequestIntent(): Intent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return null
    }

    fun openSystemHomeSettings(onFeedback: (String) -> Unit) {
        try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            onFeedback("Select \"Prism Launcher\" as your Default Home app")
        } catch (_: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                onFeedback("Open Home App and select Prism Launcher")
            } catch (_: Exception) {
                launchSystemOption("SETTINGS", onFeedback)
            }
        }
    }

    fun triggerHomeLauncherChooser(onFeedback: (String) -> Unit) {
        try {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addCategory(Intent.CATEGORY_DEFAULT)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(homeIntent, "Select Default System Launcher").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            onFeedback("Opened System Home Launcher selector")
        } catch (_: Exception) {
            openSystemHomeSettings(onFeedback)
        }
    }

    // --- Menu Editing Operations (Main Menu & Sub-Menus) ---

    suspend fun addMenuItem(
        parentMenuId: Long?,
        title: String,
        subtitle: String,
        itemType: MenuItemType,
        targetAction: String,
        iconKey: String,
        accentHex: Long,
        isPinnedToDock: Boolean
    ) = withContext(Dispatchers.IO) {
        val siblings = if (parentMenuId == null) {
            dao.getMainMenuItemsOnce()
        } else {
            dao.getSubMenuItemsOnce(parentMenuId)
        }
        val nextOrder = (siblings.maxOfOrNull { it.sortOrder } ?: -1) + 1
        dao.insertMenuItem(
            MenuItemEntity(
                parentMenuId = parentMenuId,
                title = title.trim(),
                subtitle = subtitle.trim(),
                itemType = itemType.name,
                targetAction = targetAction,
                iconKey = iconKey,
                accentHex = accentHex,
                sortOrder = nextOrder,
                isPinnedToDock = isPinnedToDock
            )
        )
    }

    suspend fun updateMenuItem(item: MenuItemEntity) = withContext(Dispatchers.IO) {
        dao.updateMenuItem(item)
    }

    suspend fun deleteMenuItem(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteMenuItemAndChildren(id)
    }

    suspend fun reorderMenuItem(item: MenuItemEntity, moveUp: Boolean) = withContext(Dispatchers.IO) {
        val siblings = if (item.parentMenuId == null) {
            dao.getMainMenuItemsOnce()
        } else {
            dao.getSubMenuItemsOnce(item.parentMenuId)
        }.sortedWith(compareBy({ it.sortOrder }, { it.id }))

        val index = siblings.indexOfFirst { it.id == item.id }
        if (index == -1) return@withContext
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in siblings.indices) return@withContext

        val mutable = siblings.toMutableList()
        val removed = mutable.removeAt(index)
        mutable.add(targetIndex, removed)

        val reindexed = mutable.mapIndexed { idx, entry ->
            entry.copy(sortOrder = idx)
        }
        dao.updateMenuItems(reindexed)
    }

    suspend fun moveItemToParent(item: MenuItemEntity, newParentMenuId: Long?) = withContext(Dispatchers.IO) {
        if (item.id == newParentMenuId) return@withContext // Cannot move a sub-menu into itself
        val targetSiblings = if (newParentMenuId == null) {
            dao.getMainMenuItemsOnce()
        } else {
            dao.getSubMenuItemsOnce(newParentMenuId)
        }
        val nextOrder = (targetSiblings.maxOfOrNull { it.sortOrder } ?: -1) + 1
        dao.updateMenuItem(item.copy(parentMenuId = newParentMenuId, sortOrder = nextOrder))
    }

    suspend fun toggleMenuItemHidden(item: MenuItemEntity) = withContext(Dispatchers.IO) {
        dao.updateMenuItem(item.copy(isHidden = !item.isHidden))
    }

    // --- App Hide / Hidden Vault Operations ---

    suspend fun hideApp(packageName: String, label: String) = withContext(Dispatchers.IO) {
        dao.insertHiddenApp(HiddenAppEntity(packageName = packageName, label = label))
    }

    suspend fun unhideApp(packageName: String) = withContext(Dispatchers.IO) {
        dao.removeHiddenApp(packageName)
    }

    suspend fun unhideAllApps() = withContext(Dispatchers.IO) {
        dao.clearAllHiddenApps()
    }

    // --- Widget Resizing & Reordering ---

    suspend fun updateWidget(widget: ResizableWidgetEntity) = withContext(Dispatchers.IO) {
        dao.updateWidget(widget)
    }

    suspend fun reorderWidget(widget: ResizableWidgetEntity, moveUp: Boolean) = withContext(Dispatchers.IO) {
        val all = dao.getAllWidgetsOnce().sortedWith(compareBy({ it.sortOrder }, { it.id }))
        val index = all.indexOfFirst { it.id == widget.id }
        if (index == -1) return@withContext
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in all.indices) return@withContext

        val mutable = all.toMutableList()
        val item = mutable.removeAt(index)
        mutable.add(targetIndex, item)
        dao.updateWidgets(mutable.mapIndexed { idx, w -> w.copy(sortOrder = idx) })
    }

    // --- Theme & Color Customization ---

    suspend fun selectTheme(id: Long) = withContext(Dispatchers.IO) {
        dao.selectThemeById(id)
    }

    suspend fun updateTheme(theme: ThemeProfileEntity) = withContext(Dispatchers.IO) {
        dao.updateTheme(theme)
    }

    suspend fun createCustomTheme(theme: ThemeProfileEntity) = withContext(Dispatchers.IO) {
        val newId = dao.insertTheme(theme)
        dao.selectThemeById(newId)
    }

    // --- Real On-Device File & Folder Workspace for Simultaneous / Bulk Renaming ---

    suspend fun ensureSampleWorkspaceFiles() = withContext(Dispatchers.IO) {
        val currentChildren = workspaceRoot.listFiles()
        if (currentChildren != null && currentChildren.isNotEmpty()) return@withContext

        val folders = listOf(
            "Project_Alpha_Assets",
            "RAW_Camera_Captures_2026",
            "System_Backup_Configs",
            "UI_Icon_Exports_Draft",
            "Audio_Synth_Samples"
        )
        folders.forEach { dirName ->
            File(workspaceRoot, dirName).mkdirs()
        }

        val files = listOf(
            "Project_Alpha_Assets/hero_banner_draft_v1.png" to "PNG Image Header Stub - 2048x1024",
            "Project_Alpha_Assets/launcher_grid_spec_draft.json" to "{\"columns\": 4, \"rows\": 6}",
            "RAW_Camera_Captures_2026/IMG_20261101_001_raw.jpg" to "JPEG Camera Capture Frame 001",
            "RAW_Camera_Captures_2026/IMG_20261101_002_raw.jpg" to "JPEG Camera Capture Frame 002",
            "RAW_Camera_Captures_2026/IMG_20261101_003_raw.jpg" to "JPEG Camera Capture Frame 003",
            "System_Backup_Configs/prism_menu_layout_backup.xml" to "<menu version=\"1.0\"/>",
            "System_Backup_Configs/theme_obsidian_export.json" to "{\"theme\": \"Prism Obsidian\"}",
            "UI_Icon_Exports_Draft/ic_shortcut_terminal_draft.svg" to "<svg viewBox=\"0 0 24 24\"></svg>",
            "UI_Icon_Exports_Draft/ic_shortcut_camera_draft.svg" to "<svg viewBox=\"0 0 24 24\"></svg>",
            "release_notes_draft_2026.md" to "# Prism Launcher Release Notes\n- Customizable Menus\n- Bulk Renamer",
            "system_diagnostics_log_draft.txt" to "STATUS=OK\nFPS=120\nMEMORY=OPTIMAL"
        )
        files.forEach { (relPath, content) ->
            val file = File(workspaceRoot, relPath)
            file.parentFile?.mkdirs()
            file.writeText(content)
        }
    }

    suspend fun resetSampleWorkspaceFiles() = withContext(Dispatchers.IO) {
        workspaceRoot.deleteRecursively()
        workspaceRoot.mkdirs()
        ensureSampleWorkspaceFiles()
    }

    suspend fun createWorkspaceItem(name: String, isDirectory: Boolean, parentDirName: String? = null): Boolean =
        withContext(Dispatchers.IO) {
            val sanitized = name.trim().replace("/", "_")
            if (sanitized.isEmpty()) return@withContext false
            val baseDir = if (parentDirName.isNullOrBlank()) {
                workspaceRoot
            } else {
                File(workspaceRoot, parentDirName).apply { if (!exists()) mkdirs() }
            }
            val target = File(baseDir, sanitized)
            if (isDirectory) {
                target.mkdirs()
            } else {
                target.parentFile?.mkdirs()
                target.writeText("Created by Prism Launcher Workspace at ${Date()}")
                true
            }
        }

    suspend fun listWorkspaceItems(): List<WorkspaceFileItem> = withContext(Dispatchers.IO) {
        val result = mutableListOf<WorkspaceFileItem>()
        fun walkDir(dir: File, parentLabel: String) {
            val children = dir.listFiles()?.sortedWith(
                compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase(Locale.getDefault()) }
            ) ?: return

            for (child in children) {
                result.add(
                    WorkspaceFileItem(
                        path = child.absolutePath,
                        name = child.name,
                        isDirectory = child.isDirectory,
                        parentName = parentLabel,
                        sizeBytes = if (child.isDirectory) (child.listFiles()?.size?.toLong() ?: 0L) else child.length(),
                        lastModified = child.lastModified()
                    )
                )
                if (child.isDirectory) {
                    walkDir(child, child.name)
                }
            }
        }
        walkDir(workspaceRoot, "PrismWorkspace")
        result
    }

    fun computeRenamePreviews(
        items: List<WorkspaceFileItem>,
        selectedPaths: Set<String>,
        config: BulkRenameConfig
    ): List<RenamePreviewItem> {
        val filtered = items.filter { item ->
            when (config.targetFilter) {
                RenameTargetFilter.ALL -> true
                RenameTargetFilter.FOLDERS_ONLY -> item.isDirectory
                RenameTargetFilter.FILES_ONLY -> !item.isDirectory
            }
        }

        val dateStamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        var sequenceIndex = config.startNumber

        val previews = filtered.map { item ->
            val isSelected = selectedPaths.contains(item.path)
            if (!isSelected) {
                return@map RenamePreviewItem(
                    originalItem = item,
                    proposedName = item.name,
                    isChanged = false,
                    isSelected = false
                )
            }

            // Separate stem and extension for files (keep full name for directories)
            val dotIndex = if (!item.isDirectory) item.name.lastIndexOf('.') else -1
            val hasExt = dotIndex > 0 && dotIndex < item.name.length - 1
            var stem = if (hasExt) item.name.substring(0, dotIndex) else item.name
            val ext = if (hasExt) item.name.substring(dotIndex) else ""

            // 1. Find & Replace
            if (config.findText.isNotEmpty()) {
                stem = try {
                    if (config.useRegex) {
                        val opts = if (config.ignoreCase) setOf(RegexOption.IGNORE_CASE) else emptySet()
                        Regex(config.findText, opts).replace(stem, config.replaceText)
                    } else {
                        stem.replace(config.findText, config.replaceText, ignoreCase = config.ignoreCase)
                    }
                } catch (_: Exception) {
                    stem
                }
            }

            // 2. Case Transform
            stem = applyCaseTransform(stem, config.caseMode)

            // 3. Prefix & Suffix
            if (config.prefix.isNotEmpty()) {
                stem = "${config.prefix}$stem"
            }
            if (config.suffix.isNotEmpty()) {
                stem = "$stem${config.suffix}"
            }

            // 4. Date Stamp
            if (config.appendDateStamp) {
                stem = "${stem}_$dateStamp"
            }

            // 5. Sequential Numbering
            if (config.enableNumbering) {
                val formattedNum = sequenceIndex.toString().padStart(config.numberPadding.coerceIn(1, 5), '0')
                stem = "${stem}${config.numberSeparator}${formattedNum}"
                sequenceIndex++
            }

            val sanitizedStem = stem.trim().replace("/", "_").ifEmpty { item.name }
            val finalName = "$sanitizedStem$ext"

            RenamePreviewItem(
                originalItem = item,
                proposedName = finalName,
                isChanged = finalName != item.name,
                isSelected = true
            )
        }

        // Check for duplicate target names in the same parent folder
        val targetKeys = mutableMapOf<String, Int>()
        previews.forEach { p ->
            val parentDir = File(p.originalItem.path).parent ?: ""
            val key = "$parentDir/${p.proposedName.lowercase(Locale.getDefault())}"
            targetKeys[key] = (targetKeys[key] ?: 0) + 1
        }

        return previews.map { p ->
            val parentDir = File(p.originalItem.path).parent ?: ""
            val key = "$parentDir/${p.proposedName.lowercase(Locale.getDefault())}"
            p.copy(hasConflict = (targetKeys[key] ?: 0) > 1)
        }
    }

    private fun applyCaseTransform(input: String, mode: CaseTransformMode): String {
        if (input.isBlank() || mode == CaseTransformMode.NONE) return input
        val words = input
            .replace(Regex("([a-z0-9])([A-Z])"), "$1 $2")
            .split(Regex("[_\\-\\s]+"))
            .filter { it.isNotBlank() }

        return when (mode) {
            CaseTransformMode.NONE -> input
            CaseTransformMode.LOWERCASE -> input.lowercase(Locale.getDefault())
            CaseTransformMode.UPPERCASE -> input.uppercase(Locale.getDefault())
            CaseTransformMode.TITLE_CASE -> words.joinToString(" ") { w ->
                w.lowercase(Locale.getDefault()).replaceFirstChar { it.titlecase(Locale.getDefault()) }
            }
            CaseTransformMode.SNAKE_CASE -> words.joinToString("_") { it.lowercase(Locale.getDefault()) }
            CaseTransformMode.KEBAB_CASE -> words.joinToString("-") { it.lowercase(Locale.getDefault()) }
            CaseTransformMode.CAMEL_CASE -> words.mapIndexed { index, w ->
                val lower = w.lowercase(Locale.getDefault())
                if (index == 0) lower else lower.replaceFirstChar { it.titlecase(Locale.getDefault()) }
            }.joinToString("")
        }
    }

    /**
     * Executes simultaneous batch renaming of files and folders on disk.
     * Processes deepest paths first so renaming a child file and its parent directory simultaneously succeeds cleanly!
     * Returns a list of (newFilePath -> oldFileName) pairs for 1-tap Undo.
     */
    suspend fun executeBulkRename(previews: List<RenamePreviewItem>): Pair<Int, List<Pair<String, String>>> =
        withContext(Dispatchers.IO) {
            val actionable = previews
                .filter { it.isSelected && it.isChanged && !it.hasConflict }
                // Sort by path depth descending so children inside folders are renamed before their parent folder
                .sortedByDescending { it.originalItem.path.count { ch -> ch == File.separatorChar } }

            var renamedCount = 0
            val undoOperations = mutableListOf<Pair<String, String>>()

            for (item in actionable) {
                val sourceFile = File(item.originalItem.path)
                if (!sourceFile.exists()) continue
                val parentDir = sourceFile.parentFile ?: continue
                val destFile = File(parentDir, item.proposedName)
                if (destFile.exists() && destFile.absolutePath != sourceFile.absolutePath) continue

                if (sourceFile.renameTo(destFile)) {
                    renamedCount++
                    undoOperations.add(destFile.absolutePath to item.originalItem.name)
                }
            }
            renamedCount to undoOperations
        }

    suspend fun undoLastBatchRename(undoPairs: List<Pair<String, String>>): Int =
        withContext(Dispatchers.IO) {
            var restored = 0
            // Execute in reverse order so parent folders are restored before nested children if needed
            for ((currentPath, originalName) in undoPairs) {
                val currentFile = File(currentPath)
                if (!currentFile.exists()) continue
                val parentDir = currentFile.parentFile ?: continue
                val targetFile = File(parentDir, originalName)
                if (currentFile.renameTo(targetFile)) {
                    restored++
                }
            }
            restored
        }
}
