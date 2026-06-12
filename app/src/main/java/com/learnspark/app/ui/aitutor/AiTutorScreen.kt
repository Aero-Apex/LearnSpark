package com.learnspark.app.ui.aitutor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.learnspark.app.ui.components.BottomTab
import com.learnspark.app.ui.components.LearnSparkBottomNav
import com.learnspark.app.ui.components.SparkyMascotWithPrefs
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.playTapSound

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorScreen(
    vm: AiTutorViewModel,
    onTabSelect: (BottomTab) -> Unit,
) {
    val state by vm.state.collectAsState()
    val coins by vm.coins.collectAsState()
    val xp by vm.xp.collectAsState()

    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ai_tutor_header), color = Color.White, fontWeight = FontWeight.Bold) },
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
                currentTab = BottomTab.AI_TUTOR,
                onTabSelect = onTabSelect
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.messages, key = { it.id }) { msg ->
                    ChatBubbleRow(msg = msg, vm = vm)
                }

                if (state.loading) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 8.dp, top = 8.dp)
                        ) {
                            SparkyMascotWithPrefs(prefs = vm.prefs, mascotSize = 40)
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = SparkColors.GreenSoft,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(color = SparkColors.Green, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(R.string.rethinking), color = SparkColors.GreenDark, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(20.dp))
                }
            }

            // Quick Actions Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickChip(text = stringResource(R.string.ai_tutor_btn_analogy), onClick = { vm.send("Give me a vivid analogy for my favorite topic") }, modifier = Modifier.weight(1f))
                QuickChip(text = stringResource(R.string.ai_tutor_btn_quiz), onClick = { vm.send("Give me a quick 3-question mini quiz!") }, modifier = Modifier.weight(1f))
            }

            // Chat Input Box
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = state.inputText,
                        onValueChange = vm::onInputChange,
                        enabled = !state.loading,
                        placeholder = { Text(stringResource(R.string.ai_tutor_input_hint), color = SparkColors.Muted) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            disabledBorderColor = Color.Transparent
                        ),
                        maxLines = 3
                    )
                    Spacer(Modifier.width(8.dp))
                    FilledIconButton(
                        onClick = { vm.send(state.inputText) },
                        enabled = state.inputText.isNotBlank() && !state.loading,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = SparkColors.Green),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleRow(msg: ChatUiMessage, vm: AiTutorViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!msg.isUser) {
            SparkyMascotWithPrefs(prefs = vm.prefs, mascotSize = 44)
            Spacer(Modifier.width(8.dp))
        }

        val bgColor = if (msg.isUser) SparkColors.Green else SparkColors.GreenSoft
        val textColor = if (msg.isUser) Color.White else SparkColors.TextLight
        val bubbleShape = if (msg.isUser) {
            RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 4.dp)
        } else {
            RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 20.dp)
        }

        Surface(
            color = bgColor,
            shape = bubbleShape,
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = msg.text,
                style = MaterialTheme.typography.bodyLarge,
                color = textColor,
                modifier = Modifier.padding(16.dp),
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun QuickChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = { playTapSound(); onClick() },
        colors = ButtonDefaults.buttonColors(containerColor = SparkColors.Gold.copy(alpha = 0.15f), contentColor = SparkColors.GoldDark),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Text(text, fontWeight = FontWeight.Bold, maxLines = 1, fontSize = 12.sp)
    }
}
