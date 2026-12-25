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
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.ironpulse.workout.model.DietPlan
import com.ironpulse.workout.model.FoodSearchResult
import com.ironpulse.workout.model.MealLogEntry
import com.ironpulse.workout.ui.theme.IronColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CalorieCounterScreen(
    userName: String,
    dietPlan: DietPlan?,
    mealLogs: List<MealLogEntry>,
    isAnalyzingMeal: Boolean,
    analyzedPreview: MealLogEntry?,
    analysisError: String?,
    isSearchingFood: Boolean,
    foodSearchResults: List<FoodSearchResult>,
    onSearchFood: (String) -> Unit,
    onClearFoodSearch: () -> Unit,
    onAnalyzePhoto: (Uri, String) -> Unit,
    onConfirmAnalyzedMeal: () -> Unit,
    onDismissAnalyzedMeal: () -> Unit,
    onAddManualMeal: (String, Int, Int, Int, Int, String) -> Unit,
    onOpenProgress: () -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    val context = LocalContext.current
    var dayOffset by remember { mutableIntStateOf(0) }
    val selectedDateKey = remember(dayOffset) {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
    val selectedDateLabel = remember(dayOffset) {
        when (dayOffset) {
            0 -> "Today"
            -1 -> "Yesterday"
            else -> {
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
                SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(cal.time)
            }
        }
    }
    val todayMeals = remember(mealLogs, selectedDateKey) { mealLogs.filter { it.dateKey == selectedDateKey } }

    val targetCal = dietPlan?.targets?.targetCalories ?: 2200
    val targetPro = dietPlan?.targets?.proteinGrams ?: 140
    val targetCarb = dietPlan?.targets?.carbsGrams ?: 240
    val targetFat = dietPlan?.targets?.fatGrams ?: 65

    val eatenCal = todayMeals.sumOf { it.calories }
    val eatenPro = todayMeals.sumOf { it.proteinGrams }
    val eatenCarb = todayMeals.sumOf { it.carbsGrams }
    val eatenFat = todayMeals.sumOf { it.fatGrams }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var photoAwaitingNoteUri by remember { mutableStateOf<Uri?>(null) }
    var photoNoteText by remember { mutableStateOf("") }

    var showManualDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFoodForPortion by remember { mutableStateOf<FoodSearchResult?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && pendingCameraUri != null) {
            photoNoteText = ""
            photoAwaitingNoteUri = pendingCameraUri
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            photoNoteText = ""
            photoAwaitingNoteUri = uri
        }
    }

    fun launchCamera() {
        val dir = File(context.cacheDir, "meal_photos").apply { mkdirs() }
        val photoFile = File(dir, "meal_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
        pendingCameraUri = uri
        cameraLauncher.launch(uri)
    }

    // 3) Optional Description & Portion Dialog after Snap / Gallery
    if (photoAwaitingNoteUri != null) {
        val uriToAnalyze = photoAwaitingNoteUri!!
        AlertDialog(
            onDismissRequest = { photoAwaitingNoteUri = null },
            containerColor = IronColors.Graphite,
            title = { Text("Describe Meal (Optional)", color = IronColors.CrispWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Add a quick note about ingredients or portion size for sharper accuracy, or tap Skip.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = photoNoteText,
                        onValueChange = { photoNoteText = it },
                        placeholder = { Text("e.g., 2 rotis, 150g paneer bhurji, 1 tsp ghee", color = IronColors.SteelGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IronColors.VoltLime,
                            unfocusedBorderColor = IronColors.Hairline,
                            focusedTextColor = IronColors.CrispWhite,
                            unfocusedTextColor = IronColors.CrispWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val note = photoNoteText.trim()
                    photoAwaitingNoteUri = null
                    photoNoteText = ""
                    onAnalyzePhoto(uriToAnalyze, note)
                }) {
                    Text(if (photoNoteText.isBlank()) "Skip & Analyze" else "Analyze", color = IronColors.VoltLime)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    photoAwaitingNoteUri = null
                    photoNoteText = ""
                }) {
                    Text("Cancel", color = IronColors.CrispWhite)
                }
            }
        )
    }

    // 1) Add Meal Manually Dialog with Auto-Calculated kcal = 4P + 4C + 9F
    if (showManualDialog) {
        var title by remember { mutableStateOf("") }
        var cal by remember { mutableStateOf("") }
        var pro by remember { mutableStateOf("") }
        var carb by remember { mutableStateOf("") }
        var fat by remember { mutableStateOf("") }

        fun recalcCalories(pStr: String, cStr: String, fStr: String) {
            val p = pStr.toIntOrNull() ?: 0
            val c = cStr.toIntOrNull() ?: 0
            val f = fStr.toIntOrNull() ?: 0
            val total = p * 4 + c * 4 + f * 9
            cal = if (total > 0) total.toString() else ""
        }

        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            containerColor = IronColors.Graphite,
            title = { Text("Add Meal Manually", color = IronColors.CrispWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title, onValueChange = { title = it }, label = { Text("Meal Name") }, singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pro,
                            onValueChange = { v ->
                                pro = v.filter { c -> c.isDigit() }.take(4)
                                recalcCalories(pro, carb, fat)
                            },
                            label = { Text("Pro (g)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite)
                        )
                        OutlinedTextField(
                            value = carb,
                            onValueChange = { v ->
                                carb = v.filter { c -> c.isDigit() }.take(4)
                                recalcCalories(pro, carb, fat)
                            },
                            label = { Text("Carb (g)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = fat,
                            onValueChange = { v ->
                                fat = v.filter { c -> c.isDigit() }.take(4)
                                recalcCalories(pro, carb, fat)
                            },
                            label = { Text("Fat (g)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedTextColor = IronColors.CrispWhite, unfocusedTextColor = IronColors.CrispWhite)
                        )
                        OutlinedTextField(
                            value = cal,
                            onValueChange = { cal = it.filter { c -> c.isDigit() }.take(5) },
                            label = { Text("kcal (auto)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IronColors.VoltLime, unfocusedBorderColor = IronColors.Hairline, focusedLabelColor = IronColors.VoltLime, focusedTextColor = IronColors.VoltLime, unfocusedTextColor = IronColors.VoltLime)
                        )
                    }
                    Text("kcal auto-calculates as 4×Pro + 4×Carb + 9×Fat (editable).", style = MaterialTheme.typography.bodyMedium, fontSize = 11.5.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val p = pro.toIntOrNull() ?: 0
                    val c = carb.toIntOrNull() ?: 0
                    val f = fat.toIntOrNull() ?: 0
                    val k = cal.toIntOrNull() ?: (p * 4 + c * 4 + f * 9)
                    onAddManualMeal(title, k, p, c, f, selectedDateKey)
                    showManualDialog = false
                }) { Text("Add", color = IronColors.VoltLime) }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text("Cancel", color = IronColors.CrispWhite) }
            }
        )
    }

    // 2) Edit Portion Dialog for a searched food item
    if (selectedFoodForPortion != null) {
        val food = selectedFoodForPortion!!
        var gramsText by remember(food.id) { mutableStateOf(food.baseGrams.toString()) }
        val grams = gramsText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: food.baseGrams.toDouble()
        val ratio = grams / food.baseGrams.coerceAtLeast(1).toDouble()

        val scaledCal = (food.calories * ratio).roundToInt()
        val scaledPro = (food.proteinGrams * ratio).roundToInt()
        val scaledCarb = (food.carbsGrams * ratio).roundToInt()
        val scaledFat = (food.fatGrams * ratio).roundToInt()

        AlertDialog(
            onDismissRequest = { selectedFoodForPortion = null },
            containerColor = IronColors.Graphite,
            title = { Text(food.name, color = IronColors.CrispWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Base: ${food.baseServingLabel} (${food.baseGrams}g = ${food.calories} kcal)", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = gramsText,
                        onValueChange = { gramsText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                        label = { Text("Portion Size (grams)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IronColors.VoltLime,
                            unfocusedBorderColor = IronColors.Hairline,
                            focusedTextColor = IronColors.CrispWhite,
                            unfocusedTextColor = IronColors.CrispWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0.5, 1.0, 1.5, 2.0).forEach { mult ->
                            val targetG = (food.baseGrams * mult).roundToInt()
                            Surface(
                                color = IronColors.SlateSurface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { gramsText = targetG.toString() }
                            ) {
                                Text("${mult}x", color = IronColors.VoltLime, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                    Surface(color = IronColors.VoltMuted, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("$scaledCal kcal", style = MaterialTheme.typography.titleMedium, color = IronColors.VoltLime, fontWeight = FontWeight.Bold)
                            Text("Protein: ${scaledPro}g  •  Carbs: ${scaledCarb}g  •  Fat: ${scaledFat}g", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAddManualMeal("${food.name} (${grams.roundToInt()}g)", scaledCal, scaledPro, scaledCarb, scaledFat, selectedDateKey)
                    selectedFoodForPortion = null
                }) { Text("Add to Log", color = IronColors.VoltLime) }
            },
            dismissButton = {
                TextButton(onClick = { selectedFoodForPortion = null }) { Text("Cancel", color = IronColors.CrispWhite) }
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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("CALORIE COUNTER • ${userName.uppercase()}", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                        Text("$selectedDateLabel's Nutrition", style = MaterialTheme.typography.headlineMedium)
                    }
                    OutlinedButton(
                        onClick = onOpenProgress,
                        border = BorderStroke(1.dp, IronColors.VoltLime),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.ShowChart, null, tint = IronColors.VoltLime, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Trends", color = IronColors.VoltLime)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { dayOffset -= 1 }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day", tint = IronColors.CrispWhite)
                        }
                        Text("$selectedDateLabel ($selectedDateKey)", style = MaterialTheme.typography.titleMedium, color = IronColors.VoltLime)
                        IconButton(enabled = dayOffset < 0, onClick = { dayOffset += 1 }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Next day", tint = if (dayOffset < 0) IronColors.CrispWhite else IronColors.Hairline)
                        }
                    }
                }
            }

            // 4) Fixed Daily Calories & Macros Summary Card (2-line macro layout so Protein & Carbs never clip!)
            item {
                val calProgress = (eatenCal / targetCal.toFloat()).coerceIn(0f, 1f)
                val remaining = (targetCal - eatenCal).coerceAtLeast(0)
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                            Column {
                                Text("$eatenCal / $targetCal kcal", style = MaterialTheme.typography.headlineMedium, color = IronColors.VoltLime)
                                Text(
                                    if (eatenCal > targetCal) "${eatenCal - targetCal} kcal over target" else "$remaining kcal remaining",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (eatenCal > targetCal) IronColors.CoralAlert else IronColors.SteelGray
                                )
                            }
                            if (dietPlan == null) {
                                Text("Default target", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { calProgress },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = if (eatenCal > targetCal) IronColors.CoralAlert else IronColors.VoltLime,
                            trackColor = IronColors.SlateSurface
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MacroMiniBar("Protein", eatenPro, targetPro, Modifier.weight(1f))
                            MacroMiniBar("Carbs", eatenCarb, targetCarb, Modifier.weight(1f))
                            MacroMiniBar("Fat", eatenFat, targetFat, Modifier.weight(1f))
                        }
                    }
                }
            }

            // 2) Food Search Box (API Search + Edit Portion)
            item {
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("SEARCH FOOD & PORTION", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("e.g., paneer, chicken breast, roti", color = IronColors.SteelGray) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = IronColors.VoltLime,
                                    unfocusedBorderColor = IronColors.Hairline,
                                    focusedTextColor = IronColors.CrispWhite,
                                    unfocusedTextColor = IronColors.CrispWhite
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                enabled = searchQuery.isNotBlank() && !isSearchingFood,
                                onClick = { onSearchFood(searchQuery) },
                                colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier.height(54.dp)
                            ) {
                                if (isSearchingFood) {
                                    CircularProgressIndicator(color = IronColors.Obsidian, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                } else {
                                    Icon(Icons.Rounded.Search, contentDescription = "Search")
                                }
                            }
                        }

                        if (foodSearchResults.isNotEmpty()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Tap a food to set portion:", style = MaterialTheme.typography.bodyMedium)
                                Text("Clear", style = MaterialTheme.typography.bodyMedium, color = IronColors.CoralAlert, modifier = Modifier.clickable { onClearFoodSearch() })
                            }
                            foodSearchResults.forEach { item ->
                                Surface(
                                    color = IronColors.SlateSurface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().clickable { selectedFoodForPortion = item }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "${item.baseServingLabel} • ${item.calories} kcal • P:${item.proteinGrams}g C:${item.carbsGrams}g F:${item.fatGrams}g",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = IronColors.VoltLime
                                            )
                                        }
                                        Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Edit portion", tint = IronColors.VoltLime)
                                    }
                                }
                            }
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

            // Analyzed Meal Preview Card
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
                Text("LOGGED MEALS (${todayMeals.size})", style = MaterialTheme.typography.labelLarge, color = IronColors.SteelGray)
            }

            if (todayMeals.isEmpty()) {
                item {
                    Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("No meals logged today", style = MaterialTheme.typography.titleMedium)
                            Text("Search a food, snap a photo, or log manually to track your daily calories and macros.", style = MaterialTheme.typography.bodyMedium)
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
    val over = eaten > target
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 12.sp,
            color = IronColors.SteelGray,
            maxLines = 1
        )
        Text(
            text = "${eaten}/${target}g",
            style = MaterialTheme.typography.titleMedium,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (over) IronColors.CoralAlert else IronColors.CrispWhite,
            maxLines = 1
        )
        LinearProgressIndicator(
            progress = { (eaten / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp),
            color = if (over) IronColors.CoralAlert else IronColors.Emerald,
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
