package com.kero.forgot.ui.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kero.forgot.domain.model.ReminderOccurrence
import com.kero.forgot.domain.model.TimelineItem
import com.kero.forgot.ui.components.EmptyStateView
import com.kero.forgot.ui.components.ForgotCard
import com.kero.forgot.ui.components.ForgotChip
import com.kero.forgot.ui.components.ForgotIcon
import com.kero.forgot.ui.components.ForgotIconSize
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.components.ForgotInlineIconButton
import com.kero.forgot.ui.home.DaySnapshot
import com.kero.forgot.ui.theme.ForgotTheme
import java.time.format.DateTimeFormatter

private val timelineTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun TimelineSection(
    snapshot: DaySnapshot,
    onToggleOccurrenceCompleted: (ReminderOccurrence) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        if (snapshot.timelineItems.isEmpty()) {
            EmptyStateView(
                icon = ForgotIcons.RemindersEmpty,
                title = "No reminders scheduled"
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 2.dp, bottom = 20.dp)
            ) {
                items(
                    items = snapshot.timelineItems,
                    key = { item ->
                        when (item) {
                            is TimelineItem.TimeSlot -> "slot_${item.time}"
                            is TimelineItem.TimeGap -> "gap_${item.startTime}_${item.endTime}"
                        }
                    }
                ) { item ->
                    when (item) {
                        is TimelineItem.TimeSlot -> TimelineSlotRow(
                            slot = item,
                            onToggleOccurrenceCompleted = onToggleOccurrenceCompleted
                        )
                        is TimelineItem.TimeGap -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineSlotRow(
    slot: TimelineItem.TimeSlot,
    onToggleOccurrenceCompleted: (ReminderOccurrence) -> Unit
) {
    val tokens = ForgotTheme.tokens
    val allDone = slot.occurrences.all { it.isCompleted }
    val firstActiveOrFirst = slot.occurrences.firstOrNull { !it.isCompleted } ?: slot.occurrences.first()
    val primaryNote = tokens.categoryNoteColors(firstActiveOrFirst.categoryColorArgb)
    val dashColor = tokens.edge

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ForgotChip(
            text = slot.time.format(timelineTimeFormatter),
            containerColor = if (allDone) tokens.doneBg else primaryNote.bg,
            borderColor = if (allDone) tokens.doneEdge else primaryNote.edge,
            contentColor = if (allDone) tokens.inkMuted else primaryNote.ink,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
            modifier = Modifier.width(54.dp)
        )

        // Vertical dotted rail that expands to match the full height of the single or merged card
        Column(
            modifier = Modifier
                .width(22.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerX = size.width / 2f
                    drawLine(
                        color = dashColor,
                        start = Offset(centerX, 0f),
                        end = Offset(centerX, size.height),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(if (allDone) tokens.doneEdge else primaryNote.ink)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerX = size.width / 2f
                    drawLine(
                        color = dashColor,
                        start = Offset(centerX, 0f),
                        end = Offset(centerX, size.height),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp)
        ) {
            TimelineSlotCard(
                occurrences = slot.occurrences,
                onToggleOccurrenceCompleted = onToggleOccurrenceCompleted
            )
        }
    }
}

@Composable
private fun TimelineSlotCard(
    occurrences: List<ReminderOccurrence>,
    onToggleOccurrenceCompleted: (ReminderOccurrence) -> Unit
) {
    val tokens = ForgotTheme.tokens
    val allDone = occurrences.all { it.isCompleted }
    val distinctCategories = occurrences.map { it.categoryColorArgb }.distinct()
    val singleNote = if (distinctCategories.size == 1) {
        tokens.categoryNoteColors(distinctCategories.first())
    } else {
        null
    }

    val cardContainerColor = when {
        allDone -> tokens.doneBg
        singleNote != null -> singleNote.bg
        else -> tokens.paper
    }
    val cardBorderColor = when {
        allDone -> tokens.doneEdge
        singleNote != null -> singleNote.edge
        else -> tokens.edge
    }

    ForgotCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = cardContainerColor,
        borderColor = cardBorderColor,
        shadowElevation = if (allDone) 0.dp else tokens.paperElevation
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            occurrences.forEachIndexed { index, occurrence ->
                if (index > 0) {
                    HorizontalDivider(
                        thickness = tokens.borderWidth,
                        color = cardBorderColor
                    )
                }
                TimelineOccurrenceRow(
                    occurrence = occurrence,
                    useRowBackground = occurrences.size > 1,
                    onClick = { onToggleOccurrenceCompleted(occurrence) }
                )
            }
        }
    }
}

@Composable
private fun TimelineOccurrenceRow(
    occurrence: ReminderOccurrence,
    useRowBackground: Boolean,
    onClick: () -> Unit
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    val note = tokens.categoryNoteColors(occurrence.categoryColorArgb)
    val rowAlpha = if (occurrence.isCompleted) 0.58f else 1f
    val rowBg = if (occurrence.isCompleted) tokens.doneBg else note.bg
    val borderColor = if (occurrence.isCompleted) tokens.doneEdge else note.edge

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (useRowBackground) Modifier.background(rowBg) else Modifier)
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(note.ink.copy(alpha = rowAlpha))
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = occurrence.title,
                style = textStyles.cardTitle,
                color = tokens.ink.copy(alpha = rowAlpha),
                textDecoration = if (occurrence.isCompleted) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ForgotChip(
                    text = occurrence.categoryName,
                    containerColor = if (tokens.isDark) tokens.desk.copy(alpha = 0.55f) else tokens.paper.copy(alpha = 0.72f),
                    borderColor = borderColor.copy(alpha = rowAlpha),
                    contentColor = note.ink.copy(alpha = rowAlpha),
                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp)
                )
                if (occurrence.isPeriodic) {
                    ForgotIcon(
                        imageVector = ForgotIcons.Repeat,
                        contentDescription = "Periodic",
                        size = ForgotIconSize.Small,
                        tint = tokens.inkMuted.copy(alpha = rowAlpha)
                    )
                }
                if (occurrence.description.isNotBlank()) {
                    Text(
                        text = occurrence.description,
                        style = textStyles.caption,
                        color = tokens.inkMuted.copy(alpha = rowAlpha),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        ForgotInlineIconButton(
            icon = if (occurrence.isCompleted) ForgotIcons.CheckCircle else ForgotIcons.RadioUnchecked,
            contentDescription = if (occurrence.isCompleted) "Completed" else "Mark completed",
            tint = note.ink.copy(alpha = if (occurrence.isCompleted) 0.85f else 0.75f),
            iconSize = ForgotIconSize.Large,
            onClick = onClick
        )
    }
}
