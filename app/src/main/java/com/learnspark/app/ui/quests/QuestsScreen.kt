package com.learnspark.app.ui.quests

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
import com.learnspark.app.ui.components.BottomTab
import com.learnspark.app.ui.components.LearnSparkBottomNav
import com.learnspark.app.ui.components.SparkyMascotWithPrefs
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.playTapSound

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestsScreen(
    vm: QuestsViewModel,
    onTabSelect: (BottomTab) -> Unit,
) {
    val qLesson by vm.questLesson.collectAsState()
    val qPractice by vm.questPractice.collectAsState()
    val qQuiz by vm.questQuiz.collectAsState()
    val claimed by vm.questsClaimed.collectAsState()

    val coins by vm.coins.collectAsState()
    val xp by vm.xp.collectAsState()
    val streak by vm.streak.collectAsState()
    val paths by vm.paths.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.quests_title), color = Color.White, fontWeight = FontWeight.Bold) },
                actions = {
                    Row(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clip(RoundedCornerShape(50))
                            .background(SparkColors.GreenDark)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🪙", fontSize = 16.sp)
                        Text("$coins", color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Text("💎", fontSize = 16.sp)
                        Text("$xp", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SparkColors.Green)
            )
        },
        bottomBar = {
            LearnSparkBottomNav(
                currentTab = BottomTab.QUESTS,
                onTabSelect = onTabSelect
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Intro Header Banner
            Surface(
                color = SparkColors.Gold,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SparkyMascotWithPrefs(prefs = vm.prefs, mascotSize = 100)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.quests_subtitle),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 24.sp
                        )
                    }
                }
            }

            // Daily Quests Section
            Text(
                text = "⚡ ${stringResource(R.string.nav_stats)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = SparkColors.GreenDark
            )

            // Quest 1: Complete 1 lesson step
            QuestCard(
                emoji = "📖",
                title = stringResource(R.string.quest_lesson_title),
                desc = stringResource(R.string.quest_lesson_desc),
                current = qLesson,
                target = 1,
                rewardCoins = 25,
                questId = "quest_lesson",
                isClaimed = "quest_lesson" in claimed,
                onClaim = { vm.claim("quest_lesson", 25) }
            )

            // Quest 2: Solve 2 active practice problems
            QuestCard(
                emoji = "🧠",
                title = stringResource(R.string.quest_practice_title),
                desc = stringResource(R.string.quest_practice_desc),
                current = qPractice,
                target = 2,
                rewardCoins = 30,
                questId = "quest_practice",
                isClaimed = "quest_practice" in claimed,
                onClaim = { vm.claim("quest_practice", 30) }
            )

            // Quest 3: Finish an AI quiz completely correct
            QuestCard(
                emoji = "👑",
                title = stringResource(R.string.quest_quiz_title),
                desc = stringResource(R.string.quest_quiz_desc),
                current = qQuiz,
                target = 1,
                rewardCoins = 50,
                questId = "quest_quiz",
                isClaimed = "quest_quiz" in claimed,
                onClaim = { vm.claim("quest_quiz", 50) }
            )

            // Study Analytics Section
            Spacer(Modifier.height(8.dp))
            Text(
                text = "📊 ${stringResource(R.string.analytics_title)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = SparkColors.GreenDark
            )

            Surface(
                color = SparkColors.GreenSoft,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AnalyticBadge("🔥", "$streak", stringResource(R.string.streak))
                        AnalyticBadge("💎", "$xp", stringResource(R.string.analytics_total_xp))
                        AnalyticBadge("🪙", "$coins", stringResource(R.string.analytics_total_coins))
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SparkColors.Green.copy(alpha = 0.2f)))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val masteredCount = paths.count { it.masteryPct >= 80 }
                        AnalyticBadge("🎯", "$masteredCount / ${paths.size}", stringResource(R.string.analytics_mastered_paths))
                    }
                }
            }

            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun QuestCard(
    emoji: String,
    title: String,
    desc: String,
    current: Int,
    target: Int,
    rewardCoins: Int,
    questId: String,
    isClaimed: Boolean,
    onClaim: () -> Unit,
) {
    val isComplete = current >= target
    val borderColor = when {
        isClaimed -> SparkColors.Green
        isComplete -> SparkColors.Gold
        else -> SparkColors.Outline
    }
    val bgColor = when {
        isClaimed -> SparkColors.GreenSoft.copy(alpha = 0.4f)
        isComplete -> SparkColors.Gold.copy(alpha = 0.1f)
        else -> MaterialTheme.colorScheme.surface
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(2.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (isComplete) SparkColors.Gold else SparkColors.Outline.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 28.sp)
            }
            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SparkColors.Muted
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (current.toFloat() / target).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (isComplete) SparkColors.Gold else SparkColors.Green,
                    trackColor = SparkColors.Outline
                )
            }
            Spacer(Modifier.width(16.dp))

            when {
                isClaimed -> {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Claimed",
                        tint = SparkColors.Green,
                        modifier = Modifier.size(36.dp)
                    )
                }
                isComplete -> {
                    Button(
                        onClick = { playTapSound(); onClaim() },
                        colors = ButtonDefaults.buttonColors(containerColor = SparkColors.Green),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.quest_reward_btn, rewardCoins),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                else -> {
                    Text(
                        text = "$current / $target",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = SparkColors.Muted,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticBadge(emoji: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 28.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = SparkColors.GreenDark)
        Text(label, style = MaterialTheme.typography.labelMedium, color = SparkColors.Muted, textAlign = TextAlign.Center)
    }
}
