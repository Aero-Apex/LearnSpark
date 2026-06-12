package com.learnspark.app.ui.quests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.audio.SoundManager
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
class QuestsViewModel @Inject constructor(
    private val repo: LearningRepository,
    val prefs: UserPrefs,
) : ViewModel() {

    val questLesson = prefs.questLessonToday.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val questPractice = prefs.questPracticeToday.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val questQuiz = prefs.questQuizToday.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val questsClaimed = prefs.questsClaimed.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val coins  = prefs.coins.stateIn(viewModelScope, SharingStarted.Eagerly, 50)
    val xp     = prefs.xp.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val streak = prefs.streak.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val paths: StateFlow<List<LearningPath>> = repo.observePaths()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            prefs.checkDailyQuestsReset()
        }
    }

    fun claim(questId: String, rewardCoins: Int) {
        viewModelScope.launch {
            prefs.claimQuest(questId, rewardCoins)
            SoundManager.play(SoundManager.Sfx.STREAK)
        }
    }
}
