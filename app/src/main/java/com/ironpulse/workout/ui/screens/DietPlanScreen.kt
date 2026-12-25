package com.ironpulse.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.model.DietPlan
import com.ironpulse.workout.ui.theme.IronColors

@Composable
fun DietPlanScreen(
    userName: String,
    dietPlan: DietPlan?,
    onStartDietQuestionnaire: () -> Unit,
    onOpenRecipes: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(IronColors.Obsidian).padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("DIET PLANNER • ${userName.uppercase()}", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                    Text("Nutrition & Calories", style = MaterialTheme.typography.headlineMedium)
                }
                if (dietPlan != null) {
                    OutlinedButton(
                        onClick = onStartDietQuestionnaire,
                        border = BorderStroke(1.dp, IronColors.VoltLime),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Rebuild", color = IronColors.VoltLime)
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenRecipes,
                border = BorderStroke(1.dp, IronColors.VoltLime),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = IronColors.VoltLime, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("HEALTHY RECIPE GENERATOR", color = IronColors.VoltLime, style = MaterialTheme.typography.labelLarge)
            }
        }

        if (dietPlan == null) {
            item {
                Surface(
                    color = IronColors.Graphite,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, IronColors.Hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = IronColors.VoltLime, modifier = Modifier.size(32.dp))
                        Text("Build Your Personalized Diet Plan", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Answer a quick 3-step nutrition questionnaire to calculate your exact daily calorie & macro needs and generate a meal-by-meal diet.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = onStartDietQuestionnaire,
                            colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Rounded.Add, null)
                            Spacer(Modifier.width(8.dp))
                            Text("CREATE DIET PLAN", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else {
            item {
                val t = dietPlan.targets
                Surface(
                    color = IronColors.VoltMuted,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, IronColors.VoltLime),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${dietPlan.goalLabel.uppercase()} • ${dietPlan.dietType.uppercase()}", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                        Text("${t.targetCalories} kcal / day", style = MaterialTheme.typography.headlineLarge)
                        Text("BMR ${t.bmr} kcal  •  TDEE ${t.tdee} kcal  •  Water ${t.waterLiters} L", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MacroBadge("Protein", "${t.proteinGrams}g")
                            MacroBadge("Carbs", "${t.carbsGrams}g")
                            MacroBadge("Fat", "${t.fatGrams}g")
                            MacroBadge("Fiber", "${t.fiberGrams}g")
                        }
                    }
                }
            }

            item {
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Strategy", style = MaterialTheme.typography.titleMedium, color = IronColors.VoltLime)
                        Text(dietPlan.summary, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            item {
                Text("DAILY MEAL PLAN", style = MaterialTheme.typography.labelLarge, color = IronColors.SteelGray)
            }

            items(dietPlan.meals) { meal ->
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(meal.mealName, style = MaterialTheme.typography.titleMedium, color = IronColors.VoltLime, fontWeight = FontWeight.Bold)
                            Text(meal.timing, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(meal.foods, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "${meal.calories} kcal  •  P: ${meal.proteinGrams}g  •  C: ${meal.carbsGrams}g  •  F: ${meal.fatGrams}g",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IronColors.Emerald
                        )
                    }
                }
            }

            if (dietPlan.groceryTips.isNotEmpty()) {
                item {
                    Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Prep & Grocery Tips", style = MaterialTheme.typography.titleMedium)
                            dietPlan.groceryTips.forEach { tip -> Text("• $tip", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite) }
                        }
                    }
                }
            }

            if (dietPlan.hydrationAndSupplements.isNotEmpty()) {
                item {
                    Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Hydration & Supplements", style = MaterialTheme.typography.titleMedium)
                            dietPlan.hydrationAndSupplements.forEach { tip -> Text("• $tip", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite) }
                        }
                    }
                }
            }

            item {
                Text(dietPlan.disclaimer, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun MacroBadge(label: String, value: String) {
    Surface(color = IronColors.Obsidian, shape = RoundedCornerShape(10.dp)) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = IronColors.VoltLime, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
