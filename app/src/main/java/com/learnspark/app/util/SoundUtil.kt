package com.learnspark.app.util

import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import com.learnspark.app.audio.SoundManager

fun Modifier.clickableWithSound(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    this.clickable(
        enabled = enabled,
        onClick = {
            if (enabled) {
                SoundManager.play(SoundManager.Sfx.TAP)
                onClick()
            }
        }
    )
}

fun playTapSound() {
    SoundManager.play(SoundManager.Sfx.TAP)
}
