package com.example.travelcopilot.viewmodel.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.core.conversation.ConversationManager
import com.example.travelcopilot.data.repository.ChatRepository
import com.example.travelcopilot.data.repository.TripRepository
import com.example.travelcopilot.domain.model.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val conversationManager: ConversationManager,
    private val chatRepository: ChatRepository,
    private val tripRepository: TripRepository
) : ViewModel() {

    val messages: StateFlow<List<ChatMessage>> =
        flow {

            val activeTrip =
                tripRepository.getActiveTrip()

            if (activeTrip != null) {

                emitAll(
                    chatRepository.observeMessages(activeTrip.id)
                )

            } else {

                emit(emptyList())
            }

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun sendMessage(text: String) {

        viewModelScope.launch {

            conversationManager
                .processUserInput(text)
                .collect {
                    // Flow must be collected
                    // UI already reacts via DB-backed message stream
                }
        }
    }
}