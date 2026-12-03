package com.kero.forgot.ui.reminders.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.kero.forgot.domain.model.ReminderCategory
import com.kero.forgot.ui.components.ForgotButton
import com.kero.forgot.ui.components.ForgotButtonVariant
import com.kero.forgot.ui.components.ForgotDialog
import com.kero.forgot.ui.components.ForgotTextField
import com.kero.forgot.ui.theme.CategoryPalette
import com.kero.forgot.ui.theme.ForgotTheme

@Composable
fun CategoryEditorDialog(
    initialCategory: ReminderCategory?,
    nextSortOrder: Int,
    onDismiss: () -> Unit,
    onSave: (ReminderCategory) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    var name by remember(initialCategory) { mutableStateOf(initialCategory?.name.orEmpty()) }
    var selectedColor by remember(initialCategory) {
        mutableLongStateOf(initialCategory?.colorArgb ?: CategoryPalette.first())
    }

    ForgotDialog(
        title = if (initialCategory == null) "New category" else "Edit category",
        onDismissRequest = onDismiss,
        confirmButton = {
            ForgotButton(
                text = "Save",
                onClick = {
                    onSave(
                        ReminderCategory(
                            id = initialCategory?.id ?: 0L,
                            name = name.trim(),
                            colorArgb = selectedColor,
                            isEnabled = initialCategory?.isEnabled ?: true,
                            sortOrder = nextSortOrder,
                            activeFrom = initialCategory?.activeFrom,
                            activeUntil = initialCategory?.activeUntil
                        )
                    )
                },
                enabled = name.isNotBlank(),
                variant = ForgotButtonVariant.Primary
            )
        },
        dismissButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onDelete != null) {
                    ForgotButton(
                        text = "Delete",
                        onClick = onDelete,
                        variant = ForgotButtonVariant.Destructive
                    )
                }
                ForgotButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    variant = ForgotButtonVariant.Ghost
                )
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ForgotTextField(
                value = name,
                onValueChange = { name = it },
                label = "Category name",
                placeholder = "e.g. Health, Work",
                singleLine = true
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Color",
                    style = textStyles.fieldLabel,
                    color = tokens.inkMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CategoryPalette.forEach { colorArgb ->
                        val isSelected = selectedColor == colorArgb
                        val note = tokens.categoryNoteColors(colorArgb)
                        val swatchShape = RoundedCornerShape(tokens.cardRadius)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(swatchShape)
                                .background(note.ink)
                                .border(
                                    width = if (isSelected) 2.5.dp else tokens.borderWidth,
                                    color = if (isSelected) tokens.ink else note.edge,
                                    shape = swatchShape
                                )
                                .clickable { selectedColor = colorArgb }
                        )
                    }
                }
            }
        }
    }
}
