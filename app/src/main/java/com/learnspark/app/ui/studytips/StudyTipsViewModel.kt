package com.learnspark.app.ui.studytips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.data.remote.dto.StudyTipsDto
import com.learnspark.app.data.repository.LearningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StudyTipsUiState(
    val tips: StudyTipsDto? = null,
    val loading: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class StudyTipsViewModel @Inject constructor(
    private val repo: LearningRepository,
    val prefs: UserPrefs,
) : ViewModel() {

    private val _state = MutableStateFlow(StudyTipsUiState())
    val state: StateFlow<StudyTipsUiState> = _state.asStateFlow()

    fun load(pathId: Long) {
        _state.value = StudyTipsUiState(loading = true)
        viewModelScope.launch {
            try {
                val tips = repo.generateStudyTips(pathId)
                _state.value = StudyTipsUiState(tips = tips, loading = false)
            } catch (t: Throwable) {
                _state.value = StudyTipsUiState(
                    loading = false,
                    error = t.message ?: "Could not generate study tips."
                )
            }
        }
    }
}
