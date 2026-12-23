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
import com.ironpulse.workout.ui.theme.IronColors
import kotlin.math.roundToInt

@Composable
fun CalculatorScreen(onBack: () -> Unit) {
    var workingText by remember { mutableStateOf("80") }
    var barWeight by remember { mutableStateOf(20.0) }

    val workingWeight = workingText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    fun roundToPlate(w: Double): Double = ((w / 2.5).roundToInt() * 2.5).coerceAtLeast(barWeight)

    fun platesPerSide(total: Double): String {
        var remaining = (total - barWeight) / 2.0
        if (remaining <= 0.0) return "Bar only"
        val plates = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
        val result = mutableListOf<String>()
        for (p in plates) {
            val count = (remaining / p).toInt()
            if (count > 0) {
                val label = if (p % 1.0 == 0.0) "${p.toInt()}" else "$p"
                result.add("${count}×${label}kg")
                remaining -= count * p
            }
        }
        return if (result.isEmpty()) "Bar only" else result.joinToString(" + ")
    }

    val warmupSets = listOf(
        Triple("Set 1 (Empty Bar)", barWeight, "10 reps"),
        Triple("Set 2 (~50%)", roundToPlate(workingWeight * 0.50), "5–8 reps"),
        Triple("Set 3 (~70%)", roundToPlate(workingWeight * 0.70), "3–5 reps"),
        Triple("Set 4 (~85%)", roundToPlate(workingWeight * 0.85), "1–2 reps"),
        Triple("Working Weight", workingWeight.coerceAtLeast(barWeight), "Target reps")
    )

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
                Text("WARM-UP & PLATE CALCULATOR", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
            }
        }

        item {
            Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = workingText,
                        onValueChange = { workingText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                        label = { Text("Working Set Weight (kg)") },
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
                    Text("Barbell Weight:", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(20.0, 15.0, 10.0).forEach { bw ->
                            val selected = barWeight == bw
                            Surface(
                                color = if (selected) IronColors.VoltMuted else IronColors.SlateSurface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (selected) IronColors.VoltLime else IronColors.Hairline),
                                modifier = Modifier.clickable { barWeight = bw }
                            ) {
                                Text(
                                    "${bw.toInt()} kg",
                                    color = if (selected) IronColors.VoltLime else IronColors.CrispWhite,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("RAMP-UP SETS & PLATES PER SIDE", style = MaterialTheme.typography.labelLarge, color = IronColors.SteelGray)
        }

        warmupSets.forEachIndexed { idx, (label, weight, reps) ->
            item {
                val isWorking = idx == warmupSets.lastIndex
                Surface(
                    color = if (isWorking) IronColors.VoltMuted else IronColors.Graphite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isWorking) IronColors.VoltLime else IronColors.Hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.titleMedium, color = if (isWorking) IronColors.VoltLime else IronColors.CrispWhite)
                            Text("Per side: ${platesPerSide(weight)}", style = MaterialTheme.typography.bodyMedium)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val wStr = if (weight % 1.0 == 0.0) "${weight.toInt()} kg" else "$weight kg"
                            Text(wStr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = IronColors.VoltLime)
                            Text(reps, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
