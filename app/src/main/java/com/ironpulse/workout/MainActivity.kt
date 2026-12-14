package com.ironpulse.workout

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Key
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
    val savedWorkouts by vm.savedWorkouts.collectAsState()
    val profileInput by vm.profileInput.collectAsState()
    val activePlan by vm.activePlan.collectAsState()
    val apiKey by vm.apiKey.collectAsState()
    val modelName by vm.modelName.collectAsState()
    val isGenerating by vm.isGenerating.collectAsState()
    val generationError by vm.generationError.collectAsState()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute == "home" || currentRoute == "saved" || currentRoute == "api_setup"

    Scaffold(
        containerColor = IronColors.Obsidian,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = IronColors.Graphite,
                    contentColor = IronColors.CrispWhite
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = {
                            navController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                        },
                        icon = { Icon(Icons.Rounded.FitnessCenter, contentDescription = "Train") },
                        label = { Text("Train") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = IronColors.Obsidian,
                            selectedTextColor = IronColors.VoltLime,
                            indicatorColor = IronColors.VoltLime,
                            unselectedIconColor = IronColors.SteelGray,
                            unselectedTextColor = IronColors.SteelGray
                        )
                    )
                    NavigationBarItem(
                        selected = currentRoute == "saved",
                        onClick = {
                            navController.navigate("saved") {
                                popUpTo("home")
                            }
                        },
                        icon = { Icon(Icons.Rounded.Bookmark, contentDescription = "Saved") },
                        label = { Text("Saved") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = IronColors.Obsidian,
                            selectedTextColor = IronColors.VoltLime,
                            indicatorColor = IronColors.VoltLime,
                            unselectedIconColor = IronColors.SteelGray,
                            unselectedTextColor = IronColors.SteelGray
                        )
                    )
                    NavigationBarItem(
                        selected = currentRoute == "api_setup",
                        onClick = {
                            navController.navigate("api_setup") {
                                popUpTo("home")
                            }
                        },
                        icon = { Icon(Icons.Rounded.Key, contentDescription = "API Key") },
                        label = { Text("API Setup") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = IronColors.Obsidian,
                            selectedTextColor = IronColors.VoltLime,
                            indicatorColor = IronColors.VoltLime,
                            unselectedIconColor = IronColors.SteelGray,
                            unselectedTextColor = IronColors.SteelGray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    savedWorkouts = savedWorkouts,
                    hasApiKey = apiKey.isNotBlank(),
                    onOpenApiSetup = { navController.navigate("api_setup") },
                    onStartNewWorkout = {
                        vm.resetQuestionnaire()
                        navController.navigate("questionnaire")
                    },
                    onOpenSavedList = { navController.navigate("saved") },
                    onOpenPlan = { plan ->
                        vm.selectPlan(plan)
                        navController.navigate("detail")
                    }
                )
            }
            composable("api_setup") {
                ApiSetupScreen(
                    currentKey = apiKey,
                    currentModel = modelName,
                    onSaveKey = { key, model -> vm.saveGeminiApiKey(key, model) },
                    onClearKey = { vm.clearGeminiApiKey() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("questionnaire") {
                QuestionnaireScreen(
                    input = profileInput,
                    isGenerating = isGenerating,
                    errorMessage = generationError,
                    onUpdate = { transform -> vm.updateProfile(transform) },
                    onBack = { navController.popBackStack() },
                    onOpenApiSetup = {
                        vm.clearGenerationError()
                        navController.navigate("api_setup")
                    },
                    onGenerateWithGemini = {
                        vm.generatePlanWithGemini {
                            navController.navigate("detail") {
                                popUpTo("home")
                            }
                        }
                    },
                    onGenerateOfflineFallback = {
                        vm.generatePlanOfflineFallback {
                            navController.navigate("detail") {
                                popUpTo("home")
                            }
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
                    onDeletePlan = { id -> vm.deleteSavedPlan(id) }
                )
            }
            composable("detail") {
                activePlan?.let { plan ->
                    PlanDetailScreen(
                        plan = plan,
                        isSaved = vm.isPlanSaved(plan.id),
                        onSavePlan = { vm.saveActivePlan() },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
