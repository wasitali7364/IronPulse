package com.ironpulse.workout.model

import java.util.UUID

data class BodyWeightEntry(
    val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val weightKg: Double,
    val note: String = ""
)

data class WorkoutSessionRecord(
    val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val dayTitle: String,
    val totalSets: Int,
    val totalVolumeKg: Double
)

data class ExercisePR(
    val exerciseName: String,
    val bestWeightKg: Double,
    val bestReps: Int,
    val estimated1RmKg: Double,
    val dateKey: String
)

data class RecipeRequestInput(
    val mealType: String = "Lunch / Dinner",
    val dietGoalLabel: String = "Fat Loss (Cut)",
    val dietType: String = "Non-Vegetarian",
    val cuisine: String = "Indian Home-Style",
    val maxCookMinutes: Int = 25,
    val targetCalories: Int = 450,
    val targetProteinGrams: Int = 35,
    val servings: Int = 1,
    val availableIngredients: String = "",
    val avoidIngredients: String = ""
)

data class GeneratedRecipe(
    val id: String = UUID.randomUUID().toString(),
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val title: String,
    val prepTime: String,
    val servings: Int,
    val caloriesPerServing: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val fiberGrams: Int,
    val whyItFitsGoal: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val chefTips: List<String>
)
