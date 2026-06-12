package com.learnspark.app.ui.practice

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnspark.app.R
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.components.DuoOutlineButton
import com.learnspark.app.ui.components.DuoSecondaryButton
import com.learnspark.app.ui.components.SparkyMascotWithPrefs
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.playTapSound

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    vm: PracticeViewModel,
    pathId: Long,
    onBack: () -> Unit,
) {
    LaunchedEffect(pathId) { vm.load(pathId) }
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.study_tutor_title), color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { playTapSound(); onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }
                },
                actions = {
                    Surface(
                        color = SparkColors.Gold,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Text(
                            text = "🪙 +${state.coinsEarned}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SparkColors.Green)
            )
        }
    ) { padding ->
        if (state.loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SparkyMascotWithPrefs(prefs = vm.prefs, mascotSize = 140)
                    Spacer(Modifier.height(16.dp))
                    CircularProgressIndicator(color = SparkColors.Green)
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.rethinking), color = SparkColors.Muted)
                }
            }
            return@Scaffold
        }

        val problem = state.problem ?: return@Scaffold

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Sparky Question Bubble
            Surface(
                color = SparkColors.GreenSoft,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SparkyMascotWithPrefs(prefs = vm.prefs, mascotSize = 80)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.practice_ask_problem),
                            style = MaterialTheme.typography.titleLarge,
                            color = SparkColors.GreenDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = problem.prompt,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 32.sp
                    )
                }
            }

            // Hint section
            if (problem.hint.isNotBlank()) {
                TextButton(onClick = vm::toggleHint) {
                    Text(if (state.showHint) "🙈 Hide Hint" else "💡 Show Hint", color = SparkColors.Orange)
                }
                AnimatedVisibility(visible = state.showHint) {
                    Surface(
                        color = SparkColors.Orange.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Hint: ${problem.hint}",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = SparkColors.Orange
                        )
                    }
                }
            }

            // Answer Input
            OutlinedTextField(
                value = state.typedAnswer,
                onValueChange = vm::onAnswerChange,
                enabled = state.feedback == null,
                placeholder = { Text(stringResource(R.string.quiz_answer_label)) },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                textStyle = MaterialTheme.typography.titleMedium,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SparkColors.Green,
                    unfocusedBorderColor = SparkColors.Outline
                )
            )

            // Feedback Banner
            if (state.feedback != null) {
                val bannerColor = if (state.isCorrect == true) SparkColors.Green else SparkColors.Red
                Surface(
                    color = bannerColor.copy(alpha = 0.15f),
                    border = BorderStroke(2.dp, bannerColor),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.feedback!!,
                        modifier = Modifier.padding(20.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = bannerColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (state.error != null) {
                Text(state.error!!, color = SparkColors.Red, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.weight(1f))

            if (state.feedback == null) {
                DuoButton(
                    text = stringResource(R.string.practice_submit),
                    enabled = state.typedAnswer.isNotBlank(),
                    onClick = { playTapSound(); vm.submitAnswer() }
                )
            } else {
                DuoButton(
                    text = stringResource(R.string.quiz_continue),
                    onClick = { playTapSound(); vm.nextProblem() }
                )
            }

            DuoOutlineButton(
                text = stringResource(R.string.back_home),
                onClick = { playTapSound(); onBack() }
            )

            Spacer(Modifier.height(40.dp))
        }
    }
}
