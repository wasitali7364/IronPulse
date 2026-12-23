package com.ironpulse.workout.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ironpulse.workout.data.ApiKeyRepository
import com.ironpulse.workout.data.UserProfileRepository
import com.ironpulse.workout.data.WorkoutLogRepository
import com.ironpulse.workout.data.WorkoutRepository
import com.ironpulse.workout.engine.GeminiWorkoutService
import com.ironpulse.workout.engine.WorkoutGenerator
import com.ironpulse.workout.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WorkoutRepository(application.applicationContext)
    private val apiKeyRepository = ApiKeyRepository(application.applicationContext)
    private val profileRepository = UserProfileRepository(application.applicationContext)
    private val logRepository = WorkoutLogRepository(application.applicationContext)

    val savedWorkouts: StateFlow<List<WorkoutPlan>> = repository.savedWorkouts
    val apiKey: StateFlow<String> = apiKeyRepository.apiKey
    val modelName: StateFlow<String> = apiKeyRepository.modelName

    private val _profileInput = MutableStateFlow(profileRepository.loadProfile())
    val profileInput: StateFlow<UserProfileInput> = _profileInput.asStateFlow()

    private val _activePlan = MutableStateFlow<WorkoutPlan?>(null)
    val activePlan: StateFlow<WorkoutPlan?> = _activePlan.asStateFlow()

    private val _activeDayIndex = MutableStateFlow(0)
    val activeDayIndex: StateFlow<Int> = _activeDayIndex.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _generationError = MutableStateFlow<String?>(null)
    val generationError: StateFlow<String?> = _generationError.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    // API Key test state
    private val _isTestingKey = MutableStateFlow(false)
    val isTestingKey: StateFlow<Boolean> = _isTestingKey.asStateFlow()

    private val _keyTestResult = MutableStateFlow<Pair<Boolean, String>?>(null)
    val keyTestResult: StateFlow<Pair<Boolean, String>?> = _keyTestResult.asStateFlow()

    // Ask Coach chat state
    private val _coachMessages = MutableStateFlow<List<CoachMessage>>(emptyList())
    val coachMessages: StateFlow<List<CoachMessage>> = _coachMessages.asStateFlow()

    private val _isCoachThinking = MutableStateFlow(false)
    val isCoachThinking: StateFlow<Boolean> = _isCoachThinking.asStateFlow()

    fun updateProfile(transform: (UserProfileInput) -> UserProfileInput) {
        val next = transform(_profileInput.value)
        _profileInput.value = next
        profileRepository.saveProfile(next)
    }

    fun resetQuestionnaire() {
        val fresh = UserProfileInput()
        _profileInput.value = fresh
        profileRepository.clearProfile()
        _generationError.value = null
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun saveGeminiApiKey(key: String, model: String = ApiKeyRepository.DEFAULT_MODEL) {
        apiKeyRepository.saveApiKey(key, model)
        _generationError.value = null
        _keyTestResult.value = null
    }

    fun clearGeminiApiKey() {
        apiKeyRepository.clearApiKey()
        _keyTestResult.value = null
    }

    fun testGeminiApiKey(key: String, model: String) {
        _isTestingKey.value = true
        _keyTestResult.value = null
        viewModelScope.launch {
            val result = GeminiWorkoutService.testApiKey(key, model)
            _isTestingKey.value = false
            result.onSuccess { msg ->
                _keyTestResult.value = true to msg
            }.onFailure { err ->
                _keyTestResult.value = false to (err.message ?: "API key test failed.")
            }
        }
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
        profileRepository.saveProfile(_profileInput.value)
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
                _coachMessages.value = emptyList()
                onSuccess()
            }.onFailure { err ->
                _generationError.value = err.message ?: "Failed to generate workout with Gemini."
            }
        }
    }

    fun generatePlanOfflineFallback(onSuccess: () -> Unit) {
        profileRepository.saveProfile(_profileInput.value)
        _generationError.value = null
        val plan = WorkoutGenerator.generate(_profileInput.value)
        _activePlan.value = plan
        _coachMessages.value = emptyList()
        onSuccess()
    }

    fun selectPlan(plan: WorkoutPlan) {
        _activePlan.value = plan
        _coachMessages.value = emptyList()
    }

    fun startActiveWorkout(dayIndex: Int) {
        _activeDayIndex.value = dayIndex
    }

    fun saveActivePlan(customTitle: String? = null) {
        val current = _activePlan.value ?: return
        val updated = if (!customTitle.isNullOrBlank()) current.copy(title = customTitle.trim()) else current
        _activePlan.value = updated
        repository.saveWorkout(updated)
    }

    fun renameSavedPlan(planId: String, newTitle: String) {
        repository.renameWorkout(planId, newTitle)
        if (_activePlan.value?.id == planId) {
            _activePlan.value = _activePlan.value?.copy(title = newTitle.trim())
        }
    }

    fun duplicateSavedPlan(planId: String) {
        repository.duplicateWorkout(planId)
    }

    fun deleteSavedPlan(planId: String) {
        repository.deleteWorkout(planId)
    }

    fun isPlanSaved(planId: String): Boolean = repository.isSaved(planId)

    // Exercise Swap (Gemini with offline fallback)
    fun swapExercise(dayIndex: Int, exerciseIndex: Int) {
        val plan = _activePlan.value ?: return
        val day = plan.trainingDays.getOrNull(dayIndex) ?: return
        val currentEx = day.exercises.getOrNull(exerciseIndex) ?: return
        val key = apiKeyRepository.apiKey.value

        _isGenerating.value = true
        viewModelScope.launch {
            val replacement = if (key.isNotBlank()) {
                GeminiWorkoutService.swapExercise(
                    apiKey = key,
                    modelName = apiKeyRepository.modelName.value,
                    current = currentEx,
                    input = _profileInput.value
                ).getOrElse {
                    WorkoutGenerator.swapExerciseOffline(currentEx, _profileInput.value)
                }
            } else {
                WorkoutGenerator.swapExerciseOffline(currentEx, _profileInput.value)
            }

            val updatedExercises = day.exercises.toMutableList().apply { set(exerciseIndex, replacement) }
            val updatedDays = plan.trainingDays.toMutableList().apply { set(dayIndex, day.copy(exercises = updatedExercises)) }
            val updatedPlan = plan.copy(trainingDays = updatedDays)
            _activePlan.value = updatedPlan
            repository.updateIfSaved(updatedPlan)
            _isGenerating.value = false
            _actionMessage.value = "Swapped ${currentEx.name} → ${replacement.name}"
        }
    }

    // Regenerate Single Day
    fun regenerateDay(dayIndex: Int, tweakInstruction: String) {
        val plan = _activePlan.value ?: return
        val day = plan.trainingDays.getOrNull(dayIndex) ?: return
        val key = apiKeyRepository.apiKey.value
        if (key.isBlank()) {
            _actionMessage.value = "Add a Gemini API key in Setup to regenerate a single day."
            return
        }

        _isGenerating.value = true
        viewModelScope.launch {
            val result = GeminiWorkoutService.regenerateSingleDay(
                apiKey = key,
                modelName = apiKeyRepository.modelName.value,
                currentDay = day,
                instruction = tweakInstruction.ifBlank { "Fresh exercise variations with similar goals" },
                input = _profileInput.value
            )
            _isGenerating.value = false
            result.onSuccess { newDay ->
                val updatedDays = plan.trainingDays.toMutableList().apply { set(dayIndex, newDay) }
                val updatedPlan = plan.copy(trainingDays = updatedDays)
                _activePlan.value = updatedPlan
                repository.updateIfSaved(updatedPlan)
                _actionMessage.value = "${newDay.title} regenerated!"
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Failed to regenerate day."
            }
        }
    }

    // Ask Your Coach
    fun sendCoachQuestion(question: String) {
        val plan = _activePlan.value ?: return
        val trimmed = question.trim()
        if (trimmed.isBlank()) return

        _coachMessages.value = _coachMessages.value + CoachMessage(isUser = true, text = trimmed)
        val key = apiKeyRepository.apiKey.value
        if (key.isBlank()) {
            _coachMessages.value = _coachMessages.value + CoachMessage(
                isUser = false,
                text = "Please add and save your Gemini API key in API Setup to chat with your coach."
            )
            return
        }

        _isCoachThinking.value = true
        viewModelScope.launch {
            val result = GeminiWorkoutService.askCoach(
                apiKey = key,
                modelName = apiKeyRepository.modelName.value,
                plan = plan,
                question = trimmed
            )
            _isCoachThinking.value = false
            val reply = result.getOrElse { err -> "Error: ${err.message ?: "Could not reach Gemini."}" }
            _coachMessages.value = _coachMessages.value + CoachMessage(isUser = false, text = reply)
        }
    }

    // Weight & Rep Logging
    fun getLastLogs(exerciseName: String): List<SetLogEntry> = logRepository.getLastLogs(exerciseName)

    fun saveWorkoutLogs(logsByExercise: Map<String, List<SetLogEntry>>) {
        logRepository.saveSessionLogs(logsByExercise)
        _actionMessage.value = "Workout complete! Sets & weights saved."
    }
}
