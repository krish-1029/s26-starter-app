package com.krish.s26starter.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.krish.s26starter.data.CanvasPaperStyle
import com.krish.s26starter.data.EditorMode
import com.krish.s26starter.data.NoteBlock
import com.krish.s26starter.data.NoteFolder
import com.krish.s26starter.data.NoteItem
import com.krish.s26starter.data.NotesRepository
import com.krish.s26starter.data.NotesStoreData
import com.krish.s26starter.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

const val FILTER_ALL = "__ALL__"
const val FILTER_PINNED = "__PINNED__"

data class LaylaUiState(
    val notes: List<NoteItem> = emptyList(),
    val folders: List<NoteFolder> = emptyList(),
    val selectedFilterId: String = FILTER_ALL,
    val searchQuery: String = "",
    val isGridLayout: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val activeNoteId: String? = null,
) {
    val activeNote: NoteItem?
        get() = notes.find { it.id == activeNoteId }

    val filteredNotes: List<NoteItem>
        get() {
            val query = searchQuery.trim().lowercase()
            return notes
                .filter { note ->
                    val matchesFolder = when (selectedFilterId) {
                        FILTER_ALL -> true
                        FILTER_PINNED -> note.isPinned
                        else -> note.folderId == selectedFilterId
                    }
                    val matchesQuery = query.isEmpty() ||
                        note.title.lowercase().contains(query) ||
                        note.blocks.any { it.text.lowercase().contains(query) }
                    matchesFolder && matchesQuery
                }
                .sortedWith(
                    compareByDescending<NoteItem> { it.isPinned }
                        .thenByDescending { it.updatedAt }
                )
        }
}

class LaylaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NotesRepository(application)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<LaylaUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): LaylaUiState {
        val store = repository.loadStore()
        return LaylaUiState(
            notes = store.notes,
            folders = store.folders,
            themeMode = repository.loadThemeMode(),
            isGridLayout = repository.loadIsGridLayout(),
        )
    }

    private fun persist(state: LaylaUiState) {
        repository.saveStore(NotesStoreData(notes = state.notes, folders = state.folders))
    }

    fun selectFilter(filterId: String) {
        _uiState.update { it.copy(selectedFilterId = filterId) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleLayout() {
        _uiState.update { current ->
            val next = !current.isGridLayout
            repository.saveIsGridLayout(next)
            current.copy(isGridLayout = next)
        }
    }

    fun cycleThemeMode() {
        _uiState.update { current ->
            val next = when (current.themeMode) {
                ThemeMode.SYSTEM -> ThemeMode.LIGHT
                ThemeMode.LIGHT -> ThemeMode.DARK
                ThemeMode.DARK -> ThemeMode.SYSTEM
            }
            repository.saveThemeMode(next)
            current.copy(themeMode = next)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        repository.saveThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun createNote(mode: EditorMode): String {
        val currentFilter = _uiState.value.selectedFilterId
        val defaultFolderId = if (currentFilter != FILTER_ALL && currentFilter != FILTER_PINNED) {
            currentFilter
        } else {
            null
        }
        val now = System.currentTimeMillis()
        val newNote = NoteItem(
            id = UUID.randomUUID().toString(),
            title = "",
            blocks = listOf(NoteBlock()),
            strokes = emptyList(),
            folderId = defaultFolderId,
            isPinned = currentFilter == FILTER_PINNED,
            canvasStyle = if (mode == EditorMode.DRAW) CanvasPaperStyle.DOTTED else CanvasPaperStyle.BLANK,
            preferredMode = mode,
            createdAt = now,
            updatedAt = now,
        )
        _uiState.update { current ->
            val updated = current.copy(
                notes = listOf(newNote) + current.notes,
                activeNoteId = newNote.id,
            )
            persist(updated)
            updated
        }
        return newNote.id
    }

    fun openNote(noteId: String) {
        _uiState.update { it.copy(activeNoteId = noteId) }
    }

    fun closeActiveNote() {
        _uiState.update { current ->
            val active = current.activeNote
            val cleanedNotes = if (active != null && active.isEmpty) {
                current.notes.filterNot { it.id == active.id }
            } else {
                current.notes
            }
            val updated = current.copy(notes = cleanedNotes, activeNoteId = null)
            persist(updated)
            updated
        }
    }

    fun updateNote(updatedNote: NoteItem) {
        _uiState.update { current ->
            val stamped = updatedNote.copy(updatedAt = System.currentTimeMillis())
            val updatedList = current.notes.map { if (it.id == stamped.id) stamped else it }
            val nextState = current.copy(notes = updatedList)
            persist(nextState)
            nextState
        }
    }

    fun togglePin(noteId: String) {
        _uiState.update { current ->
            val updatedList = current.notes.map {
                if (it.id == noteId) it.copy(isPinned = !it.isPinned) else it
            }
            val nextState = current.copy(notes = updatedList)
            persist(nextState)
            nextState
        }
    }

    fun moveNoteToFolder(noteId: String, folderId: String?) {
        _uiState.update { current ->
            val updatedList = current.notes.map {
                if (it.id == noteId) it.copy(folderId = folderId) else it
            }
            val nextState = current.copy(notes = updatedList)
            persist(nextState)
            nextState
        }
    }

    fun deleteNote(noteId: String) {
        _uiState.update { current ->
            val nextState = current.copy(
                notes = current.notes.filterNot { it.id == noteId },
                activeNoteId = if (current.activeNoteId == noteId) null else current.activeNoteId,
            )
            persist(nextState)
            nextState
        }
    }

    fun createFolder(name: String, colorId: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val folder = NoteFolder(name = trimmed, colorId = colorId)
        _uiState.update { current ->
            val nextState = current.copy(
                folders = current.folders + folder,
                selectedFilterId = folder.id,
            )
            persist(nextState)
            nextState
        }
    }

    fun renameFolder(folderId: String, newName: String, newColorId: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { current ->
            val updatedFolders = current.folders.map {
                if (it.id == folderId) it.copy(name = trimmed, colorId = newColorId) else it
            }
            val nextState = current.copy(folders = updatedFolders)
            persist(nextState)
            nextState
        }
    }

    fun deleteFolder(folderId: String) {
        _uiState.update { current ->
            val updatedFolders = current.folders.filterNot { it.id == folderId }
            val updatedNotes = current.notes.map {
                if (it.folderId == folderId) it.copy(folderId = null) else it
            }
            val nextFilter = if (current.selectedFilterId == folderId) FILTER_ALL else current.selectedFilterId
            val nextState = current.copy(
                folders = updatedFolders,
                notes = updatedNotes,
                selectedFilterId = nextFilter,
            )
            persist(nextState)
            nextState
        }
    }
}
