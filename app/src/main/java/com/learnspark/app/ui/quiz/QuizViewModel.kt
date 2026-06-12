package com.learnspark.app.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.audio.SoundManager
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.data.repository.LearningRepository
import com.learnspark.app.domain.model.LearningPath
import com.learnspark.app.domain.model.QuestionType
import com.learnspark.app.domain.model.QuizQuestion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class FeedbackState {
    data object None : FeedbackState()
    data class Correct(val explanation: String?) : FeedbackState()
    data class Wrong(val correctAnswer: String, val explanation: String?) : FeedbackState()
}

data class QuizUiState(
    val path: LearningPath? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val index: Int = 0,
    val selected: String? = null,
    val typed: String = "",
    val feedback: FeedbackState = FeedbackState.None,
    val correctCount: Int = 0,
    val xpEarned: Int = 0,
    val coinsEarned: Int = 0,
    val loading: Boolean = true,
    val error: String? = null,
    val done: Boolean = false,
)

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val repo: LearningRepository,
    val prefs: UserPrefs,
) : ViewModel() {

    private val _state = MutableStateFlow(QuizUiState())
    val state: StateFlow<QuizUiState> = _state.asStateFlow()

    private var pathId: Long = -1L
    private var weakOnly: Boolean = false

    fun load(pathId: Long, weakOnly: Boolean) {
        this.pathId = pathId
        this.weakOnly = weakOnly
        _state.value = QuizUiState(loading = true)
        viewModelScope.launch {
            try {
                val p = repo.getPath(pathId)
                val qs: List<QuizQuestion> = if (weakOnly) {
                    repo.getQuestions(pathId, weakOnly = true)
                        .ifEmpty { repo.getQuestions(pathId, weakOnly = false) }
                } else {
                    val existing = repo.getQuestions(pathId, weakOnly = false)
                    if (existing.isNotEmpty()) existing
                    else repo.generateQuiz(pathId)
                }
                if (qs.isEmpty()) {
                    _state.value = QuizUiState(path = p, loading = false, error = "No questions.")
                } else {
                    _state.value = QuizUiState(path = p, questions = qs, loading = false)
                }
            } catch (t: Throwable) {
                _state.value = QuizUiState(loading = false, error = t.message ?: "Quiz failed")
            }
        }
    }

    fun select(option: String) {
        if (_state.value.feedback != FeedbackState.None) return
        _state.value = _state.value.copy(selected = option)
    }

    fun type(text: String) {
        if (_state.value.feedback != FeedbackState.None) return
        _state.value = _state.value.copy(typed = text)
    }

    fun check() {
        val s = _state.value
        val q = s.questions.getOrNull(s.index) ?: return
        if (s.feedback != FeedbackState.None) return

        val answer = when (q.type) {
            QuestionType.FILL_BLANK -> s.typed.trim()
            else -> s.selected ?: return
        }
        val correct = answer.equals(q.correctAnswer.trim(), ignoreCase = true)

        viewModelScope.launch {
            repo.recordAnswer(q.id, q.pathId, correct)
            var xpAdd = 0
            var coinsAdd = 0

            val isRepeatedTopic = s.path?.isRepeatedTopic == true
            val isAlreadyRewarded = s.path?.xpRewardedCompleted == true

            if (correct) {
                if (!isRepeatedTopic && !isAlreadyRewarded) {
                    val diff = s.path?.difficultyRating ?: 3
                    xpAdd = when {
                        diff >= 5 -> 30
                        diff == 4 -> 20
                        diff == 3 -> 15
                        else      -> 10
                    }
                    coinsAdd = when {
                        diff >= 4 -> 8
                        else      -> 5
                    }
                    prefs.addXp(xpAdd)
                    prefs.addCoins(coinsAdd)
                }
                SoundManager.play(SoundManager.Sfx.CORRECT)
            } else {
                SoundManager.play(SoundManager.Sfx.WRONG)
            }
            _state.value = s.copy(
                feedback = if (correct) FeedbackState.Correct(q.explanation)
                           else FeedbackState.Wrong(q.correctAnswer, q.explanation),
                correctCount = s.correctCount + if (correct) 1 else 0,
                xpEarned = s.xpEarned + xpAdd,
                coinsEarned = s.coinsEarned + coinsAdd,
            )
        }
    }

    fun next(onFinished: (correct: Int, total: Int, xpEarned: Int, coinsEarned: Int, isReplay: Boolean, isRepeated: Boolean, diff: Int) -> Unit) {
        val s = _state.value
        val nextIndex = s.index + 1
        if (nextIndex >= s.questions.size) {
            viewModelScope.launch {
                val pct = (s.correctCount * 100 / s.questions.size.coerceAtLeast(1))
                repo.updateMastery(pathId, pct, completed = true)
                if (s.correctCount == s.questions.size) {
                    prefs.incrementQuestQuiz()
                }

                val isRepeatedTopic = s.path?.isRepeatedTopic == true
                val isAlreadyRewarded = s.path?.xpRewardedCompleted == true
                val diff = s.path?.difficultyRating ?: 3

                if (!isRepeatedTopic && !isAlreadyRewarded) {
                    repo.markXpRewarded(pathId)
                }

                prefs.touchStreak()
                SoundManager.play(SoundManager.Sfx.LEVEL_COMPLETE)
                _state.value = s.copy(done = true)
                onFinished(s.correctCount, s.questions.size, s.xpEarned, s.coinsEarned, isAlreadyRewarded, isRepeatedTopic, diff)
            }
        } else {
            _state.value = s.copy(
                index = nextIndex,
                selected = null,
                typed = "",
                feedback = FeedbackState.None,
            )
        }
    }
}
