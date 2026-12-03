package com.kero.forgot.ui.archive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kero.forgot.ui.archive.components.ArchivedTodoRow
import com.kero.forgot.ui.components.EmptyStateView
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.components.ScreenTopHeader
import com.kero.forgot.ui.components.TaskListCard
import com.kero.forgot.ui.theme.ForgotTheme

@Composable
fun ArchiveScreen(
    uiState: ArchiveUiState,
    onRestoreToToday: (Long) -> Unit,
    onRestoreToTomorrow: (Long) -> Unit,
    onDeleteTodo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = ForgotTheme.tokens

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = tokens.desk,
        topBar = {
            ScreenTopHeader(
                title = "Archive",
                icon = ForgotIcons.Archive,
                iconContainerColor = tokens.noteArchive.bg,
                iconBorderColor = tokens.noteArchive.edge,
                iconTint = tokens.noteArchive.ink,
                badgeCount = uiState.archivedTodos.size
            )
        }
    ) { innerPadding ->
        if (uiState.archivedTodos.isEmpty()) {
            EmptyStateView(
                icon = ForgotIcons.ArchiveEmpty,
                title = "No archived tasks",
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                TaskListCard(
                    items = uiState.archivedTodos,
                    key = { it.id },
                    containerColor = tokens.paper,
                    borderColor = tokens.edge,
                    dividerColor = tokens.edge
                ) { todo ->
                    ArchivedTodoRow(
                        todo = todo,
                        onRestoreToToday = { onRestoreToToday(todo.id) },
                        onRestoreToTomorrow = { onRestoreToTomorrow(todo.id) },
                        onDelete = { onDeleteTodo(todo.id) }
                    )
                }
            }
        }
    }
}
