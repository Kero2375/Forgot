package com.kero.forgot.ui.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kero.forgot.domain.model.TodoItem
import com.kero.forgot.ui.components.ForgotCard
import com.kero.forgot.ui.components.ForgotCheckbox
import com.kero.forgot.ui.components.ForgotDropdownMenu
import com.kero.forgot.ui.components.ForgotDropdownMenuItem
import com.kero.forgot.ui.components.ForgotIcon
import com.kero.forgot.ui.components.ForgotIconSize
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.components.ForgotInlineIconButton
import com.kero.forgot.ui.components.TaskListCard
import com.kero.forgot.ui.theme.ForgotTheme

@Composable
fun TodoSection(
    todos: List<TodoItem>,
    onAddTodoClick: () -> Unit,
    onEditTodoClick: (TodoItem) -> Unit,
    onToggleTodoCompleted: (Long, Boolean) -> Unit,
    onMoveTodoToNextDay: (TodoItem) -> Unit,
    onArchiveTodo: (Long) -> Unit,
    onDeleteTodo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles

    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        if (todos.isEmpty()) {
            ForgotCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = tokens.notePrimary.bg,
                borderColor = tokens.notePrimary.edge,
                onClick = onAddTodoClick
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ForgotCard(
                        modifier = Modifier.size(24.dp),
                        containerColor = tokens.paper.copy(alpha = if (tokens.isDark) 0.55f else 0.75f),
                        borderColor = tokens.notePrimary.edge,
                        cornerRadius = tokens.chipRadius,
                        shadowElevation = 0.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ForgotIcon(
                                imageVector = ForgotIcons.Add,
                                contentDescription = null,
                                size = ForgotIconSize.Small,
                                tint = tokens.notePrimary.ink
                            )
                        }
                    }
                    Text(
                        text = "Add a task for this day",
                        style = textStyles.bodyMedium,
                        color = tokens.notePrimary.ink
                    )
                }
            }
        } else {
            TaskListCard(
                items = todos,
                key = { it.id },
                containerColor = tokens.notePrimary.bg,
                borderColor = tokens.notePrimary.edge,
                dividerColor = tokens.notePrimary.edge
            ) { todo ->
                TodoRow(
                    todo = todo,
                    onToggleCompleted = { onToggleTodoCompleted(todo.id, !todo.isCompleted) },
                    onEdit = { onEditTodoClick(todo) },
                    onMoveNextDay = { onMoveTodoToNextDay(todo) },
                    onArchive = { onArchiveTodo(todo.id) },
                    onDelete = { onDeleteTodo(todo.id) }
                )
            }
        }
    }
}

@Composable
private fun TodoRow(
    todo: TodoItem,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onMoveNextDay: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleCompleted)
            .padding(start = 6.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ForgotCheckbox(
            checked = todo.isCompleted,
            onCheckedChange = { onToggleCompleted() }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = todo.title,
                style = if (todo.isCompleted) textStyles.body else textStyles.bodyMedium,
                color = if (todo.isCompleted) tokens.inkMuted else tokens.ink,
                textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else null,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (todo.notes.isNotBlank()) {
                Text(
                    text = todo.notes,
                    style = textStyles.caption,
                    color = tokens.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box {
            ForgotInlineIconButton(
                icon = ForgotIcons.More,
                contentDescription = "Task options",
                tint = tokens.inkMuted,
                onClick = { menuExpanded = true }
            )
            ForgotDropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                ForgotDropdownMenuItem(
                    text = "Edit",
                    icon = ForgotIcons.Edit,
                    onClick = {
                        menuExpanded = false
                        onEdit()
                    }
                )
                ForgotDropdownMenuItem(
                    text = "Move to next day",
                    icon = ForgotIcons.MoveDay,
                    onClick = {
                        menuExpanded = false
                        onMoveNextDay()
                    }
                )
                ForgotDropdownMenuItem(
                    text = "Archive",
                    icon = ForgotIcons.Archive,
                    onClick = {
                        menuExpanded = false
                        onArchive()
                    }
                )
                ForgotDropdownMenuItem(
                    text = "Delete",
                    icon = ForgotIcons.Delete,
                    tint = tokens.noteDanger.ink,
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    }
                )
            }
        }
    }
}
