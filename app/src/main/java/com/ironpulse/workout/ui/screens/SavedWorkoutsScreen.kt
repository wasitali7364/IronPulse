package com.ironpulse.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.model.WorkoutPlan
import com.ironpulse.workout.ui.theme.IronColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedWorkoutsScreen(
    savedWorkouts: List<WorkoutPlan>,
    onOpenPlan: (WorkoutPlan) -> Unit,
    onRenamePlan: (String, String) -> Unit,
    onDuplicatePlan: (String) -> Unit,
    onDeletePlan: (String) -> Unit
) {
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var renameTarget by remember { mutableStateOf<WorkoutPlan?>(null) }
    var renameText by remember { mutableStateOf("") }

    if (pendingDeleteId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            containerColor = IronColors.Graphite,
            title = { Text("Delete Workout?", color = IronColors.CrispWhite) },
            text = { Text("This removes the saved routine from your list.", color = IronColors.SteelGray) },
            confirmButton = {
                TextButton(onClick = {
                    pendingDeleteId?.let(onDeletePlan)
                    pendingDeleteId = null
                }) {
                    Text("Delete", color = IronColors.CoralAlert)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text("Cancel", color = IronColors.CrispWhite)
                }
            }
        )
    }

    if (renameTarget != null) {
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = IronColors.Graphite,
            title = { Text("Rename Workout", color = IronColors.CrispWhite) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IronColors.VoltLime,
                        unfocusedBorderColor = IronColors.Hairline,
                        focusedTextColor = IronColors.CrispWhite,
                        unfocusedTextColor = IronColors.CrispWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    renameTarget?.let { onRenamePlan(it.id, renameText) }
                    renameTarget = null
                }) {
                    Text("Save", color = IronColors.VoltLime)
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text("Cancel", color = IronColors.CrispWhite)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(IronColors.Obsidian).padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("MY SAVED WORKOUT LIST", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
            Spacer(Modifier.height(4.dp))
            Text("Saved Routines", style = MaterialTheme.typography.headlineMedium)
        }

        if (savedWorkouts.isEmpty()) {
            item {
                Surface(
                    color = IronColors.Graphite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, IronColors.Hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Your list is empty", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Generate a personalized workout from the Train tab and tap Save to store it here.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            items(savedWorkouts, key = { it.id }) { plan ->
                val formattedDate = remember(plan.createdAtEpochMs) {
                    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(plan.createdAtEpochMs))
                }
                Surface(
                    color = IronColors.Graphite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, IronColors.Hairline),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenPlan(plan) }
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(plan.title, style = MaterialTheme.typography.titleMedium)
                        Text("${plan.splitName} • Saved $formattedDate", style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(onClick = {
                                renameText = plan.title
                                renameTarget = plan
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Rename", tint = IronColors.VoltLime)
                            }
                            IconButton(onClick = { onDuplicatePlan(plan.id) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate", tint = IronColors.CrispWhite)
                            }
                            IconButton(onClick = { pendingDeleteId = plan.id }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = IronColors.CoralAlert)
                            }
                        }
                    }
                }
            }
        }
    }
}
