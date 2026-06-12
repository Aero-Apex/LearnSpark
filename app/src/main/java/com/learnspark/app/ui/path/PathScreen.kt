package com.learnspark.app.ui.path

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.learnspark.app.R
import com.learnspark.app.domain.model.LessonStep
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.theme.SparkColors
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PathScreen(
    vm: PathViewModel,
    pathId: Long,
    onBack: () -> Unit,
    onOpenStep: (Int) -> Unit,
    onStartQuiz: () -> Unit,
) {
    LaunchedEffect(pathId) { vm.load(pathId) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) vm.refresh(pathId)
        }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }

    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.path?.title ?: "Lesson path") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            null,
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SparkColors.Green,
                    titleContentColor = Color.White,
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

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(8.dp))

            val firstUnlocked = state.steps.indexOfFirst { !it.completed }
                .let { if (it == -1) state.steps.size else it }

            state.steps.forEachIndexed { idx, step ->
                PathNode(
                    index = idx,
                    step = step,
                    label = stringResource(R.string.path_step_format, idx + 1, step.title),
                    unlocked = idx <= firstUnlocked,
                    isCurrent = idx == firstUnlocked && !step.completed,
                    onClick = { if (idx <= firstUnlocked) onOpenStep(idx) }
                )
            }

            // Quiz node
            Spacer(Modifier.height(12.dp))
            val allDone = state.steps.isNotEmpty() && state.steps.all { it.completed }
            QuizNode(
            unlocked = allDone,
            label = stringResource(R.string.path_quiz_node),
            onClick = { if (allDone) onStartQuiz() },
        )

            Spacer(Modifier.height(20.dp))
            Box(Modifier.fillMaxWidth().padding(16.dp)) {
                DuoButton(
                    text = if (allDone)
                        stringResource(R.string.path_start_quiz)
                    else
                        stringResource(R.string.path_continue),
                    onClick = {
                        if (allDone) onStartQuiz()
                        else onOpenStep(firstUnlocked.coerceAtMost(state.steps.lastIndex))
                    },
                    enabled = state.steps.isNotEmpty()
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PathNode(
    index: Int,
    step: LessonStep,
    label: String,
    unlocked: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    // Winding path: alternate horizontal offset using a sine wave.
    val offsetDp = (sin(index * 0.9) * 60).toInt().dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(offsetDp.coerceAtLeast(0.dp)))
        NodeCircle(
            icon = when {
                step.completed -> Icons.Filled.Check
                !unlocked      -> Icons.Filled.Lock
                else           -> Icons.Filled.Star
            },
            color = when {
                step.completed -> SparkColors.Gold
                isCurrent      -> SparkColors.Green
                !unlocked      -> SparkColors.Outline
                else           -> SparkColors.Blue
            },
            shadow = when {
                step.completed -> SparkColors.GoldDark
                isCurrent      -> SparkColors.GreenDark
                !unlocked      -> SparkColors.Muted
                else           -> SparkColors.BlueDark
            },
            label = label,
            onClick = onClick,
            enabled = unlocked
        )
        if (offsetDp < 0.dp) Spacer(Modifier.width(-offsetDp))
    }
}

@Composable
private fun QuizNode(unlocked: Boolean, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        NodeCircle(
            icon = if (unlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
            color = if (unlocked) SparkColors.Gold else SparkColors.Outline,
            shadow = if (unlocked) SparkColors.GoldDark else SparkColors.Muted,
            label = label,
            onClick = onClick,
            enabled = unlocked
        )
    }
}

@Composable
private fun NodeCircle(
    icon: ImageVector,
    color: Color,
    shadow: Color,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(shadow)
                .padding(bottom = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(color)
                    .clickable(enabled = enabled, onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.widthIn(max = 240.dp)
        )
    }
}
