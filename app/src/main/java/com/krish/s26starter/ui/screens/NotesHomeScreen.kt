package com.krish.s26starter.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.krish.s26starter.data.BlockType
import com.krish.s26starter.data.EditorMode
import com.krish.s26starter.data.NoteFolder
import com.krish.s26starter.data.NoteFontFamily
import com.krish.s26starter.data.NoteItem
import com.krish.s26starter.ui.FILTER_ALL
import com.krish.s26starter.ui.FILTER_PINNED
import com.krish.s26starter.ui.LaylaUiState
import com.krish.s26starter.ui.components.DrawingThumbnailCanvas
import com.krish.s26starter.ui.theme.LaylaFolderColors
import com.krish.s26starter.ui.theme.LocalIsLaylaDark
import com.krish.s26starter.ui.theme.resolveFolderDotColor
import com.krish.s26starter.ui.theme.resolveInkColor
import com.krish.s26starter.ui.theme.resolvePaperTint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesHomeScreen(
    uiState: LaylaUiState,
    onSelectFilter: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleLayout: () -> Unit,
    onCycleTheme: () -> Unit,
    onCreateNote: (EditorMode) -> Unit,
    onOpenNote: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onMoveNoteToFolder: (String, String?) -> Unit,
    onDeleteNote: (String) -> Unit,
    onCreateFolder: (String, String) -> Unit,
    onRenameFolder: (String, String, String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var editingFolder by remember { mutableStateOf<NoteFolder?>(null) }
    var moveFolderForNote by remember { mutableStateOf<NoteItem?>(null) }

    val filteredNotes = uiState.filteredNotes

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Notes",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${filteredNotes.size} ${if (filteredNotes.size == 1) "note" else "notes"} • saved locally",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        IconButton(onClick = onToggleLayout) {
                            Icon(
                                imageVector = if (uiState.isGridLayout) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                                contentDescription = "Toggle layout",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    ThemeModeIconButton(
                        themeMode = uiState.themeMode,
                        onCycleTheme = onCycleTheme,
                    )
                }
            }

            // Search bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    androidx.compose.foundation.text.BasicTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 10.dp),
                        decorationBox = { inner ->
                            if (uiState.searchQuery.isEmpty()) {
                                Text(
                                    text = "Search notes, headings, lists…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                )
                            }
                            inner()
                        },
                    )
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Folder filter strip
            FolderFilterRow(
                notes = uiState.notes,
                folders = uiState.folders,
                selectedFilterId = uiState.selectedFilterId,
                onSelectFilter = onSelectFilter,
                onAddFolder = { showCreateFolderDialog = true },
                onLongPressFolder = { editingFolder = it },
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Notes content
            if (filteredNotes.isEmpty()) {
                EmptyNotesState(
                    hasQuery = uiState.searchQuery.isNotBlank(),
                    onCreateTyped = { onCreateNote(EditorMode.WRITE) },
                    onCreateDrawing = { onCreateNote(EditorMode.DRAW) },
                )
            } else if (uiState.isGridLayout) {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 110.dp,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp,
                ) {
                    items(filteredNotes, key = { it.id }) { note ->
                        val folder = uiState.folders.find { it.id == note.folderId }
                        NotePreviewCard(
                            note = note,
                            folder = folder,
                            isCompact = true,
                            onClick = { onOpenNote(note.id) },
                            onTogglePin = { onTogglePin(note.id) },
                            onMoveFolder = { moveFolderForNote = note },
                            onDelete = { onDeleteNote(note.id) },
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 110.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(filteredNotes, key = { it.id }) { note ->
                        val folder = uiState.folders.find { it.id == note.folderId }
                        NotePreviewCard(
                            note = note,
                            folder = folder,
                            isCompact = false,
                            onClick = { onOpenNote(note.id) },
                            onTogglePin = { onTogglePin(note.id) },
                            onMoveFolder = { moveFolderForNote = note },
                            onDelete = { onDeleteNote(note.id) },
                        )
                    }
                }
            }
        }

        // Dual FAB: Draw Note + Write Note
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SmallFloatingActionButton(
                onClick = { onCreateNote(EditorMode.DRAW) },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Draw,
                    contentDescription = "New drawing note",
                )
            }
            ExtendedFloatingActionButton(
                onClick = { onCreateNote(EditorMode.WRITE) },
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                    )
                },
                text = { Text("New Note", fontWeight = FontWeight.Medium) },
            )
        }
    }

    if (showCreateFolderDialog) {
        FolderEditorDialog(
            title = "New Folder",
            initialName = "",
            initialColorId = "sage",
            showDelete = false,
            onDismiss = { showCreateFolderDialog = false },
            onConfirm = { name, colorId ->
                onCreateFolder(name, colorId)
                showCreateFolderDialog = false
            },
            onDelete = {},
        )
    }

    editingFolder?.let { folder ->
        FolderEditorDialog(
            title = "Edit Folder",
            initialName = folder.name,
            initialColorId = folder.colorId,
            showDelete = true,
            onDismiss = { editingFolder = null },
            onConfirm = { name, colorId ->
                onRenameFolder(folder.id, name, colorId)
                editingFolder = null
            },
            onDelete = {
                onDeleteFolder(folder.id)
                editingFolder = null
            },
        )
    }

    moveFolderForNote?.let { note ->
        MoveToFolderDialog(
            folders = uiState.folders,
            currentFolderId = note.folderId,
            onDismiss = { moveFolderForNote = null },
            onSelectFolder = { folderId ->
                onMoveNoteToFolder(note.id, folderId)
                moveFolderForNote = null
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderFilterRow(
    notes: List<NoteItem>,
    folders: List<NoteFolder>,
    selectedFilterId: String,
    onSelectFilter: (String) -> Unit,
    onAddFolder: () -> Unit,
    onLongPressFolder: (NoteFolder) -> Unit,
) {
    val pinnedCount = notes.count { it.isPinned }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterChipPill(
            label = "All",
            count = notes.size,
            dotColor = null,
            selected = selectedFilterId == FILTER_ALL,
            onClick = { onSelectFilter(FILTER_ALL) },
        )

        FilterChipPill(
            label = "Pinned",
            count = pinnedCount,
            dotColor = MaterialTheme.colorScheme.secondary,
            selected = selectedFilterId == FILTER_PINNED,
            onClick = { onSelectFilter(FILTER_PINNED) },
        )

        folders.forEach { folder ->
            val count = notes.count { it.folderId == folder.id }
            FilterChipPill(
                label = folder.name,
                count = count,
                dotColor = resolveFolderDotColor(folder.colorId),
                selected = selectedFilterId == folder.id,
                onClick = { onSelectFilter(folder.id) },
                onLongClick = { onLongPressFolder(folder) },
            )
        }

        Surface(
            onClick = onAddFolder,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CreateNewFolder,
                    contentDescription = "New folder",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Folder",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FilterChipPill(
    label: String,
    count: Int,
    dotColor: Color?,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = if (selected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        },
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
            )
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.65f),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NotePreviewCard(
    note: NoteItem,
    folder: NoteFolder?,
    isCompact: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveFolder: () -> Unit,
    onDelete: () -> Unit,
) {
    val isDark = LocalIsLaylaDark.current
    val cardBg = resolvePaperTint(note.paperTintId, isDark)
    var showMenu by remember { mutableStateOf(false) }

    val noteFont = when (note.fontFamily) {
        NoteFontFamily.SANS -> FontFamily.SansSerif
        NoteFontFamily.SERIF -> FontFamily.Serif
        NoteFontFamily.MONO -> FontFamily.Monospace
        NoteFontFamily.CURSIVE -> FontFamily.Cursive
    }

    Box {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { showMenu = true },
                ),
            shape = RoundedCornerShape(20.dp),
            color = cardBg,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Live Drawing Preview if note has strokes
                if (note.hasDrawing) {
                    DrawingThumbnailCanvas(
                        strokes = note.strokes,
                        paperStyle = note.canvasStyle,
                        backgroundColor = cardBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isCompact) 118.dp else 156.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp),
                            ),
                    )
                }

                // Title row + Pin indicator
                if (note.title.isNotBlank() || note.isPinned) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = note.title.ifBlank { if (note.hasDrawing) "Untitled Sketch" else "Untitled" },
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = noteFont,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (note.isPinned) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }

                // Rich text blocks preview
                val visibleBlocks = note.blocks.filter { it.text.isNotBlank() }.take(if (isCompact) 4 else 5)
                if (visibleBlocks.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        visibleBlocks.forEach { block ->
                            val inkColor = resolveInkColor(block.colorId, isDark)
                            val prefix = when (block.type) {
                                BlockType.BULLET -> "• "
                                BlockType.CHECKLIST -> if (block.checked) "☑ " else "☐ "
                                BlockType.QUOTE -> "▎ "
                                else -> ""
                            }
                            val fontSize = when (block.type) {
                                BlockType.HEADING_1 -> 15.sp
                                BlockType.HEADING_2 -> 14.sp
                                BlockType.HEADING_3 -> 13.5.sp
                                else -> 12.5.sp
                            }
                            val weight = when {
                                block.isBold -> FontWeight.SemiBold
                                block.type == BlockType.HEADING_1 || block.type == BlockType.HEADING_2 -> FontWeight.SemiBold
                                else -> FontWeight.Normal
                            }
                            Text(
                                text = prefix + block.text,
                                fontFamily = noteFont,
                                fontSize = fontSize,
                                lineHeight = (fontSize.value + 5f).sp,
                                fontWeight = weight,
                                fontStyle = if (block.isItalic || block.type == BlockType.QUOTE) FontStyle.Italic else FontStyle.Normal,
                                textDecoration = if (block.type == BlockType.CHECKLIST && block.checked) {
                                    TextDecoration.LineThrough
                                } else {
                                    TextDecoration.None
                                },
                                color = if (block.type == BlockType.CHECKLIST && block.checked) {
                                    inkColor.copy(alpha = 0.55f)
                                } else {
                                    inkColor.copy(alpha = 0.88f)
                                },
                                maxLines = if (isCompact) 2 else 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Footer metadata: folder pill + timestamp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (folder != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(resolveFolderDotColor(folder.colorId)),
                            )
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else if (note.hasDrawing) {
                        Text(
                            text = "Sketch",
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Text(
                        text = formatRelativeTime(note.updatedAt),
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    )
                }
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            DropdownMenuItem(
                text = { Text(if (note.isPinned) "Unpin note" else "Pin to top") },
                leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null) },
                onClick = {
                    showMenu = false
                    onTogglePin()
                },
            )
            DropdownMenuItem(
                text = { Text("Move to folder") },
                leadingIcon = { Icon(Icons.Rounded.FolderOpen, contentDescription = null) },
                onClick = {
                    showMenu = false
                    onMoveFolder()
                },
            )
            DropdownMenuItem(
                text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                },
                onClick = {
                    showMenu = false
                    onDelete()
                },
            )
        }
    }
}

@Composable
private fun EmptyNotesState(
    hasQuery: Boolean,
    onCreateTyped: () -> Unit,
    onCreateDrawing: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (hasQuery) "No matching notes" else "A quiet blank page",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (hasQuery) {
                    "Try a different keyword or folder."
                } else {
                    "Capture thoughts with rich formatting or sketch freely with your finger."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!hasQuery) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = onCreateTyped,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Write", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Surface(
                        onClick = onCreateDrawing,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.Draw, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Draw", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderEditorDialog(
    title: String,
    initialName: String,
    initialColorId: String,
    showDelete: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
    onDelete: () -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedColor by remember { mutableStateOf(initialColorId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Folder name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LaylaFolderColors.forEach { (colorId, color) ->
                        val isSelected = selectedColor == colorId
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.5.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .clickable { selectedColor = colorId },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color(0xFFF6F3EE),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, selectedColor) },
                enabled = name.trim().isNotEmpty(),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                if (showDelete) {
                    TextButton(onClick = onDelete) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        },
    )
}

@Composable
private fun MoveToFolderDialog(
    folders: List<NoteFolder>,
    currentFolderId: String?,
    onDismiss: () -> Unit,
    onSelectFolder: (String?) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        title = { Text("Move to Folder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FolderSelectRow(
                    name = "No folder",
                    dotColor = null,
                    selected = currentFolderId == null,
                    onClick = { onSelectFolder(null) },
                )
                folders.forEach { folder ->
                    FolderSelectRow(
                        name = folder.name,
                        dotColor = resolveFolderDotColor(folder.colorId),
                        selected = currentFolderId == folder.id,
                        onClick = { onSelectFolder(folder.id) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
private fun FolderSelectRow(
    name: String,
    dotColor: Color?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

private fun formatRelativeTime(timestampMs: Long): String {
    val diffMs = System.currentTimeMillis() - timestampMs
    val minutes = diffMs / 60_000L
    val hours = minutes / 60L
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestampMs))
    }
}
