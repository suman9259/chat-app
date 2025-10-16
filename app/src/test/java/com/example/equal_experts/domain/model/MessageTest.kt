package com.example.equal_experts.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MessageTest {

    @Test
    fun `Message should have correct default timestamp`() {
        val message = Message(
            id = "1",
            text = "Test message",
            isFromUser = true
        )
        
        assertThat(message.timestamp).isGreaterThan(0)
    }

    @Test
    fun `Message properties should be correctly set`() {
        val testId = "test-id-123"
        val testText = "Hello, World!"
        val testIsFromUser = true
        val testTimestamp = 1234567890L
        
        val message = Message(
            id = testId,
            text = testText,
            isFromUser = testIsFromUser,
            timestamp = testTimestamp
        )
        
        assertThat(message.id).isEqualTo(testId)
        assertThat(message.text).isEqualTo(testText)
        assertThat(message.isFromUser).isTrue()
        assertThat(message.timestamp).isEqualTo(testTimestamp)
    }

    @Test
    fun `Message should be equal when properties are the same`() {
        val message1 = Message("1", "Test", true, 12345)
        val message2 = Message("1", "Test", true, 12345)
        
        assertThat(message1).isEqualTo(message2)
        assertThat(message1.hashCode()).isEqualTo(message2.hashCode())
    }

    @Test
    fun `Message should not be equal when properties are different`() {
        val message1 = Message("1", "Test", true, 12345)
        val message2 = Message("2", "Different", false, 67890)
        
        assertThat(message1).isNotEqualTo(message2)
        assertThat(message1.hashCode()).isNotEqualTo(message2.hashCode())
    }
}
