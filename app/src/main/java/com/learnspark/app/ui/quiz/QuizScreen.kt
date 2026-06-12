package com.learnspark.app.ui.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.unit.dp
import com.learnspark.app.R
import com.learnspark.app.domain.model.QuestionType
import com.learnspark.app.domain.model.QuizQuestion
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.components.FeedbackBanner
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.clickableWithSound
import com.learnspark.app.util.playTapSound

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    vm: QuizViewModel,
    pathId: Long,
    weakOnly: Boolean,
    onBack: () -> Unit,
    onFinished: (Int, Int) -> Unit,
) {
    LaunchedEffect(pathId, weakOnly) { vm.load(pathId, weakOnly) }
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.quiz_title), color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { playTapSound(); onBack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            null,
                            tint = Color.White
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
                    CircularProgressIndicator(color = SparkColors.Green)
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.quiz_loading))
                }
            }
            return@Scaffold
        }
        if (state.error != null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(state.error!!, color = SparkColors.Red)
            }
            return@Scaffold
        }
        val q = state.questions.getOrNull(state.index) ?: return@Scaffold

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            LinearProgressIndicator(
                progress = { (state.index + 1f) / state.questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = SparkColors.Green,
                trackColor = SparkColors.Outline
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = labelFor(q.type),
                    color = SparkColors.Muted,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = q.prompt,
                    style = MaterialTheme.typography.headlineMedium
                )

                when (q.type) {
                    QuestionType.MULTIPLE_CHOICE,
                    QuestionType.TRUE_FALSE -> OptionList(
                        question = q,
                        selected = state.selected,
                        revealed = state.feedback != FeedbackState.None,
                        onPick = vm::select
                    )
                    QuestionType.FILL_BLANK -> OutlinedTextField(
                        value = state.typed,
                        onValueChange = vm::type,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state.feedback == FeedbackState.None,
                        label = { Text(stringResource(R.string.quiz_answer_label)) }
                    )
                }
                Spacer(Modifier.height(40.dp))
            }

            when (val fb = state.feedback) {
                is FeedbackState.None -> {
                    Box(Modifier.fillMaxWidth().padding(16.dp)) {
                        DuoButton(
                            text = stringResource(R.string.quiz_check),
                            enabled = when (q.type) {
                                QuestionType.FILL_BLANK -> state.typed.isNotBlank()
                                else -> state.selected != null
                            },
                            onClick = { vm.check() }
                        )
                    }
                }
                is FeedbackState.Correct -> FeedbackBanner(
                    correct = true,
                    title = stringResource(R.string.correct),
                    explanation = fb.explanation,
                    onContinue = { vm.next(onFinished) },
                    continueLabel = stringResource(R.string.quiz_continue)
                )
                is FeedbackState.Wrong -> FeedbackBanner(
                    correct = false,
                    title = stringResource(R.string.oops),
                    explanation = buildString {
                        append(stringResource(R.string.quiz_correct_answer_was, fb.correctAnswer))
                        if (!fb.explanation.isNullOrBlank()) {
                            append("\n\n")
                            append(fb.explanation)
                        }
                    },
                    onContinue = { vm.next(onFinished) },
                    continueLabel = stringResource(R.string.quiz_continue)
                )
            }
        }
    }
}

@Composable
private fun OptionList(
    question: QuizQuestion,
    selected: String?,
    revealed: Boolean,
    onPick: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        question.options.forEach { opt ->
            val isSel = opt == selected
            val isCorrect = opt.trim().equals(question.correctAnswer.trim(), ignoreCase = true)

            val bg = when {
                revealed && isCorrect -> SparkColors.GreenSoft
                revealed && isSel     -> Color(0xFFFFE3E3)
                isSel                 -> SparkColors.GreenSoft
                else                  -> Color.White
            }
            val border = when {
                revealed && isCorrect -> SparkColors.Green
                revealed && isSel     -> SparkColors.Red
                isSel                 -> SparkColors.Green
                else                  -> SparkColors.Outline
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg)
                    .border(2.dp, border, RoundedCornerShape(16.dp))
                    .clickableWithSound(enabled = !revealed) { onPick(opt) }
                    .padding(16.dp)
            ) {
                Text(opt, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun labelFor(t: QuestionType): String = when (t) {
    QuestionType.MULTIPLE_CHOICE -> stringResource(R.string.quiz_pick_one)
    QuestionType.TRUE_FALSE      -> stringResource(R.string.quiz_true_false)
    QuestionType.FILL_BLANK      -> stringResource(R.string.quiz_fill_blank)
}
