package com.learnspark.app.ui.results

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnspark.app.R
import com.learnspark.app.audio.SoundManager
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.components.DuoSecondaryButton
import com.learnspark.app.ui.theme.SparkColors

@Composable
fun ResultsScreen(
    pathId: Long,
    correct: Int,
    total: Int,
    onHome: () -> Unit,
    onReview: () -> Unit,
) {
    LaunchedEffect(Unit) {
        // Celebrate when results appear.
        SoundManager.play(SoundManager.Sfx.STREAK)
    }

    val xpEarned = correct * 10
    val pct = if (total == 0) 0 else correct * 100 / total

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SparkColors.GreenSoft)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.sparky_mascot),
            contentDescription = null,
            modifier = Modifier.size(180.dp)
        )
        Text(
            text = stringResource(R.string.results_title),
            style = MaterialTheme.typography.displayMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Surface(
            color = SparkColors.CardLight,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Stat(stringResource(R.string.results_score),   "$correct / $total")
                Stat(stringResource(R.string.results_mastery), "$pct%")
                Stat(stringResource(R.string.results_xp),      "+$xpEarned")
            }
        }
        Spacer(Modifier.weight(1f))
        DuoButton(
            text = stringResource(R.string.back_home),
            onClick = onHome
        )
        Spacer(Modifier.height(10.dp))
        if (correct < total) {
            DuoSecondaryButton(
                text = stringResource(R.string.review_mistakes),
                onClick = onReview
            )
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SparkColors.GreenDark)
        Text(label, style = MaterialTheme.typography.labelMedium, color = SparkColors.Muted)
    }
}
