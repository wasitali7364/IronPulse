package com.ironpulse.workout

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ironpulse.workout.ui.WorkoutViewModel
import com.ironpulse.workout.ui.screens.*
import com.ironpulse.workout.ui.theme.IronColors
import com.ironpulse.workout.ui.theme.IronPulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IronPulseTheme {
                IronPulseApp()
            }
        }
    }
}

@Composable
fun IronPulseApp(vm: WorkoutViewModel = viewModel()) {
    val navController = rememberNavController()
    val users by vm.users.collectAsState()
    val activeUser by vm.activeUser.collectAsState()
    val savedWorkouts by vm.savedWorkouts.collectAsState()
    val profileInput by vm.profileInput.collectAsState()
    val dietInput by vm.dietInput.collectAsState()
    val dietPlan by vm.dietPlan.collectAsState()
    val mealLogs by vm.mealLogs.collectAsState()
    val activePlan by vm.activePlan.collectAsState()
    val activeDayIndex by vm.activeDayIndex.collectAsState()
    val apiKey by vm.apiKey.collectAsState()
    val modelName by vm.modelName.collectAsState()
    val isGenerating by vm.isGenerating.collectAsState()
    val generationError by vm.generationError.collectAsState()
    val actionMessage by vm.actionMessage.collectAsState()
    val isTestingKey by vm.isTestingKey.collectAsState()
    val keyTestResult by vm.keyTestResult.collectAsState()
    val coachMessages by vm.coachMessages.collectAsState()
    val isCoachThinking by vm.isCoachThinking.collectAsState()
    val isAnalyzingMeal by vm.isAnalyzingMeal.collectAsState()
    val analyzedPreview by vm.analyzedMealPreview.collectAsState()
    val mealAnalysisError by vm.mealAnalysisError.collectAsState()
    val isSearchingFood by vm.isSearchingFood.collectAsState()
    val foodSearchResults by vm.foodSearchResults.collectAsState()
    val weightEntries by vm.weightEntries.collectAsState()
    val workoutSessions by vm.workoutSessions.collectAsState()
    val exercisePRs by vm.exercisePRs.collectAsState()
    val recipeInput by vm.recipeInput.collectAsState()
    val activeRecipe by vm.activeRecipe.collectAsState()
    val savedRecipes by vm.savedRecipes.collectAsState()
    val isGeneratingRecipe by vm.isGeneratingRecipe.collectAsState()
    val recipeError by vm.recipeError.collectAsState()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val mainRoutes = setOf("home", "diet", "calories", "saved", "api_setup")
    val showBottomBar = currentRoute in mainRoutes

    Scaffold(
        containerColor = IronColors.Obsidian,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = IronColors.Graphite, contentColor = IronColors.CrispWhite) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = IronColors.Obsidian,
                        selectedTextColor = IronColors.VoltLime,
                        indicatorColor = IronColors.VoltLime,
                        unselectedIconColor = IronColors.SteelGray,
                        unselectedTextColor = IronColors.SteelGray
                    )
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = { navController.navigate("home") { popUpTo("home") { inclusive = true } } },
                        icon = { Icon(Icons.Rounded.FitnessCenter, contentDescription = "Train") },
                        label = { Text("Train") },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == "diet",
                        onClick = { navController.navigate("diet") { popUpTo("home") } },
                        icon = { Icon(Icons.Rounded.Restaurant, contentDescription = "Diet") },
                        label = { Text("Diet") },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == "calories",
                        onClick = { navController.navigate("calories") { popUpTo("home") } },
                        icon = { Icon(Icons.Rounded.CameraAlt, contentDescription = "Calories") },
                        label = { Text("Track") },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == "saved",
                        onClick = { navController.navigate("saved") { popUpTo("home") } },
                        icon = { Icon(Icons.Rounded.Bookmark, contentDescription = "Saved") },
                        label = { Text("Saved") },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == "api_setup",
                        onClick = { navController.navigate("api_setup") { popUpTo("home") } },
                        icon = { Icon(Icons.Rounded.Key, contentDescription = "API") },
                        label = { Text("API") },
                        colors = navColors
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "user_select",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("user_select") {
                UserSelectionScreen(
                    users = users,
                    onSelectUser = { user ->
                        vm.selectUser(user)
                        navController.navigate("home") {
                            popUpTo("user_select") { inclusive = true }
                        }
                    },
                    onAddUser = { name -> vm.addUser(name) },
                    onRemoveUser = { id -> vm.removeUser(id) }
                )
            }
            composable("home") {
                HomeScreen(
                    activeUserName = activeUser?.name ?: "Athlete",
                    savedWorkouts = savedWorkouts,
                    hasApiKey = apiKey.isNotBlank(),
                    onSwitchUser = {
                        navController.navigate("user_select") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    onOpenApiSetup = { navController.navigate("api_setup") },
                    onOpenCalculator = { navController.navigate("calculator") },
                    onOpenProgress = { navController.navigate("progress") },
                    onOpenRecipes = { navController.navigate("recipes") },
                    onStartNewWorkout = { navController.navigate("questionnaire") },
                    onOpenSavedList = { navController.navigate("saved") },
                    onOpenPlan = { plan ->
                        vm.selectPlan(plan)
                        navController.navigate("detail")
                    }
                )
            }
            composable("diet") {
                DietPlanScreen(
                    userName = activeUser?.name ?: "Athlete",
                    dietPlan = dietPlan,
                    onStartDietQuestionnaire = {
                        vm.clearGenerationError()
                        navController.navigate("diet_questionnaire")
                    },
                    onOpenRecipes = { navController.navigate("recipes") }
                )
            }
            composable("diet_questionnaire") {
                DietQuestionnaireScreen(
                    input = dietInput,
                    isGenerating = isGenerating,
                    errorMessage = generationError,
                    onUpdate = { transform -> vm.updateDietInput(transform) },
                    onGenerateWithGemini = {
                        vm.generateDietWithGemini { navController.popBackStack() }
                    },
                    onGenerateOffline = {
                        vm.generateDietOffline { navController.popBackStack() }
                    },
                    onOpenApiSetup = {
                        vm.clearGenerationError()
                        navController.navigate("api_setup")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("calories") {
                CalorieCounterScreen(
                    userName = activeUser?.name ?: "Athlete",
                    dietPlan = dietPlan,
                    mealLogs = mealLogs,
                    isAnalyzingMeal = isAnalyzingMeal,
                    analyzedPreview = analyzedPreview,
                    analysisError = mealAnalysisError,
                    isSearchingFood = isSearchingFood,
                    foodSearchResults = foodSearchResults,
                    onSearchFood = { q -> vm.searchFoods(q) },
                    onClearFoodSearch = { vm.clearFoodSearchResults() },
                    onAnalyzePhoto = { uri, note -> vm.analyzeMealPhoto(uri, note) },
                    onConfirmAnalyzedMeal = { vm.confirmAddAnalyzedMeal() },
                    onDismissAnalyzedMeal = { vm.dismissAnalyzedMeal() },
                    onAddManualMeal = { t, c, p, cb, f, dateKey -> vm.addManualMeal(t, c, p, cb, f, dateKey) },
                    onOpenProgress = { navController.navigate("progress") },
                    onDeleteMeal = { id -> vm.deleteMealLog(id) }
                )
            }
            composable("api_setup") {
                ApiSetupScreen(
                    currentKey = apiKey,
                    currentModel = modelName,
                    isTestingKey = isTestingKey,
                    keyTestResult = keyTestResult,
                    onSaveKey = { key, model -> vm.saveGeminiApiKey(key, model) },
                    onTestKey = { key, model -> vm.testGeminiApiKey(key, model) },
                    onClearKey = { vm.clearGeminiApiKey() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("calculator") {
                CalculatorScreen(onBack = { navController.popBackStack() })
            }
            composable("progress") {
                ProgressScreen(
                    userName = activeUser?.name ?: "Athlete",
                    weightEntries = weightEntries,
                    workoutSessions = workoutSessions,
                    exercisePRs = exercisePRs,
                    mealLogs = mealLogs,
                    onAddWeight = { w, n -> vm.addBodyWeight(w, n) },
                    onDeleteWeight = { id -> vm.deleteBodyWeight(id) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("recipes") {
                RecipeGeneratorScreen(
                    input = recipeInput,
                    activeRecipe = activeRecipe,
                    savedRecipes = savedRecipes,
                    isGenerating = isGeneratingRecipe,
                    errorMessage = recipeError,
                    onUpdateInput = { transform -> vm.updateRecipeInput(transform) },
                    onGenerateWithGemini = { vm.generateRecipeWithGemini() },
                    onGenerateOffline = { vm.generateRecipeOffline() },
                    onSaveRecipe = { r -> vm.saveRecipe(r) },
                    onDeleteRecipe = { id -> vm.deleteRecipe(id) },
                    onLogRecipeToCalories = { r -> vm.logRecipeToCalories(r) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("questionnaire") {
                QuestionnaireScreen(
                    input = profileInput,
                    isGenerating = isGenerating,
                    errorMessage = generationError,
                    onUpdate = { transform -> vm.updateProfile(transform) },
                    onResetProfile = { vm.resetQuestionnaire() },
                    onBack = { navController.popBackStack() },
                    onOpenApiSetup = {
                        vm.clearGenerationError()
                        navController.navigate("api_setup")
                    },
                    onGenerateWithGemini = {
                        vm.generatePlanWithGemini {
                            navController.navigate("detail") { popUpTo("home") }
                        }
                    },
                    onGenerateOfflineFallback = {
                        vm.generatePlanOfflineFallback {
                            navController.navigate("detail") { popUpTo("home") }
                        }
                    }
                )
            }
            composable("saved") {
                SavedWorkoutsScreen(
                    savedWorkouts = savedWorkouts,
                    onOpenPlan = { plan ->
                        vm.selectPlan(plan)
                        navController.navigate("detail")
                    },
                    onRenamePlan = { id, title -> vm.renameSavedPlan(id, title) },
                    onDuplicatePlan = { id -> vm.duplicateSavedPlan(id) },
                    onDeletePlan = { id -> vm.deleteSavedPlan(id) }
                )
            }
            composable("detail") {
                activePlan?.let { plan ->
                    PlanDetailScreen(
                        plan = plan,
                        isSaved = vm.isPlanSaved(plan.id),
                        isBusy = isGenerating,
                        actionMessage = actionMessage,
                        onClearMessage = { vm.clearActionMessage() },
                        onSavePlan = { vm.saveActivePlan() },
                        onStartWorkout = { dayIdx ->
                            vm.startActiveWorkout(dayIdx)
                            navController.navigate("active_workout")
                        },
                        onOpenCoach = { navController.navigate("coach") },
                        onSwapExercise = { dIdx, eIdx -> vm.swapExercise(dIdx, eIdx) },
                        onRegenerateDay = { dIdx, note -> vm.regenerateDay(dIdx, note) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable("active_workout") {
                val plan = activePlan
                val day = plan?.trainingDays?.getOrNull(activeDayIndex)
                if (day != null) {
                    ActiveWorkoutScreen(
                        day = day,
                        getLastLogs = { name -> vm.getLastLogs(name) },
                        onSwapExercise = { exIdx -> vm.swapExercise(activeDayIndex, exIdx) },
                        onOpenCalculator = { navController.navigate("calculator") },
                    onOpenProgress = { navController.navigate("progress") },
                    onOpenRecipes = { navController.navigate("recipes") },
                        onFinishWorkout = { logs ->
                            vm.saveWorkoutLogs(day.title, logs)
                            navController.popBackStack()
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable("coach") {
                activePlan?.let { plan ->
                    CoachChatScreen(
                        planTitle = plan.title,
                        messages = coachMessages,
                        isThinking = isCoachThinking,
                        onSendQuestion = { q -> vm.sendCoachQuestion(q) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
