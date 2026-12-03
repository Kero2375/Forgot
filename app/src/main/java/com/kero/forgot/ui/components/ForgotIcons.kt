package com.kero.forgot.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ScheduleSend
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.kero.forgot.ui.theme.ForgotTheme

/**
 * Centralized icon catalog for the Forgot app.
 * Swap an icon here to update every screen and popup using it.
 */
object ForgotIcons {
    val Day: ImageVector = Icons.Rounded.Today
    val Reminders: ImageVector = Icons.Rounded.NotificationsActive
    val RemindersEmpty: ImageVector = Icons.Rounded.NotificationsNone
    val Archive: ImageVector = Icons.Rounded.Archive
    val ArchiveEmpty: ImageVector = Icons.Rounded.Inventory2

    val Add: ImageVector = Icons.Rounded.Add
    val Remove: ImageVector = Icons.Rounded.Remove
    val Close: ImageVector = Icons.Rounded.Close
    val Check: ImageVector = Icons.Rounded.Check
    val CheckCircle: ImageVector = Icons.Rounded.CheckCircle
    val RadioUnchecked: ImageVector = Icons.Rounded.RadioButtonUnchecked

    val Edit: ImageVector = Icons.Rounded.Edit
    val Delete: ImageVector = Icons.Rounded.DeleteOutline
    val More: ImageVector = Icons.Rounded.MoreVert
    val Restore: ImageVector = Icons.Rounded.Restore
    val MoveDay: ImageVector = Icons.AutoMirrored.Rounded.ScheduleSend
    val NewCategory: ImageVector = Icons.Rounded.CreateNewFolder

    val ChevronLeft: ImageVector = Icons.Rounded.ChevronLeft
    val ChevronRight: ImageVector = Icons.Rounded.ChevronRight
    val CalendarMonth: ImageVector = Icons.Rounded.CalendarMonth
    val CalendarWeek: ImageVector = Icons.Rounded.CalendarViewWeek
    val CalendarDay: ImageVector = Icons.Rounded.CalendarToday
    val DateRange: ImageVector = Icons.Rounded.DateRange
    val AlwaysActive: ImageVector = Icons.Rounded.AllInclusive
    val Repeat: ImageVector = Icons.Rounded.Repeat
    val Time: ImageVector = Icons.Rounded.AccessTime
    val PendingUpdate: ImageVector = Icons.Rounded.Update
}

enum class ForgotIconSize {
    Small,
    Medium,
    Large
}

@Composable
fun ForgotIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: ForgotIconSize = ForgotIconSize.Medium,
    tint: Color = ForgotTheme.tokens.ink
) {
    val tokens = ForgotTheme.tokens
    val dp = when (size) {
        ForgotIconSize.Small -> tokens.iconSmall
        ForgotIconSize.Medium -> tokens.iconMedium
        ForgotIconSize.Large -> tokens.iconLarge
    }
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(dp)
    )
}
