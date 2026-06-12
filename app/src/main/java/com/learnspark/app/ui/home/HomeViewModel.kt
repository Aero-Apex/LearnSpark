package com.learnspark.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.data.repository.LearningRepository
import com.learnspark.app.domain.model.LearningPath
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repo: LearningRepository,
    val prefs: UserPrefs,
) : ViewModel() {

    val paths: StateFlow<List<LearningPath>> = repo.observePaths()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val name   = prefs.name.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val xp     = prefs.xp.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val streak = prefs.streak.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val coins  = prefs.coins.stateIn(viewModelScope, SharingStarted.Eagerly, 50)

    init {
        viewModelScope.launch {
            prefs.checkSparkPassReset()
        }
    }

    fun deletePath(id: Long) {
        viewModelScope.launch { repo.deletePath(id) }
    }
}
