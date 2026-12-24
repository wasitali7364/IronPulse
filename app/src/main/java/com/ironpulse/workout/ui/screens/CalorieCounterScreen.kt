package com.ironpulse.workout.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.ironpulse.workout.model.DietPlan
import com.ironpulse.workout.model.MealLogEntry
import com.ironpulse.workout.ui.theme.IronColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CalorieCounterScreen(
    userName: String,
    dietPlan: DietPlan?,
    mealLogs: List<MealLogEntry>,
    isAnalyzingMeal: Boolean,
    analyzedPreview: MealLogEntry?,
    analysisError: String?,
    onAnalyzePhoto: (Uri) -> Unit,
    onConfirmAnalyzedMeal: () -> Unit,
    onDismissAnalyzedMeal: () -> Unit,
    onAddManualMeal: (String, Int, Int, Int, Int) -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    val context = LocalContext.current
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val todayMeals = remember(mealLogs, todayKey) { mealLogs.filter { it.dateKey == todayKey } }

    val targetCal = dietPlan?.targets?.targetCalories ?: 2200
    val targetPro = dietPlan?.targets?.proteinGrams ?: 140
    val targetCarb = dietPlan?.targets?.carbsGrams ?: 240
    val targetFat = dietPlan?.targets?.fatGrams ?: 65

    val eatenCal = todayMeals.sumOf { it.calories }
    val eatenPro = todayMeals.sumOf { it.proteinGrams }
    val eatenCarb = todayMeals.sumOf { it.carbsGrams }
    val eatenFat = todayMeals.sumOf { it.fatGrams }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showManualDialog by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            pendingCameraUri?.let(onAnalyzePhoto)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let(onAnalyzePhoto)
    }

    fun launchCamera() {
        val dir = File(context.cacheDir, "meal_photos").apply { mkdirs() }
        val photoFile = File(dir, "meal_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
        pendingCameraUri = uri
        cameraLauncher.launch(uri)
    }

    if (showManualDialog) {
        var title by remember { mutableStateOf("") }
        var cal by remember { mutableStateOf("") }
        var pro by remember { mutableStateOf("") }
        var carb by remember { mutableStateOf("") }
        var fat by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            containerColor = IronColors.Graphite,
            title = { Text("Add Meal Manually", color = IronColors.CrispWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title, onValueChange = { title = it }, label = { Text("Meal Name") }, singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cal, onValueChange = { cal = it.filter { c -> c.isDigit() } }, label = { Text("kcal") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite)
                        )
                        OutlinedTextField(
                            value = pro, onValueChange = { pro = it.filter { c -> c.isDigit() } }, label = { Text("Pro(g)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = carb, onValueChange = { carb = it.filter { c -> c.isDigit() } }, label = { Text("Carb(g)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite)
                        )
                        OutlinedTextField(
                            value = fat, onValueChange = { fat = it.filter { c -> c.isDigit() } }, label = { Text("Fat(g)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAddManualMeal(title, cal.toIntOrNull() ?: 0, pro.toIntOrNull() ?: 0, carb.toIntOrNull() ?: 0, fat.toIntOrNull() ?: 0)
                    showManualDialog = false
                }) { Text("Add", color = IronColors.VoltLime) }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text("Cancel", color = IronColors.CrispWhite) }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(IronColors.Obsidian)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("CALORIE COUNTER • ${userName.uppercase()}", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                Text("Today's Nutrition", style = MaterialTheme.typography.headlineMedium)
            }

            // Daily Calories & Macros Summary Card
            item {
                val calProgress = (eatenCal / targetCal.toFloat()).coerceIn(0f, 1f)
                val remaining = (targetCal - eatenCal).coerceAtLeast(0)
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                            Column {
                                Text("$eatenCal / $targetCal kcal", style = MaterialTheme.typography.headlineMedium, color = IronColors.VoltLime)
                                Text("$remaining kcal remaining", style = MaterialTheme.typography.bodyMedium)
                            }
                            if (dietPlan == null) {
                                Text("Default target", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { calProgress },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = IronColors.VoltLime,
                            trackColor = IronColors.SlateSurface
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MacroMiniBar("Protein", eatenPro, targetPro, Modifier.weight(1f))
                            MacroMiniBar("Carbs", eatenCarb, targetCarb, Modifier.weight(1f))
                            MacroMiniBar("Fat", eatenFat, targetFat, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Snap a Meal Actions
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { launchCamera() },
                        colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("SNAP MEAL", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        border = BorderStroke(1.dp, IronColors.VoltLime),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, null, tint = IronColors.VoltLime, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("GALLERY", color = IronColors.VoltLime, style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showManualDialog = true },
                    border = BorderStroke(1.dp, IronColors.Hairline),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Icon(Icons.Rounded.Add, null, tint = IronColors.CrispWhite, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("LOG MANUALLY", color = IronColors.CrispWhite, style = MaterialTheme.typography.labelLarge)
                }
            }

            if (analysisError != null) {
                item {
                    Surface(color = IronColors.CoralMuted, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, IronColors.CoralAlert), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(analysisError, style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite, modifier = Modifier.weight(1f))
                            IconButton(onClick = onDismissAnalyzedMeal) {
                                Icon(Icons.Rounded.Close, null, tint = IronColors.CoralAlert)
                            }
                        }
                    }
                }
            }

            // Analyzed Meal Preview Card (Detailed Nutrient Breakdown!)
            if (analyzedPreview != null) {
                item {
                    Surface(color = IronColors.VoltMuted, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, IronColors.VoltLime), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("AI MEAL BREAKDOWN", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                            Text(analyzedPreview.mealTitle, style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${analyzedPreview.calories} kcal • P: ${analyzedPreview.proteinGrams}g • C: ${analyzedPreview.carbsGrams}g • F: ${analyzedPreview.fatGrams}g",
                                style = MaterialTheme.typography.titleMedium,
                                color = IronColors.VoltLime
                            )
                            Text(
                                "Fiber: ${analyzedPreview.fiberGrams}g • Sugar: ${analyzedPreview.sugarGrams}g • Sodium: ${analyzedPreview.sodiumMg}mg",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IronColors.CrispWhite
                            )
                            if (analyzedPreview.micronutrients.isNotBlank()) {
                                Text("Micronutrients: ${analyzedPreview.micronutrients}", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite)
                            }
                            if (analyzedPreview.items.isNotEmpty()) {
                                Text("Detected Items:", style = MaterialTheme.typography.titleMedium)
                                analyzedPreview.items.forEach { item ->
                                    Text(
                                        "• ${item.name} (${item.portion}): ${item.calories} kcal (P:${item.proteinGrams}g C:${item.carbsGrams}g F:${item.fatGrams}g)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IronColors.CrispWhite
                                    )
                                }
                            }
                            if (analyzedPreview.coachNote.isNotBlank()) {
                                Text("Coach Note: ${analyzedPreview.coachNote}", style = MaterialTheme.typography.bodyMedium, color = IronColors.Emerald)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onConfirmAnalyzedMeal,
                                    colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text("ADD TO LOG", style = MaterialTheme.typography.labelLarge) }
                                OutlinedButton(
                                    onClick = onDismissAnalyzedMeal,
                                    border = BorderStroke(1.dp, IronColors.Hairline),
                                    shape = RoundedCornerShape(12.dp)
                                ) { Text("Discard", color = IronColors.CrispWhite) }
                            }
                        }
                    }
                }
            }

            item {
                Text("TODAY'S LOGGED MEALS (${todayMeals.size})", style = MaterialTheme.typography.labelLarge, color = IronColors.SteelGray)
            }

            if (todayMeals.isEmpty()) {
                item {
                    Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("No meals logged today", style = MaterialTheme.typography.titleMedium)
                            Text("Snap a photo of your plate or log manually to track your daily calories and macros.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                items(todayMeals, key = { it.id }) { meal ->
                    LoggedMealCard(meal = meal, onDelete = { onDeleteMeal(meal.id) })
                }
            }
        }

        if (isAnalyzingMeal) {
            Box(
                modifier = Modifier.fillMaxSize().background(IronColors.Obsidian.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, IronColors.VoltLime)) {
                    Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = IronColors.VoltLime)
                        Text("Analyzing Meal Photo...", style = MaterialTheme.typography.titleMedium)
                        Text("Gemini Vision is estimating portions, macros & micronutrients.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroMiniBar(label: String, eaten: Int, target: Int, modifier: Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("$label: ${eaten}/${target}g", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite, maxLines = 1)
        LinearProgressIndicator(
            progress = { (eaten / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp),
            color = IronColors.Emerald,
            trackColor = IronColors.SlateSurface
        )
    }
}

@Composable
private fun LoggedMealCard(meal: MealLogEntry, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Surface(
        color = IronColors.Graphite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, IronColors.Hairline),
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(meal.mealTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${meal.calories} kcal • P:${meal.proteinGrams}g C:${meal.carbsGrams}g F:${meal.fatGrams}g", style = MaterialTheme.typography.bodyMedium, color = IronColors.VoltLime)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = IronColors.CoralAlert)
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (meal.fiberGrams > 0 || meal.sugarGrams > 0 || meal.sodiumMg > 0) {
                        Text("Fiber: ${meal.fiberGrams}g • Sugar: ${meal.sugarGrams}g • Sodium: ${meal.sodiumMg}mg", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (meal.micronutrients.isNotBlank()) {
                        Text("Micronutrients: ${meal.micronutrients}", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite)
                    }
                    meal.items.forEach { item ->
                        Text("• ${item.name} (${item.portion}): ${item.calories} kcal", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (meal.coachNote.isNotBlank()) {
                        Text("Coach: ${meal.coachNote}", style = MaterialTheme.typography.bodyMedium, color = IronColors.Emerald)
                    }
                }
            }
        }
    }
}
