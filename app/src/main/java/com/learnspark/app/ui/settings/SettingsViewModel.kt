package com.learnspark.app.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.audio.SoundManager
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.util.LocaleManager
import com.learnspark.app.util.UiLocale
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Languages Sparky can teach in. Same codes accepted by the AI plan call. */
data class TeachingLanguage(val code: String, val displayName: String, val flag: String)

object TeachingLanguages {
    val all: List<TeachingLanguage> = listOf(
        TeachingLanguage("",   "",   "🌐"),       // placeholder; UI shows "Auto"
        TeachingLanguage("en", "English",     "🇺🇸"),
        TeachingLanguage("uk", "Українська",  "🇺🇦"),
        TeachingLanguage("cs", "Čeština",     "🇨🇿"),
        TeachingLanguage("zh", "中文",         "🇨🇳"),
        TeachingLanguage("es", "Español",     "🇪🇸"),
        TeachingLanguage("fr", "Français",    "🇫🇷"),
        TeachingLanguage("de", "Deutsch",     "🇩🇪"),
        TeachingLanguage("it", "Italiano",    "🇮🇹"),
        TeachingLanguage("pt", "Português",   "🇵🇹"),
        TeachingLanguage("ja", "日本語",       "🇯🇵"),
        TeachingLanguage("ko", "한국어",       "🇰🇷"),
        TeachingLanguage("ru", "Русский",     "🇷🇺"),
        TeachingLanguage("pl", "Polski",      "🇵🇱"),
    )
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: UserPrefs,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    val supportedUiLocales: List<UiLocale> = LocaleManager.supportedLocales
    val teachingLanguages: List<TeachingLanguage> = TeachingLanguages.all

    private val _uiLocaleTag = MutableStateFlow("")
    val uiLocaleTag: StateFlow<String> = _uiLocaleTag.asStateFlow()

    val teachingLang = prefs.teachingLanguage
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val soundEnabled = prefs.soundEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    init {
        viewModelScope.launch {
            _uiLocaleTag.value = LocaleManager.getStoredTag(context)
        }
        // Mirror prefs into SoundManager so the toggle takes effect immediately.
        viewModelScope.launch {
            prefs.soundEnabled.collect { SoundManager.soundEnabled = it }
        }
    }

    fun setUiLocale(tag: String, onAfterApply: () -> Unit) {
        viewModelScope.launch {
            LocaleManager.setStoredTag(context, tag)
            _uiLocaleTag.value = tag
            onAfterApply()
        }
    }

    fun setTeachingLanguage(code: String) {
        viewModelScope.launch { prefs.setTeachingLanguage(code) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setSoundEnabled(enabled) }
        SoundManager.soundEnabled = enabled
        if (enabled) SoundManager.play(SoundManager.Sfx.TAP)
    }
}
