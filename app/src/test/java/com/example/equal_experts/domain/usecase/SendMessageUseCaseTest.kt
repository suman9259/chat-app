package com.example.equal_experts.domain.usecase

import com.example.equal_experts.domain.model.Message
import com.example.equal_experts.domain.repository.MessageRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class SendMessageUseCaseTest {

    private val mockRepository: MessageRepository = mockk()
    private val sendMessageUseCase = SendMessageUseCase(mockRepository)

    @Test
    fun `execute should add message to repository and return it`() = runTest {
        // Given
        val testText = "Hello, World!"
        val messageSlot = slot<Message>()

        coEvery { mockRepository.addMessage(capture(messageSlot)) } returns Unit

        // When
        val result = sendMessageUseCase.execute(testText)

        // Then
        coVerify { mockRepository.addMessage(any()) }

        // Verify the captured message
        val capturedMessage = messageSlot.captured
        assertThat(capturedMessage.text).isEqualTo(testText)
        assertThat(capturedMessage.isFromUser).isTrue()

        // Verify the returned message
        assertThat(result.text).isEqualTo(testText)
        assertThat(result.isFromUser).isTrue()
        assertThat(result.id).isNotEmpty() // Ensure ID is generated
    }

    @Test
    fun `execute should trim whitespace from message text`() = runTest {
        // Given
        val inputText = "  Hello, World!  "
        val expectedText = "Hello, World!"

        // Mock the repository to accept any message
        coEvery { mockRepository.addMessage(any()) } returns Unit

        // When
        val result = sendMessageUseCase.execute(inputText)

        // Then
        assertThat(result.text).isEqualTo(expectedText)
        coVerify { mockRepository.addMessage(any()) }
    }


    @Test
    fun `execute should throw when message is blank`() = runTest {
        // Given
        val blankMessage = "   "

        // When & Then
        val exception = assertFailsWith<IllegalArgumentException> {
            sendMessageUseCase.execute(blankMessage)
        }

        assertThat(exception).hasMessageThat().contains("Message cannot be blank")
    }

    @Test
    fun `execute should generate unique IDs for messages`() = runTest {
        // Given
        val testText = "Test message"

        // Mock the repository to accept any message
        coEvery { mockRepository.addMessage(any()) } returns Unit

        // When
        val message1 = sendMessageUseCase.execute(testText)
        val message2 = sendMessageUseCase.execute(testText)

        // Then
        assertThat(message1.id).isNotEqualTo(message2.id)
        coVerify(exactly = 2) { mockRepository.addMessage(any()) }
    }
}
