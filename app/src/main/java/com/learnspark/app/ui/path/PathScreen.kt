package com.learnspark.app.ui.path

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.learnspark.app.R
import com.learnspark.app.domain.model.LessonStep
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.clickableWithSound
import com.learnspark.app.util.playTapSound
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PathScreen(
    vm: PathViewModel,
    pathId: Long,
    onBack: () -> Unit,
    onOpenStep: (Int) -> Unit,
    onStartQuiz: () -> Unit,
    onStartPractice: () -> Unit,
    onOpenStudyTips: () -> Unit,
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
                title = { Text(state.path?.title ?: "Lesson path", color = Color.White, fontWeight = FontWeight.Bold) },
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

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            state.path?.let { p ->
                Surface(
                    color = SparkColors.Gold.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SparkColors.Gold),
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("⭐ AI Difficulty Rating: Tier ${p.difficultyRating} / 5", color = SparkColors.GoldDark, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                        if (!p.difficultyExplanation.isNullOrBlank()) {
                            Text(p.difficultyExplanation, color = SparkColors.TextLight, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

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
            Spacer(Modifier.height(16.dp))
            val allDone = state.steps.isNotEmpty() && state.steps.all { it.completed }
            QuizNode(
                unlocked = allDone,
                label = stringResource(R.string.path_quiz_node),
                onClick = { if (allDone) onStartQuiz() },
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "🌟 Expert Tools",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SparkColors.GreenDark,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 10.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpertToolCard(
                    emoji = "💬",
                    title = stringResource(R.string.study_tutor_title),
                    onClick = { playTapSound(); onStartPractice() },
                    modifier = Modifier.weight(1f)
                )
                ExpertToolCard(
                    emoji = "💡",
                    title = stringResource(R.string.study_tips_title),
                    onClick = { playTapSound(); onOpenStudyTips() },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(24.dp))

            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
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
            Spacer(Modifier.height(60.dp))
        }
    }
}

@Composable
private fun ExpertToolCard(emoji: String, title: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        color = SparkColors.GreenSoft,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickableWithSound(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(emoji, fontSize = 32.sp)
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SparkColors.GreenDark, textAlign = TextAlign.Center, maxLines = 2)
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
                    .clickableWithSound(enabled = enabled, onClick = onClick),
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
            modifier = Modifier.widthIn(max = 240.dp),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold
        )
    }
}
