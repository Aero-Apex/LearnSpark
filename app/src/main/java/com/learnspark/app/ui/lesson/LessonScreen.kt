package com.learnspark.app.ui.lesson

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
import androidx.compose.ui.unit.dp
import com.learnspark.app.R
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.components.DuoSecondaryButton
import com.learnspark.app.ui.components.MascotBubble
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.playTapSound

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    vm: LessonViewModel,
    pathId: Long,
    stepIndex: Int,
    onBack: () -> Unit,
    onNextStep: (Int) -> Unit,
    onStartQuiz: () -> Unit,
) {
    LaunchedEffect(pathId, stepIndex) { vm.load(pathId, stepIndex) }
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            R.string.lesson_step_progress,
                            state.stepIndex + 1,
                            state.totalSteps
                        ),
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { playTapSound(); onBack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            null,
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SparkColors.Green
                )
            )
        }
    ) { padding ->
        if (state.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SparkColors.Green)
            }
            return@Scaffold
        }
        val step = state.step ?: return@Scaffold

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            LinearProgressIndicator(
                progress = { (state.stepIndex + 1f) / state.totalSteps.coerceAtLeast(1) },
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
                    text = step.title,
                    style = MaterialTheme.typography.headlineMedium,
                )
                Surface(
                    color = SparkColors.GreenSoft,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = step.content,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                if (!step.example.isNullOrBlank()) {
                    MascotBubble(
                        text = stringResource(R.string.example_prefix, step.example),
                        mascotSize = 80,
                        prefs = vm.prefs
                    )
                }
                if (state.error != null) {
                    Text(state.error!!, color = SparkColors.Red)
                }
                Spacer(Modifier.height(40.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.reExplaining) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = SparkColors.Green,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 3.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.rethinking))
                    }
                }
                DuoButton(
                    text = stringResource(R.string.got_it),
                    onClick = {
                        vm.gotIt { next ->
                            if (next != null) onNextStep(next) else onStartQuiz()
                        }
                    }
                )
                DuoSecondaryButton(
                    text = stringResource(R.string.explain_diff),
                    onClick = { vm.explainDifferently() },
                    enabled = !state.reExplaining
                )
            }
        }
    }
}
