package com.ironpulse.workout.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ApiKeyRepository(context: Context) {

    private val prefs = context.getSharedPreferences("ironpulse_settings", Context.MODE_PRIVATE)

    private val _apiKey = MutableStateFlow(prefs.getString(KEY_GEMINI_API, "").orEmpty())
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _modelName = MutableStateFlow(prefs.getString(KEY_GEMINI_MODEL, DEFAULT_MODEL).orEmpty().ifBlank { DEFAULT_MODEL })
    val modelName: StateFlow<String> = _modelName.asStateFlow()

    fun saveApiKey(key: String, model: String = DEFAULT_MODEL) {
        val cleanedKey = key.trim()
        val cleanedModel = model.trim().ifBlank { DEFAULT_MODEL }
        prefs.edit()
            .putString(KEY_GEMINI_API, cleanedKey)
            .putString(KEY_GEMINI_MODEL, cleanedModel)
            .apply()
        _apiKey.value = cleanedKey
        _modelName.value = cleanedModel
    }

    fun clearApiKey() {
        prefs.edit().remove(KEY_GEMINI_API).apply()
        _apiKey.value = ""
    }

    companion object {
        private const val KEY_GEMINI_API = "gemini_api_key"
        private const val KEY_GEMINI_MODEL = "gemini_model_name"
        const val DEFAULT_MODEL = "gemini-2.5-flash"
    }
}
