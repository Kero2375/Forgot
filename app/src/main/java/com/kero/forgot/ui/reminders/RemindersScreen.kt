package com.kero.forgot.ui.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kero.forgot.domain.model.Reminder
import com.kero.forgot.domain.model.ReminderCategory
import com.kero.forgot.ui.components.EmptyStateView
import com.kero.forgot.ui.components.ForgotButton
import com.kero.forgot.ui.components.ForgotButtonVariant
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.components.ScreenTopHeader
import com.kero.forgot.ui.reminders.components.CategoryActivationSheet
import com.kero.forgot.ui.reminders.components.CategoryEditorDialog
import com.kero.forgot.ui.reminders.components.CategoryGroupCard
import com.kero.forgot.ui.reminders.components.ReminderEditorSheet
import com.kero.forgot.ui.theme.ForgotTheme
import java.time.LocalDate

@Composable
fun RemindersScreen(
    uiState: RemindersUiState,
    onSetCategoryActivation: (categoryId: Long, enabled: Boolean, activeFrom: LocalDate?, activeUntil: LocalDate?) -> Unit,
    onSaveCategory: (ReminderCategory) -> Unit,
    onDeleteCategory: (Long) -> Unit,
    onToggleReminder: (Long, Boolean) -> Unit,
    onSaveReminder: (Reminder) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = ForgotTheme.tokens
    var editingReminder by remember { mutableStateOf<Reminder?>(null) }
    var creatingReminder by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<ReminderCategory?>(null) }
    var creatingCategory by remember { mutableStateOf(false) }
    var activatingCategory by remember { mutableStateOf<ReminderCategory?>(null) }

    val totalReminders = uiState.groups.sumOf { it.reminders.size }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = tokens.desk,
        topBar = {
            ScreenTopHeader(
                title = "Reminders",
                icon = ForgotIcons.Reminders,
                iconContainerColor = tokens.noteHealth.bg,
                iconBorderColor = tokens.noteHealth.edge,
                iconTint = tokens.noteHealth.ink,
                badgeCount = totalReminders
            ) {
                ForgotButton(
                    text = "Category",
                    onClick = { creatingCategory = true },
                    leadingIcon = ForgotIcons.NewCategory,
                    variant = ForgotButtonVariant.Secondary,
                    height = 34.dp
                )
            }
        },
        floatingActionButton = {
            if (uiState.categories.isNotEmpty()) {
                ForgotButton(
                    text = "Reminder",
                    onClick = { creatingReminder = true },
                    leadingIcon = ForgotIcons.Add,
                    variant = ForgotButtonVariant.Primary,
                    height = 48.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp)
                )
            }
        }
    ) { innerPadding ->
        if (uiState.groups.isEmpty()) {
            EmptyStateView(
                icon = ForgotIcons.Reminders,
                title = "No categories yet",
                modifier = Modifier.padding(innerPadding),
                action = {
                    ForgotButton(
                        text = "New category",
                        onClick = { creatingCategory = true },
                        leadingIcon = ForgotIcons.Add,
                        variant = ForgotButtonVariant.Primary
                    )
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.groups, key = { it.category.id }) { group ->
                    CategoryGroupCard(
                        group = group,
                        onToggleCategory = { enabled ->
                            if (enabled) {
                                activatingCategory = group.category
                            } else {
                                onSetCategoryActivation(
                                    group.category.id,
                                    false,
                                    group.category.activeFrom,
                                    group.category.activeUntil
                                )
                            }
                        },
                        onScheduleCategoryClick = { activatingCategory = group.category },
                        onEditCategory = { editingCategory = group.category },
                        onToggleReminder = onToggleReminder,
                        onEditReminder = { editingReminder = it }
                    )
                }
            }
        }
    }

    activatingCategory?.let { category ->
        CategoryActivationSheet(
            category = category,
            onDismiss = { activatingCategory = null },
            onConfirmAlwaysActive = {
                onSetCategoryActivation(category.id, true, null, null)
                activatingCategory = null
            },
            onConfirmScheduled = { from, until ->
                onSetCategoryActivation(category.id, true, from, until)
                activatingCategory = null
            }
        )
    }

    if (creatingReminder) {
        ReminderEditorSheet(
            initialReminder = null,
            categories = uiState.categories,
            onDismiss = { creatingReminder = false },
            onSave = { reminder ->
                onSaveReminder(reminder)
                creatingReminder = false
            }
        )
    }

    editingReminder?.let { reminder ->
        ReminderEditorSheet(
            initialReminder = reminder,
            categories = uiState.categories,
            onDismiss = { editingReminder = null },
            onSave = { updated ->
                onSaveReminder(updated)
                editingReminder = null
            },
            onDelete = { id ->
                onDeleteReminder(id)
                editingReminder = null
            }
        )
    }

    if (creatingCategory) {
        CategoryEditorDialog(
            initialCategory = null,
            nextSortOrder = uiState.categories.size,
            onDismiss = { creatingCategory = false },
            onSave = { category ->
                onSaveCategory(category)
                creatingCategory = false
            }
        )
    }

    editingCategory?.let { category ->
        CategoryEditorDialog(
            initialCategory = category,
            nextSortOrder = category.sortOrder,
            onDismiss = { editingCategory = null },
            onSave = { updated ->
                onSaveCategory(updated)
                editingCategory = null
            },
            onDelete = if (uiState.categories.size > 1) {
                {
                    onDeleteCategory(category.id)
                    editingCategory = null
                }
            } else {
                null
            }
        )
    }
}
