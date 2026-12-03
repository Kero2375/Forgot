package com.kero.forgot.ui.reminders.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kero.forgot.domain.model.Reminder
import com.kero.forgot.domain.model.ReminderCategory
import com.kero.forgot.domain.model.ReminderSchedule
import com.kero.forgot.ui.components.ForgotBottomSheet
import com.kero.forgot.ui.components.ForgotButton
import com.kero.forgot.ui.components.ForgotButtonVariant
import com.kero.forgot.ui.components.ForgotChip
import com.kero.forgot.ui.components.ForgotDialog
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.components.ForgotSegmentedRow
import com.kero.forgot.ui.components.ForgotStepper
import com.kero.forgot.ui.components.ForgotTextField
import com.kero.forgot.ui.components.SquaredToggle
import com.kero.forgot.ui.theme.ForgotTheme
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private enum class ScheduleKind(val label: String) {
    ONE_SHOT("Once"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

private sealed interface TimePickerMode {
    data object Add : TimePickerMode
    data class Edit(val originalTime: LocalTime) : TimePickerMode
}

private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderEditorSheet(
    initialReminder: Reminder?,
    categories: List<ReminderCategory>,
    onDismiss: () -> Unit,
    onSave: (Reminder) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val today = remember { LocalDate.now() }

    var title by remember(initialReminder) { mutableStateOf(initialReminder?.title.orEmpty()) }
    var description by remember(initialReminder) { mutableStateOf(initialReminder?.description.orEmpty()) }
    var selectedCategoryId by remember(initialReminder, categories) {
        mutableLongStateOf(initialReminder?.categoryId ?: categories.firstOrNull()?.id ?: 0L)
    }
    var isEnabled by remember(initialReminder) { mutableStateOf(initialReminder?.isEnabled ?: true) }

    var scheduleKind by remember(initialReminder) {
        mutableStateOf(
            when (initialReminder?.schedule) {
                is ReminderSchedule.OneShot -> ScheduleKind.ONE_SHOT
                is ReminderSchedule.Daily -> ScheduleKind.DAILY
                is ReminderSchedule.Weekly -> ScheduleKind.WEEKLY
                is ReminderSchedule.Monthly -> ScheduleKind.MONTHLY
                null -> ScheduleKind.DAILY
            }
        )
    }

    var oneShotDate by remember(initialReminder) {
        mutableStateOf((initialReminder?.schedule as? ReminderSchedule.OneShot)?.date ?: today)
    }
    var dailyInterval by remember(initialReminder) {
        mutableIntStateOf((initialReminder?.schedule as? ReminderSchedule.Daily)?.intervalDays ?: 1)
    }
    var weeklyDays by remember(initialReminder) {
        mutableStateOf(
            (initialReminder?.schedule as? ReminderSchedule.Weekly)?.daysOfWeek
                ?: setOf(
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY
                )
        )
    }
    var dayOfMonth by remember(initialReminder) {
        mutableIntStateOf((initialReminder?.schedule as? ReminderSchedule.Monthly)?.dayOfMonth ?: today.dayOfMonth)
    }
    var triggerTimes by remember(initialReminder) {
        mutableStateOf(
            initialReminder?.triggerTimes?.sorted() ?: listOf(LocalTime.of(9, 0))
        )
    }

    var timePickerMode by remember { mutableStateOf<TimePickerMode?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedCategory = categories.find { it.id == selectedCategoryId }
    val selectedNote = selectedCategory?.let { tokens.categoryNoteColors(it.colorArgb) } ?: tokens.notePrimary

    val canSave = title.isNotBlank() &&
        selectedCategoryId != 0L &&
        triggerTimes.isNotEmpty() &&
        (scheduleKind != ScheduleKind.WEEKLY || weeklyDays.isNotEmpty())

    ForgotBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (initialReminder == null) "New reminder" else "Edit reminder",
                    style = textStyles.dialogTitle,
                    color = tokens.ink
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isEnabled) "Active" else "Off",
                        style = textStyles.chipLabel,
                        color = tokens.inkMuted
                    )
                    SquaredToggle(
                        checked = isEnabled,
                        onCheckedChange = { isEnabled = it },
                        activeTrackColor = selectedNote.ink
                    )
                }
            }

            ForgotTextField(
                value = title,
                onValueChange = { title = it },
                label = "Title",
                placeholder = "e.g. Brush teeth",
                singleLine = true
            )

            ForgotTextField(
                value = description,
                onValueChange = { description = it },
                label = "Description (optional)",
                placeholder = "Morning, after lunch, and before bed",
                singleLine = false,
                maxLines = 2
            )

            // Category selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Category",
                    style = textStyles.fieldLabel,
                    color = tokens.inkMuted
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        val isSelected = selectedCategoryId == category.id
                        val note = tokens.categoryNoteColors(category.colorArgb)
                        ForgotChip(
                            text = category.name,
                            leadingDotColor = note.ink,
                            containerColor = if (isSelected) note.bg else tokens.desk,
                            borderColor = if (isSelected) note.ink else tokens.edge,
                            contentColor = if (isSelected) note.ink else tokens.inkMuted,
                            onClick = { selectedCategoryId = category.id },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Schedule type selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Schedule",
                    style = textStyles.fieldLabel,
                    color = tokens.inkMuted
                )

                ForgotSegmentedRow(
                    items = ScheduleKind.entries,
                    selectedItem = scheduleKind,
                    onSelect = { scheduleKind = it },
                    labelFor = { it.label }
                )

                when (scheduleKind) {
                    ScheduleKind.ONE_SHOT -> {
                        ForgotButton(
                            text = oneShotDate.format(dateFormatter),
                            onClick = { showDatePicker = true },
                            leadingIcon = ForgotIcons.CalendarDay,
                            variant = ForgotButtonVariant.Secondary,
                            height = 40.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    ScheduleKind.DAILY -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (dailyInterval == 1) "Every day" else "Every $dailyInterval days",
                                style = textStyles.bodyMedium,
                                color = tokens.ink
                            )
                            ForgotStepper(
                                value = dailyInterval,
                                onDecrement = { if (dailyInterval > 1) dailyInterval-- },
                                onIncrement = { if (dailyInterval < 30) dailyInterval++ },
                                canDecrement = dailyInterval > 1,
                                canIncrement = dailyInterval < 30
                            )
                        }
                    }

                    ScheduleKind.WEEKLY -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DayOfWeek.entries.forEach { day ->
                                val selected = day in weeklyDays
                                ForgotChip(
                                    text = day.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                    containerColor = if (selected) selectedNote.bg else tokens.desk,
                                    borderColor = if (selected) selectedNote.edge else tokens.edge,
                                    contentColor = if (selected) selectedNote.ink else tokens.inkMuted,
                                    onClick = {
                                        weeklyDays = if (selected) weeklyDays - day else weeklyDays + day
                                    },
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    ScheduleKind.MONTHLY -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Day of month",
                                style = textStyles.bodyMedium,
                                color = tokens.ink
                            )
                            ForgotStepper(
                                value = dayOfMonth,
                                onDecrement = { if (dayOfMonth > 1) dayOfMonth-- },
                                onIncrement = { if (dayOfMonth < 31) dayOfMonth++ },
                                canDecrement = dayOfMonth > 1,
                                canIncrement = dayOfMonth < 31
                            )
                        }
                    }
                }
            }

            // Multiple reminder times section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Times (${triggerTimes.size})",
                    style = textStyles.fieldLabel,
                    color = tokens.inkMuted
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    triggerTimes.forEach { time ->
                        ForgotChip(
                            text = time.format(timeFormatter),
                            leadingIcon = ForgotIcons.Time,
                            trailingIcon = if (triggerTimes.size > 1) ForgotIcons.Close else null,
                            onTrailingClick = if (triggerTimes.size > 1) {
                                { triggerTimes = triggerTimes - time }
                            } else null,
                            containerColor = selectedNote.bg,
                            borderColor = selectedNote.edge,
                            contentColor = selectedNote.ink,
                            onClick = { timePickerMode = TimePickerMode.Edit(time) },
                            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                    ForgotChip(
                        text = "+ Add",
                        containerColor = tokens.paper,
                        borderColor = tokens.edge,
                        contentColor = tokens.ink,
                        onClick = { timePickerMode = TimePickerMode.Add },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (initialReminder != null && onDelete != null) {
                    ForgotButton(
                        text = "Delete",
                        onClick = { onDelete(initialReminder.id) },
                        leadingIcon = ForgotIcons.Delete,
                        variant = ForgotButtonVariant.Destructive,
                        height = 42.dp
                    )
                }

                ForgotButton(
                    text = if (initialReminder == null) "Create reminder" else "Save reminder",
                    onClick = {
                        val existingStart = when (val s = initialReminder?.schedule) {
                            is ReminderSchedule.Daily -> s.startDate
                            is ReminderSchedule.Weekly -> s.startDate
                            is ReminderSchedule.Monthly -> s.startDate
                            else -> today
                        }
                        val schedule = when (scheduleKind) {
                            ScheduleKind.ONE_SHOT -> ReminderSchedule.OneShot(date = oneShotDate)
                            ScheduleKind.DAILY -> ReminderSchedule.Daily(
                                intervalDays = dailyInterval,
                                startDate = existingStart
                            )
                            ScheduleKind.WEEKLY -> ReminderSchedule.Weekly(
                                daysOfWeek = weeklyDays,
                                startDate = existingStart
                            )
                            ScheduleKind.MONTHLY -> ReminderSchedule.Monthly(
                                dayOfMonth = dayOfMonth,
                                startDate = existingStart
                            )
                        }
                        onSave(
                            Reminder(
                                id = initialReminder?.id ?: 0L,
                                title = title.trim(),
                                description = description.trim(),
                                categoryId = selectedCategoryId,
                                isEnabled = isEnabled,
                                schedule = schedule,
                                triggerTimes = triggerTimes.distinct().sorted(),
                                createdAtEpochMillis = initialReminder?.createdAtEpochMillis
                                    ?: System.currentTimeMillis()
                            )
                        )
                    },
                    enabled = canSave,
                    variant = ForgotButtonVariant.Primary,
                    height = 42.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    timePickerMode?.let { mode ->
        val initialTime = when (mode) {
            TimePickerMode.Add -> triggerTimes.lastOrNull()?.plusHours(2) ?: LocalTime.of(9, 0)
            is TimePickerMode.Edit -> mode.originalTime
        }
        val timePickerState = rememberTimePickerState(
            initialHour = initialTime.hour,
            initialMinute = initialTime.minute,
            is24Hour = true
        )
        val isEditing = mode is TimePickerMode.Edit
        ForgotDialog(
            title = if (isEditing) "Edit reminder time" else "Add reminder time",
            onDismissRequest = { timePickerMode = null },
            confirmButton = {
                ForgotButton(
                    text = if (isEditing) "Save" else "Add",
                    onClick = {
                        val picked = LocalTime.of(timePickerState.hour, timePickerState.minute)
                        triggerTimes = when (mode) {
                            TimePickerMode.Add -> (triggerTimes + picked).distinct().sorted()
                            is TimePickerMode.Edit -> (triggerTimes - mode.originalTime + picked)
                                .distinct()
                                .sorted()
                        }
                        timePickerMode = null
                    },
                    variant = ForgotButtonVariant.Primary
                )
            },
            dismissButton = {
                ForgotButton(
                    text = "Cancel",
                    onClick = { timePickerMode = null },
                    variant = ForgotButtonVariant.Ghost
                )
            }
        ) {
            TimePicker(
                state = timePickerState,
                colors = TimePickerDefaults.colors(
                    clockDialColor = tokens.desk,
                    selectorColor = tokens.notePrimary.ink,
                    containerColor = tokens.paper,
                    timeSelectorSelectedContainerColor = tokens.notePrimary.bg,
                    timeSelectorSelectedContentColor = tokens.notePrimary.ink,
                    timeSelectorUnselectedContainerColor = tokens.desk,
                    timeSelectorUnselectedContentColor = tokens.ink
                )
            )
        }
    }

    if (showDatePicker) {
        val initialMillis = oneShotDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            shape = RoundedCornerShape(tokens.dialogRadius),
            colors = DatePickerDefaults.colors(containerColor = tokens.paper),
            confirmButton = {
                ForgotButton(
                    text = "OK",
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            oneShotDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    },
                    variant = ForgotButtonVariant.Primary,
                    modifier = Modifier.padding(end = 12.dp, bottom = 8.dp)
                )
            },
            dismissButton = {
                ForgotButton(
                    text = "Cancel",
                    onClick = { showDatePicker = false },
                    variant = ForgotButtonVariant.Ghost,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = tokens.paper,
                    selectedDayContainerColor = tokens.notePrimary.ink,
                    selectedDayContentColor = if (tokens.isDark) tokens.desk else tokens.paper,
                    todayDateBorderColor = tokens.notePrimary.ink,
                    todayContentColor = tokens.notePrimary.ink
                )
            )
        }
    }
}
