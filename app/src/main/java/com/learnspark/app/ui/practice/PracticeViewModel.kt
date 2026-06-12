package com.learnspark.app.ui.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.audio.SoundManager
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.data.remote.dto.PracticeProblemDto
import com.learnspark.app.data.repository.LearningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PracticeUiState(
    val problem: PracticeProblemDto? = null,
    val typedAnswer: String = "",
    val feedback: String? = null,
    val isCorrect: Boolean? = null,
    val showHint: Boolean = false,
    val loading: Boolean = true,
    val error: String? = null,
    val coinsEarned: Int = 0,
)

@HiltViewModel
class PracticeViewModel @Inject constructor(
    private val repo: LearningRepository,
    val prefs: UserPrefs,
) : ViewModel() {

    private val _state = MutableStateFlow(PracticeUiState())
    val state: StateFlow<PracticeUiState> = _state.asStateFlow()

    private var pathId: Long = -1L

    fun load(pathId: Long) {
        this.pathId = pathId
        nextProblem()
    }

    fun nextProblem() {
        _state.value = PracticeUiState(loading = true, coinsEarned = _state.value.coinsEarned)
        viewModelScope.launch {
            try {
                val problem = repo.generatePracticeProblem(pathId)
                _state.value = _state.value.copy(
                    problem = problem,
                    loading = false,
                    error = null
                )
            } catch (t: Throwable) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = t.message ?: "Could not generate practice problem."
                )
            }
        }
    }

    fun onAnswerChange(text: String) {
        if (_state.value.feedback != null) return
        _state.value = _state.value.copy(typedAnswer = text)
    }

    fun toggleHint() {
        _state.value = _state.value.copy(showHint = !_state.value.showHint)
        SoundManager.play(SoundManager.Sfx.TAP)
    }

    fun submitAnswer() {
        val s = _state.value
        val p = s.problem ?: return
        if (s.feedback != null) return

        val userAns = s.typedAnswer.trim()
        val correctAns = p.correctAnswer.trim()

        // Friendly matching
        val isCorrect = userAns.equals(correctAns, ignoreCase = true) ||
                        userAns.contains(correctAns, ignoreCase = true) ||
                        correctAns.contains(userAns, ignoreCase = true) && userAns.length >= 2

        viewModelScope.launch {
            if (isCorrect) {
                prefs.addCoins(5)
                prefs.addXp(10)
                prefs.incrementQuestPractice()
                SoundManager.play(SoundManager.Sfx.CORRECT)
            } else {
                SoundManager.play(SoundManager.Sfx.WRONG)
            }

            _state.value = s.copy(
                isCorrect = isCorrect,
                feedback = if (isCorrect) "🎉 Correct! " + p.explanation else "💡 Not quite. Answer: " + p.correctAnswer + "\n" + p.explanation,
                coinsEarned = s.coinsEarned + (if (isCorrect) 5 else 0)
            )
        }
    }
}
