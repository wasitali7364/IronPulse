package com.ironpulse.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.model.WorkoutPlan
import com.ironpulse.workout.ui.theme.IronColors

private val motivationalQuotes = listOf(
    "Discipline is built one rep at a time.",
    "Train for strength. Show up for consistency.",
    "No shortcuts. Just progressive overload.",
    "Earn the body you want through daily execution."
)

@Composable
fun HomeScreen(
    activeUserName: String,
    savedWorkouts: List<WorkoutPlan>,
    hasApiKey: Boolean,
    onSwitchUser: () -> Unit,
    onOpenApiSetup: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenRecipes: () -> Unit,
    onStartNewWorkout: () -> Unit,
    onOpenSavedList: () -> Unit,
    onOpenPlan: (WorkoutPlan) -> Unit
) {
    val quote = remember { motivationalQuotes.random() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(IronColors.Obsidian).padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.clickable(onClick = onSwitchUser)
                ) {
                    Surface(color = IronColors.VoltMuted, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.Person, contentDescription = "Switch User", tint = IronColors.VoltLime, modifier = Modifier.padding(10.dp).size(22.dp))
                    }
                    Column {
                        Text("ACTIVE USER • SWITCH", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                        Text(activeUserName, style = MaterialTheme.typography.headlineMedium, maxLines = 1)
                    }
                }

                Surface(
                    color = if (hasApiKey) IronColors.VoltMuted else IronColors.CoralMuted,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (hasApiKey) IronColors.VoltLime.copy(alpha = 0.6f) else IronColors.CoralAlert.copy(alpha = 0.6f)),
                    modifier = Modifier.clickable(onClick = onOpenApiSetup)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = "API Setup", tint = if (hasApiKey) IronColors.VoltLime else IronColors.CoralAlert, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (hasApiKey) "Gemini" else "API Key",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (hasApiKey) IronColors.VoltLime else IronColors.CoralAlert,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Motivational Hero Card
        item {
            Surface(color = IronColors.Graphite, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = IronColors.VoltLime, modifier = Modifier.size(18.dp))
                        Text("DAILY MINDSET", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                    }
                    Text("\"$quote\"", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Build balanced or single body-part workouts tailored to your profile, goals, and equipment.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = onStartNewWorkout,
                        colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("GENERATE NEW WORKOUT", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Quick Tools Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickToolCard(Icons.Rounded.ShowChart, "History, Weight & Progress", "Body weight chart, PRs & workout logs", onOpenProgress)
                QuickToolCard(Icons.Rounded.MenuBook, "Healthy Recipe Generator", "Custom macro-matched recipes by goal", onOpenRecipes)
                QuickToolCard(Icons.Rounded.Calculate, "Warm-up & Plate Calculator", "Ramp-up sets + plates per side", onOpenCalculator)
            }
        }

        // Saved Workouts Preview
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("MY SAVED WORKOUTS (${savedWorkouts.size})", style = MaterialTheme.typography.labelLarge, color = IronColors.SteelGray)
                if (savedWorkouts.isNotEmpty()) {
                    Text("View All", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime, modifier = Modifier.clickable { onOpenSavedList() })
                }
            }
        }

        if (savedWorkouts.isEmpty()) {
            item {
                Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No saved routines yet", style = MaterialTheme.typography.titleMedium)
                        Text("Generate your first personalized plan above and save it here for quick gym access.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(savedWorkouts.take(3), key = { it.id }) { plan ->
                SavedPlanSummaryCard(plan = plan, onClick = { onOpenPlan(plan) })
            }
        }
    }
}

@Composable
fun SavedPlanSummaryCard(plan: WorkoutPlan, onClick: () -> Unit) {
    Surface(color = IronColors.Graphite, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, IronColors.Hairline), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(plan.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = IronColors.VoltMuted, shape = RoundedCornerShape(8.dp)) {
                        Text(plan.goalLabel, style = MaterialTheme.typography.bodyMedium, color = IronColors.VoltLime, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                    Surface(color = IronColors.SlateSurface, shape = RoundedCornerShape(8.dp)) {
                        Text("${plan.daysPerWeek} Days/Wk", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Open", tint = IronColors.SteelGray)
        }
    }
}


@Composable
private fun QuickToolCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        color = IronColors.Graphite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, IronColors.Hairline),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                Surface(color = IronColors.VoltMuted, shape = RoundedCornerShape(10.dp)) {
                    Icon(icon, contentDescription = null, tint = IronColors.VoltLime, modifier = Modifier.padding(10.dp).size(20.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = IronColors.SteelGray)
        }
    }
}
