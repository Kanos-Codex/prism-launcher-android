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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.BulkRenameConfig
import com.example.data.CaseTransformMode
import com.example.data.RenamePreviewItem
import com.example.data.RenameTargetFilter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BulkRenameScreen(
    config: BulkRenameConfig,
    previews: List<RenamePreviewItem>,
    canUndo: Boolean,
    onUpdateConfig: ((BulkRenameConfig) -> BulkRenameConfig) -> Unit,
    onToggleItemSelection: (String) -> Unit,
    onSelectAll: (Boolean) -> Unit,
    onExecuteBatchRename: () -> Unit,
    onUndoLastBatch: () -> Unit,
    onCreateNewWorkspaceItem: (String, Boolean) -> Unit,
    onResetSampleWorkspace: () -> Unit,
    onSuggestRulesWithAi: (String) -> Unit
) {
    var aiRulePrompt by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var createIsFolder by remember { mutableStateOf(true) }
    var createNameInput by remember { mutableStateOf("") }

    val changedCount = remember(previews) {
        previews.count { it.isSelected && it.isChanged && !it.hasConflict }
    }
    val folderCount = remember(previews) {
        previews.count { it.originalItem.isDirectory && it.isSelected }
    }
    val fileCount = remember(previews) {
        previews.count { !it.originalItem.isDirectory && it.isSelected }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Title & Workspace Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Simultaneous Bulk Renamer",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Batch rename folders & files simultaneously with live diff preview",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onResetSampleWorkspace,
                    modifier = Modifier.testTag("bulk_rename_reset_workspace_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset Sample Files & Folders")
                }
            }
        }

        // Low-Latency AI Smart Rule Generator Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "AI SMART RENAME RULE BUILDER (FLASH-LITE)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = aiRulePrompt,
                            onValueChange = { aiRulePrompt = it },
                            placeholder = { Text("e.g., Replace draft with v2 and use snake_case") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bulk_rename_ai_prompt_input")
                        )
                        FilledTonalButton(
                            onClick = { onSuggestRulesWithAi(aiRulePrompt) },
                            modifier = Modifier.testTag("bulk_rename_ai_apply_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Auto-Rule")
                        }
                    }
                }
            }
        }

        // Rename Rules Engine Panel
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "BATCH RENAME RULES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Find & Replace Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = config.findText,
                            onValueChange = { txt -> onUpdateConfig { it.copy(findText = txt) } },
                            label = { Text("Find Text / Regex") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bulk_find_input")
                        )
                        OutlinedTextField(
                            value = config.replaceText,
                            onValueChange = { txt -> onUpdateConfig { it.copy(replaceText = txt) } },
                            label = { Text("Replace With") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bulk_replace_input")
                        )
                    }

                    // Prefix & Suffix Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = config.prefix,
                            onValueChange = { txt -> onUpdateConfig { it.copy(prefix = txt) } },
                            label = { Text("Prefix (Start)") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bulk_prefix_input")
                        )
                        OutlinedTextField(
                            value = config.suffix,
                            onValueChange = { txt -> onUpdateConfig { it.copy(suffix = txt) } },
                            label = { Text("Suffix (End)") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bulk_suffix_input")
                        )
                    }

                    // Case Transformation Chips
                    Text(
                        text = "CASE TRANSFORMATION",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CaseTransformMode.entries, key = { it.name }) { mode ->
                            FilterChip(
                                selected = config.caseMode == mode,
                                onClick = { onUpdateConfig { it.copy(caseMode = mode) } },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("case_chip_${mode.name}")
                            )
                        }
                    }

                    // Toggles Row: Sequential Numbering, Regex, Date Stamp
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = config.enableNumbering,
                            onClick = { onUpdateConfig { it.copy(enableNumbering = !it.enableNumbering) } },
                            label = { Text("Sequential Numbering (_01, _02)") },
                            modifier = Modifier.testTag("toggle_numbering_chip")
                        )
                        FilterChip(
                            selected = config.appendDateStamp,
                            onClick = { onUpdateConfig { it.copy(appendDateStamp = !it.appendDateStamp) } },
                            label = { Text("Date Stamp (_YYYYMMDD)") },
                            modifier = Modifier.testTag("toggle_datestamp_chip")
                        )
                        FilterChip(
                            selected = config.useRegex,
                            onClick = { onUpdateConfig { it.copy(useRegex = !it.useRegex) } },
                            label = { Text("Regex Match") }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    // Target Scope Filter (Files & Folders Simultaneously, Folders Only, Files Only)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RenameTargetFilter.entries.forEach { filter ->
                                FilterChip(
                                    selected = config.targetFilter == filter,
                                    onClick = { onUpdateConfig { it.copy(targetFilter = filter) } },
                                    label = { Text(filter.label) },
                                    modifier = Modifier.testTag("filter_chip_${filter.name}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action Bar: Execute Batch Rename + Undo + Create Test Folder/File
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onExecuteBatchRename,
                    enabled = changedCount > 0,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("execute_batch_rename_button")
                ) {
                    Icon(Icons.Default.DriveFileRenameOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Rename $changedCount Items ($folderCount Folders, $fileCount Files)")
                }

                if (canUndo) {
                    OutlinedButton(
                        onClick = onUndoLastBatch,
                        modifier = Modifier.testTag("undo_batch_rename_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo Batch Rename")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Undo")
                    }
                }
            }
        }

        // Selection & Add Folder/File Toolbar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { onSelectAll(true) }) {
                        Text("Select All")
                    }
                    TextButton(onClick = { onSelectAll(false) }) {
                        Text("Clear")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            createIsFolder = true
                            createNameInput = "New_Folder_Draft"
                            showCreateDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("new_workspace_folder_button")
                    ) {
                        Icon(Icons.Default.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+Folder", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = {
                            createIsFolder = false
                            createNameInput = "notes_draft_item.txt"
                            showCreateDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("new_workspace_file_button")
                    ) {
                        Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+File", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Live Simultaneous Preview List (Folders & Files)
        items(previews, key = { it.originalItem.path }) { preview ->
            val item = preview.originalItem
            val accentColor = if (item.isDirectory) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.primary
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = when {
                            preview.hasConflict -> MaterialTheme.colorScheme.error
                            preview.isChanged && preview.isSelected -> accentColor.copy(alpha = 0.55f)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        },
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onToggleItemSelection(item.path) }
                    .testTag("rename_preview_row_${item.name}"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = preview.isSelected,
                        onCheckedChange = { onToggleItemSelection(item.path) }
                    )

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (item.isDirectory) Icons.Default.Folder else Icons.Default.Description,
                            contentDescription = if (item.isDirectory) "Folder" else "File",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = accentColor.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (item.isDirectory) "FOLDER" else "FILE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                text = "in /${item.parentName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // Current Name -> New Name Diff
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (preview.isChanged) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (preview.isChanged && preview.isSelected) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Renamed to",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = preview.proposedName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (preview.hasConflict) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (preview.isChanged && preview.isSelected && !preview.hasConflict) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Ready to rename",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        Dialog(onDismissRequest = { showCreateDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (createIsFolder) "Create Workspace Folder" else "Create Workspace File",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = createNameInput,
                        onValueChange = { createNameInput = it },
                        label = { Text(if (createIsFolder) "Folder Name" else "File Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showCreateDialog = false }) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onCreateNewWorkspaceItem(createNameInput, createIsFolder)
                                showCreateDialog = false
                            }
                        ) {
                            Text("Create")
                        }
                    }
                }
            }
        }
    }
}
