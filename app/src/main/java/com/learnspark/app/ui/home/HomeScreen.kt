package com.learnspark.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.learnspark.app.R
import com.learnspark.app.domain.model.LearningPath
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.components.TopProgressBar
import com.learnspark.app.ui.theme.SparkColors

@Composable
fun HomeScreen(
    vm: HomeViewModel,
    onNewTopic: () -> Unit,
    onOpenPath: (Long) -> Unit,
    onOpenProfile: () -> Unit,
) {
    val paths by vm.paths.collectAsState()
    val name by vm.name.collectAsState()
    val xp by vm.xp.collectAsState()
    val hearts by vm.hearts.collectAsState()
    val streak by vm.streak.collectAsState()

    Column(Modifier.fillMaxSize()) {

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
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = stringResource(R.string.home_subtitle),
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            IconButton(onClick = onOpenProfile) {
                Icon(Icons.Filled.Person, contentDescription = "Profile", tint = Color.White)
            }
        }

        TopProgressBar(
            progress = if (paths.isEmpty()) 0f
                       else paths.count { it.completed }.toFloat() / paths.size,
            hearts = hearts,
            streak = streak,
            xp = xp,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(8.dp))

        if (paths.isEmpty()) {
            EmptyState(onNewTopic)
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

        Box(Modifier.fillMaxWidth().padding(16.dp)) {
            DuoButton(
                text = stringResource(R.string.new_topic),
                onClick = onNewTopic
            )
        }
    }
}

@Composable
private fun EmptyState(onNewTopic: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(R.drawable.sparky_mascot),
            contentDescription = null,
            modifier = Modifier.size(180.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.home_empty_title),
            style = MaterialTheme.typography.titleLarge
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
            .clickable(onClick = onClick),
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
                    Text(path.title, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                    Text(
                        "Language: ${path.language.uppercase()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SparkColors.Muted
                    )
                }
                AssistChip(
                    onClick = onClick,
                    label = { Text("${path.masteryPct}%") }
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
