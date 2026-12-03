package com.kero.forgot.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kero.forgot.di.AppContainer
import com.kero.forgot.ui.archive.ArchiveScreen
import com.kero.forgot.ui.archive.ArchiveViewModel
import com.kero.forgot.ui.components.ForgotIcon
import com.kero.forgot.ui.components.ForgotIconSize
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.home.HomeScreen
import com.kero.forgot.ui.home.HomeViewModel
import com.kero.forgot.ui.reminders.RemindersScreen
import com.kero.forgot.ui.reminders.RemindersViewModel
import com.kero.forgot.ui.theme.ForgotTheme

private enum class AppDestination(
    val label: String,
    val icon: ImageVector
) {
    HOME("Day", ForgotIcons.Day),
    REMINDERS("Reminders", ForgotIcons.Reminders),
    ARCHIVE("Archive", ForgotIcons.Archive)
}

@Composable
fun ForgotApp(
    modifier: Modifier = Modifier,
    container: AppContainer,
    requestedDestination: String? = null,
    onDestinationConsumed: () -> Unit = {},
) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }

    LaunchedEffect(requestedDestination) {
        when (requestedDestination) {
            "home" -> {
                currentDestination = AppDestination.HOME
                onDestinationConsumed()
            }
            "reminders" -> {
                currentDestination = AppDestination.REMINDERS
                onDestinationConsumed()
            }
        }
    }

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.factory(
            categoryRepository = container.categoryRepository,
            reminderRepository = container.reminderRepository,
            todoRepository = container.todoRepository
        )
    )
    val remindersViewModel: RemindersViewModel = viewModel(
        factory = RemindersViewModel.factory(
            categoryRepository = container.categoryRepository,
            reminderRepository = container.reminderRepository,
            reminderScheduler = container.reminderScheduler
        )
    )
    val archiveViewModel: ArchiveViewModel = viewModel(
        factory = ArchiveViewModel.factory(
            todoRepository = container.todoRepository
        )
    )

    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val remindersUiState by remindersViewModel.uiState.collectAsStateWithLifecycle()
    val archiveUiState by archiveViewModel.uiState.collectAsStateWithLifecycle()
    val tokens = ForgotTheme.tokens

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = tokens.desk,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            ForgotBottomNavBar(
                currentDestination = currentDestination,
                onSelect = { destination ->
                    if (destination == AppDestination.HOME) {
                        homeViewModel.refreshToday()
                    }
                    currentDestination = destination
                }
            )
        }
    ) { innerPadding ->
        val screenModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (currentDestination) {
            AppDestination.HOME -> HomeScreen(
                uiState = homeUiState,
                onSelectDate = homeViewModel::selectDate,
                onJumpToToday = homeViewModel::jumpToToday,
                onToggleCalendarMode = homeViewModel::toggleCalendarMode,
                onAddTodo = homeViewModel::addTodo,
                onUpdateTodo = homeViewModel::updateTodo,
                onToggleTodoCompleted = homeViewModel::toggleTodoCompleted,
                onArchiveTodo = homeViewModel::archiveTodo,
                onDeleteTodo = homeViewModel::deleteTodo,
                onMoveTodoToDate = homeViewModel::moveTodoToDate,
                onMoveAllPendingPastToToday = homeViewModel::moveAllPendingPastToToday,
                onArchiveAllPendingPast = homeViewModel::archiveAllPendingPast,
                onToggleOccurrenceCompleted = homeViewModel::toggleOccurrenceCompleted,
                modifier = screenModifier
            )

            AppDestination.REMINDERS -> RemindersScreen(
                uiState = remindersUiState,
                onSetCategoryActivation = remindersViewModel::setCategoryActivation,
                onSaveCategory = remindersViewModel::saveCategory,
                onDeleteCategory = remindersViewModel::deleteCategory,
                onToggleReminder = remindersViewModel::toggleReminder,
                onSaveReminder = remindersViewModel::saveReminder,
                onDeleteReminder = remindersViewModel::deleteReminder,
                modifier = screenModifier
            )

            AppDestination.ARCHIVE -> ArchiveScreen(
                uiState = archiveUiState,
                onRestoreToToday = archiveViewModel::restoreToToday,
                onRestoreToTomorrow = archiveViewModel::restoreToTomorrow,
                onDeleteTodo = archiveViewModel::deleteTodo,
                modifier = screenModifier
            )
        }
    }
}

@Composable
private fun ForgotBottomNavBar(
    currentDestination: AppDestination,
    onSelect: (AppDestination) -> Unit
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    val pillShape = RoundedCornerShape(tokens.buttonRadius)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = tokens.header,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = tokens.borderWidth, color = tokens.edge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppDestination.entries.forEach { destination ->
                    val isSelected = currentDestination == destination
                    val iconTint = when {
                        isSelected && tokens.isDark -> tokens.notePrimary.ink
                        isSelected -> tokens.ink
                        else -> tokens.inkMuted
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelect(destination) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(width = 60.dp, height = 30.dp),
                            color = if (isSelected) tokens.notePrimary.bg else Color.Transparent,
                            shape = pillShape,
                            border = if (isSelected) BorderStroke(tokens.borderWidth, tokens.notePrimary.edge) else null
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                ForgotIcon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label,
                                    size = ForgotIconSize.Large,
                                    tint = iconTint
                                )
                            }
                        }
                        Text(
                            text = destination.label,
                            style = textStyles.navLabel.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) tokens.ink else tokens.inkMuted
                        )
                    }
                }
            }
        }
    }
}
