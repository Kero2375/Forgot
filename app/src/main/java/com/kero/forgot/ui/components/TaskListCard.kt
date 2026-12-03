package com.kero.forgot.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kero.forgot.ui.theme.ForgotTheme

@Composable
fun <T> TaskListCard(
    items: List<T>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    containerColor: Color = ForgotTheme.tokens.paper,
    borderColor: Color = ForgotTheme.tokens.edge,
    dividerColor: Color = borderColor,
    cornerRadius: Dp = ForgotTheme.tokens.cardRadius,
    shadowElevation: Dp = ForgotTheme.tokens.paperElevation,
    rowContent: @Composable (T) -> Unit
) {
    ForgotCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = containerColor,
        borderColor = borderColor,
        cornerRadius = cornerRadius,
        shadowElevation = shadowElevation
    ) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            itemsIndexed(items, key = { _, item -> key(item) }) { index, item ->
                if (index > 0) {
                    DashedHorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        color = dividerColor
                    )
                }
                rowContent(item)
            }
        }
    }
}
