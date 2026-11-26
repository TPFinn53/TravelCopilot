package com.example.travelcopilot.viewmodel.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.core.conversation.ConversationManager
import com.example.travelcopilot.data.repository.ChatRepository
import com.example.travelcopilot.data.repository.TripRepository
import com.example.travelcopilot.domain.model.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val conversationManager: ConversationManager,
    private val chatRepository: ChatRepository,
    private val tripRepository: TripRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val tripId: Long? = savedStateHandle.get<Long>("tripId")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<ChatMessage>> =
        (tripId?.let { flowOf<Long?>(it) } ?: tripRepository.observeActiveTripId())
            .flatMapLatest { chatRepository.observeMessages(it) }.stateIn(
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