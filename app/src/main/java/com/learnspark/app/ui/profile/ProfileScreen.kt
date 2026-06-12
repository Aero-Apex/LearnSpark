package com.learnspark.app.ui.profile

import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.learnspark.app.R
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.components.DuoSecondaryButton
import com.learnspark.app.ui.theme.SparkColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    vm: ProfileViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val name by vm.name.collectAsState()
    val xp by vm.xp.collectAsState()
    val streak by vm.streak.collectAsState()
    val hearts by vm.hearts.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile), color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.open_settings), tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SparkColors.Green)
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
                Image(
                    painter = painterResource(R.drawable.sparky_mascot),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (name.isBlank()) "Learner" else name,
                        style = MaterialTheme.typography.headlineMedium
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
                    StatBig("❤️", "$hearts", stringResource(R.string.hearts))
                }
            }

            Spacer(Modifier.weight(1f))

            DuoSecondaryButton(
                text = stringResource(R.string.open_settings),
                onClick = onOpenSettings
            )
            DuoButton(
                text = stringResource(R.string.refill_hearts),
                onClick = { vm.refillHearts() }
            )
        }
    }
}

@Composable
private fun StatBig(emoji: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, style = MaterialTheme.typography.headlineMedium)
        Text(value, style = MaterialTheme.typography.headlineMedium, color = SparkColors.GreenDark)
        Text(label, style = MaterialTheme.typography.labelMedium, color = SparkColors.Muted)
    }
}
