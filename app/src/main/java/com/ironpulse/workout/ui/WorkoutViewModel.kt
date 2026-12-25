package com.ironpulse.workout.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ironpulse.workout.data.*
import com.ironpulse.workout.engine.DietCalculator
import com.ironpulse.workout.engine.GeminiNutritionService
import com.ironpulse.workout.engine.GeminiWorkoutService
import com.ironpulse.workout.engine.WorkoutGenerator
import com.ironpulse.workout.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val userAccountRepo = UserAccountRepository(application.applicationContext)
    private val repository = WorkoutRepository(application.applicationContext)
    private val apiKeyRepository = ApiKeyRepository(application.applicationContext)
    private val profileRepository = UserProfileRepository(application.applicationContext)
    private val logRepository = WorkoutLogRepository(application.applicationContext)
    private val nutritionRepository = NutritionRepository(application.applicationContext)
    private val progressRepository = ProgressRepository(application.applicationContext)

    val users: StateFlow<List<AppUser>> = userAccountRepo.users
    val savedWorkouts: StateFlow<List<WorkoutPlan>> = repository.savedWorkouts
    val apiKey: StateFlow<String> = apiKeyRepository.apiKey
    val modelName: StateFlow<String> = apiKeyRepository.modelName
    val dietPlan: StateFlow<DietPlan?> = nutritionRepository.dietPlan
    val mealLogs: StateFlow<List<MealLogEntry>> = nutritionRepository.mealLogs
    val savedRecipes: StateFlow<List<GeneratedRecipe>> = nutritionRepository.savedRecipes
    val weightEntries: StateFlow<List<BodyWeightEntry>> = progressRepository.weightEntries
    val workoutSessions: StateFlow<List<WorkoutSessionRecord>> = progressRepository.workoutSessions
    val exercisePRs: StateFlow<List<ExercisePR>> = progressRepository.exercisePRs

    private val _activeUser = MutableStateFlow<AppUser?>(null)
    val activeUser: StateFlow<AppUser?> = _activeUser.asStateFlow()

    private val _profileInput = MutableStateFlow(UserProfileInput())
    val profileInput: StateFlow<UserProfileInput> = _profileInput.asStateFlow()

    private val _dietInput = MutableStateFlow(DietQuestionnaireInput())
    val dietInput: StateFlow<DietQuestionnaireInput> = _dietInput.asStateFlow()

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

    // Meal Snap analysis state
    private val _isAnalyzingMeal = MutableStateFlow(false)
    val isAnalyzingMeal: StateFlow<Boolean> = _isAnalyzingMeal.asStateFlow()

    private val _analyzedMealPreview = MutableStateFlow<MealLogEntry?>(null)
    val analyzedMealPreview: StateFlow<MealLogEntry?> = _analyzedMealPreview.asStateFlow()

    private val _mealAnalysisError = MutableStateFlow<String?>(null)
    val mealAnalysisError: StateFlow<String?> = _mealAnalysisError.asStateFlow()

    // Food Search state
    private val _isSearchingFood = MutableStateFlow(false)
    val isSearchingFood: StateFlow<Boolean> = _isSearchingFood.asStateFlow()

    private val _foodSearchResults = MutableStateFlow<List<FoodSearchResult>>(emptyList())
    val foodSearchResults: StateFlow<List<FoodSearchResult>> = _foodSearchResults.asStateFlow()

    // Recipe Generator state
    private val _recipeInput = MutableStateFlow(RecipeRequestInput())
    val recipeInput: StateFlow<RecipeRequestInput> = _recipeInput.asStateFlow()

    private val _activeRecipe = MutableStateFlow<GeneratedRecipe?>(null)
    val activeRecipe: StateFlow<GeneratedRecipe?> = _activeRecipe.asStateFlow()

    private val _isGeneratingRecipe = MutableStateFlow(false)
    val isGeneratingRecipe: StateFlow<Boolean> = _isGeneratingRecipe.asStateFlow()

    private val _recipeError = MutableStateFlow<String?>(null)
    val recipeError: StateFlow<String?> = _recipeError.asStateFlow()

    // --- Multi-User Management ---
    fun selectUser(user: AppUser) {
        _activeUser.value = user
        repository.setActiveUser(user.id)
        profileRepository.setActiveUser(user.id)
        logRepository.setActiveUser(user.id)
        nutritionRepository.setActiveUser(user.id)
        progressRepository.setActiveUser(user.id)

        val loadedProfile = profileRepository.loadProfile()
        _profileInput.value = loadedProfile
        _dietInput.value = _dietInput.value.copy(
            age = loadedProfile.age,
            gender = loadedProfile.gender,
            heightCm = loadedProfile.heightCm,
            weightKg = loadedProfile.weightKg
        )
        _activePlan.value = null
        _coachMessages.value = emptyList()
        _analyzedMealPreview.value = null
        _mealAnalysisError.value = null
        _foodSearchResults.value = emptyList()
        _activeRecipe.value = null
        _recipeError.value = null
        val goalLabel = nutritionRepository.dietPlan.value?.goalLabel ?: loadedProfile.primaryGoal.label
        _recipeInput.value = _recipeInput.value.copy(
            dietGoalLabel = goalLabel,
            dietType = nutritionRepository.dietPlan.value?.dietType ?: "Non-Vegetarian"
        )
    }

    fun addUser(name: String): AppUser = userAccountRepo.addUser(name)

    fun removeUser(userId: String) {
        userAccountRepo.removeUser(userId)
        if (_activeUser.value?.id == userId) {
            _activeUser.value = null
        }
    }

    // --- Profile & Questionnaire ---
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

    fun updateDietInput(transform: (DietQuestionnaireInput) -> DietQuestionnaireInput) {
        _dietInput.value = transform(_dietInput.value)
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    // --- API Key ---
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
            result.onSuccess { msg -> _keyTestResult.value = true to msg }
                .onFailure { err -> _keyTestResult.value = false to (err.message ?: "API key test failed.") }
        }
    }

    fun clearGenerationError() {
        _generationError.value = null
    }

    // --- Workout Generation ---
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

    fun swapExercise(dayIndex: Int, exerciseIndex: Int) {
        val plan = _activePlan.value ?: return
        val day = plan.trainingDays.getOrNull(dayIndex) ?: return
        val currentEx = day.exercises.getOrNull(exerciseIndex) ?: return
        val key = apiKeyRepository.apiKey.value

        _isGenerating.value = true
        viewModelScope.launch {
            val replacement = if (key.isNotBlank()) {
                GeminiWorkoutService.swapExercise(key, apiKeyRepository.modelName.value, currentEx, _profileInput.value)
                    .getOrElse { WorkoutGenerator.swapExerciseOffline(currentEx, _profileInput.value) }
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
                key, apiKeyRepository.modelName.value, day,
                tweakInstruction.ifBlank { "Fresh exercise variations with similar goals" },
                _profileInput.value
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

    fun sendCoachQuestion(question: String) {
        val plan = _activePlan.value ?: return
        val trimmed = question.trim()
        if (trimmed.isBlank()) return

        _coachMessages.value = _coachMessages.value + CoachMessage(isUser = true, text = trimmed)
        val key = apiKeyRepository.apiKey.value
        if (key.isBlank()) {
            _coachMessages.value = _coachMessages.value + CoachMessage(isUser = false, text = "Please add your Gemini API key in API Setup to chat with your coach.")
            return
        }

        _isCoachThinking.value = true
        viewModelScope.launch {
            val result = GeminiWorkoutService.askCoach(key, apiKeyRepository.modelName.value, plan, trimmed)
            _isCoachThinking.value = false
            val reply = result.getOrElse { err -> "Error: ${err.message ?: "Could not reach Gemini."}" }
            _coachMessages.value = _coachMessages.value + CoachMessage(isUser = false, text = reply)
        }
    }

    fun getLastLogs(exerciseName: String): List<SetLogEntry> = logRepository.getLastLogs(exerciseName)

    fun saveWorkoutLogs(dayTitle: String, logsByExercise: Map<String, List<SetLogEntry>>) {
        logRepository.saveSessionLogs(logsByExercise)
        progressRepository.recordWorkoutSession(dayTitle, logsByExercise)
        _actionMessage.value = "Workout complete! Sets, volume & PRs saved."
    }

    // --- Diet Planner ---
    fun generateDietWithGemini(onSuccess: () -> Unit) {
        val key = apiKeyRepository.apiKey.value
        if (key.isBlank()) {
            _generationError.value = "No Gemini API key configured. Add your key in Setup or use Offline Mode."
            return
        }
        _isGenerating.value = true
        _generationError.value = null
        viewModelScope.launch {
            val result = GeminiNutritionService.generateDietPlan(key, apiKeyRepository.modelName.value, _dietInput.value)
            _isGenerating.value = false
            result.onSuccess { plan ->
                nutritionRepository.saveDietPlan(plan)
                onSuccess()
            }.onFailure { err ->
                _generationError.value = err.message ?: "Failed to generate diet plan."
            }
        }
    }

    fun generateDietOffline(onSuccess: () -> Unit) {
        _generationError.value = null
        val plan = DietCalculator.generateOfflineDietPlan(_dietInput.value)
        nutritionRepository.saveDietPlan(plan)
        onSuccess()
    }

    // --- Calorie Counter, Food Search & Snap-a-Meal ---
    fun searchFoods(query: String) {
        val q = query.trim()
        if (q.isBlank()) return
        val key = apiKeyRepository.apiKey.value
        if (key.isBlank()) {
            _mealAnalysisError.value = "Please set your Gemini API key in API Setup to search foods."
            return
        }
        _isSearchingFood.value = true
        _mealAnalysisError.value = null
        viewModelScope.launch {
            val result = GeminiNutritionService.searchFoods(key, apiKeyRepository.modelName.value, q)
            _isSearchingFood.value = false
            result.onSuccess { list ->
                _foodSearchResults.value = list
            }.onFailure { err ->
                _mealAnalysisError.value = err.message ?: "Food search failed."
            }
        }
    }

    fun clearFoodSearchResults() {
        _foodSearchResults.value = emptyList()
        _activeRecipe.value = null
        _recipeError.value = null
        val goalLabel = nutritionRepository.dietPlan.value?.goalLabel ?: loadedProfile.primaryGoal.label
        _recipeInput.value = _recipeInput.value.copy(
            dietGoalLabel = goalLabel,
            dietType = nutritionRepository.dietPlan.value?.dietType ?: "Non-Vegetarian"
        )
    }

    fun analyzeMealPhoto(uri: Uri, userDescription: String = "") {
        val key = apiKeyRepository.apiKey.value
        if (key.isBlank()) {
            _mealAnalysisError.value = "Please set your Gemini API key in API Setup to analyze meal photos."
            return
        }
        _isAnalyzingMeal.value = true
        _mealAnalysisError.value = null
        _analyzedMealPreview.value = null
        val goalLabel = dietPlan.value?.goalLabel ?: _profileInput.value.primaryGoal.label

        viewModelScope.launch {
            val result = GeminiNutritionService.analyzeMealPhoto(
                context = getApplication<Application>().applicationContext,
                apiKey = key,
                modelName = apiKeyRepository.modelName.value,
                imageUri = uri,
                userGoalLabel = goalLabel,
                userDescription = userDescription
            )
            _isAnalyzingMeal.value = false
            result.onSuccess { entry ->
                _analyzedMealPreview.value = entry
            }.onFailure { err ->
                _mealAnalysisError.value = err.message ?: "Could not analyze meal photo."
            }
        }
    }

    fun confirmAddAnalyzedMeal() {
        val preview = _analyzedMealPreview.value ?: return
        nutritionRepository.addMealLog(preview)
        _analyzedMealPreview.value = null
    }

    fun dismissAnalyzedMeal() {
        _analyzedMealPreview.value = null
        _mealAnalysisError.value = null
    }

    fun addManualMeal(title: String, calories: Int, protein: Int, carbs: Int, fat: Int, dateKey: String? = null) {
        val key = dateKey ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        nutritionRepository.addMealLog(
            MealLogEntry(
                dateKey = key,
                mealTitle = title.trim().ifBlank { "Manual Meal" },
                calories = calories.coerceAtLeast(0),
                proteinGrams = protein.coerceAtLeast(0),
                carbsGrams = carbs.coerceAtLeast(0),
                fatGrams = fat.coerceAtLeast(0)
            )
        )
    }

    // --- Body Weight & Progress ---
    fun addBodyWeight(weightKg: Double, note: String = "") {
        progressRepository.addBodyWeight(weightKg, note)
    }

    fun deleteBodyWeight(id: String) {
        progressRepository.deleteBodyWeight(id)
    }

    // --- Healthy Recipe Generator ---
    fun updateRecipeInput(transform: (RecipeRequestInput) -> RecipeRequestInput) {
        _recipeInput.value = transform(_recipeInput.value)
    }

    fun generateRecipeWithGemini() {
        val key = apiKeyRepository.apiKey.value
        if (key.isBlank()) {
            _recipeError.value = "No Gemini API key configured. Add your key in API Setup or use Offline Recipe."
            return
        }
        _isGeneratingRecipe.value = true
        _recipeError.value = null
        viewModelScope.launch {
            val result = GeminiNutritionService.generateRecipe(key, apiKeyRepository.modelName.value, _recipeInput.value)
            _isGeneratingRecipe.value = false
            result.onSuccess { recipe ->
                _activeRecipe.value = recipe
            }.onFailure { err ->
                _recipeError.value = err.message ?: "Failed to generate recipe."
            }
        }
    }

    fun generateRecipeOffline() {
        _recipeError.value = null
        _activeRecipe.value = GeminiNutritionService.generateOfflineRecipe(_recipeInput.value)
    }

    fun saveRecipe(recipe: GeneratedRecipe) {
        nutritionRepository.saveRecipe(recipe)
    }

    fun deleteRecipe(id: String) {
        nutritionRepository.deleteRecipe(id)
    }

    fun logRecipeToCalories(recipe: GeneratedRecipe) {
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        nutritionRepository.addMealLog(
            MealLogEntry(
                dateKey = todayKey,
                mealTitle = recipe.title,
                calories = recipe.caloriesPerServing,
                proteinGrams = recipe.proteinGrams,
                carbsGrams = recipe.carbsGrams,
                fatGrams = recipe.fatGrams,
                fiberGrams = recipe.fiberGrams,
                coachNote = recipe.whyItFitsGoal
            )
        )
    }

    fun deleteMealLog(id: String) {
        nutritionRepository.deleteMealLog(id)
    }
}
