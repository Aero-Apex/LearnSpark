package com.learnspark.app.ui.results

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    xpEarned: Int,
    coinsEarned: Int,
    isReplay: Boolean,
    isRepeated: Boolean,
    diffRating: Int,
    onHome: () -> Unit,
    onReview: () -> Unit,
) {
    LaunchedEffect(pathId) {
        SoundManager.play(SoundManager.Sfx.STREAK)
    }

    val pct = if (total <= 0) 0 else (correct * 100 / total)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SparkColors.GreenSoft)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.height(40.dp))

        Text(
            text = stringResource(R.string.results_title),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.ExtraBold,
            color = SparkColors.GreenDark,
            textAlign = TextAlign.Center
        )
        
        Spacer(Modifier.height(16.dp))

        if (isRepeated || isReplay) {
            Surface(
                color = SparkColors.Blue.copy(alpha = 0.15f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SparkColors.Blue)
            ) {
                Text(
                    text = stringResource(R.string.results_replay_mode),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = SparkColors.BlueDark,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Surface(
                color = SparkColors.Gold.copy(alpha = 0.15f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SparkColors.Gold)
            ) {
                Text(
                    text = stringResource(R.string.results_new_knowledge_note, diffRating),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = SparkColors.GoldDark,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(30.dp))
        
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Stat(stringResource(R.string.results_score), "$correct / $total")
                Stat(stringResource(R.string.results_mastery), "$pct%")
                Stat(stringResource(R.string.results_xp), "+$xpEarned")
                Stat(stringResource(R.string.coins), "+$coinsEarned")
            }
        }

        Spacer(Modifier.weight(1f))

        DuoButton(
            text = stringResource(R.string.back_home),
            onClick = onHome
        )
        Spacer(Modifier.height(12.dp))
        if (correct < total && total > 0) {
            DuoSecondaryButton(
                text = stringResource(R.string.review_mistakes),
                onClick = onReview
            )
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SparkColors.GreenDark)
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = SparkColors.Muted, fontWeight = FontWeight.Bold)
    }
}
