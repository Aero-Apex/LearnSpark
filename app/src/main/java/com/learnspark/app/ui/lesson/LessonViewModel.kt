package com.learnspark.app.ui.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.audio.SoundManager
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.data.repository.LearningRepository
import com.learnspark.app.domain.model.LessonStep
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LessonUiState(
    val step: LessonStep? = null,
    val totalSteps: Int = 0,
    val stepIndex: Int = 0,
    val loading: Boolean = true,
    val reExplaining: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class LessonViewModel @Inject constructor(
    private val repo: LearningRepository,
    val prefs: UserPrefs,
) : ViewModel() {

    private val _state = MutableStateFlow(LessonUiState())
    val state: StateFlow<LessonUiState> = _state.asStateFlow()

    fun load(pathId: Long, stepIndex: Int) {
        viewModelScope.launch {
            val steps = repo.getSteps(pathId)
            if (stepIndex !in steps.indices) {
                _state.value = LessonUiState(loading = false, error = "Step not found")
                return@launch
            }
            _state.value = LessonUiState(
                step = steps[stepIndex],
                totalSteps = steps.size,
                stepIndex = stepIndex,
                loading = false
            )
        }
    }

    fun explainDifferently() {
        val s = _state.value
        val step = s.step ?: return
        if (s.reExplaining) return
        _state.value = s.copy(reExplaining = true, error = null)
        viewModelScope.launch {
            try {
                val newStep = repo.explainDifferently(step.pathId, step.id)
                _state.value = _state.value.copy(step = newStep, reExplaining = false)
            } catch (t: Throwable) {
                _state.value = _state.value.copy(
                    reExplaining = false,
                    error = t.message ?: "Could not re-explain."
                )
            }
        }
    }

    fun gotIt(onNext: (nextIndex: Int?) -> Unit) {
        val s = _state.value
        val step = s.step ?: return
        viewModelScope.launch {
            repo.markStepCompleted(step.id, step.pathId)
            prefs.addXp(5)
            prefs.addCoins(2)
            prefs.incrementQuestLesson()
            SoundManager.play(SoundManager.Sfx.XP)
            val next = if (s.stepIndex + 1 < s.totalSteps) s.stepIndex + 1 else null
            onNext(next)
        }
    }
}
