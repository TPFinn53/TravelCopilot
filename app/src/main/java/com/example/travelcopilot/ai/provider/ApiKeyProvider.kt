package com.example.travelcopilot.ai.provider

interface ApiKeyProvider {
    fun getOpenAiKey(): String
}