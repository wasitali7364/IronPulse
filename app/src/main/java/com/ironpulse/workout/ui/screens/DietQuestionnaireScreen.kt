package com.ironpulse.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.engine.DietCalculator
import com.ironpulse.workout.model.*
import com.ironpulse.workout.ui.theme.IronColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DietQuestionnaireScreen(
    input: DietQuestionnaireInput,
    isGenerating: Boolean,
    errorMessage: String?,
    onUpdate: ((DietQuestionnaireInput) -> DietQuestionnaireInput) -> Unit,
    onGenerateWithGemini: () -> Unit,
    onGenerateOffline: () -> Unit,
    onOpenApiSetup: () -> Unit,
    onBack: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    val totalSteps = 3

    var ageText by remember(input.age) { mutableStateOf(input.age.toString()) }
    var heightText by remember(input.heightCm) { mutableStateOf(input.heightCm.toString()) }
    var weightText by remember(input.weightKg) { mutableStateOf(input.weightKg.toString()) }

    val previewTargets = remember(input) { DietCalculator.calculateTargets(input) }

    Box(modifier = Modifier.fillMaxSize().background(IronColors.Obsidian)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(enabled = !isGenerating, onClick = { if (step > 1) step-- else onBack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = IronColors.CrispWhite)
                    }
                    Text("DIET PLANNER • STEP $step/$totalSteps", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                    Spacer(Modifier.width(48.dp))
                }
                LinearProgressIndicator(
                    progress = { step / totalSteps.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = IronColors.VoltLime,
                    trackColor = IronColors.SlateSurface
                )
                if (errorMessage != null) {
                    Surface(
                        color = IronColors.CoralMuted,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, IronColors.CoralAlert.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(errorMessage, style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = onOpenApiSetup) { Text("Set API Key", color = IronColors.VoltLime) }
                                TextButton(onClick = onGenerateOffline) { Text("Use Offline Mode", color = IronColors.CrispWhite) }
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                when (step) {
                    1 -> {
                        item {
                            Text("Body Metrics & Activity", style = MaterialTheme.typography.headlineMedium)
                            Text("Used to calculate your exact BMR, TDEE, and daily calorie requirement.", style = MaterialTheme.typography.bodyMedium)
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                DietNumberBox("Age", ageText, {
                                    val d = it.filter { c -> c.isDigit() }.take(2)
                                    ageText = d
                                    d.toIntOrNull()?.takeIf { v -> v in 13..95 }?.let { v -> onUpdate { cur -> cur.copy(age = v) } }
                                }, Modifier.weight(1f))
                                DietNumberBox("Ht (cm)", heightText, {
                                    val d = it.filter { c -> c.isDigit() }.take(3)
                                    heightText = d
                                    d.toIntOrNull()?.takeIf { v -> v in 120..230 }?.let { v -> onUpdate { cur -> cur.copy(heightCm = v) } }
                                }, Modifier.weight(1f))
                                DietNumberBox("Wt (kg)", weightText, {
                                    val d = it.filter { c -> c.isDigit() }.take(3)
                                    weightText = d
                                    d.toIntOrNull()?.takeIf { v -> v in 35..220 }?.let { v -> onUpdate { cur -> cur.copy(weightKg = v) } }
                                }, Modifier.weight(1f))
                            }
                        }
                        item {
                            Text("Gender", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Gender.entries.forEach { g ->
                                    DietChip(g.label, input.gender == g) { onUpdate { it.copy(gender = g) } }
                                }
                            }
                        }
                        item {
                            Text("Daily Activity Level", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ActivityMultiplier.entries.forEach { act ->
                                    DietOptionCard(act.label, act.subtitle, input.activityLevel == act) {
                                        onUpdate { it.copy(activityLevel = act) }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            Text("Calorie Goal & Target Preview", style = MaterialTheme.typography.headlineMedium)
                            Text("Choose your nutrition goal to see live calorie & macro requirements.", style = MaterialTheme.typography.bodyMedium)
                        }
                        item {
                            Surface(
                                color = IronColors.VoltMuted,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, IronColors.VoltLime),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("ESTIMATED DAILY TARGET", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                                    Text("${previewTargets.targetCalories} kcal / day", style = MaterialTheme.typography.headlineMedium)
                                    Text(
                                        "BMR: ${previewTargets.bmr} • TDEE: ${previewTargets.tdee} • P: ${previewTargets.proteinGrams}g • C: ${previewTargets.carbsGrams}g • F: ${previewTargets.fatGrams}g",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IronColors.CrispWhite
                                    )
                                }
                            }
                        }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                DietGoal.entries.forEach { goal ->
                                    DietOptionCard(goal.label, goal.tagline, input.dietGoal == goal) {
                                        onUpdate { it.copy(dietGoal = goal) }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        item {
                            Text("Food Preferences & Lifestyle", style = MaterialTheme.typography.headlineMedium)
                            Text("Customizes meals so the plan is realistic to cook and stick to.", style = MaterialTheme.typography.bodyMedium)
                        }
                        item {
                            Text("Dietary Type", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Non-Vegetarian", "Vegetarian", "Eggetarian", "Vegan", "High-Protein Keto").forEach { d ->
                                    DietChip(d, input.dietType == d) { onUpdate { it.copy(dietType = d) } }
                                }
                            }
                        }
                        item {
                            Text("Cuisine Style", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Indian Home-Style", "South Indian", "North Indian", "Global / Western", "Quick Student Meals").forEach { c ->
                                    DietChip(c, input.cuisineStyle == c) { onUpdate { it.copy(cuisineStyle = c) } }
                                }
                            }
                        }
                        item {
                            Text("Meals Per Day: ${input.mealsPerDay}", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(3, 4, 5, 6).forEach { m ->
                                    DietChip("$m Meals", input.mealsPerDay == m) { onUpdate { it.copy(mealsPerDay = m) } }
                                }
                            }
                        }
                        item {
                            Text("Budget Level", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Budget-Friendly", "Moderate", "Flexible").forEach { b ->
                                    DietChip(b, input.budgetLevel == b) { onUpdate { it.copy(budgetLevel = b) } }
                                }
                            }
                        }
                        item {
                            DietTextBox("Allergies / Disliked Foods (Optional)", input.allergiesOrDislikes, "e.g., Lactose intolerant, no mushrooms") { v ->
                                onUpdate { it.copy(allergiesOrDislikes = v) }
                            }
                            Spacer(Modifier.height(10.dp))
                            DietTextBox("Health Conditions (Optional)", input.healthConditions, "e.g., Diabetes, thyroid, acid reflux") { v ->
                                onUpdate { it.copy(healthConditions = v) }
                            }
                            Spacer(Modifier.height(10.dp))
                            DietTextBox("Supplements Used (Optional)", input.supplements, "e.g., Whey protein, creatine, multivitamin") { v ->
                                onUpdate { it.copy(supplements = v) }
                            }
                        }
                    }
                }
            }

            Surface(color = IronColors.Graphite, border = BorderStroke(1.dp, IronColors.Hairline)) {
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Button(
                        enabled = !isGenerating,
                        onClick = { if (step < totalSteps) step++ else onGenerateWithGemini() },
                        colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(if (step < totalSteps) "CONTINUE" else "GENERATE DIET PLAN", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (isGenerating) {
            Box(
                modifier = Modifier.fillMaxSize().background(IronColors.Obsidian.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, IronColors.VoltLime)) {
                    Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = IronColors.VoltLime)
                        Text("Crafting Your Diet Plan...", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun DietNumberBox(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = IronColors.VoltLime,
            unfocusedBorderColor = IronColors.Hairline,
            focusedLabelColor = IronColors.VoltLime,
            unfocusedLabelColor = IronColors.SteelGray,
            focusedTextColor = IronColors.CrispWhite,
            unfocusedTextColor = IronColors.CrispWhite
        ),
        modifier = modifier
    )
}

@Composable
private fun DietTextBox(label: String, value: String, placeholder: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = IronColors.SteelGray) },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = IronColors.VoltLime,
            unfocusedBorderColor = IronColors.Hairline,
            focusedLabelColor = IronColors.VoltLime,
            unfocusedLabelColor = IronColors.SteelGray,
            focusedTextColor = IronColors.CrispWhite,
            unfocusedTextColor = IronColors.CrispWhite
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun DietChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) IronColors.VoltMuted else IronColors.Graphite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (selected) IronColors.VoltLime else IronColors.Hairline),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) IronColors.VoltLime else IronColors.CrispWhite,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun DietOptionCard(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) IronColors.VoltMuted else IronColors.Graphite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (selected) IronColors.VoltLime else IronColors.Hairline),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = if (selected) IronColors.VoltLime else IronColors.CrispWhite)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
