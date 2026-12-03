package com.kero.forgot.ui.reminders.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kero.forgot.domain.logic.ReminderScheduleEngine
import com.kero.forgot.domain.model.Reminder
import com.kero.forgot.ui.components.DashedHorizontalDivider
import com.kero.forgot.ui.components.ForgotCard
import com.kero.forgot.ui.components.ForgotChip
import com.kero.forgot.ui.components.ForgotIcon
import com.kero.forgot.ui.components.ForgotIconSize
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.components.ForgotInlineIconButton
import com.kero.forgot.ui.components.SquaredToggle
import com.kero.forgot.ui.reminders.CategoryWithReminders
import com.kero.forgot.ui.theme.ForgotTheme
import com.kero.forgot.ui.theme.NoteColors
import java.time.format.DateTimeFormatter

private val timeChipFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun CategoryGroupCard(
    group: CategoryWithReminders,
    onToggleCategory: (Boolean) -> Unit,
    onScheduleCategoryClick: () -> Unit,
    onEditCategory: () -> Unit,
    onToggleReminder: (Long, Boolean) -> Unit,
    onEditReminder: (Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    val category = group.category
    val note = tokens.categoryNoteColors(category.colorArgb)
    val scheduleLabel = ReminderScheduleEngine.formatCategorySchedule(category)
    val cardBg = if (category.isEnabled) note.bg else tokens.doneBg
    val cardEdge = if (category.isEnabled) note.edge else tokens.doneEdge

    ForgotCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = cardBg,
        borderColor = cardEdge,
        shadowElevation = if (category.isEnabled) tokens.paperElevation else 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle top adhesive band
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(note.ink.copy(alpha = if (category.isEnabled) 0.08f else 0.04f))
                    .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(note.ink)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = category.name,
                        style = textStyles.sectionTitle,
                        color = tokens.ink,
                        modifier = Modifier.weight(1f)
                    )
                    ForgotInlineIconButton(
                        icon = ForgotIcons.Edit,
                        contentDescription = "Edit category",
                        tint = tokens.inkMuted,
                        onClick = onEditCategory
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    SquaredToggle(
                        checked = category.isEnabled,
                        onCheckedChange = onToggleCategory,
                        activeTrackColor = note.ink
                    )
                }

                if (category.isEnabled) {
                    ForgotChip(
                        text = scheduleLabel ?: "Always active",
                        leadingIcon = if (scheduleLabel != null) ForgotIcons.DateRange else ForgotIcons.AlwaysActive,
                        containerColor = if (tokens.isDark) tokens.desk.copy(alpha = 0.55f) else tokens.paper.copy(alpha = 0.72f),
                        borderColor = note.edge,
                        contentColor = note.ink,
                        onClick = onScheduleCategoryClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(thickness = tokens.borderWidth, color = cardEdge)

            if (group.reminders.isEmpty()) {
                Text(
                    text = "No reminders yet",
                    style = textStyles.caption,
                    color = tokens.inkMuted,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                )
            } else {
                group.reminders.forEachIndexed { index, reminder ->
                    if (index > 0) {
                        DashedHorizontalDivider(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            color = cardEdge
                        )
                    }
                    ReminderItemRow(
                        reminder = reminder,
                        note = note,
                        categoryEnabled = category.isEnabled,
                        onToggle = { enabled -> onToggleReminder(reminder.id, enabled) },
                        onClick = { onEditReminder(reminder) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReminderItemRow(
    reminder: Reminder,
    note: NoteColors,
    categoryEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    val effectiveAlpha = if (categoryEnabled && reminder.isEnabled) 1f else 0.5f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
            .alpha(effectiveAlpha),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = reminder.title,
                    style = textStyles.cardTitle,
                    color = tokens.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (reminder.schedule.isPeriodic) {
                    ForgotIcon(
                        imageVector = ForgotIcons.Repeat,
                        contentDescription = "Periodic",
                        size = ForgotIconSize.Small,
                        tint = note.ink
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                reminder.triggerTimes.distinct().sorted().forEach { time ->
                    ForgotChip(
                        text = time.format(timeChipFormatter),
                        containerColor = if (tokens.isDark) tokens.desk.copy(alpha = 0.55f) else tokens.paper.copy(alpha = 0.8f),
                        borderColor = note.edge,
                        contentColor = note.ink,
                        contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        SquaredToggle(
            checked = reminder.isEnabled,
            onCheckedChange = onToggle,
            activeTrackColor = note.ink
        )
    }
}
