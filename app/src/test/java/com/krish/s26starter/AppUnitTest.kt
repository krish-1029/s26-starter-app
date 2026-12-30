package com.krish.s26starter

import com.krish.s26starter.data.BlockType
import com.krish.s26starter.data.DrawingStroke
import com.krish.s26starter.data.NoteBlock
import com.krish.s26starter.data.NoteFolder
import com.krish.s26starter.data.NoteItem
import com.krish.s26starter.data.NotesRepository
import com.krish.s26starter.data.NotesStoreData
import com.krish.s26starter.data.StrokePoint
import com.krish.s26starter.ui.FILTER_ALL
import com.krish.s26starter.ui.FILTER_PINNED
import com.krish.s26starter.ui.LaylaUiState
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUnitTest {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun versionMetadataIsValid() {
        assertTrue(BuildConfig.VERSION_CODE > 0)
        assertTrue(BuildConfig.VERSION_NAME.isNotBlank())
    }

    @Test
    fun notesStoreSerializationRoundTripPreservesBlocksAndStrokes() {
        val seed = NotesRepository.createInitialSeedData(now = 1_700_000_000_000L)
        val encoded = json.encodeToString(seed)
        val decoded = json.decodeFromString<NotesStoreData>(encoded)

        assertEquals(seed.folders.size, decoded.folders.size)
        assertEquals(seed.notes.size, decoded.notes.size)
        assertEquals(seed.notes.first().blocks.size, decoded.notes.first().blocks.size)
        assertEquals(seed.notes.last().strokes.size, decoded.notes.last().strokes.size)
    }

    @Test
    fun filteringAndPinSortingWorksAsExpected() {
        val folderA = NoteFolder(id = "f-a", name = "Work")
        val pinnedOld = NoteItem(
            id = "n-1",
            title = "Pinned Strategy",
            blocks = listOf(NoteBlock(type = BlockType.HEADING_1, text = "Goals")),
            folderId = folderA.id,
            isPinned = true,
            updatedAt = 100L,
        )
        val recentUnpinned = NoteItem(
            id = "n-2",
            title = "Grocery List",
            blocks = listOf(NoteBlock(type = BlockType.CHECKLIST, text = "Coffee", checked = true)),
            strokes = listOf(DrawingStroke(points = listOf(StrokePoint(0.2f, 0.3f)))),
            folderId = null,
            isPinned = false,
            updatedAt = 500L,
        )

        val state = LaylaUiState(
            notes = listOf(recentUnpinned, pinnedOld),
            folders = listOf(folderA),
            selectedFilterId = FILTER_ALL,
        )

        assertEquals(listOf("n-1", "n-2"), state.filteredNotes.map { it.id })
        assertEquals(listOf("n-1"), state.copy(selectedFilterId = FILTER_PINNED).filteredNotes.map { it.id })
        assertEquals(listOf("n-2"), state.copy(searchQuery = "coffee").filteredNotes.map { it.id })
        assertTrue(recentUnpinned.hasDrawing)
        assertFalse(pinnedOld.hasDrawing)
        assertEquals("☑ Coffee", recentUnpinned.plainTextPreview())
    }
}
