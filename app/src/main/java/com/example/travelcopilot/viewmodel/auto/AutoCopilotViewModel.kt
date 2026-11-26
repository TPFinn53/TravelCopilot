package com.example.travelcopilot.viewmodel.auto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.domain.repository.IChatRepository
import com.example.travelcopilot.domain.voice.IVoiceSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoCopilotViewModel @Inject constructor(
    val voiceSessionManager: IVoiceSessionManager,
    val chatRepository: IChatRepository
) : ViewModel() {

    private val _lastResponse = MutableStateFlow<String?>(null)
    val lastResponse: StateFlow<String?> = _lastResponse

    fun loadLastResponse(tripId: Long) {
        viewModelScope.launch {
            val message = chatRepository.latestAssistantMessage(tripId)
            _lastResponse.value = message?.content
        }
    }

    fun startVoiceSession() {
        viewModelScope.launch {
            voiceSessionManager.startListening()
        }
    }
}