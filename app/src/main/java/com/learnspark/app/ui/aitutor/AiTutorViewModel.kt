package com.learnspark.app.ui.aitutor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.audio.SoundManager
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.data.remote.AiService
import com.learnspark.app.data.remote.dto.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
)

data class AiTutorUiState(
    val messages: List<ChatUiMessage> = emptyList(),
    val inputText: String = "",
    val loading: Boolean = false,
)

@HiltViewModel
class AiTutorViewModel @Inject constructor(
    private val ai: AiService,
    val prefs: UserPrefs,
) : ViewModel() {

    private val _state = MutableStateFlow(AiTutorUiState())
    val state: StateFlow<AiTutorUiState> = _state.asStateFlow()

    val coins  = prefs.coins.stateIn(viewModelScope, SharingStarted.Eagerly, 50)
    val xp     = prefs.xp.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private var msgIdCounter = 0L

    init {
        // Welcome message
        _state.value = AiTutorUiState(
            messages = listOf(
                ChatUiMessage(msgIdCounter++, false, "👋 Hi, I am Sparky! Do you want to review a specific lesson topic, hear a vivid analogy, or take a custom mini-test?")
            )
        )
    }

    fun onInputChange(text: String) {
        _state.value = _state.value.copy(inputText = text)
    }

    fun send(prompt: String) {
        if (prompt.isBlank() || _state.value.loading) return

        val userMsg = ChatUiMessage(msgIdCounter++, true, prompt.trim())
        val newMsgs = _state.value.messages + userMsg

        _state.value = _state.value.copy(
            messages = newMsgs,
            inputText = "",
            loading = true
        )
        SoundManager.play(SoundManager.Sfx.TAP)

        viewModelScope.launch {
            try {
                val apiHistory = newMsgs.map { m ->
                    if (m.isUser) ChatMessage.user(m.text) else ChatMessage.assistant(m.text)
                }
                val lang = prefs.teachingLanguage.first().ifBlank { "en" }

                val replyText = ai.chatWithTutor(apiHistory, lang)
                val sparkyMsg = ChatUiMessage(msgIdCounter++, false, replyText)

                prefs.addCoins(1) // small reward for learning
                SoundManager.play(SoundManager.Sfx.CORRECT)

                _state.value = _state.value.copy(
                    messages = _state.value.messages + sparkyMsg,
                    loading = false
                )
            } catch (t: Throwable) {
                val errorMsg = ChatUiMessage(msgIdCounter++, false, "⚠️ " + (t.message ?: "Could not reach Sparky AI."))
                SoundManager.play(SoundManager.Sfx.WRONG)

                _state.value = _state.value.copy(
                    messages = _state.value.messages + errorMsg,
                    loading = false
                )
            }
        }
    }
}
