package com.learnspark.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.learnspark.app.R
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.ui.theme.SparkColors

/** Sparky the fox in a corner with a speech bubble next to him. */
@Composable
fun MascotBubble(
    text: String,
    modifier: Modifier = Modifier,
    mascotSize: Int = 120,
    prefs: UserPrefs? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom
    ) {
        if (prefs != null) {
            SparkyMascotWithPrefs(
                prefs = prefs,
                mascotSize = mascotSize
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.sparky_mascot),
                contentDescription = "Sparky",
                modifier = Modifier.size(mascotSize.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .border(2.dp, SparkColors.Outline, RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(16.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = SparkColors.TextLight
            )
        }
    }
}
