package com.krish.s26starter.data

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class BlockType {
    PARAGRAPH,
    HEADING_1,
    HEADING_2,
    HEADING_3,
    BULLET,
    CHECKLIST,
    QUOTE,
}

@Serializable
enum class NoteFontFamily(val label: String) {
    SANS("Clean"),
    SERIF("Editorial"),
    MONO("Mono"),
    CURSIVE("Script"),
}

@Serializable
enum class NoteTextSize(val label: String, val scale: Float) {
    SMALL("Small", 0.9f),
    MEDIUM("Medium", 1.0f),
    LARGE("Large", 1.15f),
    EXTRA_LARGE("XL", 1.3f),
}

@Serializable
enum class CanvasPaperStyle(val label: String) {
    BLANK("Blank"),
    DOTTED("Dotted"),
    LINED("Lined"),
}

@Serializable
enum class EditorMode {
    WRITE,
    DRAW,
}

enum class DrawingTool {
    PEN,
    HIGHLIGHTER,
    ERASER,
}

@Serializable
data class NoteFolder(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colorId: String = "sage",
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class NoteBlock(
    val id: String = UUID.randomUUID().toString(),
    val type: BlockType = BlockType.PARAGRAPH,
    val text: String = "",
    val checked: Boolean = false,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val colorId: String = "default",
)

@Serializable
data class StrokePoint(
    val x: Float,
    val y: Float,
)

@Serializable
data class DrawingStroke(
    val id: String = UUID.randomUUID().toString(),
    val points: List<StrokePoint> = emptyList(),
    val colorId: String = "default",
    val widthFraction: Float = 0.008f,
    val isHighlighter: Boolean = false,
)

@Serializable
data class NoteItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val blocks: List<NoteBlock> = listOf(NoteBlock()),
    val strokes: List<DrawingStroke> = emptyList(),
    val folderId: String? = null,
    val isPinned: Boolean = false,
    val paperTintId: String = "default",
    val fontFamily: NoteFontFamily = NoteFontFamily.SANS,
    val textSize: NoteTextSize = NoteTextSize.MEDIUM,
    val canvasStyle: CanvasPaperStyle = CanvasPaperStyle.DOTTED,
    val preferredMode: EditorMode = EditorMode.WRITE,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val hasTextContent: Boolean
        get() = title.isNotBlank() || blocks.any { it.text.isNotBlank() }

    val hasDrawing: Boolean
        get() = strokes.isNotEmpty()

    val isEmpty: Boolean
        get() = !hasTextContent && !hasDrawing

    fun plainTextPreview(): String {
        return blocks
            .filter { it.text.isNotBlank() }
            .joinToString("\n") { block ->
                when (block.type) {
                    BlockType.BULLET -> "• ${block.text}"
                    BlockType.CHECKLIST -> "${if (block.checked) "☑" else "☐"} ${block.text}"
                    BlockType.QUOTE -> "“${block.text}”"
                    else -> block.text
                }
            }
    }
}

@Serializable
data class NotesStoreData(
    val notes: List<NoteItem> = emptyList(),
    val folders: List<NoteFolder> = emptyList(),
)
