package com.ironpulse.workout.engine

import com.ironpulse.workout.model.*
import kotlin.math.roundToInt

object DietCalculator {

    fun calculateTargets(input: DietQuestionnaireInput): MacroTargets {
        // Mifflin-St Jeor Equation
        val genderOffset = when (input.gender) {
            Gender.MALE -> 5.0
            Gender.FEMALE -> -161.0
            Gender.OTHER -> -78.0
        }
        val bmr = (10.0 * input.weightKg + 6.25 * input.heightCm - 5.0 * input.age + genderOffset).roundToInt()
        val tdee = (bmr * input.activityLevel.factor).roundToInt()
        val minSafe = if (input.gender == Gender.FEMALE) 1250 else 1500
        val targetCalories = (tdee + input.dietGoal.calorieDelta).coerceAtLeast(minSafe)

        val proteinFactor = when (input.dietGoal) {
            DietGoal.FAT_LOSS_MILD, DietGoal.FAT_LOSS_MODERATE -> 2.0
            DietGoal.RECOMP -> 1.9
            DietGoal.LEAN_BULK, DietGoal.MUSCLE_GAIN -> 1.8
        }
        val proteinGrams = (input.weightKg * proteinFactor).roundToInt()
        val fatCalories = (targetCalories * 0.25).roundToInt()
        val fatGrams = (fatCalories / 9.0).roundToInt().coerceAtLeast(45)
        val remainingCalories = (targetCalories - (proteinGrams * 4) - (fatGrams * 9)).coerceAtLeast(200)
        val carbsGrams = (remainingCalories / 4.0).roundToInt()
        val fiberGrams = ((targetCalories / 1000.0) * 14.0).roundToInt().coerceIn(25, 45)
        val waterLiters = ((input.weightKg * 0.04) * 10.0).roundToInt() / 10.0

        return MacroTargets(
            bmr = bmr,
            tdee = tdee,
            targetCalories = targetCalories,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams,
            fiberGrams = fiberGrams,
            waterLiters = waterLiters.coerceIn(2.5, 5.0)
        )
    }

    fun generateOfflineDietPlan(input: DietQuestionnaireInput): DietPlan {
        val targets = calculateTargets(input)
        val isVeg = input.dietType.contains("Veg", ignoreCase = true) && !input.dietType.contains("Non-Veg", ignoreCase = true)
        val proteinSource1 = if (isVeg) "150g Paneer / Tofu bhurji + 2 whole-wheat rotis" else "4 whole eggs / 150g chicken breast + 2 whole-wheat toasts"
        val proteinSource2 = if (isVeg) "1.5 cups cooked Dal + 100g Soya chunks/Paneer + 150g cooked rice + salad" else "180g grilled chicken/fish + 150g cooked rice + mixed vegetables"
        val snackSource = if (isVeg) "1 scoop whey/plant protein + 1 banana + 15g roasted almonds" else "1 scoop whey protein or 3 boiled egg whites + 1 apple + 15g peanuts"
        val dinnerSource = if (isVeg) "150g Paneer/Tofu stir-fry + 2 rotis + cucumber curd raita" else "180g lean chicken/fish curry (low oil) + 2 rotis + green salad"

        val c1 = (targets.targetCalories * 0.25).roundToInt()
        val c2 = (targets.targetCalories * 0.35).roundToInt()
        val c3 = (targets.targetCalories * 0.15).roundToInt()
        val c4 = targets.targetCalories - c1 - c2 - c3

        val meals = listOf(
            DietMealItem("Breakfast", "8:00 AM", proteinSource1, c1, (targets.proteinGrams * 0.25).roundToInt(), (targets.carbsGrams * 0.25).roundToInt(), (targets.fatGrams * 0.25).roundToInt()),
            DietMealItem("Lunch", "1:30 PM", proteinSource2, c2, (targets.proteinGrams * 0.35).roundToInt(), (targets.carbsGrams * 0.40).roundToInt(), (targets.fatGrams * 0.30).roundToInt()),
            DietMealItem("Pre / Post Workout Snack", "5:30 PM", snackSource, c3, (targets.proteinGrams * 0.15).roundToInt(), (targets.carbsGrams * 0.15).roundToInt(), (targets.fatGrams * 0.15).roundToInt()),
            DietMealItem("Dinner", "8:30 PM", dinnerSource, c4, (targets.proteinGrams * 0.25).roundToInt(), (targets.carbsGrams * 0.20).roundToInt(), (targets.fatGrams * 0.30).roundToInt())
        )

        return DietPlan(
            goalLabel = input.dietGoal.label,
            dietType = input.dietType,
            targets = targets,
            summary = "Calculated via Mifflin-St Jeor for a ${input.age}yo (${input.heightCm} cm, ${input.weightKg} kg) at ${input.activityLevel.label}. Target: ${targets.targetCalories} kcal/day for ${input.dietGoal.label}.",
            meals = meals,
            groceryTips = listOf(
                "Measure cooking oil with a teaspoon (1 tsp = ~45 kcal) to keep calories accurate.",
                "Prep protein sources in bulk for 2–3 days to stay consistent.",
                "Include a fist-sized portion of high-fiber vegetables at lunch and dinner."
            ),
            hydrationAndSupplements = listOf(
                "Drink at least ${targets.waterLiters} L of water daily (+500 ml per hour of intense training).",
                "Supplements noted: ${input.supplements.ifBlank { "Food-first approach" }}."
            ),
            disclaimer = "Nutritional estimates are for educational fitness planning and are not medical nutrition therapy. Consult a registered dietitian or physician if you have medical conditions."
        )
    }
}
