package com.kero.forgot.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.kero.forgot.ui.theme.ForgotTheme

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    iconTint: Color = ForgotTheme.tokens.inkMuted,
    action: (@Composable () -> Unit)? = null
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ForgotIcon(
                imageVector = icon,
                contentDescription = null,
                size = ForgotIconSize.Large,
                tint = iconTint
            )
            Text(
                text = title,
                style = textStyles.bodyMedium,
                color = tokens.inkMuted
            )
            action?.invoke()
        }
    }
}
