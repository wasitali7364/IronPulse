package com.ironpulse.workout.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.model.SetLogEntry
import com.ironpulse.workout.model.TrainingDay
import com.ironpulse.workout.ui.theme.IronColors
import kotlinx.coroutines.delay

@Composable
fun ActiveWorkoutScreen(
    day: TrainingDay,
    getLastLogs: (String) -> List<SetLogEntry>,
    onSwapExercise: (Int) -> Unit,
    onOpenCalculator: () -> Unit,
    onFinishWorkout: (Map<String, List<SetLogEntry>>) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    // Build editable set logs keyed by exercise index
    val logsState = remember(day) {
        mutableStateMapOf<String, List<SetLogEntry>>().apply {
            day.exercises.forEach { ex ->
                val count = Regex("\\d+").find(ex.sets)?.value?.toIntOrNull()?.coerceIn(1, 10) ?: 3
                val previous = getLastLogs(ex.name)
                val initial = List(count) { idx ->
                    val prev = previous.getOrNull(idx)
                    SetLogEntry(weightKg = prev?.weightKg.orEmpty(), reps = prev?.reps.orEmpty(), completed = false)
                }
                put(ex.name, initial)
            }
        }
    }

    var restSecondsRemaining by remember { mutableIntStateOf(0) }
    var isTimerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isTimerRunning, restSecondsRemaining) {
        if (isTimerRunning && restSecondsRemaining > 0) {
            delay(1000L)
            restSecondsRemaining -= 1
            if (restSecondsRemaining == 0) {
                isTimerRunning = false
                vibratePhone(context)
            }
        }
    }

    fun startRest(restText: String) {
        val parsed = Regex("\\d+").find(restText)?.value?.toIntOrNull()?.coerceIn(30, 300) ?: 90
        restSecondsRemaining = parsed
        isTimerRunning = true
    }

    val totalSets = logsState.values.sumOf { it.size }.coerceAtLeast(1)
    val completedSets = logsState.values.sumOf { list -> list.count { it.completed } }

    Column(modifier = Modifier.fillMaxSize().background(IronColors.Obsidian)) {
        // Top Bar
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = IronColors.CrispWhite)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("ACTIVE WORKOUT", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                    Text(day.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                }
                IconButton(onClick = onOpenCalculator) {
                    Icon(Icons.Rounded.Calculate, contentDescription = "Calculator", tint = IronColors.VoltLime)
                }
            }
            LinearProgressIndicator(
                progress = { completedSets / totalSets.toFloat() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).height(6.dp),
                color = IronColors.VoltLime,
                trackColor = IronColors.SlateSurface
            )
            Text(
                text = "$completedSets / $totalSets sets completed",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Rest Timer Bar
        if (restSecondsRemaining > 0 || isTimerRunning) {
            Surface(
                color = IronColors.VoltMuted,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, IronColors.VoltLime),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = IronColors.VoltLime)
                        Text(
                            text = "Rest: ${restSecondsRemaining / 60}:${"%02d".format(restSecondsRemaining % 60)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = IronColors.VoltLime
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { restSecondsRemaining += 15 }) {
                            Text("+15s", color = IronColors.CrispWhite)
                        }
                        TextButton(onClick = {
                            restSecondsRemaining = 0
                            isTimerRunning = false
                        }) {
                            Text("Skip", color = IronColors.CoralAlert)
                        }
                    }
                }
            }
        }

        // Exercise Cards with Set Checkboxes + Logger
        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp)
        ) {
            itemsIndexed(day.exercises, key = { i, e -> "${e.name}_$i" }) { exIdx, ex ->
                val setsList = logsState[ex.name].orEmpty()
                val lastLogs = remember(ex.name) { getLastLogs(ex.name) }

                Surface(
                    color = IronColors.Graphite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, IronColors.Hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Target: ${ex.sets} × ${ex.reps}  •  Rest ${ex.rest}", style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { onSwapExercise(exIdx) }) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap", tint = IronColors.VoltLime)
                            }
                        }

                        setsList.forEachIndexed { setIdx, entry ->
                            val prev = lastLogs.getOrNull(setIdx)
                            val prevHint = if (prev != null && prev.weightKg.isNotBlank()) "${prev.weightKg}kg×${prev.reps}" else "—"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("S${setIdx + 1}", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime, modifier = Modifier.width(26.dp))
                                OutlinedTextField(
                                    value = entry.weightKg,
                                    onValueChange = { w ->
                                        val updated = setsList.toMutableList()
                                        updated[setIdx] = entry.copy(weightKg = w.filter { it.isDigit() || it == '.' }.take(5))
                                        logsState[ex.name] = updated
                                    },
                                    label = { Text("kg") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = IronColors.VoltLime,
                                        unfocusedBorderColor = IronColors.Hairline,
                                        focusedTextColor = IronColors.CrispWhite,
                                        unfocusedTextColor = IronColors.CrispWhite
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = entry.reps,
                                    onValueChange = { r ->
                                        val updated = setsList.toMutableList()
                                        updated[setIdx] = entry.copy(reps = r.filter { it.isDigit() }.take(3))
                                        logsState[ex.name] = updated
                                    },
                                    label = { Text("reps") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = IronColors.VoltLime,
                                        unfocusedBorderColor = IronColors.Hairline,
                                        focusedTextColor = IronColors.CrispWhite,
                                        unfocusedTextColor = IronColors.CrispWhite
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Checkbox(
                                    checked = entry.completed,
                                    onCheckedChange = { checked ->
                                        val updated = setsList.toMutableList()
                                        updated[setIdx] = entry.copy(completed = checked)
                                        logsState[ex.name] = updated
                                        if (checked) startRest(ex.rest)
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = IronColors.VoltLime,
                                        checkmarkColor = IronColors.Obsidian,
                                        uncheckedColor = IronColors.SteelGray
                                    )
                                )
                            }
                            if (prevHint != "—") {
                                Text("Last: $prevHint", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 34.dp))
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(60, 90, 120).forEach { secs ->
                                Surface(
                                    color = IronColors.SlateSurface,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.clickable {
                                        restSecondsRemaining = secs
                                        isTimerRunning = true
                                    }
                                ) {
                                    Text("${secs}s", style = MaterialTheme.typography.bodyMedium, color = IronColors.VoltLime, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Finish CTA
        Surface(color = IronColors.Graphite, border = BorderStroke(1.dp, IronColors.Hairline)) {
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                Button(
                    onClick = { onFinishWorkout(logsState.toMap()) },
                    colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, null)
                    Spacer(Modifier.width(8.dp))
                    Text("FINISH & SAVE LOGS", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private fun vibratePhone(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            v.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    } catch (_: Exception) {
    }
}
