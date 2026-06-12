package com.learnspark.app.ui.studytips

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnspark.app.R
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.components.SparkyMascotWithPrefs
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.playTapSound

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyTipsScreen(
    vm: StudyTipsViewModel,
    pathId: Long,
    onBack: () -> Unit,
) {
    LaunchedEffect(pathId) { vm.load(pathId) }
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.study_tips_title), color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { playTapSound(); onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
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

        val tips = state.tips ?: return@Scaffold

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Surface(
                color = SparkColors.Gold,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SparkyMascotWithPrefs(prefs = vm.prefs, mascotSize = 90)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.study_tips_intro),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            // Mnemonics Section
            if (tips.mnemonics.isNotEmpty()) {
                Text(
                    text = "🧠 Memory Tricks (Mnemonics)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = SparkColors.GreenDark
                )
                tips.mnemonics.forEachIndexed { idx, m ->
                    TipCard("💡", m)
                }
            }

            // Shortcuts Section
            if (tips.studyShortcuts.isNotEmpty()) {
                Text(
                    text = "⚡ Real-World Study Shortcuts",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = SparkColors.GreenDark
                )
                tips.studyShortcuts.forEachIndexed { idx, s ->
                    TipCard("🎯", s)
                }
            }

            Spacer(Modifier.height(16.dp))
            DuoButton(
                text = stringResource(R.string.got_it),
                onClick = { playTapSound(); onBack() }
            )
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun TipCard(emoji: String, content: String) {
    Surface(
        color = SparkColors.CardLight,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 24.sp)
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
                lineHeight = 24.sp
            )
        }
    }
}
