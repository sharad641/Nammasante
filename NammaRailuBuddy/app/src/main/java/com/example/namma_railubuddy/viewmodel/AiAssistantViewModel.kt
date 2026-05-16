package com.example.namma_railubuddy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.namma_railubuddy.ui.screens.ChatMessage
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AiAssistantViewModel : ViewModel() {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = "YOUR_GEMINI_API_KEY" // TODO: Move to secure storage
    )

    val chatMessages = mutableStateListOf(
        ChatMessage("Hello! I'm your Railu Buddy. How can I help you today?", false)
    )

    var isTyping by mutableStateOf(false)
        private set

    fun sendMessage(userPrompt: String) {
        if (userPrompt.isBlank()) return

        chatMessages.add(ChatMessage(userPrompt, true))
        isTyping = true
        
        viewModelScope.launch {
            try {
                // Simulate network delay for a more natural feel
                delay(1000)
                val response = generativeModel.generateContent(
                    content {
                        text(userPrompt)
                    }
                )
                response.text?.let {
                    chatMessages.add(ChatMessage(it, false))
                } ?: run {
                    chatMessages.add(ChatMessage("Sorry, I couldn't understand that.", false))
                }
            } catch (e: Exception) {
                // For demo purposes, if API key is missing or error occurs, provide a mock response
                delay(500)
                val mockResponse = getMockResponse(userPrompt)
                chatMessages.add(ChatMessage(mockResponse, false))
            } finally {
                isTyping = false
            }
        }
    }

    private fun getMockResponse(prompt: String): String {
        return when {
            prompt.contains("16532") -> "Train 16532 (Golconda Express) usually arrives at Platform 4 in SBC. Always check the display boards for the latest updates!"
            prompt.contains("Kaveri") -> "Kaveri Express (16022) coach position: Engine-GEN-GEN-S1-S2-S3-S4-S5-S6-B1-B2-A1-GEN. The AC coaches are usually in the middle."
            prompt.contains("SBC to MYS") -> "There are frequent trains between SBC and MYS. Popular ones include Tippu Express, Rajya Rani, and Chamundi Express. Most take about 2.5 to 3 hours."
            prompt.contains("PNR") -> "I currently don't have direct access to PNR databases, but you can check it on the official IRCTC website or app."
            else -> "That's a great question about Indian Railways! I'm here to help you with platform info, coach positions, and general train queries. What else would you like to know?"
        }
    }
}
