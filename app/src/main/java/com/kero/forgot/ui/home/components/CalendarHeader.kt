package com.kero.forgot.ui.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kero.forgot.ui.components.ForgotButton
import com.kero.forgot.ui.components.ForgotButtonVariant
import com.kero.forgot.ui.components.ForgotIconButton
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.home.CalendarViewMode
import com.kero.forgot.ui.home.DayMarker
import com.kero.forgot.ui.theme.ForgotTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val monthYearFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")
private val weekDayOrder = listOf(
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY,
    DayOfWeek.SUNDAY
)

@Composable
fun CalendarHeader(
    today: LocalDate,
    selectedDate: LocalDate,
    calendarMode: CalendarViewMode,
    markerFor: (LocalDate) -> DayMarker,
    onSelectDate: (LocalDate) -> Unit,
    onJumpToToday: () -> Unit,
    onToggleMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = tokens.header,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ForgotIconButton(
                        icon = ForgotIcons.ChevronLeft,
                        contentDescription = "Previous",
                        onClick = {
                            val target = when (calendarMode) {
                                CalendarViewMode.WEEK -> selectedDate.minusWeeks(1)
                                CalendarViewMode.MONTH -> selectedDate.minusMonths(1)
                            }
                            onSelectDate(target)
                        }
                    )

                    Text(
                        text = selectedDate.format(monthYearFormatter),
                        style = textStyles.sectionTitle,
                        color = tokens.ink,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )

                    ForgotIconButton(
                        icon = ForgotIcons.ChevronRight,
                        contentDescription = "Next",
                        onClick = {
                            val target = when (calendarMode) {
                                CalendarViewMode.WEEK -> selectedDate.plusWeeks(1)
                                CalendarViewMode.MONTH -> selectedDate.plusMonths(1)
                            }
                            onSelectDate(target)
                        }
                    )

                    if (selectedDate != today) {
                        ForgotButton(
                            text = "Today",
                            onClick = onJumpToToday,
                            variant = ForgotButtonVariant.Primary,
                            height = 34.dp
                        )
                    }

                    ForgotIconButton(
                        icon = when (calendarMode) {
                            CalendarViewMode.WEEK -> ForgotIcons.CalendarMonth
                            CalendarViewMode.MONTH -> ForgotIcons.CalendarWeek
                        },
                        contentDescription = when (calendarMode) {
                            CalendarViewMode.WEEK -> "Switch to month view"
                            CalendarViewMode.MONTH -> "Switch to week view"
                        },
                        onClick = onToggleMode,
                        containerColor = tokens.notePrimary.bg,
                        borderColor = tokens.notePrimary.edge,
                        tint = tokens.notePrimary.ink
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weekDayOrder.forEach { day ->
                        Text(
                            text = day.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                            style = textStyles.chipLabel,
                            color = tokens.inkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                AnimatedContent(
                    targetState = calendarMode,
                    label = "calendar_mode"
                ) { mode ->
                    when (mode) {
                        CalendarViewMode.WEEK -> WeekStrip(
                            today = today,
                            selectedDate = selectedDate,
                            markerFor = markerFor,
                            onSelectDate = onSelectDate
                        )
                        CalendarViewMode.MONTH -> MonthGrid(
                            today = today,
                            selectedDate = selectedDate,
                            markerFor = markerFor,
                            onSelectDate = onSelectDate
                        )
                    }
                }
            }

            HorizontalDivider(thickness = tokens.borderWidth, color = tokens.edge)
        }
    }
}

@Composable
private fun WeekStrip(
    today: LocalDate,
    selectedDate: LocalDate,
    markerFor: (LocalDate) -> DayMarker,
    onSelectDate: (LocalDate) -> Unit
) {
    val weekStart = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        for (i in 0..6) {
            val date = weekStart.plusDays(i.toLong())
            DayCell(
                date = date,
                isSelected = date == selectedDate,
                isToday = date == today,
                isInCurrentMonth = true,
                marker = markerFor(date),
                onClick = { onSelectDate(date) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MonthGrid(
    today: LocalDate,
    selectedDate: LocalDate,
    markerFor: (LocalDate) -> DayMarker,
    onSelectDate: (LocalDate) -> Unit
) {
    val yearMonth = YearMonth.from(selectedDate)
    val firstOfMonth = yearMonth.atDay(1)
    val gridStart = firstOfMonth.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val lastOfMonth = yearMonth.atEndOfMonth()
    val gridEnd = lastOfMonth.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))

    val totalDays = ChronoUnit.DAYS.between(gridStart, gridEnd).toInt() + 1
    val weeks = totalDays / 7

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        for (week in 0 until weeks) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (dayIndex in 0..6) {
                    val date = gridStart.plusDays((week * 7 + dayIndex).toLong())
                    DayCell(
                        date = date,
                        isSelected = date == selectedDate,
                        isToday = date == today,
                        isInCurrentMonth = date.month == yearMonth.month,
                        marker = markerFor(date),
                        onClick = { onSelectDate(date) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    isInCurrentMonth: Boolean,
    marker: DayMarker,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    val cellShape = RoundedCornerShape(tokens.cardRadius)

    val badgeBg = when {
        isSelected -> tokens.notePrimary.bg
        isToday -> tokens.paper
        else -> Color.Transparent
    }
    val badgeBorder = when {
        isSelected -> BorderStroke(tokens.borderWidth, tokens.notePrimary.edge)
        isToday -> BorderStroke(tokens.borderWidth, tokens.notePrimary.edge.copy(alpha = 0.7f))
        else -> null
    }
    val textColor = when {
        isSelected && tokens.isDark -> tokens.notePrimary.ink
        isSelected -> tokens.ink
        isToday -> tokens.notePrimary.ink
        isInCurrentMonth -> tokens.ink
        else -> tokens.inkMuted.copy(alpha = 0.4f)
    }

    Column(
        modifier = modifier
            .clip(cellShape)
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(34.dp),
            color = badgeBg,
            shape = cellShape,
            border = badgeBorder,
            shadowElevation = if (isSelected) tokens.paperElevation else 0.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = date.dayOfMonth.toString(),
                    style = textStyles.body.copy(
                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = textColor
                )
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.height(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (marker.hasTodos) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(tokens.noteArchive.ink)
                )
            }
            if (marker.hasReminders) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(tokens.noteHealth.ink)
                )
            }
        }
    }
}
