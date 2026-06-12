package com.learnspark.app.ui.topic

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.R
import com.learnspark.app.config.AiConfig
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.data.repository.LearningRepository
import com.learnspark.app.util.ImageUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class TopicUiState(
    val topic: String = "",
    val imageUri: Uri? = null,
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class TopicViewModel @Inject constructor(
    private val repo: LearningRepository,
    val prefs: UserPrefs,
    @ApplicationContext private val app: Context,
) : ViewModel() {

    private val _state = MutableStateFlow(TopicUiState())
    val state: StateFlow<TopicUiState> = _state.asStateFlow()

    val aiConfigured: Boolean get() = AiConfig.isConfigured

    fun onTopicChange(t: String) { _state.value = _state.value.copy(topic = t) }
    fun onImagePicked(uri: Uri?) { _state.value = _state.value.copy(imageUri = uri) }

    fun generate(onCreated: (Long) -> Unit) {
        val s = _state.value
        if (s.topic.isBlank() || s.loading) return
        if (!aiConfigured) {
            _state.value = s.copy(
                error = app.getString(R.string.error_ai_unconfigured)
            )
            return
        }
        _state.value = s.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val dataUri = s.imageUri?.let { uri ->
                    withContext(Dispatchers.IO) { ImageUtil.uriToDataUri(app, uri) }
                }
                val id = repo.createPathFromAi(s.topic.trim(), dataUri)
                _state.value = _state.value.copy(loading = false)
                onCreated(id)
            } catch (t: Throwable) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = t.message ?: "Something went wrong."
                )
            }
        }
    }
}
