package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LauncherDao {
    // --- Menu Items (Main Menu & Nested Sub-Menus) ---
    @Query("SELECT * FROM menu_items ORDER BY sortOrder ASC, id ASC")
    fun observeAllMenuItems(): Flow<List<MenuItemEntity>>

    @Query("SELECT * FROM menu_items ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllMenuItemsOnce(): List<MenuItemEntity>

    @Query("SELECT * FROM menu_items WHERE parentMenuId IS NULL ORDER BY sortOrder ASC, id ASC")
    suspend fun getMainMenuItemsOnce(): List<MenuItemEntity>

    @Query("SELECT * FROM menu_items WHERE parentMenuId = :parentId ORDER BY sortOrder ASC, id ASC")
    suspend fun getSubMenuItemsOnce(parentId: Long): List<MenuItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItems(items: List<MenuItemEntity>)

    @Update
    suspend fun updateMenuItem(item: MenuItemEntity)

    @Update
    suspend fun updateMenuItems(items: List<MenuItemEntity>)

    @Query("DELETE FROM menu_items WHERE id = :id OR parentMenuId = :id")
    suspend fun deleteMenuItemAndChildren(id: Long)

    @Query("DELETE FROM menu_items")
    suspend fun clearAllMenuItems()

    // --- Hidden Apps Vault ---
    @Query("SELECT * FROM hidden_apps ORDER BY label ASC")
    fun observeHiddenApps(): Flow<List<HiddenAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHiddenApp(app: HiddenAppEntity)

    @Query("DELETE FROM hidden_apps WHERE packageName = :packageName")
    suspend fun removeHiddenApp(packageName: String)

    @Query("DELETE FROM hidden_apps")
    suspend fun clearAllHiddenApps()

    // --- Resizable Widgets ---
    @Query("SELECT * FROM resizable_widgets ORDER BY sortOrder ASC, id ASC")
    fun observeAllWidgets(): Flow<List<ResizableWidgetEntity>>

    @Query("SELECT * FROM resizable_widgets ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllWidgetsOnce(): List<ResizableWidgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWidgets(widgets: List<ResizableWidgetEntity>)

    @Update
    suspend fun updateWidget(widget: ResizableWidgetEntity)

    @Update
    suspend fun updateWidgets(widgets: List<ResizableWidgetEntity>)

    // --- Theme Profiles ---
    @Query("SELECT * FROM theme_profiles ORDER BY id ASC")
    fun observeAllThemes(): Flow<List<ThemeProfileEntity>>

    @Query("SELECT * FROM theme_profiles ORDER BY id ASC")
    suspend fun getAllThemesOnce(): List<ThemeProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTheme(theme: ThemeProfileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThemes(themes: List<ThemeProfileEntity>)

    @Update
    suspend fun updateTheme(theme: ThemeProfileEntity)

    @Query("UPDATE theme_profiles SET isSelected = (id = :selectedId)")
    suspend fun selectThemeById(selectedId: Long)
}
