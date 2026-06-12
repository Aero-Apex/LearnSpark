package com.learnspark.app.ui.settings

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.learnspark.app.R
import com.learnspark.app.ui.theme.SparkColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    vm: SettingsViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val uiLocale by vm.uiLocaleTag.collectAsState()
    val teachingLang by vm.teachingLang.collectAsState()
    val soundEnabled by vm.soundEnabled.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title), color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = Color.White
                        )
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            // -------- App language --------
            SectionHeader(
                title = stringResource(R.string.settings_ui_language),
                subtitle = stringResource(R.string.settings_ui_language_desc),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                vm.supportedUiLocales.forEach { loc ->
                    LanguageRow(
                        flag = loc.flag,
                        label = loc.displayName,
                        selected = loc.tag == uiLocale,
                        onClick = {
                            vm.setUiLocale(loc.tag) {
                                // Recreate the Activity so the new locale takes effect.
                                (context as? Activity)?.recreate()
                            }
                        }
                    )
                }
            }

            // -------- Teaching language --------
            SectionHeader(
                title = stringResource(R.string.settings_teaching_language),
                subtitle = stringResource(R.string.settings_teaching_language_desc),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                vm.teachingLanguages.forEach { lang ->
                    val isAuto = lang.code.isBlank()
                    val display = if (isAuto)
                        stringResource(R.string.settings_teaching_auto)
                    else lang.displayName
                    LanguageRow(
                        flag = lang.flag,
                        label = display,
                        selected = lang.code == teachingLang,
                        onClick = { vm.setTeachingLanguage(lang.code) }
                    )
                }
            }

            // -------- Sound --------
            SectionHeader(
                title = stringResource(R.string.settings_sound),
                subtitle = stringResource(R.string.settings_sound_desc),
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 1.dp,
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "🔊",
                        modifier = Modifier.padding(end = 12.dp),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = stringResource(R.string.settings_sound),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = vm::setSoundEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SparkColors.Green,
                        )
                    )
                }
            }

            // -------- About --------
            SectionHeader(
                title = stringResource(R.string.settings_about),
                subtitle = null,
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SparkColors.GreenSoft,
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_about_body),
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        if (subtitle != null) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SparkColors.Muted,
            )
        }
    }
}

@Composable
private fun LanguageRow(
    flag: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val border = if (selected) SparkColors.Green else SparkColors.Outline
    val bg = if (selected) SparkColors.GreenSoft else MaterialTheme.colorScheme.surface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(2.dp, border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(flag, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        if (selected) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(SparkColors.Green),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
            }
        }
    }
}
