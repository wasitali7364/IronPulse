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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.model.*
import com.ironpulse.workout.ui.theme.IronColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionnaireScreen(
    input: UserProfileInput,
    isGenerating: Boolean,
    errorMessage: String?,
    onUpdate: ((UserProfileInput) -> UserProfileInput) -> Unit,
    onResetProfile: () -> Unit,
    onBack: () -> Unit,
    onOpenApiSetup: () -> Unit,
    onGenerateWithGemini: () -> Unit,
    onGenerateOfflineFallback: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    val totalSteps = 4

    var ageText by remember(input.age) { mutableStateOf(input.age.toString()) }
    var heightText by remember(input.heightCm) { mutableStateOf(input.heightCm.toString()) }
    var weightText by remember(input.weightKg) { mutableStateOf(input.weightKg.toString()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IronColors.Obsidian)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar & Progress
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        enabled = !isGenerating,
                        onClick = { if (step > 1) step-- else onBack() }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = IronColors.CrispWhite
                        )
                    }
                    Text(
                        text = "STEP $step OF $totalSteps",
                        style = MaterialTheme.typography.labelLarge,
                        color = IronColors.VoltLime
                    )
                    IconButton(
                        enabled = !isGenerating,
                        onClick = {
                            onResetProfile()
                            ageText = "26"
                            heightText = "175"
                            weightText = "74"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reset saved profile",
                            tint = IronColors.SteelGray
                        )
                    }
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
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(errorMessage, style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                TextButton(onClick = onOpenApiSetup) {
                                    Text("Set API Key", color = IronColors.VoltLime)
                                }
                                TextButton(onClick = onGenerateOfflineFallback) {
                                    Text("Use Offline Mode", color = IronColors.CrispWhite)
                                }
                            }
                        }
                    }
                }
            }

            // Step Body
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                when (step) {
                    1 -> {
                        item {
                            SectionHeader(
                                title = "Your Physical Baseline",
                                subtitle = "Auto-saved for future workouts. Edit any value freely."
                            )
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                NumberField(
                                    label = "Age",
                                    value = ageText,
                                    onValueChange = { txt ->
                                        val digits = txt.filter { it.isDigit() }.take(2)
                                        ageText = digits
                                        digits.toIntOrNull()?.takeIf { it in 13..95 }?.let { age ->
                                            onUpdate { it.copy(age = age) }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                NumberField(
                                    label = "Ht (cm)",
                                    value = heightText,
                                    onValueChange = { txt ->
                                        val digits = txt.filter { it.isDigit() }.take(3)
                                        heightText = digits
                                        digits.toIntOrNull()?.takeIf { it in 120..230 }?.let { h ->
                                            onUpdate { it.copy(heightCm = h) }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                NumberField(
                                    label = "Wt (kg)",
                                    value = weightText,
                                    onValueChange = { txt ->
                                        val digits = txt.filter { it.isDigit() }.take(3)
                                        weightText = digits
                                        digits.toIntOrNull()?.takeIf { it in 35..220 }?.let { w ->
                                            onUpdate { it.copy(weightKg = w) }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        item {
                            FieldLabel("Gender")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Gender.entries.forEach { g ->
                                    SelectChip(
                                        text = g.label,
                                        selected = input.gender == g,
                                        onClick = { onUpdate { it.copy(gender = g) } }
                                    )
                                }
                            }
                        }
                        item {
                            FieldLabel("Current Activity Level & Routine")
                            GymTextField(
                                value = input.currentActivity,
                                onValueChange = { v -> onUpdate { it.copy(currentActivity = v) } },
                                placeholder = "e.g., Walking 3x/week, desk job, no lifting yet"
                            )
                        }
                    }

                    2 -> {
                        item {
                            SectionHeader(
                                title = "Goals & Split Style",
                                subtitle = "Choose your goal, experience, and whether you want single body-part days."
                            )
                        }
                        item {
                            FieldLabel("Primary Fitness Goal")
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                FitnessGoal.entries.forEach { goal ->
                                    OptionCard(
                                        title = goal.label,
                                        subtitle = goal.tagline,
                                        selected = input.primaryGoal == goal,
                                        onClick = { onUpdate { it.copy(primaryGoal = goal) } }
                                    )
                                }
                            }
                        }
                        item {
                            Surface(
                                color = if (input.preferSingleBodyPart) IronColors.VoltMuted else IronColors.Graphite,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, if (input.preferSingleBodyPart) IronColors.VoltLime else IronColors.Hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Single Body Part Workout", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "Focus each day on one muscle group (Bro Split / targeted session)",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        Switch(
                                            checked = input.preferSingleBodyPart,
                                            onCheckedChange = { checked ->
                                                onUpdate { it.copy(preferSingleBodyPart = checked) }
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = IronColors.Obsidian,
                                                checkedTrackColor = IronColors.VoltLime
                                            )
                                        )
                                    }

                                    if (input.preferSingleBodyPart) {
                                        Text("Select Target Muscle Group:", style = MaterialTheme.typography.bodyMedium, color = IronColors.VoltLime)
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf("Full Rotation", "Chest", "Back", "Shoulders", "Arms", "Legs", "Abs/Core").forEach { part ->
                                                SelectChip(
                                                    text = part,
                                                    selected = input.singleBodyPartTarget == part,
                                                    onClick = { onUpdate { it.copy(singleBodyPartTarget = part) } }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            FieldLabel("Training Experience Level")
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ExperienceLevel.entries.forEach { exp ->
                                    OptionCard(
                                        title = exp.label,
                                        subtitle = exp.subtitle,
                                        selected = input.experienceLevel == exp,
                                        onClick = { onUpdate { it.copy(experienceLevel = exp) } }
                                    )
                                }
                            }
                        }
                    }

                    3 -> {
                        item {
                            SectionHeader(
                                title = "Schedule & Equipment",
                                subtitle = "Builds your weekly split around the gear and time you actually have."
                            )
                        }
                        item {
                            FieldLabel("Training Days Per Week: ${input.daysPerWeek} Days")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (2..6).forEach { days ->
                                    SelectChip(
                                        text = "$days Days",
                                        selected = input.daysPerWeek == days,
                                        onClick = { onUpdate { it.copy(daysPerWeek = days) } }
                                    )
                                }
                            }
                        }
                        item {
                            FieldLabel("Session Length: ${input.sessionMinutes} min")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(30, 45, 60, 75, 90).forEach { mins ->
                                    SelectChip(
                                        text = "$mins min",
                                        selected = input.sessionMinutes == mins,
                                        onClick = { onUpdate { it.copy(sessionMinutes = mins) } }
                                    )
                                }
                            }
                        }
                        item {
                            FieldLabel("Equipment Availability")
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                EquipmentAccess.entries.forEach { eq ->
                                    OptionCard(
                                        title = eq.label,
                                        subtitle = eq.subtitle,
                                        selected = input.equipmentAccess == eq,
                                        onClick = { onUpdate { it.copy(equipmentAccess = eq) } }
                                    )
                                }
                            }
                        }
                        if (input.equipmentAccess == EquipmentAccess.BASIC_HOME) {
                            item {
                                FieldLabel("Select Available Home Equipment")
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Dumbbells", "Bench", "Pull-up Bar", "Resistance Bands").forEach { item ->
                                        val selected = item in input.homeEquipmentItems
                                        SelectChip(
                                            text = item,
                                            selected = selected,
                                            onClick = {
                                                onUpdate { cur ->
                                                    val next = cur.homeEquipmentItems.toMutableSet()
                                                    if (selected) next.remove(item) else next.add(item)
                                                    cur.copy(homeEquipmentItems = next)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            FieldLabel("Exercise Preferences / Dislikes (Optional)")
                            GymTextField(
                                value = input.exercisePreferences,
                                onValueChange = { v -> onUpdate { it.copy(exercisePreferences = v) } },
                                placeholder = "e.g., Enjoy dumbbells, prefer no burpees"
                            )
                        }
                    }

                    4 -> {
                        item {
                            SectionHeader(
                                title = "Safety, Health & Lifestyle",
                                subtitle = "Adapts movements for joint safety and tailors recovery guidance."
                            )
                        }
                        item {
                            FieldLabel("Past Injuries or Limitations (Select any)")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Knee", "Lower Back", "Shoulder", "Wrist/Elbow").forEach { inj ->
                                    val selected = inj in input.injuries
                                    SelectChip(
                                        text = inj,
                                        selected = selected,
                                        onClick = {
                                            onUpdate { cur ->
                                                val next = cur.injuries.toMutableSet()
                                                if (selected) next.remove(inj) else next.add(inj)
                                                cur.copy(injuries = next)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                        item {
                            GymTextField(
                                value = input.customInjuryNote,
                                onValueChange = { v -> onUpdate { it.copy(customInjuryNote = v) } },
                                placeholder = "Other injury or limitation notes (optional)"
                            )
                        }
                        item {
                            FieldLabel("Health Conditions & Medications (Optional)")
                            GymTextField(
                                value = input.healthConditions,
                                onValueChange = { v -> onUpdate { it.copy(healthConditions = v) } },
                                placeholder = "Health conditions (e.g., asthma, hypertension)"
                            )
                            Spacer(Modifier.height(8.dp))
                            GymTextField(
                                value = input.medications,
                                onValueChange = { v -> onUpdate { it.copy(medications = v) } },
                                placeholder = "Current medications (optional)"
                            )
                        }
                        item {
                            FieldLabel("Dietary Preference")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("High-Protein / Balanced", "Vegetarian", "Vegan", "Low-Carb").forEach { diet ->
                                    SelectChip(
                                        text = diet,
                                        selected = input.dietaryPreference == diet,
                                        onClick = { onUpdate { it.copy(dietaryPreference = diet) } }
                                    )
                                }
                            }
                        }
                        item {
                            FieldLabel("Stress Level")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StressLevel.entries.forEach { lvl ->
                                    SelectChip(
                                        text = lvl.label,
                                        selected = input.stressLevel == lvl,
                                        onClick = { onUpdate { it.copy(stressLevel = lvl) } }
                                    )
                                }
                            }
                        }
                        item {
                            FieldLabel("Sleep Quality")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SleepQuality.entries.forEach { sq ->
                                    SelectChip(
                                        text = sq.label,
                                        selected = input.sleepQuality == sq,
                                        onClick = { onUpdate { it.copy(sleepQuality = sq) } }
                                    )
                                }
                            }
                        }
                        item {
                            FieldLabel("Occupation Type")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OccupationType.entries.forEach { occ ->
                                    SelectChip(
                                        text = occ.label,
                                        selected = input.occupationType == occ,
                                        onClick = { onUpdate { it.copy(occupationType = occ) } }
                                    )
                                }
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Include Warm-up & Cool-down", style = MaterialTheme.typography.titleMedium)
                                    Text("Dynamic mobility & post-session stretching", style = MaterialTheme.typography.bodyMedium)
                                }
                                Switch(
                                    checked = input.includeWarmupCooldown,
                                    onCheckedChange = { checked ->
                                        onUpdate { it.copy(includeWarmupCooldown = checked) }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = IronColors.Obsidian,
                                        checkedTrackColor = IronColors.VoltLime
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Bottom CTA
            Surface(color = IronColors.Graphite, border = BorderStroke(1.dp, IronColors.Hairline)) {
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Button(
                        enabled = !isGenerating,
                        onClick = { if (step < totalSteps) step++ else onGenerateWithGemini() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IronColors.VoltLime,
                            contentColor = IronColors.Obsidian
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(
                            text = if (step < totalSteps) "CONTINUE" else "GENERATE WITH GEMINI",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        if (isGenerating) {
            Box(
                modifier = Modifier.fillMaxSize().background(IronColors.Obsidian.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = IronColors.Graphite,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, IronColors.VoltLime.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = IronColors.VoltLime)
                        Text("Designing Your Routine...", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Gemini is tailoring your split, form cues, and recovery plan.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 6.dp))
}

@Composable
private fun SelectChip(text: String, selected: Boolean, onClick: () -> Unit) {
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
private fun OptionCard(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) IronColors.VoltMuted else IronColors.Graphite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (selected) IronColors.VoltLime else IronColors.Hairline),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = if (selected) IronColors.VoltLime else IronColors.CrispWhite)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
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
private fun GymTextField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = IronColors.SteelGray) },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = IronColors.VoltLime,
            unfocusedBorderColor = IronColors.Hairline,
            focusedTextColor = IronColors.CrispWhite,
            unfocusedTextColor = IronColors.CrispWhite
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
