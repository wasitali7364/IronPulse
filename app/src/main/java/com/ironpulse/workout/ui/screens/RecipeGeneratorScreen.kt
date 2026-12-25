package com.ironpulse.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.model.GeneratedRecipe
import com.ironpulse.workout.model.RecipeRequestInput
import com.ironpulse.workout.ui.theme.IronColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeGeneratorScreen(
    input: RecipeRequestInput,
    activeRecipe: GeneratedRecipe?,
    savedRecipes: List<GeneratedRecipe>,
    isGenerating: Boolean,
    errorMessage: String?,
    onUpdateInput: ((RecipeRequestInput) -> RecipeRequestInput) -> Unit,
    onGenerateWithGemini: () -> Unit,
    onGenerateOffline: () -> Unit,
    onSaveRecipe: (GeneratedRecipe) -> Unit,
    onDeleteRecipe: (String) -> Unit,
    onLogRecipeToCalories: (GeneratedRecipe) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Create, 1 = Saved
    var calText by remember(input.targetCalories) { mutableStateOf(input.targetCalories.toString()) }
    var proText by remember(input.targetProteinGrams) { mutableStateOf(input.targetProteinGrams.toString()) }
    var loggedBanner by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(IronColors.Obsidian)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = IronColors.CrispWhite)
                    }
                    Column {
                        Text("HEALTHY RECIPE GENERATOR", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                        Text("Macro-Matched Recipes", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RecipeTabPill("Create Recipe", selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
                    RecipeTabPill("Saved (${savedRecipes.size})", selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
                }
            }

            if (loggedBanner != null) {
                item {
                    Surface(color = IronColors.VoltMuted, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, IronColors.VoltLime), modifier = Modifier.fillMaxWidth().clickable { loggedBanner = null }) {
                        Text(loggedBanner!!, style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            if (selectedTab == 0) {
                if (errorMessage != null) {
                    item {
                        Surface(color = IronColors.CoralMuted, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, IronColors.CoralAlert), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(errorMessage, style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite)
                                TextButton(onClick = onGenerateOffline) { Text("Use Offline Recipe", color = IronColors.VoltLime) }
                            }
                        }
                    }
                }

                // Recipe Questionnaire
                item {
                    Surface(color = IronColors.Graphite, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Meal Type", style = MaterialTheme.typography.titleMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Breakfast", "Lunch / Dinner", "Post-Workout Snack", "Healthy Sweet Craving").forEach { m ->
                                    RecipeChip(m, input.mealType == m) { onUpdateInput { it.copy(mealType = m) } }
                                }
                            }

                            Text("Diet Type", style = MaterialTheme.typography.titleMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Non-Vegetarian", "Vegetarian", "Eggetarian", "Vegan").forEach { d ->
                                    RecipeChip(d, input.dietType == d) { onUpdateInput { it.copy(dietType = d) } }
                                }
                            }

                            Text("Cuisine Style", style = MaterialTheme.typography.titleMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Indian Home-Style", "Quick Bowl / Salad", "High-Protein Wrap", "Continental").forEach { c ->
                                    RecipeChip(c, input.cuisine == c) { onUpdateInput { it.copy(cuisine = c) } }
                                }
                            }

                            Text("Max Cooking Time: ${input.maxCookMinutes} min", style = MaterialTheme.typography.titleMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(10, 20, 30, 45).forEach { mins ->
                                    RecipeChip("$mins min", input.maxCookMinutes == mins) { onUpdateInput { it.copy(maxCookMinutes = mins) } }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = calText,
                                    onValueChange = { txt ->
                                        val d = txt.filter { it.isDigit() }.take(4)
                                        calText = d
                                        d.toIntOrNull()?.takeIf { it in 100..2000 }?.let { v -> onUpdateInput { it.copy(targetCalories = v) } }
                                    },
                                    label = { Text("Target kcal", maxLines = 1) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = proText,
                                    onValueChange = { txt ->
                                        val d = txt.filter { it.isDigit() }.take(3)
                                        proText = d
                                        d.toIntOrNull()?.takeIf { it in 5..150 }?.let { v -> onUpdateInput { it.copy(targetProteinGrams = v) } }
                                    },
                                    label = { Text("Protein (g)", maxLines = 1) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = input.availableIngredients,
                                onValueChange = { v -> onUpdateInput { it.copy(availableIngredients = v) } },
                                label = { Text("Ingredients you have (optional)") },
                                placeholder = { Text("e.g., paneer, oats, eggs, spinach", color = IronColors.SteelGray) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = input.avoidIngredients,
                                onValueChange = { v -> onUpdateInput { it.copy(avoidIngredients = v) } },
                                label = { Text("Avoid / Allergies (optional)") },
                                placeholder = { Text("e.g., dairy, peanuts, sugar", color = IronColors.SteelGray) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                enabled = !isGenerating,
                                onClick = onGenerateWithGemini,
                                colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("GENERATE HEALTHY RECIPE", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                // Generated Recipe Output Card
                if (activeRecipe != null) {
                    item {
                        RecipeResultCard(
                            recipe = activeRecipe,
                            isSaved = savedRecipes.any { it.id == activeRecipe.id },
                            onSave = {
                                onSaveRecipe(activeRecipe)
                                loggedBanner = "Saved '${activeRecipe.title}' to your recipes!"
                            },
                            onLogCalories = {
                                onLogRecipeToCalories(activeRecipe)
                                loggedBanner = "Logged '${activeRecipe.title}' (${activeRecipe.caloriesPerServing} kcal) to Today's Calories!"
                            },
                            onDelete = null
                        )
                    }
                }
            } else {
                if (savedRecipes.isEmpty()) {
                    item {
                        Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                            Text("No saved recipes yet. Generate a recipe and tap Save to keep it here.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(20.dp))
                        }
                    }
                } else {
                    items(savedRecipes, key = { it.id }) { recipe ->
                        RecipeResultCard(
                            recipe = recipe,
                            isSaved = true,
                            onSave = null,
                            onLogCalories = {
                                onLogRecipeToCalories(recipe)
                                loggedBanner = "Logged '${recipe.title}' (${recipe.caloriesPerServing} kcal) to Today's Calories!"
                            },
                            onDelete = { onDeleteRecipe(recipe.id) }
                        )
                    }
                }
            }
        }

        if (isGenerating) {
            Box(modifier = Modifier.fillMaxSize().background(IronColors.Obsidian.copy(alpha = 0.85f)), contentAlignment = Alignment.Center) {
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, IronColors.VoltLime)) {
                    Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = IronColors.VoltLime)
                        Text("Creating Healthy Recipe...", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeResultCard(
    recipe: GeneratedRecipe,
    isSaved: Boolean,
    onSave: (() -> Unit)?,
    onLogCalories: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Surface(color = IronColors.Graphite, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, IronColors.VoltLime.copy(alpha = 0.6f)), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(recipe.title, style = MaterialTheme.typography.titleLarge, color = IronColors.VoltLime)
                    Text("${recipe.prepTime} • ${recipe.servings} serving(s)", style = MaterialTheme.typography.bodyMedium)
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = IronColors.CoralAlert)
                    }
                }
            }

            Surface(color = IronColors.VoltMuted, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "${recipe.caloriesPerServing} kcal  •  P: ${recipe.proteinGrams}g  •  C: ${recipe.carbsGrams}g  •  F: ${recipe.fatGrams}g  •  Fiber: ${recipe.fiberGrams}g",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IronColors.CrispWhite,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }

            if (recipe.whyItFitsGoal.isNotBlank()) {
                Text(recipe.whyItFitsGoal, style = MaterialTheme.typography.bodyMedium, color = IronColors.Emerald)
            }

            Text("Ingredients", style = MaterialTheme.typography.titleMedium)
            recipe.ingredients.forEach { ing -> Text("• $ing", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite) }

            Text("Instructions", style = MaterialTheme.typography.titleMedium)
            recipe.steps.forEachIndexed { idx, step -> Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite) }

            if (recipe.chefTips.isNotEmpty()) {
                Text("Tips", style = MaterialTheme.typography.titleMedium)
                recipe.chefTips.forEach { tip -> Text("• $tip", style = MaterialTheme.typography.bodyMedium) }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onLogCalories,
                    colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) { Text("LOG TO CALORIES", style = MaterialTheme.typography.labelLarge) }
                if (onSave != null && !isSaved) {
                    OutlinedButton(
                        onClick = onSave,
                        border = BorderStroke(1.dp, IronColors.VoltLime),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Save", color = IronColors.VoltLime) }
                }
            }
        }
    }
}

@Composable
private fun RecipeTabPill(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        color = if (selected) IronColors.VoltLime else IronColors.Graphite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (selected) IronColors.VoltLime else IronColors.Hairline),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelLarge, color = if (selected) IronColors.Obsidian else IronColors.CrispWhite)
        }
    }
}

@Composable
private fun RecipeChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) IronColors.VoltMuted else IronColors.SlateSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) IronColors.VoltLime else IronColors.Hairline),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) IronColors.VoltLime else IronColors.CrispWhite,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
