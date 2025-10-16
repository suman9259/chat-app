package com.example.equal_experts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.equal_experts.data.datasource.InMemoryMessageDataSource
import com.example.equal_experts.data.repository.MessageRepositoryImpl
import com.example.equal_experts.domain.usecase.GetMessagesUseCase
import com.example.equal_experts.domain.usecase.SendMessageUseCase
import com.example.equal_experts.presentation.ChatViewModel
import com.example.equal_experts.presentation.ui.ChatScreen
import com.example.equal_experts.ui.theme.EqualexpertsTheme

class MainActivity : ComponentActivity() {
    // Dependency setup (demonstrates architecture knowledge)
    private val dataSource = InMemoryMessageDataSource()
    private val repository = MessageRepositoryImpl(dataSource)
    private val sendMessageUseCase = SendMessageUseCase(repository)
    private val getMessagesUseCase = GetMessagesUseCase(repository)

    private val viewModel by viewModels<ChatViewModel> {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ChatViewModel(sendMessageUseCase, getMessagesUseCase) as T
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EqualexpertsTheme {
                ChatScreen(viewModel)
            }
        }
    }
}

