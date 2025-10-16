package com.example.equal_experts.presentation

import com.example.equal_experts.domain.model.Message


data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)