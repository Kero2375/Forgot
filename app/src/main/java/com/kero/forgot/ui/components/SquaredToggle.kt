package com.kero.forgot.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.kero.forgot.ui.theme.ForgotTheme

/**
 * Centralized tactile squared rocker toggle matching the Forgot Figma design.
 */
@Composable
fun SquaredToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    activeTrackColor: Color = ForgotTheme.tokens.notePrimary.ink,
    enabled: Boolean = true
) {
    val tokens = ForgotTheme.tokens
    val trackShape = RoundedCornerShape(tokens.toggleTrackRadius)
    val thumbShape = RoundedCornerShape(tokens.toggleThumbRadius)

    val trackColor by animateColorAsState(
        targetValue = if (checked) activeTrackColor else tokens.paper,
        label = "toggle_track"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) {
            if (tokens.isDark) tokens.desk else Color.White
        } else {
            tokens.inkMuted
        },
        label = "toggle_thumb"
    )
    val thumbOffsetX by animateDpAsState(
        targetValue = if (checked) 23.dp else 3.dp,
        label = "toggle_offset"
    )

    Box(
        modifier = modifier
            .size(width = 44.dp, height = 24.dp)
            .clip(trackShape)
            .background(trackColor)
            .then(
                if (!checked) {
                    Modifier.border(tokens.borderWidth, tokens.edge, trackShape)
                } else {
                    Modifier
                }
            )
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffsetX)
                .size(18.dp)
                .clip(thumbShape)
                .background(thumbColor)
        )
    }
}
