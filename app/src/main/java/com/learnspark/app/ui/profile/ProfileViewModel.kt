package com.learnspark.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.data.prefs.UserPrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    val prefs: UserPrefs,
) : ViewModel() {
    val name   = prefs.name.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val xp     = prefs.xp.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val streak = prefs.streak.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val coins  = prefs.coins.stateIn(viewModelScope, SharingStarted.Eagerly, 50)
    val sparkPassLevel = prefs.sparkPassLevel.stateIn(viewModelScope, SharingStarted.Eagerly, 1)

    val languageOverride =
        prefs.languageOverride.stateIn(viewModelScope, SharingStarted.Eagerly, "")

    fun setLanguageOverride(code: String) =
        viewModelScope.launch { prefs.setLanguageOverride(code.trim()) }
}
