package com.learnspark.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnspark.app.R
import com.learnspark.app.data.prefs.UserPrefs

@Composable
fun SparkyMascotWithPrefs(
    prefs: UserPrefs,
    modifier: Modifier = Modifier,
    mascotSize: Int = 120,
) {
    val outfit by prefs.equippedOutfit.collectAsState(initial = "outfit_none")
    val acc by prefs.equippedAcc.collectAsState(initial = "acc_none")

    SparkyMascot(
        outfitId = outfit,
        accId = acc,
        modifier = modifier,
        mascotSize = mascotSize
    )
}

@Composable
fun SparkyMascot(
    outfitId: String,
    accId: String,
    modifier: Modifier = Modifier,
    mascotSize: Int = 120,
) {
    Box(
        modifier = modifier.size(mascotSize.dp),
        contentAlignment = Alignment.Center
    ) {
        // Base mascot image
        Image(
            painter = painterResource(id = R.drawable.sparky_mascot),
            contentDescription = "Sparky Mascot",
            modifier = Modifier.fillMaxSize()
        )

        // Outfit Overlay
        when (outfitId) {
            "outfit_hoodie" -> {
                BadgeOverlay("🧥", mascotSize, xOffset = 0.25f, yOffset = 0.35f)
            }
            "outfit_detective" -> {
                BadgeOverlay("🕵️", mascotSize, xOffset = 0.25f, yOffset = 0.35f)
            }
            "outfit_headphones" -> {
                BadgeOverlay("🎧", mascotSize, xOffset = 0.25f, yOffset = 0.35f)
            }
            "outfit_hussar" -> {
                // Hussar wings!
                BadgeOverlay("🛡️", mascotSize, xOffset = 0.3f, yOffset = 0.3f)
                BadgeOverlay("🪶", mascotSize, xOffset = -0.3f, yOffset = 0.1f)
            }
            "outfit_super" -> {
                BadgeOverlay("⚡", mascotSize, xOffset = 0.25f, yOffset = 0.35f)
            }
            "outfit_wizard" -> {
                BadgeOverlay("🧙", mascotSize, xOffset = 0.25f, yOffset = 0.35f)
            }
        }

        // Accessory Overlay
        when (accId) {
            "acc_glasses" -> {
                BadgeOverlay("🕶️", mascotSize, xOffset = 0.0f, yOffset = -0.1f)
            }
            "acc_party" -> {
                BadgeOverlay("🎉", mascotSize, xOffset = 0.15f, yOffset = -0.4f)
            }
            "acc_headset" -> {
                BadgeOverlay("🎧", mascotSize, xOffset = 0.0f, yOffset = -0.15f)
            }
            "acc_crown" -> {
                BadgeOverlay("👑", mascotSize, xOffset = 0.0f, yOffset = -0.4f)
            }
        }
    }
}

@Composable
private fun BoxScope.BadgeOverlay(
    emoji: String,
    mascotSize: Int,
    xOffset: Float, // relative to center (-0.5f to 0.5f)
    yOffset: Float,
) {
    val badgeSize = (mascotSize * 0.35f).toInt()
    val fontSizeSp = (badgeSize * 0.7f).sp

    Box(
        modifier = Modifier
            .size(badgeSize.dp)
            .offset(
                x = (mascotSize * xOffset).dp,
                y = (mascotSize * yOffset).dp
            )
            .align(Alignment.Center)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.85f))
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emoji,
            fontSize = fontSizeSp,
            lineHeight = fontSizeSp
        )
    }
}
