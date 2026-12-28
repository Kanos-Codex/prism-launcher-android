package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.LauncherDatabase
import com.example.data.SystemLauncherRepository
import com.example.ui.AiCreativeStudioScreen
import com.example.ui.BulkRenameScreen
import com.example.ui.DefaultLauncherSetupDialog
import com.example.ui.HiddenAppsVaultDialog
import com.example.ui.HomeLauncherScreen
import com.example.ui.MenuEditorScreen
import com.example.ui.ThemeStudioScreen
import com.example.ui.theme.PrismLauncherTheme
import com.example.util.configureAppCheck
import com.example.viewmodel.LauncherDestination
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        // STEP 2: Initialize Compose UI
        setContent {
            val appContext = LocalContext.current.applicationContext
            val repository = remember(appContext) {
                val db = LauncherDatabase.getInstance(appContext)
                SystemLauncherRepository(appContext, db.launcherDao())
            }
            val launcherViewModel: LauncherViewModel = viewModel(
                factory = LauncherViewModel.provideFactory(repository)
            )

            PrismLauncherApp(viewModel = launcherViewModel)
        }
    }
}

@Composable
fun PrismLauncherApp(viewModel: LauncherViewModel) {
    val themes by viewModel.themes.collectAsStateWithLifecycle()
    val activeTheme = remember(themes) {
        themes.firstOrNull { it.isSelected } ?: themes.firstOrNull()
    }

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val menuItems by viewModel.allMenuItems.collectAsStateWithLifecycle()
    val hiddenApps by viewModel.hiddenApps.collectAsStateWithLifecycle()
    val showHiddenVaultDialog by viewModel.showHiddenVaultDialog.collectAsStateWithLifecycle()
    val isVaultPinEnabled by viewModel.isVaultPinEnabled.collectAsStateWithLifecycle()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
    val showHiddenInMenuEditor by viewModel.showHiddenInMenuEditor.collectAsStateWithLifecycle()
    val defaultHomeStatus by viewModel.defaultHomeStatus.collectAsStateWithLifecycle()
    val showDefaultLauncherDialog by viewModel.showDefaultLauncherDialog.collectAsStateWithLifecycle()
    val widgets by viewModel.widgets.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val homeActiveSubMenuId by viewModel.homeActiveSubMenuId.collectAsStateWithLifecycle()
    val editorSelectedParentId by viewModel.editorSelectedParentId.collectAsStateWithLifecycle()
    val isResizeModeActive by viewModel.isResizeModeActive.collectAsStateWithLifecycle()
    val searchQuery by viewModel.launcherSearchQuery.collectAsStateWithLifecycle()
    val workspaceItems by viewModel.workspaceItems.collectAsStateWithLifecycle()
    val renameConfig by viewModel.renameConfig.collectAsStateWithLifecycle()
    val renamePreviews by viewModel.renamePreviews.collectAsStateWithLifecycle()
    val lastUndoBatch by viewModel.lastUndoBatch.collectAsStateWithLifecycle()
    val customWallpaper by viewModel.customWallpaperBitmap.collectAsStateWithLifecycle()
    val aiImageState by viewModel.aiImageState.collectAsStateWithLifecycle()
    val selectedImageModel by viewModel.selectedImageModel.collectAsStateWithLifecycle()
    val selectedImageSize by viewModel.selectedImageSize.collectAsStateWithLifecycle()
    val selectedAspectRatio by viewModel.selectedAspectRatio.collectAsStateWithLifecycle()
    val sourceEditBitmap by viewModel.sourceEditBitmap.collectAsStateWithLifecycle()
    val videoAnimationState by viewModel.videoAnimationState.collectAsStateWithLifecycle()
    val selectedVideoAspectRatio by viewModel.selectedVideoAspectRatio.collectAsStateWithLifecycle()
    val fastAiState by viewModel.fastAiState.collectAsStateWithLifecycle()

    // Native Android RoleManager.ROLE_HOME launcher
    val roleHomeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshDefaultHomeStatus()
        if (viewModel.defaultHomeStatus.value.isPrismDefaultHome) {
            viewModel.postFeedback("Prism Launcher is now your Default System Launcher!")
            viewModel.setShowDefaultLauncherDialog(false)
        } else {
            viewModel.postFeedback("Updated Default Home status")
        }
    }

    // Re-check Default Home status whenever user returns from Android Settings
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDefaultHomeStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Auto-dismiss transient status banner after 3.5 seconds
    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(3500L)
            viewModel.clearFeedback()
        }
    }

    // System Launcher Back navigation:
    // - On secondary tabs or open sub-menus, return to parent / Home
    // - On root Home screen, consume Back press (or clear search) so the System Launcher never exits on Back press
    BackHandler(enabled = true) {
        when {
            currentTab == LauncherDestination.MENU_EDITOR && editorSelectedParentId != null -> {
                viewModel.selectEditorParentMenu(null)
            }
            currentTab != LauncherDestination.HOME -> {
                viewModel.selectTab(LauncherDestination.HOME)
            }
            isResizeModeActive -> {
                viewModel.toggleResizeMode()
            }
            homeActiveSubMenuId != null -> {
                viewModel.openHomeSubMenu(null)
            }
            searchQuery.isNotBlank() -> {
                viewModel.setLauncherSearchQuery("")
            }
        }
    }

    PrismLauncherTheme(themeProfile = activeTheme) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                ) {
                    LauncherDestination.entries.forEach { destination ->
                        val icon = when (destination) {
                            LauncherDestination.HOME -> Icons.Default.Home
                            LauncherDestination.MENU_EDITOR -> Icons.Default.EditNote
                            LauncherDestination.BULK_RENAME -> Icons.Default.DriveFileRenameOutline
                            LauncherDestination.THEMES -> Icons.Default.Palette
                            LauncherDestination.AI_STUDIO -> Icons.Default.AutoAwesome
                        }
                        NavigationBarItem(
                            selected = currentTab == destination,
                            onClick = { viewModel.selectTab(destination) },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(destination.label) },
                            modifier = Modifier.testTag("nav_tab_${destination.name}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    LauncherDestination.HOME -> {
                        HomeLauncherScreen(
                            menuItems = menuItems,
                            hiddenApps = hiddenApps,
                            widgets = widgets,
                            installedApps = installedApps,
                            workspaceItems = workspaceItems,
                            activeTheme = activeTheme,
                            activeSubMenuId = homeActiveSubMenuId,
                            isResizeModeActive = isResizeModeActive,
                            searchQuery = searchQuery,
                            customWallpaper = customWallpaper,
                            fastAiState = fastAiState,
                            defaultHomeStatus = defaultHomeStatus,
                            onOpenDefaultLauncherSetup = { viewModel.setShowDefaultLauncherDialog(true) },
                            onSearchQueryChange = viewModel::setLauncherSearchQuery,
                            onToggleResizeMode = viewModel::toggleResizeMode,
                            onOpenHiddenVault = { viewModel.setShowHiddenVaultDialog(true) },
                            onOpenSubMenu = viewModel::openHomeSubMenu,
                            onMenuItemClick = viewModel::onMenuItemClicked,
                            onEditMenuInEditor = { parentId ->
                                viewModel.selectEditorParentMenu(parentId)
                                viewModel.selectTab(LauncherDestination.MENU_EDITOR)
                            },
                            onLaunchInstalledApp = viewModel::launchInstalledApp,
                            onHideInstalledApp = viewModel::hideInstalledApp,
                            onLaunchSystemOption = viewModel::launchSystemSetting,
                            onUpdateWidgetSizing = { w, span, h, r, a ->
                                viewModel.updateWidgetSizing(w, span, h, r, a)
                            },
                            onReorderWidget = viewModel::reorderWidget,
                            onNavigateTab = viewModel::selectTab,
                            onRunFastAi = viewModel::runFastLowLatencyPrompt
                        )
                    }

                    LauncherDestination.MENU_EDITOR -> {
                        MenuEditorScreen(
                            allMenuItems = menuItems,
                            selectedParentId = editorSelectedParentId,
                            showHiddenItems = showHiddenInMenuEditor,
                            installedApps = installedApps,
                            systemOptionPresets = viewModel.systemOptionPresets,
                            onSelectParentMenu = viewModel::selectEditorParentMenu,
                            onToggleShowHidden = viewModel::toggleShowHiddenInMenuEditor,
                            onAddMenuItem = viewModel::addMenuItem,
                            onUpdateMenuItem = viewModel::updateMenuItem,
                            onDeleteMenuItem = viewModel::deleteMenuItem,
                            onReorderMenuItem = viewModel::reorderMenuItem,
                            onMoveItemToMenu = viewModel::moveMenuItemToMenu,
                            onToggleMenuItemHidden = viewModel::toggleMenuItemHidden,
                            onResetDefaultMenus = viewModel::resetMenuHierarchyToDefaults
                        )
                    }

                    LauncherDestination.BULK_RENAME -> {
                        BulkRenameScreen(
                            config = renameConfig,
                            previews = renamePreviews,
                            canUndo = lastUndoBatch.isNotEmpty(),
                            onUpdateConfig = viewModel::updateRenameConfig,
                            onToggleItemSelection = viewModel::toggleWorkspaceItemSelection,
                            onSelectAll = viewModel::selectAllWorkspaceItems,
                            onExecuteBatchRename = viewModel::executeBatchRename,
                            onUndoLastBatch = viewModel::undoBatchRename,
                            onCreateNewWorkspaceItem = viewModel::createNewWorkspaceEntry,
                            onResetSampleWorkspace = viewModel::resetWorkspaceToSampleFiles,
                            onSuggestRulesWithAi = viewModel::suggestBulkRenameRulesWithAi
                        )
                    }

                    LauncherDestination.THEMES -> {
                        ThemeStudioScreen(
                            themes = themes,
                            activeTheme = activeTheme,
                            onSelectTheme = viewModel::selectTheme,
                            onUpdateActiveTheme = viewModel::updateActiveTheme,
                            onSaveNewCustomTheme = viewModel::saveNewCustomTheme
                        )
                    }

                    LauncherDestination.AI_STUDIO -> {
                        AiCreativeStudioScreen(
                            aiImageState = aiImageState,
                            selectedImageModel = selectedImageModel,
                            selectedImageSize = selectedImageSize,
                            selectedAspectRatio = selectedAspectRatio,
                            sourceEditBitmap = sourceEditBitmap,
                            videoAnimationState = videoAnimationState,
                            selectedVideoAspectRatio = selectedVideoAspectRatio,
                            fastAiState = fastAiState,
                            hasCustomWallpaper = customWallpaper != null,
                            onSelectImageModel = viewModel::setSelectedImageModel,
                            onSelectImageSize = viewModel::setSelectedImageSize,
                            onSelectAspectRatio = viewModel::setSelectedAspectRatio,
                            onSetSourceEditBitmap = viewModel::setSourceEditBitmap,
                            onGenerateOrEditImage = viewModel::generateOrEditStudioImage,
                            onApplyWallpaper = viewModel::applyBitmapAsLauncherWallpaper,
                            onClearCustomWallpaper = viewModel::clearCustomWallpaper,
                            onSelectVideoAspectRatio = viewModel::setSelectedVideoAspectRatio,
                            onAnimatePhotoToVideo = viewModel::animatePhotoIntoVideo,
                            onRunFastAiPrompt = viewModel::runFastLowLatencyPrompt
                        )
                    }
                }

                // Floating Status Toast Banner
                AnimatedVisibility(
                    visible = statusBanner != null,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.inverseSurface,
                        tonalElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = statusBanner.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.inverseOnSurface,
                                modifier = Modifier.align(Alignment.CenterStart)
                            )
                            TextButton(
                                onClick = viewModel::clearFeedback,
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                Text("OK")
                            }
                        }
                    }
                }

                // Hidden Apps & Menu Shortcuts Vault Modal
                if (showHiddenVaultDialog) {
                    val hiddenMenuItems = remember(menuItems) { menuItems.filter { it.isHidden } }
                    HiddenAppsVaultDialog(
                        hiddenApps = hiddenApps,
                        hiddenMenuItems = hiddenMenuItems,
                        allInstalledApps = installedApps,
                        isPinEnabled = isVaultPinEnabled,
                        isUnlocked = isVaultUnlocked,
                        onUnlockWithPin = viewModel::unlockVaultWithPin,
                        onConfigurePin = viewModel::configureVaultPin,
                        onHideApp = viewModel::hideInstalledApp,
                        onUnhideApp = viewModel::unhideInstalledApp,
                        onLaunchApp = viewModel::launchInstalledApp,
                        onUnhideMenuItem = viewModel::toggleMenuItemHidden,
                        onUnhideAll = viewModel::unhideAllAppsAndMenus,
                        onDismiss = { viewModel.setShowHiddenVaultDialog(false) }
                    )
                }

                // Default System Launcher Role & Settings Modal
                if (showDefaultLauncherDialog) {
                    DefaultLauncherSetupDialog(
                        status = defaultHomeStatus,
                        onRequestRolePrompt = {
                            val roleIntent = viewModel.createRoleHomeRequestIntent()
                            if (roleIntent != null) {
                                try {
                                    roleHomeLauncher.launch(roleIntent)
                                } catch (_: Exception) {
                                    viewModel.openSystemHomeSettings()
                                }
                            } else {
                                viewModel.openSystemHomeSettings()
                            }
                        },
                        onOpenHomeSettings = {
                            viewModel.openSystemHomeSettings()
                        },
                        onTriggerHomeChooser = {
                            viewModel.triggerHomeLauncherChooser()
                        },
                        onRefreshStatus = viewModel::refreshDefaultHomeStatus,
                        onDismiss = { viewModel.setShowDefaultLauncherDialog(false) }
                    )
                }
            }
        }
    }
}
