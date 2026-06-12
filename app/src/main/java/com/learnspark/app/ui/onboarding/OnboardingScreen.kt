package com.learnspark.app.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.learnspark.app.R
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.components.MascotBubble

@Composable
fun OnboardingScreen(
    vm: OnboardingViewModel,
    onDone: () -> Unit,
) {
    // If a name is already saved, skip onboarding entirely.
    val savedName by vm.nameFlow.collectAsState()
    LaunchedEffect(savedName) {
        if (savedName.isNotBlank()) onDone()
    }

    var name by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        MascotBubble(
            text = stringResource(R.string.onboarding_subtitle),
            mascotSize = 140
        )

        Text(
            text = stringResource(R.string.onboarding_title),
            style = MaterialTheme.typography.displayMedium
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.name_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.weight(1f))

        DuoButton(
            text = stringResource(R.string.cta_start),
            enabled = name.isNotBlank(),
            onClick = { vm.saveName(name) { onDone() } }
        )
    }
}
