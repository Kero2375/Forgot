package com.kero.forgot.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.kero.forgot.domain.model.TodoItem
import com.kero.forgot.ui.components.ForgotButton
import com.kero.forgot.ui.components.ForgotButtonVariant
import com.kero.forgot.ui.components.ForgotDialog
import com.kero.forgot.ui.components.ForgotTextField
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val editorDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")

@Composable
fun TodoEditorDialog(
    initialTodo: TodoItem?,
    targetDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (title: String, notes: String) -> Unit
) {
    var title by remember(initialTodo) { mutableStateOf(initialTodo?.title.orEmpty()) }
    var notes by remember(initialTodo) { mutableStateOf(initialTodo?.notes.orEmpty()) }

    ForgotDialog(
        title = if (initialTodo == null) {
            "New task · ${targetDate.format(editorDateFormatter)}"
        } else {
            "Edit task"
        },
        onDismissRequest = onDismiss,
        confirmButton = {
            ForgotButton(
                text = "Save",
                onClick = { onSave(title.trim(), notes.trim()) },
                enabled = title.isNotBlank(),
                variant = ForgotButtonVariant.Primary
            )
        },
        dismissButton = {
            ForgotButton(
                text = "Cancel",
                onClick = onDismiss,
                variant = ForgotButtonVariant.Ghost
            )
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ForgotTextField(
                value = title,
                onValueChange = { title = it },
                label = "Task",
                placeholder = "e.g. Prepare slides",
                singleLine = true
            )
            ForgotTextField(
                value = notes,
                onValueChange = { notes = it },
                label = "Notes (optional)",
                placeholder = "Add details...",
                singleLine = false,
                maxLines = 3
            )
        }
    }
}
