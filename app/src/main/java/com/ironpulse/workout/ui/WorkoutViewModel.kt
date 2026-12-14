package com.ironpulse.workout.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ironpulse.workout.data.ApiKeyRepository
import com.ironpulse.workout.data.WorkoutRepository
import com.ironpulse.workout.engine.GeminiWorkoutService
import com.ironpulse.workout.engine.WorkoutGenerator
import com.ironpulse.workout.model.UserProfileInput
import com.ironpulse.workout.model.WorkoutPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WorkoutRepository(application.applicationContext)
    private val apiKeyRepository = ApiKeyRepository(application.applicationContext)

    val savedWorkouts: StateFlow<List<WorkoutPlan>> = repository.savedWorkouts
    val apiKey: StateFlow<String> = apiKeyRepository.apiKey
    val modelName: StateFlow<String> = apiKeyRepository.modelName

    private val _profileInput = MutableStateFlow(UserProfileInput())
    val profileInput: StateFlow<UserProfileInput> = _profileInput.asStateFlow()

    private val _activePlan = MutableStateFlow<WorkoutPlan?>(null)
    val activePlan: StateFlow<WorkoutPlan?> = _activePlan.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _generationError = MutableStateFlow<String?>(null)
    val generationError: StateFlow<String?> = _generationError.asStateFlow()

    fun updateProfile(transform: (UserProfileInput) -> UserProfileInput) {
        _profileInput.value = transform(_profileInput.value)
    }

    fun resetQuestionnaire() {
        _profileInput.value = UserProfileInput()
        _generationError.value = null
    }

    fun saveGeminiApiKey(key: String, model: String = ApiKeyRepository.DEFAULT_MODEL) {
        apiKeyRepository.saveApiKey(key, model)
        _generationError.value = null
    }

    fun clearGeminiApiKey() {
        apiKeyRepository.clearApiKey()
    }

    fun clearGenerationError() {
        _generationError.value = null
    }

    fun generatePlanWithGemini(onSuccess: () -> Unit) {
        val currentKey = apiKeyRepository.apiKey.value
        if (currentKey.isBlank()) {
            _generationError.value = "No Gemini API key configured. Please paste your API key in Setup to generate with Gemini."
            return
        }

        _isGenerating.value = true
        _generationError.value = null

        viewModelScope.launch {
            val result = GeminiWorkoutService.generateWorkout(
                apiKey = currentKey,
                modelName = apiKeyRepository.modelName.value,
                input = _profileInput.value
            )
            _isGenerating.value = false
            result.onSuccess { plan ->
                _activePlan.value = plan
                onSuccess()
            }.onFailure { err ->
                _generationError.value = err.message ?: "Failed to generate workout with Gemini."
            }
        }
    }

    fun generatePlanOfflineFallback(onSuccess: () -> Unit) {
        _generationError.value = null
        val plan = WorkoutGenerator.generate(_profileInput.value)
        _activePlan.value = plan
        onSuccess()
    }

    fun selectPlan(plan: WorkoutPlan) {
        _activePlan.value = plan
    }

    fun saveActivePlan(customTitle: String? = null) {
        val current = _activePlan.value ?: return
        val updated = if (!customTitle.isNullOrBlank()) current.copy(title = customTitle.trim()) else current
        _activePlan.value = updated
        repository.saveWorkout(updated)
    }

    fun deleteSavedPlan(planId: String) {
        repository.deleteWorkout(planId)
    }

    fun isPlanSaved(planId: String): Boolean = repository.isSaved(planId)
}
