package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MedShieldAiUiState(
    val conversations: List<AiConversation> = emptyList(),
    val activeConversationId: String? = null,
    val messages: List<AiMessage> = emptyList(),
    val selectedMode: AiAssistantMode = AiAssistantMode.GENERAL,
    val isStreaming: Boolean = false,
    val streamingText: String = "",
    val streamingModel: String = "",
    val errorMessage: String? = null,
    val searchQuery: String = ""
)

class MedShieldAiViewModel(
    private val repo: MedShieldRepository,
    private val aiRepo: MedShieldAiRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _state = MutableStateFlow(MedShieldAiUiState())
    val state: StateFlow<MedShieldAiUiState> = _state.asStateFlow()

    private var messagesJob: Job? = null

    init {
        viewModelScope.launch {
            repo.observeConversations(currentUserId)
                .catch { error ->
                    val fs = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fs == null && error is CancellationException) throw error
                    Log.w("MedShieldAiVM", "Failed observing conversations", fs ?: error)
                }
                .collect { list ->
                    _state.update { it.copy(conversations = list) }
                }
        }
    }

    fun setMode(mode: AiAssistantMode) {
        _state.update { it.copy(selectedMode = mode) }
    }

    fun setSearch(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun startNewChat() {
        messagesJob?.cancel()
        _state.update {
            it.copy(
                activeConversationId = null,
                messages = emptyList(),
                streamingText = "",
                errorMessage = null
            )
        }
    }

    fun selectConversation(convId: String) {
        if (_state.value.activeConversationId == convId) return
        messagesJob?.cancel()
        _state.update { it.copy(activeConversationId = convId, messages = emptyList(), errorMessage = null) }
        messagesJob = viewModelScope.launch {
            repo.observeMessages(currentUserId, convId)
                .catch { error ->
                    val fs = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fs == null && error is CancellationException) throw error
                    Log.w("MedShieldAiVM", "Failed observing messages", fs ?: error)
                }
                .collect { msgs ->
                    _state.update { it.copy(messages = msgs) }
                }
        }
    }

    fun deleteConversation(convId: String) {
        viewModelScope.launch {
            repo.deleteAiConversation(convId)
            if (_state.value.activeConversationId == convId) startNewChat()
        }
    }

    fun sendMessage(
        prompt: String,
        settings: InstituteSettings,
        knowledgeDocs: List<KnowledgeDoc>
    ) {
        val clean = prompt.trim()
        if (clean.isBlank() || _state.value.isStreaming) return
        if (!settings.aiEnabled) {
            _state.update { it.copy(errorMessage = "MedShield AI is currently disabled in AI Settings.") }
            return
        }

        val mode = _state.value.selectedMode
        val historySnapshot = _state.value.messages.toList()

        viewModelScope.launch {
            _state.update { it.copy(isStreaming = true, streamingText = "", streamingModel = mode.modelName, errorMessage = null) }
            try {
                var convId = _state.value.activeConversationId
                if (convId == null) {
                    val created = repo.createAiConversation(
                        title = clean.take(48),
                        mode = mode.label,
                        modelUsed = mode.modelName
                    )
                    convId = created.getOrThrow()
                    selectConversation(convId)
                } else if (_state.value.messages.isEmpty()) {
                    repo.updateConversationTitle(convId, clean.take(48))
                }

                // Optimistically persist user message
                repo.appendAiMessage(convId, "user", clean, mode.modelName)

                val result = aiRepo.streamChatReply(
                    mode = mode,
                    history = historySnapshot,
                    userPrompt = clean,
                    settings = settings,
                    approvedDocs = knowledgeDocs,
                    onChunk = { accumulated, modelUsed ->
                        _state.update { it.copy(streamingText = accumulated, streamingModel = modelUsed) }
                    }
                )

                result.onSuccess { (replyText, modelUsed) ->
                    repo.appendAiMessage(convId, "model", replyText, modelUsed)
                    _state.update { it.copy(isStreaming = false, streamingText = "", streamingModel = modelUsed) }
                }.onFailure { err ->
                    _state.update {
                        it.copy(
                            isStreaming = false,
                            streamingText = "",
                            errorMessage = err.localizedMessage ?: "MedShield AI failed to respond."
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MedShieldAiVM", "Failed sending message", e)
                _state.update {
                    it.copy(
                        isStreaming = false,
                        streamingText = "",
                        errorMessage = e.localizedMessage ?: "Unable to complete request."
                    )
                }
            }
        }
    }

    fun regenerateLastReply(settings: InstituteSettings, knowledgeDocs: List<KnowledgeDoc>) {
        val lastUser = _state.value.messages.lastOrNull { it.role == "user" } ?: return
        sendMessage(lastUser.text, settings, knowledgeDocs)
    }
}
