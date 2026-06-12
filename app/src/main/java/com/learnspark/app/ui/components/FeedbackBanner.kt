package com.learnspark.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.learnspark.app.ui.theme.SparkColors

@Composable
fun FeedbackBanner(
    correct: Boolean,
    title: String,
    explanation: String?,
    onContinue: () -> Unit,
    continueLabel: String,
    modifier: Modifier = Modifier,
) {
    val bg = if (correct) SparkColors.GreenSoft else Color(0xFFFFE3E3)
    val accent = if (correct) SparkColors.GreenDark else SparkColors.RedDark
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(bg)
            .padding(20.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = accent
        )
        if (!explanation.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = SparkColors.TextLight
            )
        }
        Spacer(Modifier.height(16.dp))
        DuoButton(
            text = continueLabel,
            onClick = onContinue,
            color = if (correct) SparkColors.Green else SparkColors.Red,
            shadowColor = if (correct) SparkColors.GreenDark else SparkColors.RedDark,
        )
    }
}
