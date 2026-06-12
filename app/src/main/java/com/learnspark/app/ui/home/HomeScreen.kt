package com.learnspark.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.learnspark.app.R
import com.learnspark.app.domain.model.LearningPath
import com.learnspark.app.ui.components.BottomTab
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.components.LearnSparkBottomNav
import com.learnspark.app.ui.components.SparkyMascotWithPrefs
import com.learnspark.app.ui.components.TopProgressBar
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.clickableWithSound
import com.learnspark.app.util.playTapSound

@Composable
fun HomeScreen(
    vm: HomeViewModel,
    onNewTopic: () -> Unit,
    onOpenPath: (Long) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenShop: () -> Unit,
    onTabSelect: (BottomTab) -> Unit,
) {
    val paths by vm.paths.collectAsState()
    val name by vm.name.collectAsState()
    val xp by vm.xp.collectAsState()
    val coins by vm.coins.collectAsState()
    val streak by vm.streak.collectAsState()

    Scaffold(
        bottomBar = {
            LearnSparkBottomNav(
                currentTab = BottomTab.HOME,
                onTabSelect = onTabSelect
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SparkColors.Green)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (name.isBlank())
                            stringResource(R.string.home_greeting_hi)
                        else
                            stringResource(R.string.home_greeting_named, name),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.home_subtitle),
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                IconButton(onClick = { playTapSound(); onOpenShop() }) {
                    Text("🏪", style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = { playTapSound(); onOpenProfile() }) {
                    Icon(Icons.Filled.Person, contentDescription = "Profile", tint = Color.White)
                }
            }

            TopProgressBar(
                progress = if (paths.isEmpty()) 0f
                           else paths.count { it.completed }.toFloat() / paths.size,
                coins = coins,
                streak = streak,
                xp = xp,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = SparkColors.GreenDark,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(8.dp))

            if (paths.isEmpty()) {
                EmptyState(vm, onNewTopic)
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(paths, key = { it.id }) { p ->
                        PathCard(p) { onOpenPath(p.id) }
                    }
                }
            }

            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                DuoButton(
                    text = stringResource(R.string.new_topic),
                    onClick = onNewTopic
                )
            }
        }
    }
}

@Composable
private fun EmptyState(vm: HomeViewModel, onNewTopic: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SparkyMascotWithPrefs(
            prefs = vm.prefs,
            mascotSize = 180
        )
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.home_empty_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            stringResource(R.string.home_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = SparkColors.Muted,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun PathCard(path: LearningPath, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickableWithSound(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SparkColors.GreenSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Add, null, tint = SparkColors.GreenDark)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(path.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2)
                    Text(
                        "⭐ Diff ${path.difficultyRating} • ${path.language.uppercase()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SparkColors.Muted
                    )
                }
                AssistChip(
                    onClick = { playTapSound(); onClick() },
                    label = { Text("${path.masteryPct}%", fontWeight = FontWeight.Bold) }
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { path.masteryPct / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                color = SparkColors.Green,
                trackColor = SparkColors.Outline,
            )
        }
    }
}
