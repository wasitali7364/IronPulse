package com.ironpulse.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.model.BodyWeightEntry
import com.ironpulse.workout.model.ExercisePR
import com.ironpulse.workout.model.MealLogEntry
import com.ironpulse.workout.model.WorkoutSessionRecord
import com.ironpulse.workout.ui.theme.IronColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    userName: String,
    weightEntries: List<BodyWeightEntry>,
    workoutSessions: List<WorkoutSessionRecord>,
    exercisePRs: List<ExercisePR>,
    mealLogs: List<MealLogEntry>,
    onAddWeight: (Double, String) -> Unit,
    onDeleteWeight: (String) -> Unit,
    onBack: () -> Unit
) {
    var showWeightDialog by remember { mutableStateOf(false) }

    // 7-day nutrition stats
    val last7Keys = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        (0..6).map { offset ->
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -offset)
            fmt.format(c.time)
        }.toSet()
    }
    val recentByDay = remember(mealLogs, last7Keys) {
        mealLogs.filter { it.dateKey in last7Keys }.groupBy { it.dateKey }
    }
    val trackedDays = recentByDay.size
    val avgCalories = if (trackedDays > 0) recentByDay.values.sumOf { d -> d.sumOf { it.calories } } / trackedDays else 0
    val avgProtein = if (trackedDays > 0) recentByDay.values.sumOf { d -> d.sumOf { it.proteinGrams } } / trackedDays else 0

    if (showWeightDialog) {
        var wText by remember { mutableStateOf(weightEntries.firstOrNull()?.weightKg?.toString() ?: "") }
        var noteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            containerColor = IronColors.Graphite,
            title = { Text("Log Body Weight", color = IronColors.CrispWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = wText,
                        onValueChange = { wText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                        label = { Text("Weight (kg)") },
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
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Note (optional)") },
                        placeholder = { Text("e.g., Morning fasted", color = IronColors.SteelGray) },
                        singleLine = true,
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
                TextButton(
                    enabled = (wText.toDoubleOrNull() ?: 0.0) > 20.0,
                    onClick = {
                        wText.toDoubleOrNull()?.let { onAddWeight(it, noteText) }
                        showWeightDialog = false
                    }
                ) { Text("Save", color = IronColors.VoltLime) }
            },
            dismissButton = {
                TextButton(onClick = { showWeightDialog = false }) { Text("Cancel", color = IronColors.CrispWhite) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(IronColors.Obsidian).padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = IronColors.CrispWhite)
                }
                Column {
                    Text("PROGRESS & HISTORY • ${userName.uppercase()}", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                    Text("Body Weight & Trends", style = MaterialTheme.typography.headlineMedium)
                }
            }
        }

        // 7-Day Nutrition Averages Card
        item {
            Surface(color = IronColors.Graphite, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("7-DAY NUTRITION AVERAGE", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatTile("Avg Calories", if (trackedDays > 0) "$avgCalories kcal" else "—")
                        StatTile("Avg Protein", if (trackedDays > 0) "${avgProtein}g" else "—")
                        StatTile("Days Logged", "$trackedDays / 7")
                    }
                }
            }
        }

        // Body Weight Trend Card
        item {
            val latest = weightEntries.firstOrNull()?.weightKg
            val earliest = weightEntries.lastOrNull()?.weightKg
            val delta = if (latest != null && earliest != null && weightEntries.size >= 2) {
                ((latest - earliest) * 10.0).roundToInt() / 10.0
            } else null

            Surface(color = IronColors.Graphite, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("BODY WEIGHT TREND", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                            Text(
                                text = if (latest != null) "$latest kg" else "Not logged yet",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            if (delta != null) {
                                val sign = if (delta > 0) "+" else ""
                                Text(
                                    text = "$sign$delta kg overall change",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (delta <= 0) IronColors.Emerald else IronColors.VoltLime
                                )
                            }
                        }
                        Button(
                            onClick = { showWeightDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("LOG", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (weightEntries.size >= 2) {
                        WeightSparkline(entries = weightEntries.take(12).reversed())
                    }

                    weightEntries.take(5).forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${entry.weightKg} kg  •  ${entry.dateKey}", style = MaterialTheme.typography.bodyLarge)
                                if (entry.note.isNotBlank()) Text(entry.note, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { onDeleteWeight(entry.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = IronColors.CoralAlert, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Strength PRs Card
        item {
            Text("STRENGTH PERSONAL RECORDS (${exercisePRs.size})", style = MaterialTheme.typography.labelLarge, color = IronColors.SteelGray)
        }
        if (exercisePRs.isEmpty()) {
            item {
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Finish a session in Active Workout Mode with weights & reps logged to automatically track your PRs and estimated 1RM.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(exercisePRs.take(10), key = { it.exerciseName }) { pr ->
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pr.exerciseName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Best: ${pr.bestWeightKg} kg × ${pr.bestReps} reps (${pr.dateKey})", style = MaterialTheme.typography.bodyMedium)
                        }
                        Surface(color = IronColors.VoltMuted, shape = RoundedCornerShape(8.dp)) {
                            Text("1RM ${pr.estimated1RmKg}kg", color = IronColors.VoltLime, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }
        }

        // Completed Workout History
        item {
            Text("WORKOUT HISTORY (${workoutSessions.size} SESSIONS)", style = MaterialTheme.typography.labelLarge, color = IronColors.SteelGray)
        }
        if (workoutSessions.isEmpty()) {
            item {
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "No completed workouts recorded yet. Start any training day and tap Finish & Save Logs.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(workoutSessions.take(15), key = { it.id }) { s ->
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.dayTitle, style = MaterialTheme.typography.titleMedium)
                            Text("${s.dateKey} • ${s.totalSets} sets", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (s.totalVolumeKg > 0) {
                            Text("${s.totalVolumeKg.roundToInt()} kg vol", style = MaterialTheme.typography.bodyMedium, color = IronColors.Emerald, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = IronColors.VoltLime, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun WeightSparkline(entries: List<BodyWeightEntry>) {
    val minW = entries.minOf { it.weightKg }
    val maxW = entries.maxOf { it.weightKg }
    val range = (maxW - minW).coerceAtLeast(1.0)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .background(IronColors.SlateSurface, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        val stepX = if (entries.size > 1) size.width / (entries.size - 1) else 0f
        val path = Path()
        entries.forEachIndexed { idx, e ->
            val x = idx * stepX
            val normalizedY = ((e.weightKg - minW) / range).toFloat()
            val y = size.height - (normalizedY * size.height)
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(color = IronColors.VoltLime, radius = 6f, center = Offset(x, y))
        }
        drawPath(path = path, color = IronColors.VoltLime, style = Stroke(width = 4f, cap = StrokeCap.Round))
    }
}
