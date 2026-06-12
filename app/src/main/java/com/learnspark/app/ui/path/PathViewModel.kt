package com.learnspark.app.ui.path

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.data.repository.LearningRepository
import com.learnspark.app.domain.model.LearningPath
import com.learnspark.app.domain.model.LessonStep
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PathUiState(
    val path: LearningPath? = null,
    val steps: List<LessonStep> = emptyList(),
    val loading: Boolean = true,
)

@HiltViewModel
class PathViewModel @Inject constructor(
    private val repo: LearningRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(PathUiState())
    val state: StateFlow<PathUiState> = _state.asStateFlow()

    fun load(pathId: Long) {
        viewModelScope.launch {
            val p = repo.getPath(pathId)
            val s = repo.getSteps(pathId)
            _state.value = PathUiState(path = p, steps = s, loading = false)
        }
    }

    fun refresh(pathId: Long) = load(pathId)
}
