package com.kero.forgot.ui.archive.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kero.forgot.domain.model.TodoItem
import com.kero.forgot.ui.components.ForgotChip
import com.kero.forgot.ui.components.ForgotDropdownMenu
import com.kero.forgot.ui.components.ForgotDropdownMenuItem
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.components.ForgotInlineIconButton
import com.kero.forgot.ui.theme.ForgotTheme
import java.time.format.DateTimeFormatter

private val archivedDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")

@Composable
fun ArchivedTodoRow(
    todo: TodoItem,
    onRestoreToToday: () -> Unit,
    onRestoreToTomorrow: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = todo.title,
                    style = textStyles.bodyMedium,
                    color = tokens.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                ForgotChip(
                    text = todo.targetDate.format(archivedDateFormatter),
                    containerColor = tokens.noteArchive.bg,
                    borderColor = tokens.noteArchive.edge,
                    contentColor = tokens.noteArchive.ink,
                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp)
                )
            }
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

        ForgotInlineIconButton(
            icon = ForgotIcons.Restore,
            contentDescription = "Restore to today",
            tint = tokens.noteHealth.ink,
            onClick = onRestoreToToday
        )

        Box {
            ForgotInlineIconButton(
                icon = ForgotIcons.More,
                contentDescription = "More actions",
                tint = tokens.inkMuted,
                onClick = { menuExpanded = true }
            )
            ForgotDropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                ForgotDropdownMenuItem(
                    text = "Move to today",
                    icon = ForgotIcons.Restore,
                    onClick = {
                        menuExpanded = false
                        onRestoreToToday()
                    }
                )
                ForgotDropdownMenuItem(
                    text = "Move to tomorrow",
                    icon = ForgotIcons.MoveDay,
                    onClick = {
                        menuExpanded = false
                        onRestoreToTomorrow()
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
