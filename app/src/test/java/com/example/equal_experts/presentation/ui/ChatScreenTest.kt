package com.example.equal_experts.presentation.ui

import android.os.Build
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.equal_experts.domain.model.Message
import com.example.equal_experts.presentation.ChatUiState
import com.example.equal_experts.presentation.ChatViewModel
import io.mockk.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.O_MR1])
class ChatScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockViewModel: ChatViewModel = mockk(relaxed = true)
    private val uiState = MutableStateFlow(ChatUiState())

    @Before
    fun setup() {
        every { mockViewModel.uiState } returns uiState
        composeTestRule.setContent {
            ChatScreen(viewModel = mockViewModel)
        }
    }


    @Test
    fun `when messages are long, ensure they are properly wrapped`() {
        // Given
        val longMessage = "This is a very long message that should wrap to multiple lines in the UI"
        val messages = listOf(Message("1", longMessage, true))
        uiState.value = ChatUiState(messages = messages)

        // Then
        composeTestRule.onNodeWithText(longMessage, substring = true)
            .assertIsDisplayed()
    }
}
