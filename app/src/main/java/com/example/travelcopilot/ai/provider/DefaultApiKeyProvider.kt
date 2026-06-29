package com.example.travelcopilot.ai.provider

import android.content.Context
import javax.inject.Inject

class DefaultApiKeyProvider @Inject constructor(
    private val context: Context
) : ApiKeyProvider {

    override fun getOpenAiKey(): String {
        return context.getSharedPreferences("secure", Context.MODE_PRIVATE)
            .getString("openai_key", "") ?: ""
    }
}