package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.ThemeProfileEntity
import com.example.ui.theme.AccentSwatchPalette
import java.util.Locale
import kotlin.math.roundToInt

private enum class EditableColorSlot(val label: String) {
    PRIMARY("Primary Accent"),
    SECONDARY("Secondary Accent"),
    TERTIARY("Tertiary Glow"),
    BACKGROUND("Launcher Backdrop"),
    SURFACE("Glass Card Surface")
}

@Composable
fun ThemeStudioScreen(
    themes: List<ThemeProfileEntity>,
    activeTheme: ThemeProfileEntity?,
    onSelectTheme: (Long) -> Unit,
    onUpdateActiveTheme: (ThemeProfileEntity) -> Unit,
    onSaveNewCustomTheme: (String, ThemeProfileEntity) -> Unit
) {
    val current = activeTheme ?: themes.firstOrNull() ?: return
    var selectedColorSlot by remember { mutableStateOf(EditableColorSlot.PRIMARY) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var newThemeName by remember { mutableStateOf("${current.name} Custom") }

    val activeSlotHex = when (selectedColorSlot) {
        EditableColorSlot.PRIMARY -> current.primaryHex
        EditableColorSlot.SECONDARY -> current.secondaryHex
        EditableColorSlot.TERTIARY -> current.tertiaryHex
        EditableColorSlot.BACKGROUND -> current.backgroundHex
        EditableColorSlot.SURFACE -> current.surfaceHex
    }

    val redChannel = ((activeSlotHex shr 16) and 0xFF).toInt()
    val greenChannel = ((activeSlotHex shr 8) and 0xFF).toInt()
    val blueChannel = (activeSlotHex and 0xFF).toInt()

    fun updateSlotHex(newHex: Long) {
        val updated = when (selectedColorSlot) {
            EditableColorSlot.PRIMARY -> current.copy(primaryHex = newHex)
            EditableColorSlot.SECONDARY -> current.copy(secondaryHex = newHex)
            EditableColorSlot.TERTIARY -> current.copy(tertiaryHex = newHex)
            EditableColorSlot.BACKGROUND -> current.copy(backgroundHex = newHex)
            EditableColorSlot.SURFACE -> current.copy(surfaceHex = newHex)
        }
        onUpdateActiveTheme(updated)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Theme & Live Color Studio",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Customize launcher themes, live RGB channels, corner geometry & density",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        newThemeName = "${current.name} Remix"
                        showSaveDialog = true
                    },
                    modifier = Modifier.testTag("save_new_theme_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Preset")
                }
            }
        }

        // Theme Presets Carousel
        item {
            Text(
                text = "CURATED & SAVED THEME PROFILES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(themes, key = { it.id }) { profile ->
                    val isSelected = profile.id == current.id
                    val pColor = Color(profile.primaryHex)
                    val sColor = Color(profile.secondaryHex)
                    val bgColor = Color(profile.backgroundHex)

                    Card(
                        modifier = Modifier
                            .width(168.dp)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) pColor else pColor.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onSelectTheme(profile.id) }
                            .testTag("theme_preset_card_${profile.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = bgColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(pColor)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(sColor)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(profile.tertiaryHex))
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = pColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${profile.gridColumns} cols • ${profile.globalCornerRadiusDp}dp radius",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }

        // Live Color Channel Editor
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "LIVE COLOR MATRIX EDITOR",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "#%06X", activeSlotHex and 0xFFFFFF),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(activeSlotHex)
                        )
                    }

                    // Color Slot Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EditableColorSlot.entries, key = { it.name }) { slot ->
                            val slotColor = when (slot) {
                                EditableColorSlot.PRIMARY -> Color(current.primaryHex)
                                EditableColorSlot.SECONDARY -> Color(current.secondaryHex)
                                EditableColorSlot.TERTIARY -> Color(current.tertiaryHex)
                                EditableColorSlot.BACKGROUND -> Color(current.backgroundHex)
                                EditableColorSlot.SURFACE -> Color(current.surfaceHex)
                            }
                            FilterChip(
                                selected = selectedColorSlot == slot,
                                onClick = { selectedColorSlot = slot },
                                label = { Text(slot.label) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(slotColor)
                                            .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                                    )
                                },
                                modifier = Modifier.testTag("color_slot_${slot.name}")
                            )
                        }
                    }

                    // Quick Swatch Bar
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(AccentSwatchPalette, key = { it.first }) { (_, hex) ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (activeSlotHex == hex) 2.5.dp else 1.dp,
                                        color = if (activeSlotHex == hex) Color.White else Color.Black.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    )
                                    .clickable { updateSlotHex(hex) }
                            )
                        }
                    }

                    // RGB Channel Sliders
                    RgbChannelSlider(
                        label = "R",
                        value = redChannel,
                        tint = Color(0xFFFF5252),
                        onValueChange = { r ->
                            val combined = 0xFF000000L or ((r.toLong() and 0xFF) shl 16) or ((greenChannel.toLong() and 0xFF) shl 8) or (blueChannel.toLong() and 0xFF)
                            updateSlotHex(combined)
                        }
                    )
                    RgbChannelSlider(
                        label = "G",
                        value = greenChannel,
                        tint = Color(0xFF00E676),
                        onValueChange = { g ->
                            val combined = 0xFF000000L or ((redChannel.toLong() and 0xFF) shl 16) or ((g.toLong() and 0xFF) shl 8) or (blueChannel.toLong() and 0xFF)
                            updateSlotHex(combined)
                        }
                    )
                    RgbChannelSlider(
                        label = "B",
                        value = blueChannel,
                        tint = Color(0xFF40C4FF),
                        onValueChange = { b ->
                            val combined = 0xFF000000L or ((redChannel.toLong() and 0xFF) shl 16) or ((greenChannel.toLong() and 0xFF) shl 8) or (b.toLong() and 0xFF)
                            updateSlotHex(combined)
                        }
                    )
                }
            }
        }

        // Resizable Geometry, Grid Density & Typography Controls
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "RESIZABLE GEOMETRY, DENSITY & TYPOGRAPHY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Corner Radius Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Global Corner Radius", style = MaterialTheme.typography.bodyLarge)
                            Text("${current.globalCornerRadiusDp} dp", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = current.globalCornerRadiusDp.toFloat(),
                            onValueChange = { r ->
                                onUpdateActiveTheme(current.copy(globalCornerRadiusDp = r.roundToInt()))
                            },
                            valueRange = 0f..36f,
                            modifier = Modifier.testTag("theme_corner_radius_slider")
                        )
                    }

                    // Card Glass Opacity Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Surface Glass Opacity", style = MaterialTheme.typography.bodyLarge)
                            Text("${(current.cardGlassAlpha * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = current.cardGlassAlpha,
                            onValueChange = { alpha ->
                                onUpdateActiveTheme(current.copy(cardGlassAlpha = alpha))
                            },
                            valueRange = 0.40f..1.0f,
                            modifier = Modifier.testTag("theme_glass_alpha_slider")
                        )
                    }

                    // App Drawer Icon Scale Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Resizable App Icon Scale", style = MaterialTheme.typography.bodyLarge)
                            Text(String.format(Locale.US, "%.2fx", current.iconScale), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = current.iconScale,
                            onValueChange = { scale ->
                                onUpdateActiveTheme(current.copy(iconScale = scale))
                            },
                            valueRange = 0.85f..1.35f,
                            modifier = Modifier.testTag("theme_icon_scale_slider")
                        )
                    }

                    // App Grid Columns (3, 4, 5, 6)
                    Text(
                        text = "LAUNCHER APP DRAWER COLUMNS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 4, 5, 6).forEach { cols ->
                            FilterChip(
                                selected = current.gridColumns == cols,
                                onClick = { onUpdateActiveTheme(current.copy(gridColumns = cols)) },
                                label = { Text("$cols Columns") },
                                modifier = Modifier.testTag("grid_cols_chip_$cols")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    // Font Family Selector
                    Text(
                        text = "SYSTEM LAUNCHER FONT FAMILY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    val fontOptions = listOf(
                        "SPACE_GROTESK" to "Space Grotesk",
                        "PLUS_JAKARTA" to "Plus Jakarta Sans",
                        "JETBRAINS_MONO" to "JetBrains Mono"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(fontOptions, key = { it.first }) { (key, label) ->
                            FilterChip(
                                selected = current.fontFamilyKey == key,
                                onClick = { onUpdateActiveTheme(current.copy(fontFamilyKey = key)) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("font_family_chip_$key")
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        Dialog(onDismissRequest = { showSaveDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Save Custom Theme Preset",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = newThemeName,
                        onValueChange = { newThemeName = it },
                        label = { Text("Theme Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showSaveDialog = false }) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onSaveNewCustomTheme(newThemeName, current)
                                showSaveDialog = false
                            }
                        ) {
                            Text("Save Theme")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RgbChannelSlider(
    label: String,
    value: Int,
    tint: Color,
    onValueChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = tint,
            modifier = Modifier.width(18.dp)
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(
                thumbColor = tint,
                activeTrackColor = tint
            ),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value.toString().padStart(3, ' '),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.width(30.dp)
        )
    }
}
