package com.kero.forgot.ui.reminders.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.kero.forgot.domain.model.ReminderCategory
import com.kero.forgot.ui.components.ForgotBottomSheet
import com.kero.forgot.ui.components.ForgotButton
import com.kero.forgot.ui.components.ForgotButtonVariant
import com.kero.forgot.ui.components.ForgotCard
import com.kero.forgot.ui.components.ForgotChip
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.components.ForgotSegmentedRow
import com.kero.forgot.ui.theme.ForgotTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val activationShortDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")

private enum class ActivationMode(val label: String) {
    ALWAYS("Always active"),
    SCHEDULE("Schedule range")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryActivationSheet(
    category: ReminderCategory,
    onDismiss: () -> Unit,
    onConfirmAlwaysActive: () -> Unit,
    onConfirmScheduled: (from: LocalDate?, until: LocalDate?) -> Unit
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    val note = tokens.categoryNoteColors(category.colorArgb)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val today = remember { LocalDate.now() }

    var mode by remember(category) {
        mutableStateOf(if (category.isScheduledRange) ActivationMode.SCHEDULE else ActivationMode.ALWAYS)
    }
    val isScheduled = mode == ActivationMode.SCHEDULE

    val initialStartMillis = remember(category) {
        (category.activeFrom ?: today)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }
    val initialEndMillis = remember(category) {
        (category.activeUntil ?: (category.activeFrom ?: today).plusDays(7))
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }

    val rangePickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStartMillis,
        initialSelectedEndDateMillis = initialEndMillis
    )

    val selectedStartDate = rangePickerState.selectedStartDateMillis?.let {
        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
    }
    val selectedEndDate = rangePickerState.selectedEndDateMillis?.let {
        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
    }

    val canConfirm = !isScheduled || selectedStartDate != null

    ForgotBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(note.ink)
            )
            Text(
                text = category.name,
                style = textStyles.dialogTitle,
                color = tokens.ink
            )
        }

        ForgotSegmentedRow(
            items = ActivationMode.entries,
            selectedItem = mode,
            onSelect = { mode = it },
            labelFor = { it.label },
            iconFor = {
                when (it) {
                    ActivationMode.ALWAYS -> ForgotIcons.AlwaysActive
                    ActivationMode.SCHEDULE -> ForgotIcons.DateRange
                }
            },
            selectedBg = note.bg,
            selectedEdge = note.edge,
            selectedInk = note.ink
        )

        AnimatedVisibility(visible = isScheduled) {
            ForgotCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                containerColor = tokens.desk,
                borderColor = note.edge,
                shadowElevation = 0.dp
            ) {
                DateRangePicker(
                    state = rangePickerState,
                    title = null,
                    colors = DatePickerDefaults.colors(
                        containerColor = tokens.desk,
                        selectedDayContainerColor = note.ink,
                        selectedDayContentColor = if (tokens.isDark) tokens.desk else tokens.paper,
                        dayInSelectionRangeContainerColor = note.bg,
                        dayInSelectionRangeContentColor = note.ink,
                        todayDateBorderColor = note.ink,
                        todayContentColor = note.ink
                    ),
                    headline = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ForgotChip(
                                text = selectedStartDate?.format(activationShortDateFormatter) ?: "Start",
                                containerColor = note.bg,
                                borderColor = note.edge,
                                contentColor = note.ink
                            )
                            Text(
                                text = "→",
                                style = textStyles.bodyMedium,
                                color = tokens.inkMuted
                            )
                            ForgotChip(
                                text = selectedEndDate?.format(activationShortDateFormatter) ?: "End",
                                containerColor = note.bg,
                                borderColor = note.edge,
                                contentColor = note.ink
                            )
                        }
                    },
                    showModeToggle = false
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ForgotButton(
                text = "Cancel",
                onClick = onDismiss,
                variant = ForgotButtonVariant.Secondary,
                height = 42.dp,
                modifier = Modifier.weight(1f)
            )
            ForgotButton(
                text = if (isScheduled) "Confirm" else "Enable",
                onClick = {
                    if (isScheduled) {
                        onConfirmScheduled(selectedStartDate, selectedEndDate)
                    } else {
                        onConfirmAlwaysActive()
                    }
                },
                enabled = canConfirm,
                variant = ForgotButtonVariant.Primary,
                height = 42.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
