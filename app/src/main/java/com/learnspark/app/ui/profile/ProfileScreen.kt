package com.learnspark.app.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.learnspark.app.R
import com.learnspark.app.ui.components.BottomTab
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.components.DuoSecondaryButton
import com.learnspark.app.ui.components.LearnSparkBottomNav
import com.learnspark.app.ui.components.SparkyMascotWithPrefs
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.playTapSound

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    vm: ProfileViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenShop: () -> Unit,
    onTabSelect: (BottomTab) -> Unit,
) {
    val name by vm.name.collectAsState()
    val xp by vm.xp.collectAsState()
    val streak by vm.streak.collectAsState()
    val coins by vm.coins.collectAsState()
    val sparkPassLevel by vm.sparkPassLevel.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile), color = Color.White, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { playTapSound(); onOpenSettings() }) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.open_settings), tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SparkColors.Green)
            )
        },
        bottomBar = {
            LearnSparkBottomNav(
                currentTab = BottomTab.PROFILE,
                onTabSelect = onTabSelect
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SparkyMascotWithPrefs(
                    prefs = vm.prefs,
                    mascotSize = 96
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (name.isBlank()) "Learner" else name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.profile_with_sparky),
                        color = SparkColors.Muted
                    )
                }
            }

            Surface(
                color = SparkColors.GreenSoft,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatBig("🔥", "$streak", stringResource(R.string.streak))
                    StatBig("💎", "$xp",     stringResource(R.string.xp))
                    StatBig("🪙", "$coins",  stringResource(R.string.coins))
                }
            }

            Surface(
                color = SparkColors.Gold.copy(alpha = 0.15f),
                border = BorderStroke(2.dp, SparkColors.Gold),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🌟", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.sparkpass), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SparkColors.GoldDark)
                        Text("${stringResource(R.string.sparkpass_level)} $sparkPassLevel / 50", style = MaterialTheme.typography.bodyMedium, color = SparkColors.Muted)
                    }
                    Button(
                        onClick = { playTapSound(); onOpenShop() },
                        colors = ButtonDefaults.buttonColors(containerColor = SparkColors.Gold)
                    ) {
                        Text(stringResource(R.string.shop_open), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            DuoSecondaryButton(
                text = stringResource(R.string.customize_sparky),
                onClick = onOpenShop
            )
            DuoButton(
                text = stringResource(R.string.open_settings),
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun StatBig(emoji: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, style = MaterialTheme.typography.headlineMedium)
        Text(value, style = MaterialTheme.typography.headlineMedium, color = SparkColors.GreenDark, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = SparkColors.Muted)
    }
}
