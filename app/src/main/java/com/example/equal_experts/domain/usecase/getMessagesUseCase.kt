package com.example.equal_experts.domain.usecase


import com.example.equal_experts.domain.model.Message
import com.example.equal_experts.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow

class GetMessagesUseCase(
    private val repository: MessageRepository
) {
    fun execute(): Flow<List<Message>> = repository.getMessages()
}