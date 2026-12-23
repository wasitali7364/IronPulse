package com.ironpulse.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.model.CoachMessage
import com.ironpulse.workout.ui.theme.IronColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoachChatScreen(
    planTitle: String,
    messages: List<CoachMessage>,
    isThinking: Boolean,
    onSendQuestion: (String) -> Unit,
    onBack: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val quickPrompts = listOf(
        "Make today 30 minutes",
        "My lower back feels sore",
        "Replace barbell exercises",
        "High-protein post-workout meal?"
    )

    Column(modifier = Modifier.fillMaxSize().background(IronColors.Obsidian)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = IronColors.CrispWhite)
            }
            Column {
                Text("ASK YOUR COACH", style = MaterialTheme.typography.labelLarge, color = IronColors.VoltLime)
                Text(planTitle, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        color = IronColors.Graphite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, IronColors.Hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Ask anything about this plan", style = MaterialTheme.typography.titleMedium)
                            Text("Try one of these quick questions:", style = MaterialTheme.typography.bodyMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                quickPrompts.forEach { q ->
                                    Surface(
                                        color = IronColors.VoltMuted,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, IronColors.VoltLime.copy(alpha = 0.5f)),
                                        modifier = Modifier.clickable { onSendQuestion(q) }
                                    ) {
                                        Text(q, style = MaterialTheme.typography.bodyMedium, color = IronColors.VoltLime, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        color = if (msg.isUser) IronColors.VoltMuted else IronColors.Graphite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (msg.isUser) IronColors.VoltLime.copy(alpha = 0.5f) else IronColors.Hairline),
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = IronColors.CrispWhite,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (isThinking) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(color = IronColors.VoltLime, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text("Coach is thinking...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Surface(color = IronColors.Graphite, border = BorderStroke(1.dp, IronColors.Hairline)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask about form, swaps, soreness...", color = IronColors.SteelGray) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IronColors.VoltLime,
                        unfocusedBorderColor = IronColors.Hairline,
                        focusedTextColor = IronColors.CrispWhite,
                        unfocusedTextColor = IronColors.CrispWhite
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    enabled = inputText.isNotBlank() && !isThinking,
                    onClick = {
                        onSendQuestion(inputText)
                        inputText = ""
                    }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = IronColors.VoltLime)
                }
            }
        }
    }
}
