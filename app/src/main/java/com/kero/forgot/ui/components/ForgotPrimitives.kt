package com.kero.forgot.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kero.forgot.ui.theme.ForgotTheme

// ==========================================
// CARDS
// ==========================================

/**
 * Centralized paper / post-it card surface with uniform radius, hairline border, and shadow.
 */
@Composable
fun ForgotCard(
    modifier: Modifier = Modifier,
    containerColor: Color = ForgotTheme.tokens.paper,
    borderColor: Color = ForgotTheme.tokens.edge,
    cornerRadius: Dp = ForgotTheme.tokens.cardRadius,
    shadowElevation: Dp = ForgotTheme.tokens.paperElevation,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val tokens = ForgotTheme.tokens
    val shape = RoundedCornerShape(cornerRadius)
    val border = BorderStroke(tokens.borderWidth, borderColor)

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            color = containerColor,
            shape = shape,
            border = border,
            shadowElevation = shadowElevation,
            content = content
        )
    } else {
        Surface(
            modifier = modifier,
            color = containerColor,
            shape = shape,
            border = border,
            shadowElevation = shadowElevation,
            content = content
        )
    }
}

// ==========================================
// BUTTONS
// ==========================================

enum class ForgotButtonVariant {
    Primary,
    Secondary,
    Archive,
    Destructive,
    Ghost
}

/**
 * Centralized button primitive used for every CTA, dialog action, sheet action, and FAB.
 */
@Composable
fun ForgotButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ForgotButtonVariant = ForgotButtonVariant.Primary,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 36.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp)
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    val (bg, border, content, hasShadow) = when (variant) {
        ForgotButtonVariant.Primary -> ButtonPalette(
            bg = tokens.notePrimary.bg,
            border = tokens.notePrimary.edge,
            content = tokens.notePrimary.ink,
            hasShadow = true
        )
        ForgotButtonVariant.Secondary -> ButtonPalette(
            bg = tokens.paper,
            border = tokens.edge,
            content = tokens.ink,
            hasShadow = true
        )
        ForgotButtonVariant.Archive -> ButtonPalette(
            bg = tokens.noteArchive.bg,
            border = tokens.noteArchive.edge,
            content = tokens.noteArchive.ink,
            hasShadow = true
        )
        ForgotButtonVariant.Destructive -> ButtonPalette(
            bg = tokens.noteDanger.bg,
            border = tokens.noteDanger.edge,
            content = tokens.noteDanger.ink,
            hasShadow = true
        )
        ForgotButtonVariant.Ghost -> ButtonPalette(
            bg = Color.Transparent,
            border = Color.Transparent,
            content = tokens.inkMuted,
            hasShadow = false
        )
    }

    val alpha = if (enabled) 1f else 0.45f
    val shape = RoundedCornerShape(tokens.buttonRadius)

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        color = if (bg == Color.Transparent) Color.Transparent else bg.copy(alpha = alpha),
        shape = shape,
        border = if (border == Color.Transparent) null else BorderStroke(tokens.borderWidth, border.copy(alpha = alpha)),
        shadowElevation = if (enabled && hasShadow) tokens.paperElevation else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
        ) {
            if (leadingIcon != null) {
                ForgotIcon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    size = ForgotIconSize.Small,
                    tint = content.copy(alpha = alpha)
                )
            }
            Text(
                text = text,
                style = textStyles.buttonLabel,
                color = content.copy(alpha = alpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class ButtonPalette(
    val bg: Color,
    val border: Color,
    val content: Color,
    val hasShadow: Boolean
)

/**
 * Centralized squared bordered icon button (used in CalendarHeader, Steppers, etc.).
 */
@Composable
fun ForgotIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = ForgotTheme.tokens.paper,
    borderColor: Color = ForgotTheme.tokens.edge,
    tint: Color = ForgotTheme.tokens.ink,
    enabled: Boolean = true,
    size: Dp = 34.dp
) {
    val tokens = ForgotTheme.tokens
    val alpha = if (enabled) 1f else 0.4f

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(size),
        color = containerColor.copy(alpha = alpha),
        shape = RoundedCornerShape(tokens.buttonRadius),
        border = BorderStroke(tokens.borderWidth, borderColor.copy(alpha = alpha)),
        shadowElevation = if (enabled) tokens.paperElevation else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            ForgotIcon(
                imageVector = icon,
                contentDescription = contentDescription,
                size = ForgotIconSize.Medium,
                tint = tint.copy(alpha = alpha)
            )
        }
    }
}

/**
 * Centralized borderless compact icon action button for list rows (Edit, More, Restore, Complete).
 */
@Composable
fun ForgotInlineIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = ForgotTheme.tokens.inkMuted,
    iconSize: ForgotIconSize = ForgotIconSize.Medium,
    touchTargetSize: Dp = 34.dp
) {
    val shape = RoundedCornerShape(ForgotTheme.tokens.buttonRadius)
    Box(
        modifier = modifier
            .size(touchTargetSize)
            .clip(shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        ForgotIcon(
            imageVector = icon,
            contentDescription = contentDescription,
            size = iconSize,
            tint = tint
        )
    }
}

// ==========================================
// CHIPS & SEGMENTED SELECTOR
// ==========================================

/**
 * Centralized bordered chip for badges, date pills, category tags, time pills,
 * and interactive filter/input chips.
 */
@Composable
fun ForgotChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = ForgotTheme.tokens.paper,
    borderColor: Color = ForgotTheme.tokens.edge,
    contentColor: Color = ForgotTheme.tokens.ink,
    leadingIcon: ImageVector? = null,
    leadingDotColor: Color? = null,
    trailingIcon: ImageVector? = null,
    onTrailingClick: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    val shape = RoundedCornerShape(tokens.chipRadius)
    val border = BorderStroke(tokens.borderWidth, borderColor)

    val inner: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
        ) {
            if (leadingDotColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(leadingDotColor)
                )
            }
            if (leadingIcon != null) {
                ForgotIcon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    size = ForgotIconSize.Small,
                    tint = contentColor
                )
            }
            Text(
                text = text,
                style = textStyles.chipLabel,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingIcon != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .then(
                            if (onTrailingClick != null) Modifier.clickable(onClick = onTrailingClick)
                            else Modifier
                        )
                        .padding(1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ForgotIcon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        size = ForgotIconSize.Small,
                        tint = contentColor
                    )
                }
            }
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            color = containerColor,
            shape = shape,
            border = border,
            content = inner
        )
    } else {
        Surface(
            modifier = modifier,
            color = containerColor,
            shape = shape,
            border = border,
            content = inner
        )
    }
}

/**
 * Centralized paper segmented selector row matching the Figma sheets.
 */
@Composable
fun <T> ForgotSegmentedRow(
    items: List<T>,
    selectedItem: T,
    onSelect: (T) -> Unit,
    labelFor: (T) -> String,
    modifier: Modifier = Modifier,
    iconFor: ((T) -> ImageVector?)? = null,
    selectedBg: Color = ForgotTheme.tokens.notePrimary.bg,
    selectedEdge: Color = ForgotTheme.tokens.notePrimary.edge,
    selectedInk: Color = ForgotTheme.tokens.notePrimary.ink
) {
    val tokens = ForgotTheme.tokens
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEach { item ->
            val selected = item == selectedItem
            ForgotChip(
                text = labelFor(item),
                leadingIcon = iconFor?.invoke(item),
                containerColor = if (selected) selectedBg else tokens.desk,
                borderColor = if (selected) selectedEdge else tokens.edge,
                contentColor = if (selected) selectedInk else tokens.inkMuted,
                onClick = { onSelect(item) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ==========================================
// INPUT FIELD
// ==========================================

/**
 * Centralized labeled paper text field matching the Figma dialogs and bottom sheets.
 */
@Composable
fun ForgotTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 3
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    val shape = RoundedCornerShape(tokens.inputRadius)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = textStyles.fieldLabel,
            color = tokens.inkMuted
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = tokens.desk,
            shape = shape,
            border = BorderStroke(tokens.borderWidth, tokens.edge)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = textStyles.body,
                        color = tokens.inkMuted.copy(alpha = 0.65f)
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    maxLines = maxLines,
                    textStyle = textStyles.body.copy(color = tokens.ink),
                    cursorBrush = SolidColor(tokens.notePrimary.ink),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ==========================================
// CHECKBOX
// ==========================================

/**
 * Centralized squared paper checkbox matching the Figma post-it task list.
 */
@Composable
fun ForgotCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    checkedColor: Color = ForgotTheme.tokens.notePrimary.ink,
    uncheckedBorderColor: Color = ForgotTheme.tokens.notePrimary.ink.copy(alpha = 0.65f)
) {
    val tokens = ForgotTheme.tokens
    val shape = RoundedCornerShape(tokens.checkboxRadius)
    val bgColor by animateColorAsState(
        targetValue = if (checked) checkedColor else tokens.paper.copy(alpha = if (tokens.isDark) 0.5f else 0.7f),
        label = "checkbox_bg"
    )
    val checkTint = if (tokens.isDark) tokens.desk else Color.White

    Box(
        modifier = modifier
            .size(34.dp)
            .clip(shape)
            .clickable(
                role = Role.Checkbox,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(shape)
                .background(bgColor)
                .then(
                    if (!checked) Modifier.border(1.5.dp, uncheckedBorderColor, shape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                ForgotIcon(
                    imageVector = ForgotIcons.Check,
                    contentDescription = "Completed",
                    size = ForgotIconSize.Small,
                    tint = checkTint
                )
            }
        }
    }
}

// ==========================================
// STEPPER
// ==========================================

@Composable
fun ForgotStepper(
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    canDecrement: Boolean,
    canIncrement: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ForgotIconButton(
            icon = ForgotIcons.Remove,
            contentDescription = "Decrease",
            onClick = onDecrement,
            enabled = canDecrement,
            size = 32.dp
        )
        Text(
            text = value.toString(),
            style = textStyles.cardTitle,
            color = tokens.ink
        )
        ForgotIconButton(
            icon = ForgotIcons.Add,
            contentDescription = "Increase",
            onClick = onIncrement,
            enabled = canIncrement,
            size = 32.dp
        )
    }
}

// ==========================================
// DIALOG, BOTTOM SHEET & DROPDOWN MENU
// ==========================================

@Composable
fun ForgotDialog(
    title: String,
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = tokens.paper,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(tokens.dialogRadius),
        title = {
            Text(
                text = title,
                style = textStyles.dialogTitle,
                color = tokens.ink
            )
        },
        text = content,
        confirmButton = confirmButton,
        dismissButton = dismissButton
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = ForgotTheme.tokens
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = tokens.paper,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = tokens.sheetTopRadius, topEnd = tokens.sheetTopRadius),
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(tokens.edge)
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
fun ForgotDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = ForgotTheme.tokens
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        containerColor = tokens.paper,
        shape = RoundedCornerShape(tokens.cardRadius),
        border = BorderStroke(tokens.borderWidth, tokens.edge),
        shadowElevation = tokens.dialogElevation,
        content = content
    )
}

@Composable
fun ForgotDropdownMenuItem(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tint: Color = ForgotTheme.tokens.ink
) {
    val textStyles = ForgotTheme.textStyles
    DropdownMenuItem(
        text = {
            Text(
                text = text,
                style = textStyles.bodyMedium,
                color = tint
            )
        },
        leadingIcon = {
            ForgotIcon(
                imageVector = icon,
                contentDescription = null,
                size = ForgotIconSize.Medium,
                tint = tint
            )
        },
        onClick = onClick
    )
}
