package com.learnspark.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.data.prefs.UserPrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val prefs: UserPrefs,
) : ViewModel() {
    val nameFlow = prefs.name.stateIn(viewModelScope, SharingStarted.Eagerly, "")

    fun saveName(name: String, onDone: () -> Unit) {
        viewModelScope.launch {
            prefs.setName(name.trim())
            prefs.refillHearts(5)
            onDone()
        }
    }
}
