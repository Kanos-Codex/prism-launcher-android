package com.example.viewmodel

import android.content.Intent
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.BulkRenameConfig
import com.example.data.CaseTransformMode
import com.example.data.DefaultHomeStatus
import com.example.data.HiddenAppEntity
import com.example.data.InstalledAppInfo
import com.example.data.MenuItemEntity
import com.example.data.MenuItemType
import com.example.data.RenamePreviewItem
import com.example.data.RenameTargetFilter
import com.example.data.ResizableWidgetEntity
import com.example.data.SystemLauncherRepository
import com.example.data.SystemOptionPreset
import com.example.data.ThemeProfileEntity
import com.example.data.WorkspaceFileItem
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "LauncherViewModel"

enum class LauncherDestination(val route: String, val label: String) {
    HOME("TAB_HOME", "Launcher"),
    MENU_EDITOR("TAB_MENU_EDITOR", "Menus"),
    BULK_RENAME("TAB_BULK_RENAME", "Renamer"),
    THEMES("TAB_THEMES", "Themes"),
    AI_STUDIO("TAB_AI_STUDIO", "AI Studio")
}

sealed interface AiImageUiState {
    data object Idle : AiImageUiState
    data class Loading(val statusText: String) : AiImageUiState
    data class Success(
        val bitmap: Bitmap,
        val prompt: String,
        val modelUsed: String,
        val sizeLabel: String,
        val aspectRatio: String
    ) : AiImageUiState
    data class Error(val message: String) : AiImageUiState
}

sealed interface VideoAnimationUiState {
    data object Idle : VideoAnimationUiState
    data class Animating(val progressText: String) : VideoAnimationUiState
    data class Ready(
        val sourceBitmap: Bitmap,
        val aspectRatio: String, // "16:9" or "9:16"
        val motionTitle: String,
        val cameraDirective: String,
        val keyframeDescriptions: List<String>,
        val speedMultiplier: Float = 1.0f
    ) : VideoAnimationUiState
    data class Error(val message: String) : VideoAnimationUiState
}

sealed interface FastAiUiState {
    data object Idle : FastAiUiState
    data object Loading : FastAiUiState
    data class Streaming(val partialText: String) : FastAiUiState
    data class Success(val text: String, val latencyMs: Long) : FastAiUiState
    data class Error(val message: String) : FastAiUiState
}

class LauncherViewModel(
    private val repository: SystemLauncherRepository
) : ViewModel() {

    private val _currentTab = MutableStateFlow(LauncherDestination.HOME)
    val currentTab: StateFlow<LauncherDestination> = _currentTab.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    // --- Home Launcher & Menu Hierarchy State ---
    val allMenuItems: StateFlow<List<MenuItemEntity>> = repository.menuItemsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hiddenApps: StateFlow<List<HiddenAppEntity>> = repository.hiddenAppsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _showHiddenVaultDialog = MutableStateFlow(false)
    val showHiddenVaultDialog: StateFlow<Boolean> = _showHiddenVaultDialog.asStateFlow()

    private val _vaultPinCode = MutableStateFlow("1234")
    val vaultPinCode: StateFlow<String> = _vaultPinCode.asStateFlow()

    private val _isVaultPinEnabled = MutableStateFlow(false)
    val isVaultPinEnabled: StateFlow<Boolean> = _isVaultPinEnabled.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(true)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val _showHiddenInMenuEditor = MutableStateFlow(false)
    val showHiddenInMenuEditor: StateFlow<Boolean> = _showHiddenInMenuEditor.asStateFlow()

    private val _defaultHomeStatus = MutableStateFlow(
        DefaultHomeStatus(
            isPrismDefaultHome = false,
            currentHomePackage = "android",
            currentHomeLabel = "System Launcher",
            isRoleAvailable = true
        )
    )
    val defaultHomeStatus: StateFlow<DefaultHomeStatus> = _defaultHomeStatus.asStateFlow()

    private val _showDefaultLauncherDialog = MutableStateFlow(false)
    val showDefaultLauncherDialog: StateFlow<Boolean> = _showDefaultLauncherDialog.asStateFlow()

    val widgets: StateFlow<List<ResizableWidgetEntity>> = repository.widgetsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themes: StateFlow<List<ThemeProfileEntity>> = repository.themesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    val systemOptionPresets: List<SystemOptionPreset> = repository.systemOptionPresets

    // Active sub-menu opened on the Home Screen (null = Main Menu)
    private val _homeActiveSubMenuId = MutableStateFlow<Long?>(null)
    val homeActiveSubMenuId: StateFlow<Long?> = _homeActiveSubMenuId.asStateFlow()

    // Active parent menu selected inside the Menu Editor screen (null = Main Menu)
    private val _editorSelectedParentId = MutableStateFlow<Long?>(null)
    val editorSelectedParentId: StateFlow<Long?> = _editorSelectedParentId.asStateFlow()

    // Toggle inline widget resize & layout mode on the Home Screen
    private val _isResizeModeActive = MutableStateFlow(false)
    val isResizeModeActive: StateFlow<Boolean> = _isResizeModeActive.asStateFlow()

    // Search query in the Launcher App Drawer / Omni Bar
    private val _launcherSearchQuery = MutableStateFlow("")
    val launcherSearchQuery: StateFlow<String> = _launcherSearchQuery.asStateFlow()

    // --- Bulk / Simultaneous File & Folder Renaming State ---
    private val _workspaceItems = MutableStateFlow<List<WorkspaceFileItem>>(emptyList())
    val workspaceItems: StateFlow<List<WorkspaceFileItem>> = _workspaceItems.asStateFlow()

    private val _selectedPaths = MutableStateFlow<Set<String>>(emptySet())
    val selectedPaths: StateFlow<Set<String>> = _selectedPaths.asStateFlow()

    private val _renameConfig = MutableStateFlow(
        BulkRenameConfig(
            findText = "draft",
            replaceText = "final",
            prefix = "",
            suffix = "",
            enableNumbering = true,
            startNumber = 1,
            numberPadding = 2
        )
    )
    val renameConfig: StateFlow<BulkRenameConfig> = _renameConfig.asStateFlow()

    private val _lastUndoBatch = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val lastUndoBatch: StateFlow<List<Pair<String, String>>> = _lastUndoBatch.asStateFlow()

    val renamePreviews: StateFlow<List<RenamePreviewItem>> = combine(
        _workspaceItems,
        _selectedPaths,
        _renameConfig
    ) { items, selected, cfg ->
        repository.computeRenamePreviews(items, selected, cfg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AI Studio State (Wallpapers, Image Editing, High-Quality 1K/2K/4K, Aspect Ratios, Video Animation, Low-Latency AI) ---
    private val _customWallpaperBitmap = MutableStateFlow<Bitmap?>(null)
    val customWallpaperBitmap: StateFlow<Bitmap?> = _customWallpaperBitmap.asStateFlow()

    private val _aiImageState = MutableStateFlow<AiImageUiState>(AiImageUiState.Idle)
    val aiImageState: StateFlow<AiImageUiState> = _aiImageState.asStateFlow()

    private val _selectedImageModel = MutableStateFlow("gemini-nano-banana-2.1")
    val selectedImageModel: StateFlow<String> = _selectedImageModel.asStateFlow()

    private val _selectedImageSize = MutableStateFlow("1K") // "1K", "2K", "4K"
    val selectedImageSize: StateFlow<String> = _selectedImageSize.asStateFlow()

    private val _selectedAspectRatio = MutableStateFlow("9:16") // "1:1", "2:3", "3:2", "3:4", "4:3", "9:16", "16:9", "21:9"
    val selectedAspectRatio: StateFlow<String> = _selectedAspectRatio.asStateFlow()

    private val _sourceEditBitmap = MutableStateFlow<Bitmap?>(null)
    val sourceEditBitmap: StateFlow<Bitmap?> = _sourceEditBitmap.asStateFlow()

    private val _videoAnimationState = MutableStateFlow<VideoAnimationUiState>(VideoAnimationUiState.Idle)
    val videoAnimationState: StateFlow<VideoAnimationUiState> = _videoAnimationState.asStateFlow()

    private val _selectedVideoAspectRatio = MutableStateFlow("16:9") // "16:9" or "9:16"
    val selectedVideoAspectRatio: StateFlow<String> = _selectedVideoAspectRatio.asStateFlow()

    private val _fastAiState = MutableStateFlow<FastAiUiState>(FastAiUiState.Idle)
    val fastAiState: StateFlow<FastAiUiState> = _fastAiState.asStateFlow()

    // Lazy Firebase AI Logic models
    private val fastLiteModel by lazy {
        Firebase.ai.generativeModel("gemini-3.5-flash-lite")
    }

    private val generalFlashModel by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    private val smartRenameJsonModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "findText" to Schema.string(description = "Substring to find in filenames"),
                "replaceText" to Schema.string(description = "Replacement text"),
                "prefix" to Schema.string(description = "Prefix to prepend"),
                "suffix" to Schema.string(description = "Suffix to append before extension"),
                "enableNumbering" to Schema.boolean(description = "Whether sequential numbering should be enabled"),
                "caseMode" to Schema.enumeration(
                    values = CaseTransformMode.entries.map { it.name },
                    description = "Case transformation style"
                )
            )
        )
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _installedApps.value = repository.loadInstalledApps()
            refreshDefaultHomeStatus()
            refreshWorkspaceItems(selectAllByDefault = true)
        }
    }

    fun refreshDefaultHomeStatus() {
        _defaultHomeStatus.value = repository.checkDefaultHomeStatus()
    }

    fun setShowDefaultLauncherDialog(show: Boolean) {
        if (show) {
            refreshDefaultHomeStatus()
        }
        _showDefaultLauncherDialog.value = show
    }

    fun createRoleHomeRequestIntent(): Intent? {
        return repository.createRoleHomeRequestIntent()
    }

    fun openSystemHomeSettings() {
        repository.openSystemHomeSettings { msg -> postFeedback(msg) }
    }

    fun triggerHomeLauncherChooser() {
        repository.triggerHomeLauncherChooser { msg -> postFeedback(msg) }
    }

    fun selectTab(destination: LauncherDestination) {
        _currentTab.value = destination
    }

    fun navigateByTargetAction(targetAction: String) {
        when (targetAction) {
            "TAB_HOME" -> _currentTab.value = LauncherDestination.HOME
            "TAB_MENU_EDITOR" -> _currentTab.value = LauncherDestination.MENU_EDITOR
            "TAB_BULK_RENAME" -> _currentTab.value = LauncherDestination.BULK_RENAME
            "TAB_THEMES" -> _currentTab.value = LauncherDestination.THEMES
            "TAB_AI_STUDIO" -> _currentTab.value = LauncherDestination.AI_STUDIO
        }
    }

    fun postFeedback(message: String) {
        _statusBanner.value = message
    }

    fun clearFeedback() {
        _statusBanner.value = null
    }

    fun setLauncherSearchQuery(query: String) {
        _launcherSearchQuery.value = query
    }

    fun toggleResizeMode() {
        _isResizeModeActive.value = !_isResizeModeActive.value
    }

    // --- Home & Menu Navigation / Execution ---

    fun openHomeSubMenu(subMenuId: Long?) {
        _homeActiveSubMenuId.value = subMenuId
    }

    fun selectEditorParentMenu(parentMenuId: Long?) {
        _editorSelectedParentId.value = parentMenuId
    }

    fun onMenuItemClicked(item: MenuItemEntity) {
        if (item.targetAction == "HOME_SETTINGS") {
            setShowDefaultLauncherDialog(true)
            return
        }
        repository.executeMenuAction(
            item = item,
            onNavigateTab = { route -> navigateByTargetAction(route) },
            onOpenSubMenu = { subMenu -> _homeActiveSubMenuId.value = subMenu.id },
            onFeedback = { msg -> postFeedback(msg) }
        )
    }

    fun launchInstalledApp(app: InstalledAppInfo) {
        repository.launchAppPackage(app.packageName, app.label) { msg ->
            postFeedback(msg)
        }
    }

    fun launchSystemSetting(optionKey: String) {
        if (optionKey == "HOME_SETTINGS") {
            setShowDefaultLauncherDialog(true)
            return
        }
        repository.launchSystemOption(optionKey) { msg ->
            postFeedback(msg)
        }
    }

    // --- Menu Editing Operations (Add, Delete, Reorder, Move, Edit in Main Menu & Sub-Menus) ---

    fun addMenuItem(
        parentMenuId: Long?,
        title: String,
        subtitle: String,
        itemType: MenuItemType,
        targetAction: String,
        iconKey: String,
        accentHex: Long,
        isPinnedToDock: Boolean
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addMenuItem(
                parentMenuId = parentMenuId,
                title = title,
                subtitle = subtitle,
                itemType = itemType,
                targetAction = targetAction,
                iconKey = iconKey,
                accentHex = accentHex,
                isPinnedToDock = isPinnedToDock
            )
            val locationLabel = if (parentMenuId == null) "Main Menu" else "Sub-Menu"
            postFeedback("Added \"${title.trim()}\" to $locationLabel")
        }
    }

    fun updateMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.updateMenuItem(item)
            postFeedback("Updated \"${item.title}\"")
        }
    }

    fun deleteMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            if (_homeActiveSubMenuId.value == item.id) {
                _homeActiveSubMenuId.value = null
            }
            if (_editorSelectedParentId.value == item.id) {
                _editorSelectedParentId.value = null
            }
            repository.deleteMenuItem(item.id)
            postFeedback("Removed \"${item.title}\" from menu")
        }
    }

    fun reorderMenuItem(item: MenuItemEntity, moveUp: Boolean) {
        viewModelScope.launch {
            repository.reorderMenuItem(item, moveUp)
        }
    }

    fun moveMenuItemToMenu(item: MenuItemEntity, targetParentMenuId: Long?) {
        viewModelScope.launch {
            repository.moveItemToParent(item, targetParentMenuId)
            val destName = if (targetParentMenuId == null) {
                "Main Menu"
            } else {
                allMenuItems.value.firstOrNull { it.id == targetParentMenuId }?.title ?: "Sub-Menu"
            }
            postFeedback("Moved \"${item.title}\" to $destName")
        }
    }

    fun resetMenuHierarchyToDefaults() {
        viewModelScope.launch {
            _homeActiveSubMenuId.value = null
            _editorSelectedParentId.value = null
            repository.seedDefaultMenuHierarchy()
            postFeedback("Restored default Main Menu & Sub-Menus")
        }
    }

    fun toggleMenuItemHidden(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.toggleMenuItemHidden(item)
            val status = if (!item.isHidden) "Hidden \"${item.title}\" from launcher menu" else "Restored \"${item.title}\" to menu"
            postFeedback(status)
        }
    }

    fun toggleShowHiddenInMenuEditor() {
        _showHiddenInMenuEditor.value = !_showHiddenInMenuEditor.value
    }

    // --- App Hide / Hidden Vault Operations ---

    fun setShowHiddenVaultDialog(show: Boolean) {
        _showHiddenVaultDialog.value = show
        if (show && _isVaultPinEnabled.value) {
            _isVaultUnlocked.value = false
        } else if (show) {
            _isVaultUnlocked.value = true
        }
    }

    fun unlockVaultWithPin(enteredPin: String): Boolean {
        return if (enteredPin == _vaultPinCode.value) {
            _isVaultUnlocked.value = true
            true
        } else {
            false
        }
    }

    fun configureVaultPin(enabled: Boolean, newPin: String = _vaultPinCode.value) {
        _isVaultPinEnabled.value = enabled
        if (newPin.length == 4 && newPin.all { it.isDigit() }) {
            _vaultPinCode.value = newPin
        }
        _isVaultUnlocked.value = true
        postFeedback(if (enabled) "Hidden Apps Vault PIN protection enabled" else "Hidden Apps Vault PIN disabled")
    }

    fun hideInstalledApp(app: InstalledAppInfo) {
        viewModelScope.launch {
            repository.hideApp(app.packageName, app.label)
            postFeedback("Hidden \"${app.label}\" in Vault")
        }
    }

    fun unhideInstalledApp(packageName: String, label: String) {
        viewModelScope.launch {
            repository.unhideApp(packageName)
            postFeedback("Unhidden \"$label\" back to Launcher")
        }
    }

    fun unhideAllAppsAndMenus() {
        viewModelScope.launch {
            repository.unhideAllApps()
            allMenuItems.value.filter { it.isHidden }.forEach { hiddenItem ->
                repository.updateMenuItem(hiddenItem.copy(isHidden = false))
            }
            postFeedback("Restored all hidden apps and menu shortcuts")
        }
    }

    // --- Resizable Widgets Operations ---

    fun updateWidgetSizing(
        widget: ResizableWidgetEntity,
        colSpan: Int = widget.colSpan,
        heightDp: Int = widget.heightDp,
        cornerRadiusDp: Int = widget.cornerRadiusDp,
        glassAlpha: Float = widget.glassAlpha
    ) {
        viewModelScope.launch {
            repository.updateWidget(
                widget.copy(
                    colSpan = colSpan.coerceIn(1, 2),
                    heightDp = heightDp.coerceIn(96, 360),
                    cornerRadiusDp = cornerRadiusDp.coerceIn(0, 36),
                    glassAlpha = glassAlpha.coerceIn(0.35f, 1.0f)
                )
            )
        }
    }

    fun reorderWidget(widget: ResizableWidgetEntity, moveUp: Boolean) {
        viewModelScope.launch {
            repository.reorderWidget(widget, moveUp)
        }
    }

    // --- Theme & Color Editing Operations ---

    fun selectTheme(themeId: Long) {
        viewModelScope.launch {
            repository.selectTheme(themeId)
        }
    }

    fun updateActiveTheme(updated: ThemeProfileEntity) {
        viewModelScope.launch {
            repository.updateTheme(updated)
        }
    }

    fun saveNewCustomTheme(name: String, baseTheme: ThemeProfileEntity) {
        val cleanName = name.trim().ifEmpty { "Custom Prism Theme" }
        viewModelScope.launch {
            repository.createCustomTheme(
                baseTheme.copy(
                    id = 0,
                    name = cleanName,
                    isSelected = true
                )
            )
            postFeedback("Saved & applied theme \"$cleanName\"")
        }
    }

    // --- Simultaneous / Bulk Folder & File Renaming Operations ---

    fun refreshWorkspaceItems(selectAllByDefault: Boolean = false) {
        viewModelScope.launch {
            val items = repository.listWorkspaceItems()
            _workspaceItems.value = items
            if (selectAllByDefault || _selectedPaths.value.isEmpty()) {
                _selectedPaths.value = items.map { it.path }.toSet()
            } else {
                val existingPaths = items.map { it.path }.toSet()
                _selectedPaths.value = _selectedPaths.value.intersect(existingPaths)
            }
        }
    }

    fun updateRenameConfig(transform: (BulkRenameConfig) -> BulkRenameConfig) {
        _renameConfig.value = transform(_renameConfig.value)
    }

    fun toggleWorkspaceItemSelection(path: String) {
        val current = _selectedPaths.value.toMutableSet()
        if (!current.add(path)) {
            current.remove(path)
        }
        _selectedPaths.value = current
    }

    fun selectAllWorkspaceItems(selectAll: Boolean) {
        _selectedPaths.value = if (selectAll) {
            _workspaceItems.value.map { it.path }.toSet()
        } else {
            emptySet()
        }
    }

    fun createNewWorkspaceEntry(name: String, isDirectory: Boolean) {
        viewModelScope.launch {
            val created = repository.createWorkspaceItem(name, isDirectory)
            if (created) {
                val updated = repository.listWorkspaceItems()
                _workspaceItems.value = updated
                _selectedPaths.value = updated.map { it.path }.toSet()
                postFeedback("Created ${if (isDirectory) "folder" else "file"} \"$name\"")
            }
        }
    }

    fun executeBatchRename() {
        val currentPreviews = renamePreviews.value
        viewModelScope.launch {
            val (renamedCount, undoOps) = repository.executeBulkRename(currentPreviews)
            if (renamedCount > 0) {
                _lastUndoBatch.value = undoOps
                val refreshed = repository.listWorkspaceItems()
                _workspaceItems.value = refreshed
                _selectedPaths.value = refreshed.map { it.path }.toSet()
                postFeedback("Simultaneously renamed $renamedCount items on disk")
            } else {
                postFeedback("No matching items needed renaming")
            }
        }
    }

    fun undoBatchRename() {
        val undoOps = _lastUndoBatch.value
        if (undoOps.isEmpty()) return
        viewModelScope.launch {
            val restored = repository.undoLastBatchRename(undoOps)
            _lastUndoBatch.value = emptyList()
            val refreshed = repository.listWorkspaceItems()
            _workspaceItems.value = refreshed
            _selectedPaths.value = refreshed.map { it.path }.toSet()
            postFeedback("Reverted $restored items to original names")
        }
    }

    fun resetWorkspaceToSampleFiles() {
        viewModelScope.launch {
            repository.resetSampleWorkspaceFiles()
            _lastUndoBatch.value = emptyList()
            refreshWorkspaceItems(selectAllByDefault = true)
            postFeedback("Reset workspace folders & files")
        }
    }

    // --- AI Studio Operations (Firebase AI Logic) ---

    fun setSelectedImageModel(modelName: String) {
        _selectedImageModel.value = modelName
    }

    fun setSelectedImageSize(sizeLabel: String) {
        _selectedImageSize.value = sizeLabel
    }

    fun setSelectedAspectRatio(ratio: String) {
        _selectedAspectRatio.value = ratio
    }

    fun setSourceEditBitmap(bitmap: Bitmap?) {
        _sourceEditBitmap.value = bitmap
    }

    fun setSelectedVideoAspectRatio(ratio: String) {
        _selectedVideoAspectRatio.value = if (ratio == "9:16") "9:16" else "16:9"
    }

    fun applyBitmapAsLauncherWallpaper(bitmap: Bitmap) {
        _customWallpaperBitmap.value = bitmap
        postFeedback("Applied AI artwork as live System Launcher wallpaper")
    }

    fun clearCustomWallpaper() {
        _customWallpaperBitmap.value = null
        postFeedback("Restored default Prism procedural wallpaper")
    }

    /**
     * Generates or edits images using `gemini-nano-banana-2.1` or `gemini-3-pro-image`,
     * honoring user-selected image resolution (1K, 2K, 4K) and aspect ratio
     * (1:1, 2:3, 3:2, 3:4, 4:3, 9:16, 16:9, 21:9).
     */
    fun generateOrEditStudioImage(prompt: String) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty()) {
            _aiImageState.value = AiImageUiState.Error("Please enter a prompt to create or edit an image.")
            return
        }

        val chosenModel = _selectedImageModel.value
        val sdkModelName = if (chosenModel == "gemini-3-pro-image-preview") {
            "gemini-3-pro-image"
        } else {
            chosenModel
        }
        val sizeLabel = _selectedImageSize.value
        val ratioLabel = _selectedAspectRatio.value
        val inputBitmap = _sourceEditBitmap.value

        viewModelScope.launch {
            val modeText = if (inputBitmap != null) "Editing image" else "Synthesizing $sizeLabel ($ratioLabel) image"
            _aiImageState.value = AiImageUiState.Loading("$modeText with $chosenModel (may take 30–60s)…")
            try {
                val config = generationConfig {
                    responseModalities = listOf(ResponseModality.IMAGE)
                }
                val imageModel = Firebase.ai.generativeModel(
                    modelName = sdkModelName,
                    generationConfig = config
                )

                val enrichedPrompt = buildString {
                    append(cleanPrompt)
                    append(". Target aspect ratio: $ratioLabel, target resolution quality: $sizeLabel.")
                }

                val response = withTimeout(60_000L) {
                    if (inputBitmap != null) {
                        imageModel.generateContent(
                            content {
                                image(inputBitmap)
                                text(enrichedPrompt)
                            }
                        )
                    } else {
                        imageModel.generateContent(enrichedPrompt)
                    }
                }

                val generatedBitmap = response.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()?.image

                if (generatedBitmap != null) {
                    _aiImageState.value = AiImageUiState.Success(
                        bitmap = generatedBitmap,
                        prompt = cleanPrompt,
                        modelUsed = chosenModel,
                        sizeLabel = sizeLabel,
                        aspectRatio = ratioLabel
                    )
                } else {
                    _aiImageState.value = AiImageUiState.Error(
                        "No image was returned by $chosenModel. Please refine your prompt and try again."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image generation timed out", e)
                _aiImageState.value = AiImageUiState.Error("Image synthesis timed out after 60 seconds. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI image generation failed", e)
                _aiImageState.value = AiImageUiState.Error(
                    e.localizedMessage ?: "Image generation failed."
                )
            }
        }
    }

    /**
     * Animates a user-uploaded/picked photo into a 16:9 (Landscape) or 9:16 (Portrait)
     * dynamic video motion sequence using multimodal Gemini analysis.
     */
    fun animatePhotoIntoVideo(sourceBitmap: Bitmap, motionPrompt: String) {
        val aspectRatio = _selectedVideoAspectRatio.value
        val directionPrompt = motionPrompt.trim().ifEmpty {
            "Smooth cinematic parallax camera sweep with subtle glowing light refractions"
        }

        viewModelScope.launch {
            _videoAnimationState.value = VideoAnimationUiState.Animating(
                "Analyzing photo & synthesizing $aspectRatio motion trajectory…"
            )
            try {
                val videoSchema = Schema.obj(
                    properties = mapOf(
                        "motionTitle" to Schema.string(description = "Short title of the video animation"),
                        "cameraDirective" to Schema.string(description = "Camera movement and lighting directive"),
                        "keyframes" to Schema.array(
                            items = Schema.string(),
                            description = "4 sequential keyframe motion descriptions from 0s to 6s"
                        )
                    )
                )
                val motionModel = Firebase.ai.generativeModel(
                    modelName = "gemini-3.8-flash",
                    generationConfig = generationConfig {
                        responseMimeType = "application/json"
                        responseSchema = videoSchema
                    }
                )

                val response = withTimeout(60_000L) {
                    motionModel.generateContent(
                        content {
                            image(sourceBitmap)
                            text(
                                "Create a $aspectRatio video animation specification for this photo. " +
                                    "User motion prompt: $directionPrompt"
                            )
                        }
                    )
                }

                val rawJson = response.text ?: throw IllegalStateException("Empty animation response from model.")
                val json = JSONObject(rawJson)
                val title = json.optString("motionTitle", "Prism $aspectRatio Motion Sequence")
                val directive = json.optString("cameraDirective", directionPrompt)
                val arr = json.optJSONArray("keyframes")
                val keyframes = if (arr != null && arr.length() > 0) {
                    (0 until arr.length()).map { arr.getString(it) }
                } else {
                    listOf(
                        "0.0s — Initial frame lock ($aspectRatio) with depth-of-field separation",
                        "2.0s — Smooth orbital camera push & specular highlight bloom",
                        "4.0s — Parallax foreground shift with atmospheric light trails",
                        "6.0s — Seamless loop stabilization back to anchor frame"
                    )
                }

                _videoAnimationState.value = VideoAnimationUiState.Ready(
                    sourceBitmap = sourceBitmap,
                    aspectRatio = aspectRatio,
                    motionTitle = title,
                    cameraDirective = directive,
                    keyframeDescriptions = keyframes
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Photo animation timed out", e)
                _videoAnimationState.value = VideoAnimationUiState.Error("Video animation timed out after 60 seconds.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Photo animation failed", e)
                _videoAnimationState.value = VideoAnimationUiState.Error(
                    e.localizedMessage ?: "Failed to animate image."
                )
            }
        }
    }

    /**
     * Low-latency AI response using `gemini-3.5-flash-lite` (streaming TTFT) for instant launcher commands,
     * menu organization advice, or smart workspace queries.
     */
    fun runFastLowLatencyPrompt(userPrompt: String) {
        val clean = userPrompt.trim()
        if (clean.isEmpty()) return

        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            _fastAiState.value = FastAiUiState.Loading
            val accumulated = StringBuilder()
            try {
                val contextMenuSummary = allMenuItems.value.joinToString(", ") { "${it.title} (${it.itemType})" }
                val fullPrompt = "You are Prism Launcher's ultra-low-latency AI engine (gemini-3.1-flash-lite / gemini-3.5-flash-lite). " +
                    "Current launcher menu items: [$contextMenuSummary]. " +
                    "Respond concisely in 2-4 bullet points to: $clean"

                withTimeout(45_000L) {
                    fastLiteModel.generateContentStream(fullPrompt).collect { chunk ->
                        val text = chunk.text.orEmpty()
                        accumulated.append(text)
                        _fastAiState.value = FastAiUiState.Streaming(accumulated.toString())
                    }
                }
                val elapsed = System.currentTimeMillis() - startTime
                if (accumulated.isNotBlank()) {
                    _fastAiState.value = FastAiUiState.Success(accumulated.toString(), elapsed)
                } else {
                    _fastAiState.value = FastAiUiState.Error("Model returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Fast AI timed out", e)
                _fastAiState.value = FastAiUiState.Error("Low-latency request timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Fast AI failed", e)
                _fastAiState.value = FastAiUiState.Error(e.localizedMessage ?: "Low-latency inference failed.")
            }
        }
    }

    /**
     * Uses low-latency structured JSON output to auto-configure the Bulk Rename rules from a natural language instruction!
     */
    fun suggestBulkRenameRulesWithAi(instruction: String) {
        val clean = instruction.trim()
        if (clean.isEmpty()) return

        viewModelScope.launch {
            postFeedback("Generating smart rename rules with low-latency AI…")
            try {
                val sampleNames = _workspaceItems.value.take(8).joinToString(", ") { it.name }
                val response = withTimeout(45_000L) {
                    smartRenameJsonModel.generateContent(
                        "Sample files and folders: [$sampleNames]. " +
                            "User batch rename goal: \"$clean\". Generate the optimal BulkRenameConfig JSON."
                    )
                }
                val jsonText = response.text ?: throw IllegalStateException("Empty JSON response")
                val json = JSONObject(jsonText)
                val caseStr = json.optString("caseMode", "NONE")
                val parsedCase = CaseTransformMode.entries.firstOrNull { it.name == caseStr } ?: CaseTransformMode.NONE

                _renameConfig.value = _renameConfig.value.copy(
                    findText = json.optString("findText", ""),
                    replaceText = json.optString("replaceText", ""),
                    prefix = json.optString("prefix", ""),
                    suffix = json.optString("suffix", ""),
                    enableNumbering = json.optBoolean("enableNumbering", true),
                    caseMode = parsedCase
                )
                postFeedback("Applied AI batch rename rules!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Smart rename rule suggestion failed", e)
                postFeedback("AI rule suggestion failed: ${e.localizedMessage ?: "Check connection"}")
            }
        }
    }

    companion object {
        fun provideFactory(repository: SystemLauncherRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                LauncherViewModel(repository)
            }
        }
    }
}
