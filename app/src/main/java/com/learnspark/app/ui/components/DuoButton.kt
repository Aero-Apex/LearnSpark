package com.learnspark.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.learnspark.app.audio.SoundManager
import com.learnspark.app.ui.theme.SparkColors

/**
 * Big, rounded, three-dimensional "Duo" press-down button.
 *
 * The trick: render a darker shadow rectangle, and the actual button surface
 * sits 4dp above it. On press, slide the surface down 4dp so it "clicks" onto
 * the shadow. No external dependencies, no images.
 */
@Composable
fun DuoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = SparkColors.Green,
    shadowColor: Color = SparkColors.GreenDark,
    textColor: Color = Color.White,
    playSound: Boolean = true,
) {
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val translate = if (pressed || !enabled) 4.dp else 0.dp

    Box(
        modifier = modifier
            .heightIn(min = 56.dp)
            .fillMaxWidth()
    ) {
        // Shadow / bottom layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .background(if (enabled) shadowColor else SparkColors.Outline)
        )
        // Top surface
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = translate)
                .padding(bottom = 4.dp)
                .clip(shape)
                .background(if (enabled) color else SparkColors.Outline.copy(alpha = 0.6f))
                .clickable(
                    enabled = enabled,
                    interactionSource = interaction,
                    indication = null,
                    onClick = {
                        if (playSound) SoundManager.play(SoundManager.Sfx.TAP)
                        onClick()
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides textColor) {
                Text(
                    text = text.uppercase(),
                    textAlign = TextAlign.Center,
                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun DuoSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    DuoButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        color = SparkColors.Blue,
        shadowColor = SparkColors.BlueDark,
        textColor = Color.White,
    )
}

@Composable
fun DuoOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    DuoButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        color = Color.White,
        shadowColor = SparkColors.Outline,
        textColor = SparkColors.TextLight,
    )
}
