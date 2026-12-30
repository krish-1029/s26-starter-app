package com.krish.s26starter.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.krish.s26starter.data.BlockType
import com.krish.s26starter.data.CanvasPaperStyle
import com.krish.s26starter.data.DrawingStroke
import com.krish.s26starter.data.DrawingTool
import com.krish.s26starter.data.EditorMode
import com.krish.s26starter.data.NoteBlock
import com.krish.s26starter.data.NoteFolder
import com.krish.s26starter.data.NoteFontFamily
import com.krish.s26starter.data.NoteItem
import com.krish.s26starter.data.NoteTextSize
import com.krish.s26starter.ui.components.DrawingThumbnailCanvas
import com.krish.s26starter.ui.components.InteractiveDrawingCanvas
import com.krish.s26starter.ui.theme.LaylaInkSwatches
import com.krish.s26starter.ui.theme.LaylaPaperTints
import com.krish.s26starter.ui.theme.LocalIsLaylaDark
import com.krish.s26starter.ui.theme.resolveFolderDotColor
import com.krish.s26starter.ui.theme.resolveInkColor
import com.krish.s26starter.ui.theme.resolvePaperTint
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    note: NoteItem,
    folders: List<NoteFolder>,
    onUpdateNote: (NoteItem) -> Unit,
    onDeleteNote: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsLaylaDark.current
    val paperBg = resolvePaperTint(note.paperTintId, isDark)

    var mode by remember(note.id) { mutableStateOf(note.preferredMode) }
    var focusedBlockId by remember(note.id) { mutableStateOf(note.blocks.firstOrNull()?.id) }
    var showColorRow by remember { mutableStateOf(false) }
    var showStyleSheet by remember { mutableStateOf(false) }

    // Drawing state
    var activeTool by remember { mutableStateOf(DrawingTool.PEN) }
    var activeInkId by remember { mutableStateOf("default") }
    var activeStrokeWidth by remember { mutableFloatStateOf(0.009f) }
    val undoStack = remember(note.id) { mutableStateListOf<List<DrawingStroke>>() }
    val redoStack = remember(note.id) { mutableStateListOf<List<DrawingStroke>>() }

    val noteFont = when (note.fontFamily) {
        NoteFontFamily.SANS -> FontFamily.SansSerif
        NoteFontFamily.SERIF -> FontFamily.Serif
        NoteFontFamily.MONO -> FontFamily.Monospace
        NoteFontFamily.CURSIVE -> FontFamily.Cursive
    }

    val activeBlock = note.blocks.find { it.id == focusedBlockId } ?: note.blocks.firstOrNull()

    fun updateActiveBlock(transform: (NoteBlock) -> NoteBlock) {
        val targetId = activeBlock?.id ?: return
        val nextBlocks = note.blocks.map { if (it.id == targetId) transform(it) else it }
        onUpdateNote(note.copy(blocks = nextBlocks))
    }

    fun addBlockAfter(afterBlockId: String?, type: BlockType = BlockType.PARAGRAPH) {
        val newBlock = NoteBlock(id = UUID.randomUUID().toString(), type = type)
        val idx = note.blocks.indexOfFirst { it.id == afterBlockId }
        val nextBlocks = if (idx >= 0) {
            note.blocks.toMutableList().apply { add(idx + 1, newBlock) }
        } else {
            note.blocks + newBlock
        }
        focusedBlockId = newBlock.id
        onUpdateNote(note.copy(blocks = nextBlocks))
    }

    fun removeBlock(blockId: String) {
        if (note.blocks.size <= 1) return
        val idx = note.blocks.indexOfFirst { it.id == blockId }
        val nextBlocks = note.blocks.filterNot { it.id == blockId }
        focusedBlockId = nextBlocks.getOrNull((idx - 1).coerceAtLeast(0))?.id
        onUpdateNote(note.copy(blocks = nextBlocks))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(paperBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Editor Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }

            // Segmented Write / Draw Pill
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    ModeSegmentButton(
                        label = "Write",
                        icon = Icons.Rounded.Edit,
                        selected = mode == EditorMode.WRITE,
                        onClick = {
                            mode = EditorMode.WRITE
                            onUpdateNote(note.copy(preferredMode = EditorMode.WRITE))
                        },
                    )
                    ModeSegmentButton(
                        label = "Draw",
                        icon = Icons.Rounded.Draw,
                        selected = mode == EditorMode.DRAW,
                        onClick = {
                            mode = EditorMode.DRAW
                            onUpdateNote(note.copy(preferredMode = EditorMode.DRAW))
                        },
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onUpdateNote(note.copy(isPinned = !note.isPinned)) }) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "Pin",
                        tint = if (note.isPinned) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
                IconButton(onClick = { showStyleSheet = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Note style",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDeleteNote) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete note",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Main Editor Body
        if (mode == EditorMode.WRITE) {
            val folder = folders.find { it.id == note.folderId }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Metadata strip (folder + font/size badge)
                item(key = "meta-strip") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { showStyleSheet = true },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (folder != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(resolveFolderDotColor(folder.colorId)),
                                    )
                                    Text(
                                        text = folder.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.FolderOpen,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "Add to folder",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { showStyleSheet = true },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f),
                        ) {
                            Text(
                                text = "${note.fontFamily.label} • ${note.textSize.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                // Title field
                item(key = "title-field") {
                    BasicTextField(
                        value = note.title,
                        onValueChange = { onUpdateNote(note.copy(title = it)) },
                        textStyle = TextStyle(
                            fontFamily = noteFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = (26f * note.textSize.scale).sp,
                            lineHeight = (32f * note.textSize.scale).sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 4.dp),
                        decorationBox = { inner ->
                            if (note.title.isEmpty()) {
                                Text(
                                    text = "Title",
                                    fontFamily = noteFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (26f * note.textSize.scale).sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                )
                            }
                            inner()
                        },
                    )
                }

                // Inline drawing thumbnail if note also has a sketch
                if (note.hasDrawing) {
                    item(key = "drawing-banner") {
                        Surface(
                            onClick = { mode = EditorMode.DRAW },
                            shape = RoundedCornerShape(16.dp),
                            color = paperBg,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box {
                                DrawingThumbnailCanvas(
                                    strokes = note.strokes,
                                    paperStyle = note.canvasStyle,
                                    backgroundColor = paperBg,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp),
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Draw,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = "Edit sketch",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Rich Text Blocks
                itemsIndexed(note.blocks, key = { _, b -> b.id }) { index, block ->
                    RichBlockRow(
                        block = block,
                        fontFamily = noteFont,
                        sizeScale = note.textSize.scale,
                        isDark = isDark,
                        isFocused = focusedBlockId == block.id,
                        canRemove = note.blocks.size > 1,
                        onFocus = { focusedBlockId = block.id },
                        onTextChange = { newText ->
                            val nextBlocks = note.blocks.map {
                                if (it.id == block.id) it.copy(text = newText) else it
                            }
                            onUpdateNote(note.copy(blocks = nextBlocks))
                        },
                        onToggleChecked = {
                            val nextBlocks = note.blocks.map {
                                if (it.id == block.id) it.copy(checked = !it.checked) else it
                            }
                            onUpdateNote(note.copy(blocks = nextBlocks))
                        },
                        onRemove = { removeBlock(block.id) },
                        placeholder = if (index == 0) "Start writing…" else "Type here…",
                    )
                }

                // Add block helper
                item(key = "add-block-btn") {
                    Surface(
                        onClick = { addBlockAfter(focusedBlockId ?: note.blocks.lastOrNull()?.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Add block",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Bottom Formatting Bar (Write Mode)
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AnimatedVisibility(visible = showColorRow) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LaylaInkSwatches.forEach { swatch ->
                                val color = if (isDark) swatch.darkColor else swatch.lightColor
                                val selected = (activeBlock?.colorId ?: "default") == swatch.id
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            shape = CircleShape,
                                        )
                                        .clickable {
                                            updateActiveBlock { it.copy(colorId = swatch.id) }
                                        },
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FormatTextChip("H1", activeBlock?.type == BlockType.HEADING_1) {
                            updateActiveBlock {
                                it.copy(type = if (it.type == BlockType.HEADING_1) BlockType.PARAGRAPH else BlockType.HEADING_1)
                            }
                        }
                        FormatTextChip("H2", activeBlock?.type == BlockType.HEADING_2) {
                            updateActiveBlock {
                                it.copy(type = if (it.type == BlockType.HEADING_2) BlockType.PARAGRAPH else BlockType.HEADING_2)
                            }
                        }
                        FormatTextChip("H3", activeBlock?.type == BlockType.HEADING_3) {
                            updateActiveBlock {
                                it.copy(type = if (it.type == BlockType.HEADING_3) BlockType.PARAGRAPH else BlockType.HEADING_3)
                            }
                        }
                        FormatIconChip(
                            icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            description = "Bullet",
                            selected = activeBlock?.type == BlockType.BULLET,
                            onClick = {
                                updateActiveBlock {
                                    it.copy(type = if (it.type == BlockType.BULLET) BlockType.PARAGRAPH else BlockType.BULLET)
                                }
                            },
                        )
                        FormatIconChip(
                            icon = Icons.Rounded.CheckBox,
                            description = "Checklist",
                            selected = activeBlock?.type == BlockType.CHECKLIST,
                            onClick = {
                                updateActiveBlock {
                                    it.copy(type = if (it.type == BlockType.CHECKLIST) BlockType.PARAGRAPH else BlockType.CHECKLIST)
                                }
                            },
                        )
                        FormatIconChip(
                            icon = Icons.Rounded.FormatQuote,
                            description = "Quote",
                            selected = activeBlock?.type == BlockType.QUOTE,
                            onClick = {
                                updateActiveBlock {
                                    it.copy(type = if (it.type == BlockType.QUOTE) BlockType.PARAGRAPH else BlockType.QUOTE)
                                }
                            },
                        )
                        FormatIconChip(
                            icon = Icons.Rounded.FormatBold,
                            description = "Bold",
                            selected = activeBlock?.isBold == true,
                            onClick = { updateActiveBlock { it.copy(isBold = !it.isBold) } },
                        )
                        FormatIconChip(
                            icon = Icons.Rounded.FormatItalic,
                            description = "Italic",
                            selected = activeBlock?.isItalic == true,
                            onClick = { updateActiveBlock { it.copy(isItalic = !it.isItalic) } },
                        )
                        FormatIconChip(
                            icon = Icons.Rounded.FormatColorText,
                            description = "Text color",
                            selected = showColorRow || (activeBlock?.colorId != null && activeBlock.colorId != "default"),
                            onClick = { showColorRow = !showColorRow },
                        )
                        FormatIconChip(
                            icon = Icons.Rounded.Add,
                            description = "New block",
                            selected = false,
                            onClick = { addBlockAfter(focusedBlockId) },
                        )
                    }
                }
            }
        } else {
            // DRAW MODE
            // Optional title strip at top of canvas
            BasicTextField(
                value = note.title,
                onValueChange = { onUpdateNote(note.copy(title = it)) },
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = noteFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                decorationBox = { inner ->
                    if (note.title.isEmpty()) {
                        Text(
                            text = "Sketch title…",
                            fontFamily = noteFont,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        )
                    }
                    inner()
                },
            )

            // Interactive Finger-Drawing Canvas
            InteractiveDrawingCanvas(
                strokes = note.strokes,
                activeTool = activeTool,
                activeColorId = activeInkId,
                strokeWidthFraction = activeStrokeWidth,
                paperStyle = note.canvasStyle,
                backgroundColor = paperBg,
                onStrokeAdded = { stroke ->
                    undoStack.add(note.strokes)
                    redoStack.clear()
                    onUpdateNote(note.copy(strokes = note.strokes + stroke))
                },
                onStrokesErased = { remaining ->
                    undoStack.add(note.strokes)
                    redoStack.clear()
                    onUpdateNote(note.copy(strokes = remaining))
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(22.dp),
                    ),
            )

            // Floating Drawing Dock
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Row 1: Tools + Undo/Redo/Grid/Clear
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ToolPill(
                                label = "Pen",
                                icon = Icons.Rounded.Edit,
                                selected = activeTool == DrawingTool.PEN,
                                onClick = { activeTool = DrawingTool.PEN },
                            )
                            ToolPill(
                                label = "Marker",
                                icon = Icons.Rounded.Brush,
                                selected = activeTool == DrawingTool.HIGHLIGHTER,
                                onClick = { activeTool = DrawingTool.HIGHLIGHTER },
                            )
                            ToolPill(
                                label = "Erase",
                                icon = Icons.Rounded.AutoFixHigh,
                                selected = activeTool == DrawingTool.ERASER,
                                onClick = { activeTool = DrawingTool.ERASER },
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (undoStack.isEmpty()) return@IconButton
                                    val prev = undoStack.removeAt(undoStack.lastIndex)
                                    redoStack.add(note.strokes)
                                    onUpdateNote(note.copy(strokes = prev))
                                },
                                enabled = undoStack.isNotEmpty(),
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                                    contentDescription = "Undo",
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (redoStack.isEmpty()) return@IconButton
                                    val next = redoStack.removeAt(redoStack.lastIndex)
                                    undoStack.add(note.strokes)
                                    onUpdateNote(note.copy(strokes = next))
                                },
                                enabled = redoStack.isNotEmpty(),
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Redo,
                                    contentDescription = "Redo",
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    val nextStyle = when (note.canvasStyle) {
                                        CanvasPaperStyle.BLANK -> CanvasPaperStyle.DOTTED
                                        CanvasPaperStyle.DOTTED -> CanvasPaperStyle.LINED
                                        CanvasPaperStyle.LINED -> CanvasPaperStyle.BLANK
                                    }
                                    onUpdateNote(note.copy(canvasStyle = nextStyle))
                                },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GridOn,
                                    contentDescription = "Cycle paper grid",
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (note.strokes.isNotEmpty()) {
                                        undoStack.add(note.strokes)
                                        redoStack.clear()
                                        onUpdateNote(note.copy(strokes = emptyList()))
                                    }
                                },
                                enabled = note.strokes.isNotEmpty(),
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = "Clear canvas",
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }

                    // Row 2: Stroke sizes + Soft ink color palette
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val sizes = listOf(0.005f to 7.dp, 0.009f to 11.dp, 0.015f to 15.dp, 0.024f to 19.dp)
                        sizes.forEach { (fraction, dotDp) ->
                            val selected = activeStrokeWidth == fraction
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainerLow
                                    )
                                    .clickable { activeStrokeWidth = fraction },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(dotDp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onSurface),
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(22.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant),
                        )

                        LaylaInkSwatches.forEach { swatch ->
                            val color = if (isDark) swatch.darkColor else swatch.lightColor
                            val selected = activeInkId == swatch.id && activeTool != DrawingTool.ERASER
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = CircleShape,
                                    )
                                    .clickable {
                                        activeInkId = swatch.id
                                        if (activeTool == DrawingTool.ERASER) {
                                            activeTool = DrawingTool.PEN
                                        }
                                    },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showStyleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showStyleSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            NoteStyleSheetContent(
                note = note,
                folders = folders,
                isDark = isDark,
                onUpdateNote = onUpdateNote,
            )
        }
    }
}

@Composable
private fun RichBlockRow(
    block: NoteBlock,
    fontFamily: FontFamily,
    sizeScale: Float,
    isDark: Boolean,
    isFocused: Boolean,
    canRemove: Boolean,
    onFocus: () -> Unit,
    onTextChange: (String) -> Unit,
    onToggleChecked: () -> Unit,
    onRemove: () -> Unit,
    placeholder: String,
) {
    val baseSp = when (block.type) {
        BlockType.HEADING_1 -> 23f
        BlockType.HEADING_2 -> 19f
        BlockType.HEADING_3 -> 16.5f
        BlockType.QUOTE -> 15.5f
        else -> 15.5f
    }
    val scaledSp = (baseSp * sizeScale).sp
    val fontWeight = when {
        block.isBold -> FontWeight.Bold
        block.type == BlockType.HEADING_1 -> FontWeight.Bold
        block.type == BlockType.HEADING_2 || block.type == BlockType.HEADING_3 -> FontWeight.SemiBold
        else -> FontWeight.Normal
    }
    val inkColor = resolveInkColor(block.colorId, isDark)
    val effectiveColor = if (block.type == BlockType.CHECKLIST && block.checked) {
        inkColor.copy(alpha = 0.5f)
    } else {
        inkColor
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (block.type == BlockType.QUOTE) {
                    Modifier
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f),
                            RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                } else {
                    Modifier.padding(vertical = 2.dp)
                }
            ),
        verticalAlignment = Alignment.Top,
    ) {
        when (block.type) {
            BlockType.BULLET -> {
                Text(
                    text = "•",
                    fontSize = scaledSp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 10.dp, top = 1.dp),
                )
            }
            BlockType.CHECKLIST -> {
                Icon(
                    imageVector = if (block.checked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                    contentDescription = "Toggle check",
                    tint = if (block.checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(end = 10.dp, top = 2.dp)
                        .size(21.dp)
                        .clickable { onToggleChecked() },
                )
            }
            BlockType.QUOTE -> {
                Box(
                    modifier = Modifier
                        .padding(end = 10.dp, top = 3.dp)
                        .width(3.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.secondary),
                )
            }
            else -> Unit
        }

        BasicTextField(
            value = block.text,
            onValueChange = onTextChange,
            textStyle = TextStyle(
                fontFamily = fontFamily,
                fontSize = scaledSp,
                lineHeight = (baseSp * sizeScale + 8f).sp,
                fontWeight = fontWeight,
                fontStyle = if (block.isItalic || block.type == BlockType.QUOTE) FontStyle.Italic else FontStyle.Normal,
                textDecoration = if (block.type == BlockType.CHECKLIST && block.checked) {
                    TextDecoration.LineThrough
                } else {
                    TextDecoration.None
                },
                color = effectiveColor,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { if (it.isFocused) onFocus() },
            decorationBox = { inner ->
                if (block.text.isEmpty()) {
                    Text(
                        text = when (block.type) {
                            BlockType.HEADING_1 -> "Heading 1"
                            BlockType.HEADING_2 -> "Heading 2"
                            BlockType.HEADING_3 -> "Heading 3"
                            BlockType.CHECKLIST -> "To-do item"
                            BlockType.BULLET -> "List item"
                            BlockType.QUOTE -> "Quote"
                            BlockType.PARAGRAPH -> placeholder
                        },
                        fontFamily = fontFamily,
                        fontSize = scaledSp,
                        fontWeight = fontWeight,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f),
                    )
                }
                inner()
            },
        )

        if (isFocused && canRemove) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(26.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove block",
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
            }
        }
    }
}

@Composable
private fun ModeSegmentButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FormatTextChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun FormatIconChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
    ) {
        Box(
            modifier = Modifier.padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                modifier = Modifier.size(19.dp),
                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ToolPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NoteStyleSheetContent(
    note: NoteItem,
    folders: List<NoteFolder>,
    isDark: Boolean,
    onUpdateNote: (NoteItem) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            text = "Note Appearance & Organization",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Paper Tint
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Paper Tint",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LaylaPaperTints.forEach { tint ->
                    val swatchColor = if (isDark) tint.darkColor else tint.lightColor
                    val selected = note.paperTintId == tint.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.clickable {
                            onUpdateNote(note.copy(paperTintId = tint.id))
                        },
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Text(
                            text = tint.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Font Family
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Typography",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NoteFontFamily.entries.forEach { family ->
                    val selected = note.fontFamily == family
                    Surface(
                        onClick = { onUpdateNote(note.copy(fontFamily = family)) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = family.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        // Text Size
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Text Size",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NoteTextSize.entries.forEach { size ->
                    val selected = note.textSize == size
                    Surface(
                        onClick = { onUpdateNote(note.copy(textSize = size)) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = size.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        // Canvas Grid Style
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Drawing Canvas Paper",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CanvasPaperStyle.entries.forEach { style ->
                    val selected = note.canvasStyle == style
                    Surface(
                        onClick = { onUpdateNote(note.copy(canvasStyle = style)) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = style.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        // Folder Picker
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Folder",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val noneSelected = note.folderId == null
                Surface(
                    onClick = { onUpdateNote(note.copy(folderId = null)) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (noneSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Text(
                        text = "None",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
                folders.forEach { folder ->
                    val selected = note.folderId == folder.id
                    Surface(
                        onClick = { onUpdateNote(note.copy(folderId = folder.id)) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(resolveFolderDotColor(folder.colorId)),
                            )
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
