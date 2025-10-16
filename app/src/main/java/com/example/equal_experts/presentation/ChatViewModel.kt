package com.example.equal_experts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.equal_experts.domain.model.Message
import com.example.equal_experts.domain.usecase.GetMessagesUseCase
import com.example.equal_experts.domain.usecase.SendMessageUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class ChatViewModel(
    private val sendMessageUseCase: SendMessageUseCase,
    private val getMessagesUseCase: GetMessagesUseCase,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val autoReplies = listOf(
        "That's interesting!",
        "Tell me more about that.",
        "I see what you mean.",
        "Thanks for sharing!",
        "How was your day?",
        "That sounds great!"
    )

    init {
        observeMessages()
    }

    private fun observeMessages() {
        getMessagesUseCase.execute()
            .onEach { messages ->
                _uiState.value = _uiState.value.copy(messages = messages)
            }
            .launchIn(viewModelScope)
    }

    fun sendMessage(text: String) {
        viewModelScope.launch(dispatcher) {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)

                sendMessageUseCase.execute(text)
                scheduleAutoReply()

                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    private fun scheduleAutoReply() {
        viewModelScope.launch(dispatcher) {
            delay(1000) // 5 second delay as required

            val reply = Message(
                id = UUID.randomUUID().toString(),
                text = autoReplies.random(),
                isFromUser = false
            )

            sendMessageUseCase.addMessage(reply)
        }
    }
}