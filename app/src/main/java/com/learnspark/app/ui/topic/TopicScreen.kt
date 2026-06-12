package com.learnspark.app.ui.topic

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.learnspark.app.R
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.components.DuoOutlineButton
import com.learnspark.app.ui.components.MascotBubble
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.clickableWithSound
import com.learnspark.app.util.playTapSound

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicScreen(
    vm: TopicViewModel,
    onBack: () -> Unit,
    onCreated: (Long) -> Unit,
) {
    val state by vm.state.collectAsState()

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> vm.onImagePicked(uri) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.topic_title)) },
                navigationIcon = {
                    IconButton(onClick = { playTapSound(); onBack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SparkColors.Green,
                    titleContentColor = androidx.compose.ui.graphics.Color.White,
                    navigationIconContentColor = androidx.compose.ui.graphics.Color.White,
                )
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
            MascotBubble(
                text = stringResource(R.string.topic_mascot_hint),
                mascotSize = 100,
                prefs = vm.prefs
            )

            OutlinedTextField(
                value = state.topic,
                onValueChange = vm::onTopicChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                label = { Text(stringResource(R.string.topic_input_hint)) },
            )

            // Image attach area
            if (state.imageUri == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(SparkColors.GreenSoft)
                        .clickableWithSound {
                            picker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.PhotoCamera, null, tint = SparkColors.GreenDark)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.attach_image),
                            color = SparkColors.GreenDark,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    AsyncImage(
                        model = state.imageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    FilledIconButton(
                        onClick = { playTapSound(); vm.onImagePicked(null) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) { Icon(Icons.Filled.Close, contentDescription = "Remove") }
                }
            }

            if (state.error != null) {
                Text(
                    text = state.error!!,
                    color = SparkColors.Red,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.weight(1f))

            if (state.loading) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = SparkColors.Green)
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.loading_plan))
                }
            } else {
                DuoButton(
                    text = stringResource(R.string.generate),
                    enabled = state.topic.isNotBlank(),
                    onClick = { vm.generate(onCreated) }
                )
                DuoOutlineButton(
                    text = stringResource(R.string.cancel),
                    onClick = onBack
                )
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}
