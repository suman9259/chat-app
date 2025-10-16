package com.example.equal_experts.domain.usecase

import com.example.equal_experts.domain.model.Message
import com.example.equal_experts.domain.repository.MessageRepository
import java.util.UUID

class SendMessageUseCase(
    private val repository: MessageRepository
) {
    suspend fun execute(text: String): Message {
        if (text.isBlank()) throw IllegalArgumentException("Message cannot be blank")

        val message = Message(
            id = UUID.randomUUID().toString(),
            text = text.trim(),
            isFromUser = true
        )

        repository.addMessage(message)
        return message
    }

    suspend fun addMessage(message: Message) {
        repository.addMessage(message)
    }
}