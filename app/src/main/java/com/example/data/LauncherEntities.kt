package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MenuItemType(val label: String) {
    APP_SHORTCUT("App Shortcut"),
    SYSTEM_OPTION("System Option"),
    SUB_MENU("Sub-Menu Group"),
    QUICK_ACTION("Launcher Action")
}

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val parentMenuId: Long? = null, // null = Main Menu; non-null = inside a Sub-Menu
    val title: String,
    val subtitle: String,
    val itemType: String, // MenuItemType.name
    val targetAction: String, // packageName, system setting key, or internal action
    val iconKey: String,
    val accentHex: Long,
    val sortOrder: Int,
    val isPinnedToDock: Boolean = false,
    val isHidden: Boolean = false
)

@Entity(tableName = "hidden_apps")
data class HiddenAppEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val hiddenAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "resizable_widgets")
data class ResizableWidgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val widgetType: String, // CLOCK_TELEMETRY, MAIN_MENU_HUB, QUICK_SYSTEM_TILES, STORAGE_RENAMER, AI_STUDIO_BAR
    val title: String,
    val colSpan: Int, // 1 or 2 columns in the 2-column Bento grid
    val heightDp: Int, // 96..340 dp
    val cornerRadiusDp: Int, // 0..36 dp
    val glassAlpha: Float, // 0.35f..1.0f
    val accentHex: Long,
    val sortOrder: Int,
    val isVisible: Boolean = true
)

@Entity(tableName = "theme_profiles")
data class ThemeProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isSelected: Boolean = false,
    val primaryHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long,
    val backgroundHex: Long,
    val surfaceHex: Long,
    val cardGlassAlpha: Float = 0.82f,
    val globalCornerRadiusDp: Int = 20,
    val gridColumns: Int = 4,
    val iconScale: Float = 1.0f,
    val fontFamilyKey: String = "SPACE_GROTESK" // SPACE_GROTESK, PLUS_JAKARTA, JETBRAINS_MONO
)

data class InstalledAppInfo(
    val label: String,
    val packageName: String,
    val isSystemApp: Boolean
)

data class SystemOptionPreset(
    val key: String,
    val title: String,
    val subtitle: String,
    val iconKey: String,
    val defaultAccentHex: Long
)

data class WorkspaceFileItem(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val parentName: String,
    val sizeBytes: Long,
    val lastModified: Long
)

enum class CaseTransformMode(val label: String) {
    NONE("Keep Case"),
    LOWERCASE("lowercase"),
    UPPERCASE("UPPERCASE"),
    TITLE_CASE("Title Case"),
    SNAKE_CASE("snake_case"),
    KEBAB_CASE("kebab-case"),
    CAMEL_CASE("camelCase")
}

enum class RenameTargetFilter(val label: String) {
    ALL("Files & Folders"),
    FOLDERS_ONLY("Folders Only"),
    FILES_ONLY("Files Only")
}

data class BulkRenameConfig(
    val findText: String = "",
    val replaceText: String = "",
    val useRegex: Boolean = false,
    val ignoreCase: Boolean = true,
    val prefix: String = "",
    val suffix: String = "",
    val enableNumbering: Boolean = false,
    val startNumber: Int = 1,
    val numberPadding: Int = 2,
    val numberSeparator: String = "_",
    val caseMode: CaseTransformMode = CaseTransformMode.NONE,
    val appendDateStamp: Boolean = false,
    val targetFilter: RenameTargetFilter = RenameTargetFilter.ALL
)

data class RenamePreviewItem(
    val originalItem: WorkspaceFileItem,
    val proposedName: String,
    val isChanged: Boolean,
    val isSelected: Boolean,
    val hasConflict: Boolean = false
)
