package com.example.equal_experts.domain.usecase

import com.example.equal_experts.domain.model.Message
import com.example.equal_experts.domain.repository.MessageRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetMessagesUseCaseTest {

    private val mockRepository: MessageRepository = mockk()
    private val getMessagesUseCase = GetMessagesUseCase(mockRepository)

    @Test
    fun `execute should return messages from repository`() = runTest {
        // Given
        val testMessages = listOf(
            Message("1", "First message", true),
            Message("2", "Second message", false)
        )
        every { (mockRepository.getMessages()) } returns (flowOf(testMessages))

        // When
        val result = getMessagesUseCase.execute()

        // Then
        val messages = result.first()
        assertThat(messages).hasSize(2)
        assertThat(messages).containsExactlyElementsIn(testMessages)
        coVerify {mockRepository.getMessages()}
    }

    @Test
    fun `execute should return empty list when repository returns empty`() = runTest {
        // Given
        every { (mockRepository.getMessages()) } returns (flowOf(emptyList()))

        // When
        val result = getMessagesUseCase.execute()

        // Then
        val messages = result.first()
        assertThat(messages).isEmpty()
        coVerify { mockRepository.getMessages() }
    }

    @Test
    fun `execute should propagate errors from repository`() = runTest {
        // Given
        val testException = RuntimeException("Test exception")
        every { mockRepository.getMessages() }returns (flow { throw testException })

        // When & Then
        try {
            getMessagesUseCase.execute().collect {}
            // If we get here, the test should fail
            throw AssertionError("Expected exception was not thrown")
        } catch (e: RuntimeException) {
            assertThat(e).isSameInstanceAs(testException)
        }
    }
}
