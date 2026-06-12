package com.learnspark.app.ui.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.data.repository.LearningRepository
import com.learnspark.app.domain.model.LearningPath
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResultsUiState(
    val path: LearningPath? = null,
    val loading: Boolean = true,
)

@HiltViewModel
class ResultsViewModel @Inject constructor(
    private val repo: LearningRepository,
    val prefs: UserPrefs,
) : ViewModel() {

    private val _state = MutableStateFlow(ResultsUiState())
    val state: StateFlow<ResultsUiState> = _state.asStateFlow()

    fun load(pathId: Long) {
        viewModelScope.launch {
            val p = repo.getPath(pathId)
            _state.value = ResultsUiState(path = p, loading = false)
        }
    }
}
