package com.krish.s26starter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.krish.s26starter.ui.LaylaViewModel
import com.krish.s26starter.ui.components.LaylaLaunchReveal
import com.krish.s26starter.ui.screens.CalendarPlaceholderTab
import com.krish.s26starter.ui.screens.LaylaHomePlaceholder
import com.krish.s26starter.ui.screens.MoneyPlaceholderTab
import com.krish.s26starter.ui.screens.NoteEditorScreen
import com.krish.s26starter.ui.screens.NotesHomeScreen
import com.krish.s26starter.ui.theme.LaylaTheme

enum class LaylaTab(val label: String, val icon: ImageVector) {
    LAYLA("Layla", Icons.Rounded.AutoAwesome),
    NOTES("Notes", Icons.Rounded.EditNote),
    MONEY("Money", Icons.Rounded.AccountBalanceWallet),
    CALENDAR("Calendar", Icons.Rounded.CalendarMonth),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: LaylaViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()

            LaylaTheme(themeMode = uiState.themeMode) {
                LaylaRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun LaylaRoot(viewModel: LaylaViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(LaylaTab.NOTES) }
    var splashDone by remember { mutableStateOf(false) }

    val activeNote = uiState.activeNote

    if (activeNote != null) {
        BackHandler {
            viewModel.closeActiveNote()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (activeNote != null) {
            NoteEditorScreen(
                note = activeNote,
                folders = uiState.folders,
                onUpdateNote = viewModel::updateNote,
                onDeleteNote = { viewModel.deleteNote(activeNote.id) },
                onBack = viewModel::closeActiveNote,
            )
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 0.dp,
                    ) {
                        LaylaTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    label = "LaylaTabTransition",
                ) { tab ->
                    when (tab) {
                        LaylaTab.LAYLA -> LaylaHomePlaceholder(
                            noteCount = uiState.notes.size,
                            folderCount = uiState.folders.size,
                            themeMode = uiState.themeMode,
                            onCycleTheme = viewModel::cycleThemeMode,
                            onOpenNotes = { selectedTab = LaylaTab.NOTES },
                        )
                        LaylaTab.NOTES -> NotesHomeScreen(
                            uiState = uiState,
                            onSelectFilter = viewModel::selectFilter,
                            onSearchChange = viewModel::updateSearchQuery,
                            onToggleLayout = viewModel::toggleLayout,
                            onCycleTheme = viewModel::cycleThemeMode,
                            onCreateNote = { mode -> viewModel.createNote(mode) },
                            onOpenNote = viewModel::openNote,
                            onTogglePin = viewModel::togglePin,
                            onMoveNoteToFolder = viewModel::moveNoteToFolder,
                            onDeleteNote = viewModel::deleteNote,
                            onCreateFolder = viewModel::createFolder,
                            onRenameFolder = viewModel::renameFolder,
                            onDeleteFolder = viewModel::deleteFolder,
                        )
                        LaylaTab.MONEY -> MoneyPlaceholderTab(
                            themeMode = uiState.themeMode,
                            onCycleTheme = viewModel::cycleThemeMode,
                        )
                        LaylaTab.CALENDAR -> CalendarPlaceholderTab(
                            themeMode = uiState.themeMode,
                            onCycleTheme = viewModel::cycleThemeMode,
                        )
                    }
                }
            }
        }

        if (!splashDone) {
            LaylaLaunchReveal(onRevealComplete = { splashDone = true })
        }
    }
}
