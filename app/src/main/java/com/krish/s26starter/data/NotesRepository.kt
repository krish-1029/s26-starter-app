package com.krish.s26starter.data

import android.content.Context
import com.krish.s26starter.ui.theme.ThemeMode
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class NotesRepository(context: Context) {
    private val appContext = context.applicationContext
    private val storeFile = File(appContext.filesDir, "layla_notes_v1.json")
    private val prefs = appContext.getSharedPreferences("layla_prefs", Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    fun loadStore(): NotesStoreData {
        if (!storeFile.exists()) {
            val seeded = createInitialSeedData()
            saveStore(seeded)
            return seeded
        }
        return runCatching {
            val raw = storeFile.readText()
            json.decodeFromString<NotesStoreData>(raw)
        }.getOrElse {
            NotesStoreData()
        }
    }

    fun saveStore(data: NotesStoreData) {
        runCatching {
            val tmpFile = File(appContext.filesDir, "layla_notes_v1.json.tmp")
            tmpFile.writeText(json.encodeToString(data))
            if (!tmpFile.renameTo(storeFile)) {
                storeFile.writeText(tmpFile.readText())
                tmpFile.delete()
            }
        }
    }

    fun loadThemeMode(): ThemeMode {
        val saved = prefs.getString("theme_mode", ThemeMode.SYSTEM.name)
        return runCatching { ThemeMode.valueOf(saved ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }

    fun saveThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun loadIsGridLayout(): Boolean = prefs.getBoolean("notes_grid_layout", true)

    fun saveIsGridLayout(isGrid: Boolean) {
        prefs.edit().putBoolean("notes_grid_layout", isGrid).apply()
    }

    companion object {
        fun createInitialSeedData(now: Long = System.currentTimeMillis()): NotesStoreData {
            val personalFolder = NoteFolder(
                id = "folder-personal",
                name = "Personal",
                colorId = "sage",
                createdAt = now - 3600_000L,
            )
            val ideasFolder = NoteFolder(
                id = "folder-ideas",
                name = "Ideas",
                colorId = "clay",
                createdAt = now - 1800_000L,
            )

            val welcomeNote = NoteItem(
                id = "note-welcome",
                title = "Welcome to Layla",
                blocks = listOf(
                    NoteBlock(
                        type = BlockType.HEADING_2,
                        text = "Your calm, local-first space",
                        colorId = "sage",
                    ),
                    NoteBlock(
                        type = BlockType.PARAGRAPH,
                        text = "Everything you write and sketch here stays privately on your device.",
                    ),
                    NoteBlock(
                        type = BlockType.CHECKLIST,
                        text = "Try headings, colors, fonts & checklists",
                        checked = true,
                    ),
                    NoteBlock(
                        type = BlockType.CHECKLIST,
                        text = "Switch to Draw mode to sketch with your finger",
                        checked = false,
                    ),
                    NoteBlock(
                        type = BlockType.QUOTE,
                        text = "Tap any note card to edit, or long-press to pin & organize.",
                        isItalic = true,
                        colorId = "stone",
                    ),
                ),
                folderId = personalFolder.id,
                isPinned = true,
                paperTintId = "sand",
                fontFamily = NoteFontFamily.SERIF,
                createdAt = now - 1200_000L,
                updatedAt = now - 1200_000L,
            )

            val sketchNote = NoteItem(
                id = "note-sketch",
                title = "Quick Sketch",
                blocks = listOf(
                    NoteBlock(
                        type = BlockType.PARAGRAPH,
                        text = "Tap to open the drawing canvas.",
                    ),
                ),
                strokes = listOf(
                    DrawingStroke(
                        id = "seed-stroke-wave",
                        colorId = "sage",
                        widthFraction = 0.012f,
                        points = listOf(
                            StrokePoint(0.14f, 0.58f),
                            StrokePoint(0.24f, 0.42f),
                            StrokePoint(0.36f, 0.62f),
                            StrokePoint(0.50f, 0.36f),
                            StrokePoint(0.64f, 0.60f),
                            StrokePoint(0.76f, 0.44f),
                            StrokePoint(0.86f, 0.54f),
                        ),
                    ),
                    DrawingStroke(
                        id = "seed-stroke-accent",
                        colorId = "clay",
                        widthFraction = 0.022f,
                        isHighlighter = true,
                        points = listOf(
                            StrokePoint(0.22f, 0.72f),
                            StrokePoint(0.48f, 0.68f),
                            StrokePoint(0.78f, 0.71f),
                        ),
                    ),
                ),
                folderId = ideasFolder.id,
                isPinned = false,
                paperTintId = "sage",
                canvasStyle = CanvasPaperStyle.DOTTED,
                preferredMode = EditorMode.DRAW,
                createdAt = now - 600_000L,
                updatedAt = now - 600_000L,
            )

            return NotesStoreData(
                notes = listOf(welcomeNote, sketchNote),
                folders = listOf(personalFolder, ideasFolder),
            )
        }
    }
}
