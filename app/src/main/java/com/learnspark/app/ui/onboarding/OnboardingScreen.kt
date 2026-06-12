package com.learnspark.app.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.learnspark.app.R
import com.learnspark.app.ui.components.DuoButton
import com.learnspark.app.ui.theme.SparkColors

@Composable
fun OnboardingScreen(
    vm: OnboardingViewModel,
    onDone: () -> Unit,
) {
    val savedName by vm.nameFlow.collectAsState()
    LaunchedEffect(savedName) {
        if (savedName.isNotBlank()) onDone()
    }

    var name by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SparkColors.GreenSoft)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))
        
        // Show our magnificent premium app logo!
        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(Color.White)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.logo_app),
                contentDescription = "LearnSpark Premium Logo",
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(28.dp))
            )
        }

        Text(
            text = stringResource(R.string.onboarding_title),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.ExtraBold,
            color = SparkColors.GreenDark,
            textAlign = TextAlign.Center
        )

        Text(
            text = stringResource(R.string.onboarding_subtitle),
            style = MaterialTheme.typography.titleMedium,
            color = SparkColors.TextLight,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text(stringResource(R.string.name_hint), color = SparkColors.Muted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                textStyle = MaterialTheme.typography.titleLarge,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SparkColors.Green,
                    unfocusedBorderColor = SparkColors.Outline
                )
            )
        }

        Spacer(Modifier.weight(1f))

        DuoButton(
            text = stringResource(R.string.cta_start),
            enabled = name.isNotBlank(),
            onClick = { vm.saveName(name) { onDone() } }
        )
        
        Spacer(Modifier.height(40.dp))
    }
}
