package com.example.equal_experts.data.repository

import com.example.equal_experts.data.datasource.InMemoryMessageDataSource
import com.example.equal_experts.domain.model.Message
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import com.google.common.truth.Truth.assertThat

@OptIn(ExperimentalCoroutinesApi::class)
class MessageRepositoryImplTest {

    private lateinit var dataSource: InMemoryMessageDataSource
    private lateinit var repository: MessageRepositoryImpl

    @Before
    fun setup() {
        dataSource = InMemoryMessageDataSource()
        repository = MessageRepositoryImpl(dataSource)
    }

    @Test
    fun `getMessages should return empty list initially`() = runTest {
        // When
        val messages = repository.getMessages().first()

        // Then
        assertThat(messages).isEmpty()
    }

    @Test
    fun `addMessage should add message to the stream`() = runTest {
        // Given
        val testMessage = Message("1", "Test message", true)

        // When
        repository.addMessage(testMessage)
        val messages = repository.getMessages().first()

        // Then
        assertThat(messages).hasSize(1)
        assertThat(messages[0]).isEqualTo(testMessage)
    }

    @Test
    fun `getMessages should emit new values when messages are added`() = runTest {
        // Given
        val testMessages = listOf(
            Message("1", "First message", true),
            Message("2", "Second message", false)
        )

        // When
        testMessages.forEach { repository.addMessage(it) }
        val messages = repository.getMessages().first()

        // Then
        assertThat(messages).hasSize(2)
        assertThat(messages).containsExactlyElementsIn(testMessages).inOrder()
    }

    @Test
    fun `addMessage should not affect other messages`() = runTest {
        // Given
        val firstMessage = Message("1", "First message", true)
        repository.addMessage(firstMessage)

        // When
        val secondMessage = Message("2", "Second message", false)
        repository.addMessage(secondMessage)
        val messages = repository.getMessages().first()

        // Then
        assertThat(messages).hasSize(2)
        assertThat(messages[0]).isEqualTo(firstMessage)
        assertThat(messages[1]).isEqualTo(secondMessage)
    }
}
