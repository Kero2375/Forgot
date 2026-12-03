package com.kero.forgot.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kero.forgot.domain.model.TodoItem
import com.kero.forgot.ui.components.ForgotButton
import com.kero.forgot.ui.components.ForgotButtonVariant
import com.kero.forgot.ui.components.ForgotCard
import com.kero.forgot.ui.components.ForgotDialog
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.components.ForgotInlineIconButton
import com.kero.forgot.ui.theme.ForgotTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val rolloverDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")

@Composable
fun PendingTodosRolloverDialog(
    pendingTodos: List<TodoItem>,
    today: LocalDate,
    onMoveSingleToToday: (Long) -> Unit,
    onArchiveSingle: (Long) -> Unit,
    onMoveAllToToday: () -> Unit,
    onArchiveAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles

    ForgotDialog(
        title = "Unfinished tasks",
        onDismissRequest = onDismiss,
        confirmButton = {
            ForgotButton(
                text = "Move all to ${today.format(rolloverDateFormatter)}",
                onClick = onMoveAllToToday,
                variant = ForgotButtonVariant.Primary
            )
        },
        dismissButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ForgotButton(
                    text = "Archive all",
                    onClick = onArchiveAll,
                    variant = ForgotButtonVariant.Secondary
                )
                ForgotButton(
                    text = "Later",
                    onClick = onDismiss,
                    variant = ForgotButtonVariant.Ghost
                )
            }
        }
    ) {
        LazyColumn(
            modifier = Modifier.heightIn(max = 260.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(pendingTodos, key = { it.id }) { todo ->
                ForgotCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = tokens.notePrimary.bg,
                    borderColor = tokens.notePrimary.edge,
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = todo.title,
                                style = textStyles.bodyMedium,
                                color = tokens.ink,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = todo.targetDate.format(rolloverDateFormatter),
                                style = textStyles.caption,
                                color = tokens.inkMuted
                            )
                        }
                        ForgotInlineIconButton(
                            icon = ForgotIcons.MoveDay,
                            contentDescription = "Move to today",
                            tint = tokens.notePrimary.ink,
                            onClick = { onMoveSingleToToday(todo.id) }
                        )
                        ForgotInlineIconButton(
                            icon = ForgotIcons.Archive,
                            contentDescription = "Archive",
                            tint = tokens.inkMuted,
                            onClick = { onArchiveSingle(todo.id) }
                        )
                    }
                }
            }
        }
    }
}
