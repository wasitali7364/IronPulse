package com.ironpulse.workout.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.export.PlanExporter
import com.ironpulse.workout.model.ExercisePrescription
import com.ironpulse.workout.model.TrainingDay
import com.ironpulse.workout.model.WorkoutPlan
import com.ironpulse.workout.ui.theme.IronColors

@Composable
fun PlanDetailScreen(
    plan: WorkoutPlan,
    isSaved: Boolean,
    isBusy: Boolean,
    actionMessage: String?,
    onClearMessage: () -> Unit,
    onSavePlan: () -> Unit,
    onStartWorkout: (Int) -> Unit,
    onOpenCoach: () -> Unit,
    onSwapExercise: (Int, Int) -> Unit,
    onRegenerateDay: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var justSaved by remember(plan.id, isSaved) { mutableStateOf(isSaved) }
    var showExportMenu by remember { mutableStateOf(false) }
    var regenDayIndex by remember { mutableStateOf<Int?>(null) }
    var regenPrompt by remember { mutableStateOf("") }

    if (regenDayIndex != null) {
        val targetDay = plan.trainingDays.getOrNull(regenDayIndex!!)
        AlertDialog(
            onDismissRequest = { regenDayIndex = null },
            containerColor = IronColors.Graphite,
            title = { Text("Regenerate ${targetDay?.title ?: "Day"}", color = IronColors.CrispWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Tell Gemini how to tweak this single day (leave blank for fresh exercises).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = regenPrompt,
                        onValueChange = { regenPrompt = it },
                        placeholder = { Text("e.g., 30-min express, dumbbells only", color = IronColors.SteelGray) },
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
                    val idx = regenDayIndex!!
                    val note = regenPrompt
                    regenDayIndex = null
                    regenPrompt = ""
                    onRegenerateDay(idx, note)
                }) {
                    Text("Regenerate", color = IronColors.VoltLime)
                }
            },
            dismissButton = {
                TextButton(onClick = { regenDayIndex = null }) {
                    Text("Cancel", color = IronColors.CrispWhite)
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(IronColors.Obsidian)) {
        Scaffold(
            containerColor = IronColors.Obsidian,
            topBar = {
                Surface(color = IronColors.Obsidian) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = IronColors.CrispWhite)
                        }
                        Text("PERSONALIZED PLAN", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                        Row {
                            Box {
                                IconButton(onClick = { showExportMenu = true }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Export", tint = IronColors.CrispWhite)
                                }
                                DropdownMenu(
                                    expanded = showExportMenu,
                                    onDismissRequest = { showExportMenu = false },
                                    containerColor = IronColors.SlateSurface
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Export as PDF", color = IronColors.CrispWhite) },
                                        leadingIcon = { Icon(Icons.Rounded.PictureAsPdf, null, tint = IronColors.VoltLime) },
                                        onClick = {
                                            showExportMenu = false
                                            PlanExporter.sharePdf(context, plan)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Export as Markdown (.md)", color = IronColors.CrispWhite) },
                                        leadingIcon = { Icon(Icons.Rounded.Description, null, tint = IronColors.VoltLime) },
                                        onClick = {
                                            showExportMenu = false
                                            PlanExporter.shareMarkdown(context, plan)
                                        }
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    onSavePlan()
                                    justSaved = true
                                }
                            ) {
                                Icon(
                                    imageVector = if (justSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Save Workout",
                                    tint = if (justSaved) IronColors.VoltLime else IronColors.CrispWhite
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                Surface(color = IronColors.Graphite, border = BorderStroke(1.dp, IronColors.Hairline)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenCoach,
                            border = BorderStroke(1.dp, IronColors.VoltLime),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = IronColors.VoltLime, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("ASK COACH", color = IronColors.VoltLime, style = MaterialTheme.typography.labelLarge)
                        }
                        if (!justSaved) {
                            Button(
                                onClick = {
                                    onSavePlan()
                                    justSaved = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = IronColors.VoltLime,
                                    contentColor = IronColors.Obsidian
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("SAVE PLAN", style = MaterialTheme.typography.labelLarge)
                            }
                        } else {
                            Button(
                                onClick = { onStartWorkout(0) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = IronColors.VoltLime,
                                    contentColor = IronColors.Obsidian
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("START DAY 1", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
            ) {
                if (actionMessage != null) {
                    item {
                        Surface(
                            color = IronColors.VoltMuted,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, IronColors.VoltLime.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth().clickable { onClearMessage() }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(actionMessage, style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite, modifier = Modifier.weight(1f))
                                Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = IronColors.VoltLime, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                item {
                    Text(plan.title, style = MaterialTheme.typography.headlineMedium)
                    if (justSaved) {
                        Spacer(Modifier.height(4.dp))
                        Text("Saved in My Workout List", style = MaterialTheme.typography.bodyMedium, color = IronColors.Emerald)
                    }
                }

                // 1. Personal Profile Analysis
                item {
                    PlanSectionCard(title = "1. Personal Profile Analysis") {
                        Text(plan.profileAnalysis, style = MaterialTheme.typography.bodyLarge)
                    }
                }

                // 2. Gym Routine Overview
                item {
                    PlanSectionCard(title = "2. Gym Routine Overview") {
                        Text("Recommended Split: ${plan.splitName}", style = MaterialTheme.typography.titleMedium, color = IronColors.VoltLime)
                        Spacer(Modifier.height(6.dp))
                        Text(plan.splitRationale, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        Text("Weekly Schedule:", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        plan.weeklyScheduleOutline.forEach { dayLine ->
                            Text("• $dayLine", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite)
                        }
                    }
                }

                // 3. Detailed Workout Plan
                item {
                    Text("3. Detailed Workout Plan", style = MaterialTheme.typography.titleLarge)
                }
                itemsIndexed(plan.trainingDays, key = { idx, d -> "${plan.id}_${d.dayNumber}_$idx" }) { dayIdx, day ->
                    TrainingDayCard(
                        day = day,
                        initiallyExpanded = dayIdx == 0,
                        onStartWorkout = { onStartWorkout(dayIdx) },
                        onRegenerateDay = {
                            regenPrompt = ""
                            regenDayIndex = dayIdx
                        },
                        onSwapExercise = { exIdx -> onSwapExercise(dayIdx, exIdx) }
                    )
                }

                // 4. Progression Guidance
                item {
                    PlanSectionCard(title = "4. Progression Guidance") {
                        plan.progressionGuidance.forEach { tip ->
                            Text("• $tip", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite, modifier = Modifier.padding(bottom = 6.dp))
                        }
                    }
                }

                // 5. Cardio Recommendations
                item {
                    PlanSectionCard(title = "5. Cardio Recommendations") {
                        Text(plan.cardioRecommendations, style = MaterialTheme.typography.bodyLarge)
                    }
                }

                // 6. Lifestyle & Nutrition Notes
                item {
                    PlanSectionCard(title = "6. Lifestyle & Nutrition Notes") {
                        plan.lifestyleAndNutritionNotes.forEach { note ->
                            Text("• $note", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite, modifier = Modifier.padding(bottom = 6.dp))
                        }
                    }
                }

                // 7. Important Disclaimers
                item {
                    Surface(
                        color = IronColors.CoralMuted,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, IronColors.CoralAlert.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = IronColors.CoralAlert)
                                Text("7. Important Disclaimers & Safety", style = MaterialTheme.typography.titleMedium, color = IronColors.CoralAlert)
                            }
                            plan.disclaimers.forEach { item ->
                                Text("• $item", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite)
                            }
                        }
                    }
                }
            }
        }

        if (isBusy) {
            Box(
                modifier = Modifier.fillMaxSize().background(IronColors.Obsidian.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.VoltLime)) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = IronColors.VoltLime, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        Text("Updating with Gemini...", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanSectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = IronColors.Graphite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, IronColors.Hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun TrainingDayCard(
    day: TrainingDay,
    initiallyExpanded: Boolean,
    onStartWorkout: () -> Unit,
    onRegenerateDay: () -> Unit,
    onSwapExercise: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }

    Surface(
        color = IronColors.Graphite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (expanded) IronColors.VoltLime.copy(alpha = 0.5f) else IronColors.Hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(day.title, style = MaterialTheme.typography.titleMedium, color = IronColors.VoltLime)
                    Text(day.focus, style = MaterialTheme.typography.bodyMedium)
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = IronColors.SteelGray
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onStartWorkout,
                            colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("START DAY", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onRegenerateDay,
                            border = BorderStroke(1.dp, IronColors.Hairline),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Icon(Icons.Rounded.Autorenew, null, tint = IronColors.VoltLime, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("EDIT DAY", color = IronColors.CrispWhite, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Text("Warm-up", style = MaterialTheme.typography.titleMedium)
                    day.warmup.forEach { w -> Text("• $w", style = MaterialTheme.typography.bodyMedium) }

                    day.exercises.forEachIndexed { idx, ex ->
                        ExerciseBlock(
                            index = idx + 1,
                            ex = ex,
                            onSwap = { onSwapExercise(idx) }
                        )
                    }

                    Text("Cool-down", style = MaterialTheme.typography.titleMedium)
                    day.cooldown.forEach { c -> Text("• $c", style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}

@Composable
private fun ExerciseBlock(index: Int, ex: ExercisePrescription, onSwap: () -> Unit) {
    Surface(color = IronColors.SlateSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Exercise $index: ${ex.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onSwap, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap Exercise", tint = IronColors.VoltLime)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricPill("Sets: ${ex.sets}")
                MetricPill("Reps: ${ex.reps}")
                MetricPill("Rest: ${ex.rest}")
            }
            Text("Muscles: ${ex.musclesTargeted}", style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite)
            Text("Form Cues: ${ex.formCues}", style = MaterialTheme.typography.bodyMedium)
            Text("Avoid Mistake: ${ex.commonMistakes}", style = MaterialTheme.typography.bodyMedium, color = IronColors.CoralAlert)
        }
    }
}

@Composable
private fun MetricPill(text: String) {
    Surface(color = IronColors.Obsidian, shape = RoundedCornerShape(6.dp)) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = IronColors.VoltLime, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}
