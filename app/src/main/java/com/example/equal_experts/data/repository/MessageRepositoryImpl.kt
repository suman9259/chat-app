package com.example.equal_experts.data.repository

import com.example.equal_experts.data.datasource.InMemoryMessageDataSource
import com.example.equal_experts.domain.model.Message
import com.example.equal_experts.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow

class MessageRepositoryImpl(
    private val dataSource: InMemoryMessageDataSource
) : MessageRepository {

    override fun getMessages(): Flow<List<Message>> = dataSource.messages

    override suspend fun addMessage(message: Message) {
        dataSource.addMessage(message)
    }
}