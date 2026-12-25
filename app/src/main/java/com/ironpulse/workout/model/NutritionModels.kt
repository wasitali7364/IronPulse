package com.ironpulse.workout.model

import java.util.UUID

data class AppUser(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

enum class ActivityMultiplier(val label: String, val subtitle: String, val factor: Double) {
    SEDENTARY("Sedentary", "Desk job, little/no exercise", 1.2),
    LIGHT("Lightly Active", "Light workouts 1–3 days/wk", 1.375),
    MODERATE("Moderately Active", "Moderate training 3–5 days/wk", 1.55),
    VERY_ACTIVE("Very Active", "Hard training 6–7 days/wk", 1.725),
    ATHLETE("Athlete", "Physical job + intense daily training", 1.9)
}

enum class DietGoal(val label: String, val tagline: String, val calorieDelta: Int) {
    FAT_LOSS_MILD("Mild Fat Loss", "~0.25–0.4 kg/wk sustainable cut", -300),
    FAT_LOSS_MODERATE("Fat Loss (Cut)", "~0.5 kg/wk standard deficit", -500),
    RECOMP("Body Recomposition", "Maintain weight, build lean muscle", 0),
    LEAN_BULK("Lean Muscle Gain", "Clean surplus with minimal fat", 250),
    MUSCLE_GAIN("Muscle Gain (Bulk)", "Steady weight & strength gain", 450)
}

data class DietQuestionnaireInput(
    val age: Int = 26,
    val gender: Gender = Gender.MALE,
    val heightCm: Int = 175,
    val weightKg: Int = 74,
    val activityLevel: ActivityMultiplier = ActivityMultiplier.MODERATE,
    val dietGoal: DietGoal = DietGoal.FAT_LOSS_MODERATE,
    val dietType: String = "Non-Vegetarian",
    val cuisineStyle: String = "Indian Home-Style",
    val mealsPerDay: Int = 4,
    val allergiesOrDislikes: String = "",
    val healthConditions: String = "",
    val budgetLevel: String = "Moderate",
    val supplements: String = "Whey Protein / Creatine (Optional)"
)

data class MacroTargets(
    val bmr: Int,
    val tdee: Int,
    val targetCalories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val fiberGrams: Int,
    val waterLiters: Double
)

data class DietMealItem(
    val mealName: String,
    val timing: String,
    val foods: String,
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int
)

data class DietPlan(
    val id: String = UUID.randomUUID().toString(),
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val goalLabel: String,
    val dietType: String,
    val targets: MacroTargets,
    val summary: String,
    val meals: List<DietMealItem>,
    val groceryTips: List<String>,
    val hydrationAndSupplements: List<String>,
    val disclaimer: String
)

data class FoodBreakdownItem(
    val name: String,
    val portion: String,
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int
)

data class MealLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val mealTitle: String,
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val fiberGrams: Int = 0,
    val sugarGrams: Int = 0,
    val sodiumMg: Int = 0,
    val micronutrients: String = "",
    val coachNote: String = "",
    val items: List<FoodBreakdownItem> = emptyList()
)


data class FoodSearchResult(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val baseServingLabel: String,
    val baseGrams: Int,
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val fiberGrams: Int = 0
)
