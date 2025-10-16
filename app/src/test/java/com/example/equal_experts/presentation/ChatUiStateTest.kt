package com.example.equal_experts.presentation

import com.example.equal_experts.domain.model.Message
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ChatUiStateTest {

    @Test
    fun `ChatUiState should have correct default values`() {
        val uiState = ChatUiState()
        
        assertThat(uiState.messages).isEmpty()
        assertThat(uiState.isLoading).isFalse()
        assertThat(uiState.error).isNull()
    }

    @Test
    fun `ChatUiState copy should update only specified fields`() {
        val testMessages = listOf(
            Message("1", "Test message", true)
        )
        
        // Test updating messages
        val withMessages = ChatUiState().copy(messages = testMessages)
        assertThat(withMessages.messages).isEqualTo(testMessages)
        assertThat(withMessages.isLoading).isFalse()
        assertThat(withMessages.error).isNull()
        
        // Test updating loading state
        val withLoading = ChatUiState().copy(isLoading = true)
        assertThat(withLoading.messages).isEmpty()
        assertThat(withLoading.isLoading).isTrue()
        assertThat(withLoading.error).isNull()
        
        // Test updating error
        val errorMessage = "Test error"
        val withError = ChatUiState().copy(error = errorMessage)
        assertThat(withError.messages).isEmpty()
        assertThat(withError.isLoading).isFalse()
        assertThat(withError.error).isEqualTo(errorMessage)
    }

    @Test
    fun `ChatUiState equals and hashCode should work correctly`() {
        val message1 = Message("1", "Test", true)
        val message2 = Message("2", "Test 2", false)
        
        val state1 = ChatUiState(
            messages = listOf(message1, message2),
            isLoading = false,
            error = null
        )
        
        val state2 = ChatUiState(
            messages = listOf(message1, message2),
            isLoading = false,
            error = null
        )
        
        val differentState = ChatUiState(
            messages = listOf(message1),
            isLoading = true,
            error = "Error"
        )
        
        assertThat(state1).isEqualTo(state2)
        assertThat(state1.hashCode()).isEqualTo(state2.hashCode())
        
        assertThat(state1).isNotEqualTo(differentState)
        assertThat(state1.hashCode()).isNotEqualTo(differentState.hashCode())
    }
}
