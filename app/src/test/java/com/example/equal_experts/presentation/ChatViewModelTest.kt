package com.example.equal_experts.presentation

import com.example.equal_experts.domain.model.Message
import com.example.equal_experts.domain.usecase.GetMessagesUseCase
import com.example.equal_experts.domain.usecase.SendMessageUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    
    private lateinit var viewModel: ChatViewModel
    private val mockSendMessageUseCase: SendMessageUseCase = mockk()
    private val mockGetMessagesUseCase: GetMessagesUseCase = mockk()
    
    private val testMessages = MutableStateFlow<List<Message>>(emptyList())

    private val autoReplies = listOf(
        "That's interesting!",
        "Tell me more about that.",
        "I see what you mean.",
        "Thanks for sharing!",
        "How was your day?",
        "That sounds great!"
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        // Setup mock behavior
        every {mockGetMessagesUseCase.execute()  }returns testMessages
        coEvery { mockSendMessageUseCase.addMessage(any()) } returns Unit

        viewModel = ChatViewModel(
            sendMessageUseCase = mockSendMessageUseCase,
            getMessagesUseCase = mockGetMessagesUseCase,
            dispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should be empty`() = testScope.runTest {
        // When
        val initialState = viewModel.uiState.first()
        
        // Then
        assertThat(initialState.messages).isEmpty()
        assertThat(initialState.isLoading).isFalse()
        assertThat(initialState.error).isNull()
    }

    @Test
    fun `sendMessage should update state with new message`() = testScope.runTest {
        // Given
        val testMessage = Message("1", "Hello", true)
        val testMessagesList = mutableListOf<Message>()

        // Set up mocks
        coEvery { mockSendMessageUseCase.execute(any()) } returns testMessage
        coEvery { mockSendMessageUseCase.addMessage(any()) } coAnswers {
            testMessagesList.add(testMessage)
            testMessages.value = testMessagesList
            Unit
        }
        coEvery { mockGetMessagesUseCase.execute() } answers { flowOf(testMessagesList) }

        // When
        viewModel.sendMessage("Hello")
        testScheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertThat(state.messages).contains(testMessage)
        coVerify { mockSendMessageUseCase.execute("Hello") }
    }

    @Test
    fun `sendMessage should update loading state correctly`() = testScope.runTest {
        // Given
        val testMessage = "Test message"

        // Set up mock behavior
        coEvery { mockSendMessageUseCase.execute(any()) } returns Message("1", testMessage, true)
        coEvery { mockSendMessageUseCase.addMessage(any()) } returns Unit
        coEvery { mockGetMessagesUseCase.execute() } returns flowOf(emptyList())

        // When
        viewModel.sendMessage(testMessage)


        // Verify loading state is true during execution
        val loadingState = viewModel.uiState.value

        // Advance time to complete the operation
        testScheduler.advanceUntilIdle()

        // Then
        val finalState = viewModel.uiState.value
        assertThat(finalState.isLoading).isFalse()
    }

    @Test
    fun `sendMessage should handle errors correctly`() = testScope.runTest {
        // Given
        val errorMessage = "Test error"
        coEvery { mockSendMessageUseCase.execute(any()) } throws RuntimeException(errorMessage)

        // When
        viewModel.sendMessage("Hello")
        testScheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertThat(state.error).isEqualTo(errorMessage)
        assertThat(state.isLoading).isFalse()
    }

    @Test
    fun `should receive auto reply after sending message`() = testScope.runTest {
        // Given
        val userMessage = Message("1", "Hello", true)
        val testMessagesList = mutableListOf<Message>()

        // Set up mock behavior for user message
        coEvery { mockSendMessageUseCase.execute(any()) } answers {
            testMessagesList.add(userMessage)
            testMessages.value = testMessagesList.toList()
            userMessage
        }

        coEvery { mockSendMessageUseCase.addMessage(any()) } coAnswers {
            val message = it.invocation.args[0] as Message
            testMessagesList.add(message)
            testMessages.value = testMessagesList.toList()
            Unit
        }

        coEvery { mockGetMessagesUseCase.execute() } answers { flowOf(testMessagesList) }

        // When
        viewModel.sendMessage("Hello")
        testScheduler.advanceTimeBy(1001) // Advance time to trigger auto-reply

        // Then
        val state = viewModel.uiState.value
        assertThat(state.messages).hasSize(2)
        assertThat(state.messages[0].text).isEqualTo("Hello")
        assertThat(state.messages[0].isFromUser).isTrue()
        assertThat(state.messages[1].text).isIn(autoReplies)
        assertThat(state.messages[1].isFromUser).isFalse()
    }

    @Test
    fun `should update UI when messages change in repository`() = testScope.runTest {
        // Given
        val initialMessages = listOf(Message("1", "Hello", true))
        val updatedMessages = listOf(
            Message("1", "Hello", true),
            Message("2", "Hi there!", false)
        )
        
        // When
        testMessages.value = initialMessages
        testScheduler.advanceUntilIdle()
        
        // Then
        assertThat(viewModel.uiState.value.messages).isEqualTo(initialMessages)
        
        // When messages are updated
        testMessages.value = updatedMessages
        testScheduler.advanceUntilIdle()
        
        // Then
        assertThat(viewModel.uiState.value.messages).isEqualTo(updatedMessages)
    }
}
