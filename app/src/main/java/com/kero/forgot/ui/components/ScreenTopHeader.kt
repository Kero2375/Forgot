package com.kero.forgot.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.kero.forgot.ui.theme.ForgotTheme

@Composable
fun ScreenTopHeader(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    iconBorderColor: Color = ForgotTheme.tokens.edge,
    badgeCount: Int? = null,
    badgeContainerColor: Color = ForgotTheme.tokens.paper,
    badgeContentColor: Color = ForgotTheme.tokens.inkMuted,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = tokens.header,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ForgotCard(
                    modifier = Modifier.size(38.dp),
                    containerColor = iconContainerColor,
                    borderColor = iconBorderColor
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ForgotIcon(
                            imageVector = icon,
                            contentDescription = null,
                            size = ForgotIconSize.Large,
                            tint = iconTint
                        )
                    }
                }

                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = textStyles.screenTitle,
                        color = tokens.ink
                    )
                    if (badgeCount != null) {
                        ForgotChip(
                            text = "$badgeCount",
                            containerColor = badgeContainerColor,
                            borderColor = tokens.edge,
                            contentColor = badgeContentColor,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                trailingContent?.invoke(this)
            }

            HorizontalDivider(thickness = tokens.borderWidth, color = tokens.edge)
        }
    }
}
