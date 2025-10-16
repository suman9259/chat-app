package com.example.equal_experts.domain.repository

import com.example.equal_experts.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    fun getMessages(): Flow<List<Message>>
    suspend fun addMessage(message: Message)
}