package com.kero.forgot.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kero.forgot.ui.components.ForgotCard
import com.kero.forgot.ui.components.ForgotChip
import com.kero.forgot.ui.components.ForgotIcon
import com.kero.forgot.ui.components.ForgotIconSize
import com.kero.forgot.ui.components.ForgotIcons
import com.kero.forgot.ui.theme.ForgotTheme

@Composable
fun PendingTodosBanner(
    count: Int,
    onReviewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = ForgotTheme.tokens
    val textStyles = ForgotTheme.textStyles

    ForgotCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        containerColor = tokens.noteArchive.bg,
        borderColor = tokens.noteArchive.edge,
        onClick = onReviewClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ForgotCard(
                modifier = Modifier.size(30.dp),
                containerColor = tokens.paper.copy(alpha = if (tokens.isDark) 0.5f else 0.75f),
                borderColor = tokens.noteArchive.edge,
                cornerRadius = tokens.chipRadius,
                shadowElevation = 0.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ForgotIcon(
                        imageVector = ForgotIcons.PendingUpdate,
                        contentDescription = null,
                        size = ForgotIconSize.Medium,
                        tint = tokens.noteArchive.ink
                    )
                }
            }

            Text(
                text = if (count == 1) {
                    "1 unfinished task from earlier"
                } else {
                    "$count unfinished tasks from earlier"
                },
                style = textStyles.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = tokens.noteArchive.ink,
                modifier = Modifier.weight(1f)
            )

            ForgotChip(
                text = "Review",
                containerColor = tokens.paper,
                borderColor = tokens.noteArchive.edge,
                contentColor = tokens.noteArchive.ink
            )
        }
    }
}
