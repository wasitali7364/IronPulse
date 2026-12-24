package com.ironpulse.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.model.AppUser
import com.ironpulse.workout.ui.theme.IronColors

@Composable
fun UserSelectionScreen(
    users: List<AppUser>,
    onSelectUser: (AppUser) -> Unit,
    onAddUser: (String) -> Unit,
    onRemoveUser: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var newUserName by remember { mutableStateOf("") }
    var pendingDeleteUser by remember { mutableStateOf<AppUser?>(null) }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = IronColors.Graphite,
            title = { Text("Add New User", color = IronColors.CrispWhite) },
            text = {
                OutlinedTextField(
                    value = newUserName,
                    onValueChange = { newUserName = it },
                    label = { Text("Name") },
                    placeholder = { Text("e.g., Rahul, Priya", color = IronColors.SteelGray) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IronColors.VoltLime,
                        unfocusedBorderColor = IronColors.Hairline,
                        focusedLabelColor = IronColors.VoltLime,
                        unfocusedLabelColor = IronColors.SteelGray,
                        focusedTextColor = IronColors.CrispWhite,
                        unfocusedTextColor = IronColors.CrispWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newUserName.isNotBlank(),
                    onClick = {
                        onAddUser(newUserName)
                        newUserName = ""
                        showAddDialog = false
                    }
                ) {
                    Text("Add", color = IronColors.VoltLime)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = IronColors.CrispWhite)
                }
            }
        )
    }

    if (pendingDeleteUser != null) {
        val target = pendingDeleteUser!!
        AlertDialog(
            onDismissRequest = { pendingDeleteUser = null },
            containerColor = IronColors.Graphite,
            title = { Text("Remove ${target.name}?", color = IronColors.CrispWhite) },
            text = {
                Text(
                    "All saved workouts, logs, diet plans, and calorie history for ${target.name} will be permanently deleted.",
                    color = IronColors.SteelGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRemoveUser(target.id)
                    pendingDeleteUser = null
                }) {
                    Text("Remove", color = IronColors.CoralAlert)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteUser = null }) {
                    Text("Cancel", color = IronColors.CrispWhite)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IronColors.Obsidian)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = IronColors.VoltMuted, shape = RoundedCornerShape(12.dp)) {
                Icon(
                    imageVector = Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    tint = IronColors.VoltLime,
                    modifier = Modifier.padding(12.dp).size(26.dp)
                )
            }
            Column {
                Text("IRONPULSE", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                Text("Who's training today?", style = MaterialTheme.typography.headlineMedium)
            }
        }

        Text(
            text = "Select your profile to keep workouts, diet plans, and daily calories completely separate.",
            style = MaterialTheme.typography.bodyMedium
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(users, key = { it.id }) { user ->
                val initials = user.name.trim().split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "A" }
                Surface(
                    color = IronColors.Graphite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, IronColors.Hairline),
                    modifier = Modifier.fillMaxWidth().clickable { onSelectUser(user) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(color = IronColors.VoltMuted, shape = CircleShape, modifier = Modifier.size(44.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(initials, style = MaterialTheme.typography.titleMedium, color = IronColors.VoltLime, fontWeight = FontWeight.Bold)
                                }
                            }
                            Column {
                                Text(user.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Tap to continue", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        if (users.size > 1) {
                            IconButton(onClick = { pendingDeleteUser = user }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove user", tint = IronColors.CoralAlert)
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { showAddDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = IronColors.VoltLime, contentColor = IronColors.Obsidian),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("ADD NEW USER", style = MaterialTheme.typography.labelLarge)
        }
    }
}
